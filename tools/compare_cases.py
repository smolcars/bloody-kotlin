#!/usr/bin/env python3
"""Compile each case in tests/cases with both compilers and compare what the programs do.

A file is one case, or several if lines `// CASE: name` divide it. Each starts with what is before the first of them.
`// FILE: name` starts each source; text before the first one is Main.kt. Sources under `lib/` form a library that
Main uses. Every mix of compilers has to work then. Those under `hidden/` form one that only the library uses, and
its classes aren't there when Main compiles, only when it runs. The same goes for the library's own package `hidden`.
Those under `root/` are only there for options that name $SRC/root.
The program is the `main` in Main.kt. The classes that ours writes have to have line numbers, and no loop in them may
start with values on the stack. Header lines, which may be anywhere, say
  // PLUGIN: serialization    also compose, metro or parcelize, on both sides
  // LIBRARY: friend          Main is the library's test module, which sees its internals
  // REJECT: text             both must refuse Main with errors on the same lines, and our output must contain the text,
                              or each of several
  // OTHER LINES: reason      with REJECT, why ours are on other lines
  // KNOWN BUG: mix: text     with this mix, as `ours then jetbrains`, Main compiles and then fails with the text, for now
  // WRONG CLASSES: text      a part of what is wrong with the lines or loops of our classes, for now
  // UNSUPPORTED: text        the same text for ours alone, where JetBrains' compiler accepts Main or breaks
  // MESSAGES: options        with these options, if any, both must print the same errors and
                              warnings for Main, which doesn't run. $SRC is the sources' directory
  // NAMES: options           the same, but of the messages only the names, the places and their order are compared.
                              Only JetBrains' compiler gets -Xreport-all-warnings, as ours needs no option for them
  // ONLY OURS: message       with NAMES, a message as `Main.kt:1:2: warning: NAME` that ours has and JetBrains' doesn't
  // ONLY JETBRAINS: message  the other way round
  // OTHER COLUMNS: places    with NAMES, where ours has a message that JetBrains' has in another column of the line.
                              The order of all others is still compared
  // OTHER ORDER: reason      with NAMES, why ours are in another order, for now
  // OPTIONS: options         Main is compiled with these options. $METRO starts the name of one of Metro's
  // HIDDEN: jetbrains        JetBrains' compiler compiles hidden/ in every mix
  // LIBRARY OPTIONS: options and the library with these
  // LIBRARY PLUGIN: name     only the library is compiled with this plugin
  // WITH: variables          more jars for every compile and run, in environment variables such as KC_ANVIL_JAR
  // JAVA: folder             Java classes for both, as Android's, from this folder of tests/fixtures/testdata
  // PRINTS: text             ours has to print these lines, one after each PRINTS, and JetBrains' plugin fails on this
                              program or prints something else
  // LIBRARY: metro           it has Metro's declarations, which JetBrains' plugin reads only from
                              its own classes: don't try ours with it
  // LIBRARY: factories       the same, but ours writes what the plugin reads

In a refused case of a file with several, each of our errors must have one of the texts.
"""
import argparse
import base64
import binascii
from collections import Counter
from concurrent.futures import ThreadPoolExecutor
import difflib
import hashlib
import json
import os
from pathlib import Path
import queue
import re
import select
import shutil
import subprocess
import tempfile
import threading
import time

from apps.artifacts import ROOT, verified_origin, workspace
from classfile import class_problems

CASES = ROOT / "tests/cases"
WORKER_SOURCE = Path(__file__).resolve().parent / "CaseWorker.java"
OURS, JETBRAINS = "ours", "jetbrains"
PLUGINS = {"serialization": ("KC_SERIALIZATION_CP", "kotlinx-serialization-compiler-plugin.jar"),
           "compose": ("KC_COMPOSE_CP", "compose-compiler-plugin.jar"),
           "metro": ("KC_METRO_CP", None),
           "parcelize": (None, "parcelize-compiler.jar")}
HEADERS = ("PLUGIN", "MESSAGES", "NAMES", "OPTIONS", "LIBRARY", "HIDDEN", "LIBRARY OPTIONS", "LIBRARY PLUGIN", "WITH", "JAVA", "OTHER LINES", "OTHER COLUMNS", "OTHER ORDER")
SEVERAL = ("REJECT", "UNSUPPORTED", "PRINTS")
ONLY = ("ONLY OURS", "ONLY JETBRAINS")
BUG = "KNOWN BUG"
WRONG = "WRONG CLASSES"
FACTORIES = ["-P", "plugin:dev.zacsweers.metro.compiler:generate-factories=true"]


def cases(path):
    """The text of each case in a file by its name."""
    start, *parts = re.split(r"^// CASE: (.+)(?:\n|\Z)", path.read_text(), flags=re.M)
    found = {f"{path.stem}/{name}": start + text for name, text in zip(parts[::2], parts[1::2])}
    if len(found) * 2 != len(parts):
        raise ValueError(f"Two cases in {path} have the same name")
    return found or {path.stem: start}


