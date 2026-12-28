"""Compile and run the Gate 2 program repeatedly in one compiler process."""
import argparse
import base64
import binascii
from contextlib import ExitStack
import ctypes
import json
import os
from pathlib import Path
import select
import statistics
import subprocess
import sys
import tempfile
import time
import zipfile

from apps.artifacts import COMPILER, ROOT, digest, isolate, verified_origin, workspace

# Of a server that ends at a heap of 512 MiB, for programs of up to 31 files.
PEAK = 1024
_VERIFIER_SOURCE = """import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Base64;

public class JvmVerifier {
    private static final PrintStream SINK = new PrintStream(OutputStream.nullOutputStream());

    public static void main(String[] args) throws Exception {
        PrintStream proto = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(FileDescriptor.in), StandardCharsets.UTF_8));
        System.setIn(InputStream.nullInputStream());
        System.setOut(SINK);
        System.setErr(SINK);
        Base64.Decoder dec = Base64.getDecoder();
        Base64.Encoder enc = Base64.getEncoder();
        ClassLoader platform = ClassLoader.getPlatformClassLoader();
        proto.println("READY");
        for (String line; (line = in.readLine()) != null; ) {
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\t", -1);
            String cp = new String(dec.decode(parts[0]), StandardCharsets.UTF_8);
            String mainClass = new String(dec.decode(parts[1]), StandardCharsets.UTF_8);
            ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
            ByteArrayOutputStream errBuf = new ByteArrayOutputStream();
            PrintStream outCapture = new PrintStream(outBuf, true, StandardCharsets.UTF_8);
            PrintStream errCapture = new PrintStream(errBuf, true, StandardCharsets.UTF_8);
            ClassLoader prevCl = Thread.currentThread().getContextClassLoader();
            int code = 0;
            URLClassLoader loader = null;
            try {
                System.setIn(InputStream.nullInputStream());
                System.setOut(outCapture);
                System.setErr(errCapture);
                URL[] urls;
                if (cp.isEmpty()) {
                    urls = new URL[0];
                } else {
                    String[] entries = cp.split(File.pathSeparator);
                    urls = new URL[entries.length];
                    for (int i = 0; i < entries.length; i++) urls[i] = Path.of(entries[i]).toUri().toURL();
                }
                loader = new URLClassLoader(urls, platform);
                Thread.currentThread().setContextClassLoader(loader);
                Class<?> cls = Class.forName(mainClass, false, loader);
                Method m = cls.getMethod("main", String[].class);
                int mods = m.getModifiers();
                if (!Modifier.isPublic(mods) || !Modifier.isStatic(mods) || m.getReturnType() != void.class) {
                    throw new NoSuchMethodException("main(String[]) must be public static void");
                }
                m.setAccessible(true);
                m.invoke(null, (Object) new String[0]);
            } catch (Throwable t) {
                Throwable cause = (t instanceof InvocationTargetException && t.getCause() != null) ? t.getCause() : t;
                cause.printStackTrace(errCapture);
                code = 1;
            } finally {
                outCapture.flush();
                errCapture.flush();
                System.setIn(InputStream.nullInputStream());
                System.setOut(SINK);
                System.setErr(SINK);
                Thread.currentThread().setContextClassLoader(prevCl);
                if (loader != null) try { loader.close(); } catch (Throwable ignored) {}
            }
            byte[] replyBytes = code == 0 ? outBuf.toByteArray() : errBuf.toByteArray();
            proto.println(code + "\\t" + enc.encodeToString(replyBytes));
        }
        System.exit(0);
    }
}
"""


def program(root, count):
    templates = ROOT / "tests/fixtures/bench/gen"
    body = (templates / "file.kt.in").read_text()
    main = (templates / "main.kt.in").read_text()
    calls = []
    for i in range(count):
        j = (7 * i + 1) % count
        text = body.replace("{i}", str(i)).replace("{j}", str(j))
        text = text.replace("{p}", str(i % 10)).replace("{pj}", str(j % 10))
        (root / f"File{i}.kt").write_text(text)
        calls.append(f"    checksum += p{i % 10}.run{i}()\n")
    (root / "Main.kt").write_text(main.replace("{calls}", "".join(calls)))
    return sorted(p.name for p in root.glob("*.kt"))


def sampler(pid):
    if sys.platform == "darwin":
        lib = ctypes.CDLL("/usr/lib/libproc.dylib", use_errno=True)
        scale = (ctypes.c_uint32 * 2)()
        if ctypes.CDLL(None).mach_timebase_info(ctypes.byref(scale)):
            raise RuntimeError("Cannot read the clock scale")

        def sample():
            # rusage_info_v0 starts with a UUID and user/system times in ticks.
            info = (ctypes.c_uint64 * 64)()
            if lib.proc_pid_rusage(pid, 0, ctypes.byref(info)):
                raise OSError(ctypes.get_errno(), "proc_pid_rusage")
            return (info[2] + info[3]) * scale[0] / scale[1] / 1e9, info[8] / 2**20
    elif sys.platform == "linux":
        stat = Path(f"/proc/{pid}/stat")
        ticks = os.sysconf("SC_CLK_TCK")
        page = os.sysconf("SC_PAGE_SIZE")

        def sample():
            fields = stat.read_text().rsplit(")", 1)[1].split()
            return (int(fields[11]) + int(fields[12])) / ticks, int(fields[21]) * page / 2**20
    else:
        raise RuntimeError("Server memory check needs macOS or Linux")
    return sample


class Server:
    """A compiler that stays running. It ends once its heap is large, and the next request starts another."""

    def __init__(self, binary, root):
        self.command, self.root, self.proc, self.started, self.peak = [binary, "-serve"], root, None, 0, 0

    def __enter__(self):
        return self

    def __exit__(self, *_):
        self.close()

    def close(self):
        proc, self.proc = self.proc, None
        if proc is None:
            return
        with proc:
            proc.stdin.close()
            try:
                proc.wait(timeout=15)
            except subprocess.TimeoutExpired:
                proc.kill()
                raise
            if proc.returncode or proc.stdout.read():
                raise RuntimeError("Server did not finish cleanly")

    def exchange(self, args):
        """Return the answer, and the wall time, CPU time and peak memory it took."""
        start = time.perf_counter()
        if self.proc is None:
            self.proc = subprocess.Popen(self.command, text=True, cwd=self.root,
                                         stdin=subprocess.PIPE, stdout=subprocess.PIPE)
            self.sample = sampler(self.proc.pid)
            self.started += 1
        cpu, rss = self.sample()
        self.proc.stdin.write(json.dumps(args) + "\n")
        self.proc.stdin.flush()
        while not select.select([self.proc.stdout], [], [], .005)[0]:
            if time.perf_counter() - start > 120:
                raise TimeoutError("Server did not reply")
            rss = max(rss, self.sample()[1])
        line = self.proc.stdout.readline()
        wall = time.perf_counter() - start
        if not line:
            raise RuntimeError("Server closed before answering")
        reply = json.loads(line)
        # A process that has ended keeps its CPU time until close() waits for it.
        end, after = self.sample()
        cpu, rss = end - cpu, max(rss, after)
        if reply.pop("exit", False):
            self.close()
        self.peak = max(self.peak, rss)
        return reply, (wall, cpu, rss)

    def request(self, args):
        reply, metrics = self.exchange(args)
        if reply != {"code": 0, "out": ""}:
            raise RuntimeError(f"Unexpected reply {reply!r}")
        return metrics


def run_jvm(root, cp, main):
    args = ["java", "-XX:-UsePerfData", "-Djava.io.tmpdir=" + os.environ["TMPDIR"],
            "-Duser.home=" + os.environ["HOME"], "-Xverify:all", "-cp", cp, main]
    return subprocess.check_output(args, cwd=root, text=True, timeout=60).strip()