def read(text):
    """Split a case into its header options and the sources of the hidden module, the library and the program."""
    options, name = {}, "Main.kt"
    modules = {"hidden": {}, "lib": {}, "": {}}
    for line in text.splitlines(keepends=True):
        if match := re.match(r"// FILE: (\S+)", line):
            name = match[1]
        elif (match := re.match(r"// ([A-Z]{2,}(?: [A-Z]+)*):(.*)", line)) and match[1] in HEADERS:
            options[match[1]] = match[2].strip()
        elif match and match[1] in (*SEVERAL, *ONLY, BUG, WRONG):
            options.setdefault(match[1], []).append(match[2][1:])
        elif match:
            raise ValueError(f"No case has a header {match[1]}")
        else:
            files = modules.get(name.partition("/")[0], modules[""])
            files[name] = files.get(name, "") + line
    if len({*SEVERAL, "MESSAGES", "NAMES"} & options.keys()) > 1:
        raise ValueError("A case expects one kind of result")
    if {*ONLY, "OTHER COLUMNS"} & options.keys() and "NAMES" not in options:
        raise ValueError("Only the names of messages can have known differences")
    if options.get("OTHER COLUMNS") == "":
        raise ValueError("OTHER COLUMNS needs the places")
    return options, modules["hidden"], modules["lib"], {k: v for k, v in modules[""].items() if v.strip()}


def clean_output(text):
    """Leave out what a JVM says about its environment, and nothing else."""
    return re.sub(r".*JAVA_TOOL_OPTIONS.*\n?", "", text)