class _JvmVerifier:
    """Persistent -Xverify:all JVM that runs each generated program in a fresh URLClassLoader."""

    def __init__(self, scratch):
        self._proc = None
        src = scratch / "JvmVerifier.java"
        src.write_text(_VERIFIER_SOURCE)
        tmpdir = os.environ.get("TMPDIR", str(scratch))
        home = os.environ.get("HOME", str(scratch))
        try:
            compiled = subprocess.run(
                ["javac", "-J-XX:-UsePerfData", "-J-Djava.io.tmpdir=" + tmpdir,
                 "-J-Duser.home=" + home, "-d", str(scratch), str(src)],
                stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=60,
            )
            if compiled.returncode != 0 or not (scratch / "JvmVerifier.class").is_file():
                return
            self._proc = subprocess.Popen(
                ["java", "-XX:-UsePerfData", "-XX:TieredStopAtLevel=1",
                 "-Djava.io.tmpdir=" + tmpdir, "-Duser.home=" + home,
                 "-Xverify:all", "-cp", str(scratch), "JvmVerifier"],
                stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL,
            )
            ready = self._readline_deadline(self._proc.stdout, timeout=60.0)
            if ready is None or ready.strip() != "READY":
                self.close()
        except (OSError, subprocess.TimeoutExpired, TimeoutError, ValueError):
            self.close()

    @staticmethod
    def _readline_deadline(stream, timeout=60.0):
        fd = stream.fileno()
        deadline = time.monotonic() + timeout
        buf = bytearray()
        while True:
            remaining = deadline - time.monotonic()
            if remaining <= 0:
                raise TimeoutError("JVM verifier did not reply")
            if not select.select([fd], [], [], remaining)[0]:
                raise TimeoutError("JVM verifier did not reply")
            chunk = os.read(fd, 4096)
            if not chunk:
                return None
            buf.extend(chunk)
            if b"\n" in chunk:
                break
        line = bytes(buf)
        if not line.endswith(b"\n"):
            return None
        return line.decode("utf-8", errors="strict")

    def run(self, root, cp, main):
        if self._proc is None or self._proc.poll() is not None:
            return run_jvm(root, cp, main)
        root_path = Path(root)
        resolved_cp = os.pathsep.join(str((root_path / entry).resolve()) for entry in cp.split(os.pathsep) if entry)
        payload = (
            base64.b64encode(resolved_cp.encode("utf-8")).decode("ascii")
            + "\t"
            + base64.b64encode(main.encode("utf-8")).decode("ascii")
            + "\n"
        ).encode("utf-8")
        try:
            self._proc.stdin.write(payload)
            self._proc.stdin.flush()
            reply = self._readline_deadline(self._proc.stdout, timeout=60.0)
            if not reply or "\t" not in reply:
                self.close()
                fallback = True
            else:
                code_str, out_b64 = reply.rstrip("\r\n").split("\t", 1)
                text = base64.b64decode(out_b64.encode("ascii"), validate=True).decode("utf-8", errors="replace")
                code = int(code_str)
                fallback = False
        except (OSError, TimeoutError, ValueError, binascii.Error):
            self.close()
            fallback = True
        if fallback:
            return run_jvm(root, cp, main)
        if code != 0:
            raise RuntimeError(f"Verified program {main} failed:\n{text}")
        return text.strip()

    def close(self):
        proc = self._proc
        self._proc = None
        if proc is None:
            return
        try:
            proc.stdin.close()
        except OSError:
            pass
        try:
            proc.wait(timeout=5)
        except subprocess.TimeoutExpired:
            proc.kill()
            proc.wait(timeout=5)
        finally:
            try:
                proc.stdout.close()
            except OSError:
                pass

    def __enter__(self):
        return self

    def __exit__(self, *_):
        self.close()