def run(*args):
    result = subprocess.run([str(a) for a in args], stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
    return result.returncode, clean_output(result.stdout)


def _kotlinc_command(kotlin, assertions=False):
    if os.name == "nt":
        compiler_jar = kotlin / "lib/kotlin-compiler.jar"
        if compiler_jar.is_file():
            # Invoke java.exe directly on Windows so cmd.exe batch parsing
            # does not split -Xplugin=... or semicolon-delimited -cp entries.
            return ["java", *(["-ea"] if assertions else []), "-cp", compiler_jar, "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler"]
        command = [kotlin / "bin/kotlinc.bat"]
    else:
        command = [kotlin / "bin/kotlinc"]
    return [*command, *(["-J-ea"] if assertions else [])]


def _encode(text):
    return base64.b64encode(str(text).encode("utf-8")).decode("ascii")


def _decode(text):
    return base64.b64decode(text.encode("ascii"), validate=True).decode("utf-8", errors="replace")


class _WorkerPool:
    """Bounded pool of lazy persistent CaseWorker JVMs."""

    def __init__(self, command, size):
        if os.name != "posix":
            raise RuntimeError("_WorkerPool requires POSIX")
        self._command = [str(a) for a in command]
        self._slots = queue.Queue()
        self._lock = threading.Lock()
        self._procs = []
        for _ in range(max(1, size)):
            self._slots.put(None)

    def _spawn(self):
        proc = subprocess.Popen(
            self._command,
            stdin=subprocess.PIPE,
            stdout=subprocess.PIPE,
            stderr=subprocess.DEVNULL,
        )
        with self._lock:
            self._procs.append(proc)
        return proc

    @staticmethod
    def _readline_deadline(stream, timeout):
        fd = stream.fileno()
        deadline = time.monotonic() + timeout
        buf = bytearray()
        while True:
            remaining = deadline - time.monotonic()
            if remaining <= 0:
                return None
            if not select.select([fd], [], [], remaining)[0]:
                return None
            chunk = os.read(fd, 4096)
            if not chunk:
                return None
            buf.extend(chunk)
            if b"\n" in chunk:
                break
        line = bytes(buf)
        return line if line.endswith(b"\n") else None

    def _discard(self, proc):
        if proc is None:
            return
        try:
            proc.stdin.close()
        except OSError:
            pass
        try:
            proc.terminate()
            proc.wait(timeout=5)
        except (OSError, subprocess.TimeoutExpired):
            try:
                proc.kill()
                proc.wait(timeout=5)
            except (OSError, subprocess.TimeoutExpired):
                pass
        finally:
            try:
                proc.stdout.close()
            except OSError:
                pass
        with self._lock:
            if proc in self._procs:
                self._procs.remove(proc)

    def call(self, kind, *args, timeout=120.0):
        proc = self._slots.get()
        try:
            if proc is None or proc.poll() is not None:
                if proc is not None:
                    self._discard(proc)
                proc = self._spawn()
            line = ("\t".join([kind, *(_encode(a) for a in args)]) + "\n").encode("utf-8")
            proc.stdin.write(line)
            proc.stdin.flush()
            raw = self._readline_deadline(proc.stdout, timeout)
            if raw is None:
                self._discard(proc)
                proc = None
                return None
            reply = raw.decode("utf-8", errors="strict")
            if "\t" not in reply:
                self._discard(proc)
                proc = None
                return None
            code_str, b64 = reply.rstrip("\r\n").split("\t", 1)
            code = int(code_str)
            if code < 0:
                self._discard(proc)
                proc = None
                return None
            return code, clean_output(_decode(b64))
        except (OSError, ValueError, binascii.Error):
            self._discard(proc)
            proc = None
            return None
        finally:
            self._slots.put(proc)

    def close(self):
        with self._lock:
            procs = list(self._procs)
            self._procs.clear()
        for proc in procs:
            try:
                proc.stdin.close()
            except OSError:
                pass
        for proc in procs:
            try:
                proc.wait(timeout=5)
            except subprocess.TimeoutExpired:
                try:
                    proc.kill()
                    proc.wait(timeout=5)
                except (OSError, subprocess.TimeoutExpired):
                    pass
            finally:
                try:
                    proc.stdout.close()
                except OSError:
                    pass


class _KcPool:
    """Bounded pool of lazy persistent `bloody-kotlin -serve` processes."""

    def __init__(self, binary, size):
        if os.name != "posix":
            raise RuntimeError("_KcPool requires POSIX")
        self._command = [str(binary), "-serve"]
        self._slots = queue.Queue()
        self._lock = threading.Lock()
        self._procs = []
        for _ in range(max(1, size)):
            self._slots.put(None)

    def _spawn(self):
        stderr_file = tempfile.TemporaryFile(dir=os.environ.get("TMPDIR"))
        try:
            proc = subprocess.Popen(
                self._command,
                stdin=subprocess.PIPE,
                stdout=subprocess.PIPE,
                stderr=stderr_file,
            )
        except BaseException:
            stderr_file.close()
            raise
        entry = (proc, stderr_file)
        with self._lock:
            self._procs.append(entry)
        return entry

    def _read_and_close_stderr(self, stderr_file):
        err_text = ""
        try:
            stderr_file.seek(0)
            err_text = stderr_file.read().decode("utf-8", errors="replace")
        except OSError:
            pass
        finally:
            try:
                stderr_file.close()
            except OSError:
                pass
        return err_text

    def _discard(self, entry):
        if entry is None:
            return ""
        proc, stderr_file = entry
        try:
            proc.stdin.close()
        except OSError:
            pass
        try:
            proc.terminate()
            proc.wait(timeout=5)
        except (OSError, subprocess.TimeoutExpired):
            try:
                proc.kill()
                proc.wait(timeout=5)
            except (OSError, subprocess.TimeoutExpired):
                pass
        finally:
            try:
                proc.stdout.close()
            except OSError:
                pass
        err_text = self._read_and_close_stderr(stderr_file)
        with self._lock:
            if entry in self._procs:
                self._procs.remove(entry)
        return err_text

    def _retire(self, entry, timeout=5.0):
        """Close stdin and require an orderly exit-0 shutdown; return error text or None."""
        proc, stderr_file = entry
        try:
            proc.stdin.close()
        except OSError:
            pass
        timed_out = False
        try:
            proc.wait(timeout=timeout)
        except subprocess.TimeoutExpired:
            timed_out = True
            try:
                proc.kill()
                proc.wait(timeout=5)
            except (OSError, subprocess.TimeoutExpired):
                pass
        finally:
            try:
                proc.stdout.close()
            except OSError:
                pass
        detail = self._read_and_close_stderr(stderr_file).strip()
        with self._lock:
            if entry in self._procs:
                self._procs.remove(entry)
        if timed_out:
            return f"kc -serve: worker timed out on shutdown\n{detail}" if detail else "kc -serve: worker timed out on shutdown"
        if proc.returncode != 0:
            msg = f"kc -serve: worker exited with code {proc.returncode}"
            return f"{msg}\n{detail}" if detail else msg
        return None

    def compile(self, args, timeout=120.0):
        entry = self._slots.get()
        try:
            if entry is not None and entry[0].poll() is not None:
                rc = entry[0].returncode
                detail = self._discard(entry).strip()
                entry = None
                msg = f"kc -serve: worker exited unexpectedly (code {rc})"
                if detail:
                    msg = f"{msg}\n{detail}"
                raise RuntimeError(msg)
            if entry is None:
                entry = self._spawn()
            proc = entry[0]
            line = (json.dumps([str(a) for a in args]) + "\n").encode("utf-8")
            proc.stdin.write(line)
            proc.stdin.flush()
            raw = _WorkerPool._readline_deadline(proc.stdout, timeout)
            if raw is None:
                detail = self._discard(entry).strip()
                entry = None
                msg = f"kc -serve: exited unexpectedly or timed out: {detail}" if detail else "kc -serve: exited unexpectedly or timed out"
                raise RuntimeError(msg)
            reply = json.loads(raw.decode("utf-8", errors="strict"))
            if (not isinstance(reply, dict)
                    or type(reply.get("code")) is not int
                    or not isinstance(reply.get("out"), str)
                    or not isinstance(reply.get("exit", False), bool)):
                detail = self._discard(entry).strip()
                entry = None
                preview = raw.decode("utf-8", errors="replace").strip()[:200]
                msg = f"kc -serve: malformed reply: {preview}"
                if detail:
                    msg = f"{msg}\n{detail}"
                raise RuntimeError(msg)
            code, out = reply["code"], reply["out"]
            if reply.get("exit"):
                shutdown_err = self._retire(entry)
                entry = None
                if shutdown_err is not None:
                    raise RuntimeError(shutdown_err)
            return code, clean_output(out)
        except (OSError, ValueError) as exc:
            detail = self._discard(entry).strip() if entry is not None else ""
            entry = None
            msg = f"kc -serve: {exc}"
            if detail:
                msg = f"{msg}\n{detail}"
            raise RuntimeError(msg) from exc
        finally:
            self._slots.put(entry)

    def close(self, timeout=5.0):
        with self._lock:
            entries = list(self._procs)
            self._procs.clear()
        for proc, _ in entries:
            try:
                proc.stdin.close()
            except OSError:
                pass
        errors = []
        for entry in entries:
            err = self._retire(entry, timeout=timeout)
            if err is not None:
                errors.append(err)
        if errors:
            raise RuntimeError("\n".join(errors))


class _HashMemo:
    """Thread-safe memoized SHA-256 digest cache for immutable JARs and tools."""

    def __init__(self):
        self._lock = threading.Lock()
        self._files = {}

    def file_digest(self, path):
        path = Path(path)
        st = path.stat()
        key = (str(path), st.st_size, st.st_mtime_ns)
        with self._lock:
            hit = self._files.get(key)
        if hit is not None:
            return hit
        h = hashlib.sha256()
        with path.open("rb") as stream:
            for chunk in iter(lambda: stream.read(1 << 20), b""):
                h.update(chunk)
        value = h.digest()
        with self._lock:
            self._files[key] = value
        return value


def _cache_root(use_cache):
    if not use_cache:
        return None
    raw = os.environ.get("KC_KOTLINC_CACHE")
    if raw:
        if raw.strip().lower() in ("off", "0", "false"):
            return None
        path = Path(raw)
        if not path.is_absolute():
            raise ValueError(f"KC_KOTLINC_CACHE must be an absolute path, or off/0/false: {raw!r}")
        return path / "cases-v2"
    if os.environ.get("BLOODY_KOTLIN_WORK"):
        return workspace() / "cache/cases-v2"
    return None


class CaseRuntime:
    """Shared worker JVMs, optional kc -serve pool, and content-addressed JetBrains cache.

    With `assertions`, kotlinc also checks the classes that it inlines from. It breaks on some of its own then.
    """

    def __init__(self, jobs=4, use_cache=True, compiler=None, assertions=False):
        self.jobs = max(1, jobs)
        self.hashes = _HashMemo()
        self._compiler, self.assertions = compiler, assertions
        self.cache_dir = _cache_root(use_cache)
        if self.cache_dir is not None:
            self.cache_dir.mkdir(parents=True, exist_ok=True)
        self._java_version = self._probe_java_version()
        self._temp_classes = None
        # shortcut: persistent JVM and kc -serve worker pools use POSIX select timeouts;
        # Windows falls back to parallel subprocesses with the cases-v2 cache, revisit if
        # Windows compare_cases latency becomes a bottleneck.
        self._worker_dir = self._prepare_worker_classes() if os.name == "posix" else None
        self._compile_pool = None
        self._run_pool = None
        self._kc_pool = _KcPool(compiler, self.jobs) if compiler is not None and os.name == "posix" else None
        if self._worker_dir is not None:
            kotlin = Path(os.environ["KOTLIN_HOME"]) if "KOTLIN_HOME" in os.environ else None
            compiler_jar = kotlin / "lib/kotlin-compiler.jar" if kotlin else None
            if compiler_jar and compiler_jar.is_file():
                self._compile_pool = _WorkerPool(
                    ["java", *(["-ea"] if assertions else []), "-XX:-UsePerfData", "-cp", self._worker_dir,
                     "CaseWorker", "compile", compiler_jar],
                    self.jobs,
                )
            self._run_pool = _WorkerPool(
                ["java", "-Xverify:all", "-XX:TieredStopAtLevel=1", "-XX:-UsePerfData",
                 "-cp", self._worker_dir, "CaseWorker", "run"],
                self.jobs,
            )

    @staticmethod
    def _probe_java_version():
        try:
            _, text = run("java", "-version")
            return text
        except OSError:
            return ""

    def _prepare_worker_classes(self):
        if not WORKER_SOURCE.is_file():
            return None
        key = hashlib.sha256(
            WORKER_SOURCE.read_bytes() + b"\0" + self._java_version.encode("utf-8")
        ).hexdigest()[:24]
        if self.cache_dir is not None:
            target = self.cache_dir / f"worker-{key}"
            if (target / "CaseWorker.class").is_file():
                return target
            tmp = Path(tempfile.mkdtemp(prefix="worker-build-", dir=self.cache_dir))
            try:
                code, _ = run("javac", "-d", tmp, WORKER_SOURCE)
                if code != 0 or not (tmp / "CaseWorker.class").is_file():
                    shutil.rmtree(tmp, ignore_errors=True)
                    return None
                try:
                    tmp.rename(target)
                except OSError:
                    shutil.rmtree(tmp, ignore_errors=True)
                return target if (target / "CaseWorker.class").is_file() else None
            except OSError:
                shutil.rmtree(tmp, ignore_errors=True)
                return None
        tmp_dir = os.environ.get("TMPDIR")
        self._temp_classes = tempfile.TemporaryDirectory(prefix="case-worker-", dir=tmp_dir)
        out = Path(self._temp_classes.name)
        try:
            code, _ = run("javac", "-d", out, WORKER_SOURCE)
        except OSError:
            return None
        return out if code == 0 and (out / "CaseWorker.class").is_file() else None

    def close(self):
        kc_err = None
        try:
            if self._kc_pool is not None:
                self._kc_pool.close()
        except Exception as exc:
            kc_err = exc
        finally:
            if self._compile_pool is not None:
                self._compile_pool.close()
            if self._run_pool is not None:
                self._run_pool.close()
            if self._temp_classes is not None:
                self._temp_classes.cleanup()
        if kc_err is not None:
            raise kc_err

    def __enter__(self):
        return self

    def __exit__(self, exc_type, exc_val, exc_tb):
        if exc_type is not None:
            try:
                self.close()
            except Exception:
                pass
        else:
            self.close()

    def _cache_key(self, plugin, sources, src_root, classpath, friend=None, extra=()):
        kotlin = Path(os.environ["KOTLIN_HOME"])
        h = hashlib.sha256(b"compare_cases_v3\0" + (b"ea\0" if self.assertions else b""))
        build_txt = kotlin / "build.txt"
        h.update(build_txt.read_bytes() if build_txt.is_file() else str(kotlin).encode("utf-8"))
        h.update(b"\0")
        compiler_jar = kotlin / "lib/kotlin-compiler.jar"
        if compiler_jar.is_file():
            h.update(self.hashes.file_digest(compiler_jar))
        else:
            h.update(b"no-compiler-jar")
        h.update(b"\0" + self._java_version.encode("utf-8") + b"\0")
        if plugin:
            jar = PLUGINS[plugin][1]
            plugin_path = kotlin / "lib" / jar if jar else Path(os.environ["KC_METRO_PLUGIN"])
            h.update(plugin.encode("utf-8") + b"\0" + self.hashes.file_digest(plugin_path))
        h.update(b"\0cp\0")
        for entry in classpath.split(os.pathsep):
            if not entry:
                continue
            p = Path(entry)
            if p.is_file():
                h.update(b"f\0" + self.hashes.file_digest(p))
            elif p.is_dir():
                h.update(b"d\0")
                for file in sorted(p.rglob("*")):
                    if file.is_file():
                        h.update(file.relative_to(p).as_posix().encode("utf-8") + b"\0")
                        h.update(hashlib.sha256(file.read_bytes()).digest())
            else:
                h.update(b"m\0" + entry.encode("utf-8"))
        if friend:
            # What it has is in the classpath's part of the key.
            h.update(b"\0friend\0")
        if extra:
            h.update(b"\0messages\0" + "\0".join(extra).replace(str(src_root), "$SRC").encode("utf-8"))
        h.update(b"\0src\0")
        for src in sorted(sources, key=lambda p: p.relative_to(src_root).as_posix()):
            h.update(src.relative_to(src_root).as_posix().encode("utf-8") + b"\0")
            h.update(hashlib.sha256(src.read_bytes()).digest())
        return h.hexdigest()[:40]

    @staticmethod
    def _read_cache_meta(entry):
        meta = entry / "meta.json"
        if not meta.is_file():
            return None
        try:
            info = json.loads(meta.read_text())
        except (OSError, ValueError):
            return None
        if not isinstance(info, dict):
            return None
        code = info.get("code")
        text = info.get("text")
        if type(code) is not int or code not in (0, 1) or not isinstance(text, str):
            return None
        if code == 0 and not (entry / "out").is_dir():
            return None
        return code, text

    def cache_get(self, key, out):
        if self.cache_dir is None:
            return None
        entry = self.cache_dir / key
        parsed = self._read_cache_meta(entry)
        if parsed is None:
            return None
        code, text = parsed
        try:
            if code == 0:
                shutil.copytree(entry / "out", out, dirs_exist_ok=True)
            return code, text
        except OSError:
            shutil.rmtree(out, ignore_errors=True)
            return None

    def cache_put(self, key, out, code, text):
        if self.cache_dir is None or type(code) is not int or code not in (0, 1):
            return
        if code == 0 and not out.is_dir():
            return
        entry = self.cache_dir / key
        if self._read_cache_meta(entry) is not None:
            return
        tmp = Path(tempfile.mkdtemp(prefix="entry-", dir=self.cache_dir))
        try:
            if code == 0:
                shutil.copytree(out, tmp / "out")
            (tmp / "meta.json").write_text(json.dumps({"code": code, "text": text}))
            if entry.exists() and self._read_cache_meta(entry) is None:
                stale = self.cache_dir / f"stale-{tmp.name}"
                try:
                    entry.rename(stale)
                    shutil.rmtree(stale, ignore_errors=True)
                except OSError:
                    pass
            try:
                tmp.rename(entry)
            except OSError:
                shutil.rmtree(tmp, ignore_errors=True)
        except OSError:
            shutil.rmtree(tmp, ignore_errors=True)

    def compile_java(self, java, classpath, out):
        jc_args = ["-proc:none", "-cp", f"{out}{os.pathsep}{classpath}", "-d", str(out), *(str(s) for s in java)]
        if self._compile_pool is None:
            return run("javac", *jc_args)
        backup = Path(tempfile.mkdtemp(prefix="pre-javac-", dir=out.parent))
        try:
            if out.is_dir():
                shutil.copytree(out, backup / "out")
            jres = self._compile_pool.call("J", *jc_args)
            if jres is not None:
                return jres
            shutil.rmtree(out, ignore_errors=True)
            if (backup / "out").is_dir():
                shutil.copytree(backup / "out", out)
            return run("javac", *jc_args)
        finally:
            shutil.rmtree(backup, ignore_errors=True)

    def compile_jetbrains(self, plugin, sources, src_root, classpath, out, friend=None, extra=()):
        key = self._cache_key(plugin, sources, src_root, classpath, friend, extra) if self.cache_dir is not None else None
        if key is not None:
            hit = self.cache_get(key, out)
            if hit is not None:
                return hit

        kotlin = Path(os.environ["KOTLIN_HOME"])
        kt_args = ["-no-stdlib"]
        if plugin:
            jar = PLUGINS[plugin][1]
            kt_args.append(f"-Xplugin={kotlin / 'lib' / jar if jar else os.environ['KC_METRO_PLUGIN']}")
        if friend:
            kt_args.append(f"-Xfriend-paths={friend}")
        kt_args.extend([*_target(extra), "-cp", classpath, "-d", str(out), *(str(s) for s in sources)])

        res = self._compile_pool.call("K", *kt_args) if self._compile_pool is not None else None
        if res is None:
            shutil.rmtree(out, ignore_errors=True)
            code, text = run(*_kotlinc_command(kotlin, self.assertions), *kt_args)
        else:
            code, text = res

        java = [s for s in sources if s.suffix == ".java"]
        if code == 0 and java:
            code, more = self.compile_java(java, classpath, out)
            text += more

        if key is not None and code in (0, 1):
            self.cache_put(key, out, code, text)
        return code, text

    def compile_with_ours(self, args):
        return self._kc_pool.compile(args) if self._kc_pool is not None else run(self._compiler, *args)

    def compile_ours(self, plugin, sources, classpath, out, friend=None, extra=()):
        kc_args = []
        if plugin:
            kc_args.append(f"-{plugin}")
        if friend:
            kc_args.extend(["-friend-paths", str(friend)])
        kc_args.extend([*_target(extra), "-cp", str(classpath), "-d", str(out), *(str(s) for s in sources)])
        code, text = self.compile_with_ours(kc_args)
        java = [s for s in sources if s.suffix == ".java"]
        if code == 0 and java:
            code, more = self.compile_java(java, classpath, out)
            text += more
        return code, text

    def run_java(self, full_cp, main_class):
        if self._run_pool is not None:
            res = self._run_pool.call("R", full_cp, main_class)
            if res is not None:
                return res
        return run("java", "-Xverify:all", "-cp", full_cp, main_class)


def _target(options):
    """The options, with a JVM target if they have none."""
    return options if "-jvm-target" in options else [*options, "-jvm-target", "17"]


def compile_module(who, binary, plugin, sources, classpath, out, known=None, **options):
    """Compile a module, and refuse classes of ours with wrong lines or loops, but for what is known. Sets what it finds of that."""
    code, text = _compile_module(who, binary, plugin, sources, classpath, out, **options)
    if code == 0 and who == OURS:
        wrong = [p for file in sorted(Path(out).rglob("*.class")) for p in class_problems(file.read_bytes())]
        for part in known or {}:
            known[part] |= any(part in p for p in wrong)
        if wrong := [p for p in wrong if not any(part in p for part in known or {})]:
            return 1, "\n".join(["wrong classes", *wrong])
    return code, text


def _compile_module(who, binary, plugin, sources, classpath, out, runtime=None, src_root=None, friend=None, extra=()):
    if all(s.suffix == ".java" for s in sources):
        out.mkdir(exist_ok=True)
        return runtime.compile_java(sources, classpath, out) if runtime is not None else run("javac", "-proc:none", "-cp", classpath, "-d", out, *sources)
    if who == JETBRAINS and runtime is not None:
        inferred_root = src_root or Path(os.path.commonpath([s.parent for s in sources]))
        return runtime.compile_jetbrains(plugin, sources, inferred_root, classpath, out, friend, extra)
    if who == OURS and runtime is not None and runtime._kc_pool is not None:
        return runtime.compile_ours(plugin, sources, classpath, out, friend=friend, extra=extra)
    kotlin = Path(os.environ["KOTLIN_HOME"])
    args = [binary] if who == OURS else [*_kotlinc_command(kotlin), "-no-stdlib"]
    if plugin and who == OURS:
        args.append(f"-{plugin}")
    elif plugin:
        jar = PLUGINS[plugin][1]
        args.append(f"-Xplugin={kotlin / 'lib' / jar if jar else os.environ['KC_METRO_PLUGIN']}")
    if friend:
        args += ["-friend-paths", friend] if who == OURS else [f"-Xfriend-paths={friend}"]
    code, text = run(*args, *_target(extra), "-cp", classpath, "-d", out, *sources)
    java = [s for s in sources if s.suffix == ".java"]
    if code == 0 and java:
        if runtime is not None:
            code, more = runtime.compile_java(java, classpath, out)
        else:
            code, more = run("javac", "-proc:none", "-cp", f"{out}{os.pathsep}{classpath}", "-d", out, *java)
        text += more
    return code, text


def outcomes(case, text, binary, ours_only, runtime=None):
    """Yield the compilers used, whether Main compiled, and the compiler's or the program's output."""
    options, hidden, lib, main = read(text)
    plugin = options.get("PLUGIN")
    base = str(Path(os.environ["KOTLIN_HOME"]) / "lib/kotlin-stdlib.jar")
    if plugin:
        libraries = PLUGINS[plugin][0]
        base += os.pathsep + (os.environ[libraries] if libraries else str(Path(os.environ["KOTLIN_HOME"]) / "lib/parcelize-runtime.jar"))
    base = os.pathsep.join([base, *(os.environ[name] for name in options.get("WITH", "").split())])
    who, known = [OURS] if ours_only else [JETBRAINS, OURS], dict.fromkeys(options.get(WRONG, []), False)
    with tempfile.TemporaryDirectory(prefix=f"case-{re.sub(r'[^A-Za-z0-9]+', '_', case)}-", dir=os.environ["TMPDIR"]) as scratch:
        root = Path(scratch)
        src_root = root / "src"

        def flags(*names):
            return [flag.replace("$SRC", str(src_root)).replace("$METRO", "plugin:dev.zacsweers.metro.compiler")
                    for name in names for flag in options.get(name, "").split()]
        for name, text in {**hidden, **lib, **main}.items():
            (src_root / name).parent.mkdir(parents=True, exist_ok=True)
            (src_root / name).write_text(text)
        if "JAVA" in options:
            java = root / "java"
            java.mkdir()
            files = sorted((ROOT / "tests/fixtures/testdata" / options["JAVA"]).rglob("*.java"))
            code, text = runtime.compile_java(files, "", java) if runtime is not None else run("javac", "-proc:none", "-d", java, *files)
            if code:
                raise ValueError(f"javac refused {options['JAVA']}\n{text}")
            # Before the jars, which a server reads without the folders after them.
            base = f"{java}{os.pathsep}{base}"
        libs = {}
        for a in who if lib else []:
            out = root / f"lib-{a}"
            (root / f"hidden-{a}").mkdir()
            if hidden:
                code, text = compile_module(
                    options.get("HIDDEN", a), binary, plugin, [src_root / n for n in hidden], base, root / f"hidden-{a}",
                    known=known, runtime=runtime, src_root=src_root, extra=["-module-name", "hidden"],
                )
                if code:
                    yield (a,), False, text
                    continue
            code, text = compile_module(
                a, binary, options.get("LIBRARY PLUGIN", plugin), [src_root / n for n in lib],
                f"{base}{os.pathsep}{root / f'hidden-{a}'}" if hidden else base, out,
                known=known, runtime=runtime, src_root=src_root,
                extra=[*flags("LIBRARY OPTIONS"), *(FACTORIES if (a, options.get("LIBRARY")) == (OURS, "factories") else [])],
            )
            if code:
                yield (a,), False, text
            else:
                if (out / "hidden").exists():
                    (out / "hidden").rename(root / f"hidden-{a}/hidden")
                libs[a] = f"{base}{os.pathsep}{out}"
        for a, b in [(a, b) for a in libs for b in who] if lib else [(None, b) for b in who]:
            if (a, b) == (OURS, JETBRAINS) and options.get("LIBRARY") == "metro":
                continue
            classpath, out = libs[a] if lib else base, root / f"main-{a}-{b}"
            friend = root / f"lib-{a}" if options.get("LIBRARY") == "friend" else None
            code, text = compile_module(
                b, binary, plugin, [src_root / n for n in main if not n.startswith("root/")], classpath, out,
                known=known, runtime=runtime, src_root=src_root, friend=friend,
                extra=[*flags("MESSAGES", "NAMES", "OPTIONS"), *(["-Xrender-internal-diagnostic-names"] if "NAMES" in options else []),
                       *(["-Xreport-all-warnings"] if "NAMES" in options and b == JETBRAINS else [])],
            )
            if code == 0 and not {"REJECT", "UNSUPPORTED", "MESSAGES", "NAMES"} & options.keys():
                start = next(out.rglob("MainKt.class")).relative_to(out).with_suffix("")
                main_class = ".".join(start.parts)
                full_cp = f"{out}{os.pathsep}{classpath}{os.pathsep}{root / f'hidden-{a}'}"
                if runtime is not None:
                    code, text = runtime.run_java(full_cp, main_class)
                else:
                    code, text = run("java", "-Xverify:all", "-cp", full_cp, main_class)
                yield (a, b), True, f"exit {code}\n{text}"
            else:
                yield (a, b), code == 0, text
        for part, found in known.items():
            if not found:
                yield (), True, f"No class of ours has the known problem `{part}`"


def error_lines(who, text):
    """The file and line of each error in a compiler's output. Ours doesn't write the word error."""
    return {(file, int(line)) for file, line in re.findall(
        r"^(?:.*[/\\])?([^/\\:]+\.(?:kt|java)):(\d+):\d+: " + ("error: " if who == JETBRAINS else "(?!warning: )"), text, re.M)}


def messages(text):
    """The errors and warnings in a compiler's output, without the sources' directory.

    Ours doesn't write the word error or a final dot.
    """
    found = re.findall(r"^(?:.*[/\\])?([^/\\:]+\.kt:\d+:\d+: )(?:error: )?(.*?)\.?$", text, re.M)
    return [place + words for place, words in found]


def message_names(text):
    """The place and name of each error and warning in a compiler's output."""
    return [re.sub(r"^(\S+: (?:warning: )?)\[([A-Z_0-9]+)\].*", r"\1\2", message) for message in messages(text)]


def places(names, others):
    """The places of the messages that the others have too, in the order in which they are printed."""
    return list(dict.fromkeys(name.partition(": ")[0] for name in names if name in others))


def other_columns(ours, theirs):
    """The places of our messages that the others have in another column, or None if something else differs."""
    lines = [sorted(re.sub(r"^(\S+?:\d+):\d+", r"\1", name) for name in names) for names in (ours, theirs)]
    return sorted({name.partition(": ")[0] for name in Counter(ours) - Counter(theirs)}) if lines[0] == lines[1] else None


def known(found, options):
    """What ours has to report where JetBrains' compiler reports what was found."""
    ours, only = Counter(found), Counter(options.get("ONLY JETBRAINS", []))
    return sorted((ours - only + Counter(options.get("ONLY OURS", []))).elements()) if only <= ours else [f"without {sorted((only - ours).elements())}"]


def check(case, text, binary, ours_only, runtime=None):
    """Return a list of differences from JetBrains."""
    try:
        options = read(text)[0]
    except ValueError as error:
        return [str(error)]
    expected = options.get("REJECT", options.get("UNSUPPORTED"))
    bugs = dict(bug.split(": ", 1) for bug in options.get(BUG, []))
    problems, reference, accepted, lines, printed, with_theirs = [], None, None, None, [], None
    for who, compiled, text in outcomes(case, text, binary, ours_only, runtime=runtime):
        label = " then ".join(w for w in who if w)
        if not who:
            problems.append(text)
        elif len(who) == 1:
            problems.append(f"{label}: the library did not compile\n{text}")
        elif bug := bugs.pop(label, None):
            if not compiled or text.startswith("exit 0\n") or bug not in text:
                problems.append(f"{label}: doesn't fail with {bug}\n{text}")
        elif "UNSUPPORTED" in options and who[-1] == JETBRAINS:
            if error_lines(JETBRAINS, text):
                problems.append(f"{label}: refuses this too, so the case needs REJECT\n{text}")
        elif "PRINTS" in options and who[-1] == JETBRAINS:
            if compiled and text == "\n".join(["exit 0", *options["PRINTS"], ""]):
                problems.append(f"{label}: prints this too, so the case needs no PRINTS")
        elif "REJECT" in options and who[-1] == JETBRAINS:
            lines = error_lines(JETBRAINS, text)
            if compiled or not re.search(r"^(?:.*: )?error: ", text, re.M):
                problems.append(f"{label}: {'accepted invalid code' if compiled else 'broke'}\n{text}")
        elif expected is not None:
            if compiled:
                problems.append(f"{label}: accepted invalid code")
            elif not all(part in text for part in expected):
                problems.append(f"{label}: expected {expected}\n{text}")
            elif "REJECT" in options and "kc can't" in text:
                problems.append(f"{label}: says that it lacks something instead of what is wrong\n{text}")
            elif lines is not None and (lines == error_lines(OURS, text)) == ("OTHER LINES" in options):
                problems.append(f"{label}: has errors on the lines {sorted(error_lines(OURS, text))}, {JETBRAINS} on {sorted(lines)}\n{text}")
            elif "/" in case and not all(any(part in line for part in expected) for line in re.findall(r"^.*:\d+:\d+: (?!warning: ).*", text, re.M)):
                problems.append(f"{label}: has other errors than {expected}\n{text}")
        elif {"MESSAGES", "NAMES"} & options.keys():
            found = message_names(text) if "NAMES" in options else messages(text)
            if who[-1] == JETBRAINS:
                if who == (JETBRAINS, JETBRAINS):
                    with_theirs = (compiled, found)
                elif who == (OURS, JETBRAINS) and (compiled, found) != with_theirs:
                    problems.append(f"{label}: has other messages than with {JETBRAINS}' library\n{text}")
                reference, accepted = found, compiled
                if not (found or compiled and "NAMES" in options):
                    problems.append(f"{label}: printed no message\n{text}")
                if "NAMES" in options:
                    printed, reference = found, known(found, options)
            elif not ours_only and compiled != accepted:
                problems.append(f"{label}: {'compiled' if compiled else 'did not compile'}, unlike {JETBRAINS}\n{text}")
            elif not ours_only and "OTHER COLUMNS" in options and sorted(found) == reference:
                problems.append(f"{label}: all columns are as {JETBRAINS}', so the line OTHER COLUMNS can go")
            elif not ours_only and (ours := sorted(found) if "NAMES" in options else found) != reference and not (
                    "OTHER COLUMNS" in options and other_columns(found, reference) == sorted(options["OTHER COLUMNS"].split())):
                problems.append("\n".join([f"{label}: the messages differ", *difflib.unified_diff(reference, ours, JETBRAINS, OURS, lineterm="", n=0)]))
            elif not ours_only and "NAMES" in options and (places(found, printed) == places(printed, found)) == ("OTHER ORDER" in options):
                problems.append(f"{label}: the order is {places(found, printed)}, {JETBRAINS}' is {places(printed, found)}")
        elif not compiled:
            problems.append(f"{label}: did not compile\n{text}")
        elif text.startswith("exit 0\n") is False:
            problems.append(f"{label}: the program failed\n{text}")
        elif "PRINTS" in options:
            want = "\n".join(["exit 0", *options["PRINTS"], ""])
            if text != want:
                problems.append(f"{label}: printed\n{text}\ninstead of\n{want}")
        elif set(who) <= {None, JETBRAINS}:
            reference = text
        elif not ours_only and text != reference:
            problems.append(f"{label}: printed\n{text}\ninstead of\n{reference}")
    return problems + [f"{label} didn't run" for label in bugs if not ours_only]


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("names", nargs="*", help="Files or single cases to run instead of all, as metro_refused or metro_refused/cycle")
    parser.add_argument("--compiler", type=Path, help="Another build of our compiler")
    parser.add_argument("--ours-only", action="store_true", help="Only check that ours works, for a quick look")
    parser.add_argument("--no-cache", action="store_true", help="Re-run JetBrains without reading or writing the case cache")
    parser.add_argument("-j", "--jobs", type=int, default=4, help="Concurrent case workers (default: 4)")
    args = parser.parse_args()
    if args.jobs < 1:
        parser.error("--jobs must be at least 1")
    binary = args.compiler
    if binary is None:
        binary = workspace() / "bin/bloody-kotlin"
        verified_origin(workspace())
    paths = [CASES / f"{name.partition('/')[0]}.kt" for name in args.names] or sorted(CASES.glob("*.kt"))
    chosen = {name: text for path in paths for name, text in cases(path).items()
              if not args.names or {name, path.stem} & set(args.names)}
    if missing := set(args.names) - {part for name in chosen for part in (name, name.partition("/")[0])}:
        raise ValueError(f"No cases {sorted(missing)}")
    failed = 0
    jobs = min(args.jobs, len(chosen))
    with CaseRuntime(jobs=jobs, use_cache=not args.no_cache, compiler=binary) as runtime:
        with ThreadPoolExecutor(jobs) as pool:
            for name, problems in zip(chosen, pool.map(lambda case: check(*case, binary, args.ours_only, runtime=runtime), chosen.items())):
                failed += bool(problems)
                print(f"{'FAIL' if problems else 'ok'} {name}", *(p[:8000] for p in problems), sep="\n  ", flush=True)
    print(f"{len(chosen) - failed} of {len(chosen)} cases match")
    raise SystemExit(bool(failed))


if __name__ == "__main__":
    main()