def protocol(binary, root, verifier=None):
    """Pipelined requests must survive diagnostics and classpath eviction."""
    lib = str(Path(os.environ["KOTLIN_HOME"]) / "lib/kotlin-stdlib.jar")
    cmd = [binary, "-serve", "-libraries", "1"]
    (root / "Bad.kt").write_text('val a: Int = "wrong"\n')
    (root / "Client.kt").write_text('fun main() = println(example.value)\n')
    requests = []
    expected = []
    outputs = []

    def add(unit, output, cp=lib):
        requests.append(json.dumps(["-classpath", cp, "-jvm-target", "17", "-d", output, unit]))
        expected.append({"code": 0, "out": ""})

    for i in (1, 2):
        name = f"Lib{i}.kt"
        (root / name).write_text(f'package example\nconst val value = {i}\n')
        add(name, f"built{i}")
        # Directory entries bypass the shared cache. Each jar creates
        # a distinct key, forcing eviction with a single cache slot.
        classes = root / f"lib{i}"
        subprocess.run([binary, "-classpath", lib, "-jvm-target", "17", "-d", classes, name],
                       cwd=root, check=True, timeout=60)
        with zipfile.ZipFile(root / f"lib{i}.jar", "x") as jar:
            for file in classes.rglob("*"):
                if file.is_file():
                    jar.write(file, file.relative_to(classes))

    for kind in ("directory", "jar"):
        for i, version in enumerate((1, 1, 2, 1)):
            output = f"{kind}{i}"
            entry = f"lib{version}.jar" if kind == "jar" else f"built{version}"
            cp = entry + os.pathsep + lib
            add("Client.kt", output, cp)
            outputs.append((os.pathsep.join((output, cp)), version))
            if i == 1:
                add("Bad.kt", f"bad{kind}")
                expected[-1] = {"code": 1, "out": "Bad.kt:1:12: type mismatch: inferred type is String but Int was expected\n"}

    # Include whitespace and an unterminated final line.
    batch = " \t\n" + "\n\n".join(requests)
    result = subprocess.run(cmd, input=batch, cwd=root, text=True, capture_output=True, timeout=120)
    if result.returncode or result.stderr or [json.loads(x) for x in result.stdout.splitlines()] != expected:
        raise RuntimeError(f"Pipeline failed: {result!r}")
    execute = verifier.run if verifier is not None else run_jvm
    for cp, version in outputs:
        if execute(root, cp, "ClientKt") != str(version):
            raise RuntimeError("Stale constant after switching libraries")

    malformed = subprocess.run(cmd, input="{\n", cwd=root, text=True, capture_output=True, timeout=15)
    if (malformed.returncode != 1 or malformed.stdout or
            malformed.stderr != 'kc -serve: request "{": unexpected end of JSON input\n'):
        raise RuntimeError("Malformed request did not terminate the server cleanly")
    print("Buffered input, diagnostics, library changes, EOF and invalid JSON passed")


def threads(pid):
    if sys.platform == "darwin":
        return len(subprocess.check_output(["ps", "-M", "-p", str(pid), "-o", "pid="]).splitlines())
    return len(list(Path(f"/proc/{pid}/task").iterdir()))


def syntax_errors(binary, root):
    """The thread of a syntax error must end with it."""
    (root / "Syntax.kt").write_text("fun foo() = @\n")
    args = ["-no-jdk", "-j", "1", "-d", "out", "Syntax.kt"]
    diagnostic = ("Syntax.kt:1:13: Expected annotation identifier after '@'\n"
                  "Syntax.kt:1:14: Expecting an element\n")
    with Server(binary, root) as server:
        counts = []
        for _ in range(300):
            reply, _ = server.exchange(args)
            if reply != {"code": 1, "out": diagnostic}:
                raise RuntimeError(f"Unexpected syntax diagnostic {reply!r}")
            if server.proc:
                counts.append(threads(server.proc.pid))
        print(f"Syntax errors: {server.started} servers, at most {max(counts)} threads")
        if max(counts) > 24:
            raise RuntimeError("Syntax errors left threads behind")
        (root / "Syntax.kt").write_text("fun foo() = 1\n")
        server.request(args)
        if not (root / "out/SyntaxKt.class").is_file():
            raise RuntimeError("Missing output after fixing the syntax error")


def small_requests(binary, root):
    """However many requests there are, the memory stays bounded, because the server starts afresh in time."""
    (root / "Tiny.kt").write_text("fun tiny(x: Int) = x + 1\n")
    psi = ["-no-jdk", "-j", "1", "-d", "psi-out", str(ROOT / "tests/fixtures/psi/testdata/src/errors.kt")]
    with Server(binary, root) as server:
        for _ in range(256):
            server.request(["-no-jdk", "-j", "1", "-d", "out", "Tiny.kt"])
    bounded("Small requests", server)
    expected = None
    with Server(binary, root) as server:
        for _ in range(512):
            reply, _ = server.exchange(psi)
            if reply["code"] != 1 or not reply["out"]:
                raise RuntimeError(f"Unexpected PSI error reply {reply!r}")
            if expected is None:
                expected = reply
            elif reply != expected:
                raise RuntimeError("PSI error diagnostics changed across requests")
    bounded("Requests with syntax errors", server)


def bounded(name, server):
    print(f"{name}: {server.started} servers, peak {server.peak:.0f} MiB")
    if server.peak > PEAK:
        raise RuntimeError(f"{name} took more than {PEAK} MiB")


def benchmark(root, binaries, count, rounds, verifier=None):
    sources = program(root, count)
    stdlib = Path(os.environ["KOTLIN_HOME"]) / "lib/kotlin-stdlib.jar"
    args = ["-j", "4", "-classpath", str(stdlib), "-jvm-target", "17", *sources]
    expected = {30: "checksum: 83958", 300: "checksum: 1158257"}[count]
    records = {name: [] for name in binaries}
    execute = verifier.run if verifier is not None else run_jvm
    with ExitStack() as stack:
        clients = {k: stack.enter_context(Server(v, root)) for k, v in binaries.items()}
        for i in range(rounds):
            for name in (reversed(clients) if i % 2 else clients):
                folder = f"{name}{i}"
                row = clients[name].request(["-d", folder, *args])
                records[name].append(row)
                print(name, i + 1, *(round(x, 4) for x in row), flush=True)
                if execute(root, folder + os.pathsep + str(stdlib), "MainKt") != expected:
                    raise RuntimeError("Wrong program result")
    if count == 300:
        return
    for name, rows in records.items():
        warm = rows[3:]
        print(name, "warm medians (wall s, CPU s, peak MiB)",
              *(round(statistics.median(c), 4) for c in zip(*warm)))
        if name == "candidate":
            bounded("31 files", clients[name])


if __name__ == "__main__":
    work = workspace()
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--baseline", type=Path, help="Interleave a previous binary for comparison")
    parser.add_argument("--rounds", type=int, default=24)
    options = parser.parse_args()
    if options.rounds < 9:
        parser.error("Need at least nine rounds")
    kotlin = os.environ["KOTLIN_HOME"]
    isolate(work)
    os.environ["KOTLIN_HOME"] = kotlin
    candidate = work / "bin" / COMPILER
    origin = verified_origin(work)
    binaries = {}
    if options.baseline:
        binaries["baseline"] = options.baseline.resolve(strict=True)
        print("baseline", digest(binaries["baseline"]))
    print("candidate", origin["sha256"])
    binaries["candidate"] = candidate
    with tempfile.TemporaryDirectory(dir=work / "tmp") as tmp:
        root = Path(tmp)
        for stage in ("warm", "large", "protocol", "syntax", "small", "verifier"):
            (root / stage).mkdir()
        with _JvmVerifier(root / "verifier") as verifier:
            benchmark(root / "warm", binaries, 30, options.rounds, verifier=verifier)
            benchmark(root / "large", {"candidate": candidate}, 300, 2, verifier=verifier)
            protocol(candidate, root / "protocol", verifier=verifier)
        syntax_errors(candidate, root / "syntax")
        small_requests(candidate, root / "small")
    if verified_origin(work) != origin:
        raise RuntimeError("Compiler inputs changed during the measurement")
