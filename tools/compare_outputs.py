#!/usr/bin/env python3
"""Check that two builds of our compiler write the same classes, messages and exit codes.

Every compile that the Kotlin suites and tests/cases ask for runs with both builds, one after
the other in the same folder. Name folders to compile the app modules recorded there too, as the
failed-*.json files of tools/apps/run.py. The differing files of the first 100 differences are kept.
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import json
import os
from pathlib import Path
import re
import shlex
import shutil
import subprocess
import sys
import tempfile
import threading
import traceback

from apps.artifacts import COMPILER, VERIFIER, digest, workspace
from compare_kotlin import BASELINE, CASES, compare_reports, pinned_inputs, run_suite
from compare_packages import test_environment

KEPT = 100
# Shorter than the suites' limit for a compile, which covers both builds.
SERVER_SECONDS = 50


def destination(args):
    """The folder a compile writes to. Both builds write there, so nothing else may be meant."""
    if args.count("-d") != 1 or any(re.match(r"--d$|--?d=|@|--?(cpu|mem)profile", arg) for arg in args):
        raise ValueError("Expected one -d FOLDER, no profile and no argument file")
    return Path(args[args.index("-d") + 1])


def read_tree(root):
    return {p.relative_to(root).as_posix(): p.read_bytes() if p.is_file() else None
            for p in root.rglob("*")} if root.is_dir() else {}


def text(output):
    """Keep bytes that aren't UTF-8 apart."""
    return output.decode("utf-8", "surrogateescape")


class Compiler:
    """One build, which compiles in a process of its own or in a server that it keeps."""

    def __init__(self, binary):
        self.binary, self.server, self.stderr, self.read = binary, None, None, 0

    def once(self, args, cwd=None):
        done = subprocess.run([self.binary, *args], cwd=cwd, stdout=subprocess.PIPE,
                              stderr=subprocess.PIPE, timeout=1800)
        return dict(code=done.returncode, out=text(done.stdout), err=text(done.stderr))

    def request(self, line):
        """Return the server's answer, what it wrote to stderr and, if it crashed, its exit code."""
        if self.server is None:
            self.stderr, self.read = tempfile.TemporaryFile(), 0
            self.server = subprocess.Popen([self.binary, "-serve"], stdin=subprocess.PIPE,
                                           stdout=subprocess.PIPE, stderr=self.stderr)
        watch = threading.Timer(SERVER_SECONDS, self.server.kill)
        watch.start()
        try:
            self.server.stdin.write(line + b"\n")
            self.server.stdin.flush()
            answer = dict(answer=text(self.server.stdout.readline()))
        except BrokenPipeError:
            answer = dict(answer="")
        finally:
            watch.cancel()
        ends = answer["answer"] and json.loads(answer["answer"]).get("exit")
        if ends or not answer["answer"]:
            code = self.close()
            if ends and code == 0:
                # Its heap is large, which the other build's may not be yet. The next request starts another.
                answer["answer"] = answer["answer"].replace(',"exit":true}', "}")
            else:
                answer["code"] = code
        return dict(answer, err=self.errors())

    def errors(self):
        """What the server wrote to stderr since the last call. It shares the file's position."""
        err = os.pread(self.stderr.fileno(), os.fstat(self.stderr.fileno()).st_size - self.read, self.read)
        self.read += len(err)
        if self.server is None:
            self.stderr.close()
        return text(err)

    def close(self):
        server, self.server = self.server, None
        if server is not None:
            try:
                server.stdin.close()
            except BrokenPipeError:
                pass
            server.stdout.close()
            try:
                return server.wait(SERVER_SECONDS)
            except subprocess.TimeoutExpired:
                server.kill()
                raise


def compare(compilers, compile_one, args, results):
    """Compile with both builds, record what differs and leave what the new one wrote."""
    out = destination(args)
    before = Path(f"{out}.before")
    if out.exists():
        shutil.copytree(out, before)
    answers, trees = [], []
    for i, compiler in enumerate(compilers):
        if i:
            if out.exists():
                shutil.rmtree(out)
            if before.exists():
                shutil.copytree(before, out)
        answers.append(compile_one(compiler))
        if answers[i].get("code", 0) < 0:
            raise ValueError(f"A compiler was killed: {answers[i]}")
        trees.append(read_tree(out))
    if before.exists():
        shutil.rmtree(before)
    old, new = trees
    files = sorted(name for name in old.keys() | new.keys()
                   if name not in old or name not in new or old[name] != new[name])
    row = dict(name=next((a for a in args if a.endswith(".kt")), " ".join(args)),
               files=sum(data is not None for data in new.values()))
    if files or answers[0] != answers[1]:
        row.update(different=files, answers=answers[0] != answers[1], kept="not kept")
        if len(list(results.glob("difference-*"))) < KEPT:
            folder = Path(tempfile.mkdtemp(prefix="difference-", dir=results))
            row["kept"] = folder.name
            (folder / "compile.json").write_text(json.dumps(dict(args=args, answers=answers), indent=1))
            for side, tree in zip(("old", "new"), trees):
                for name in files:
                    if tree.get(name) is not None:
                        (folder / side / name).parent.mkdir(parents=True, exist_ok=True)
                        (folder / side / name).write_bytes(tree[name])
    # One write, because the modules' threads share the file.
    with (results / f"compiles-{os.getpid()}.jsonl").open("ab", buffering=0) as rows:
        rows.write(json.dumps(row).encode() + b"\n")
    return answers[1]


def stand_in(old, new, results, args):
    """Act as the compiler for a test runner."""
    try:
        return serve_pair([Compiler(old), Compiler(new)], results, args)
    except BaseException:
        # The runner would only see a compiler that crashed.
        (results / f"broken-{os.getpid()}.txt").write_text(traceback.format_exc())
        raise


def serve_pair(compilers, results, args):
    if args != ["-serve"]:
        answer = compare(compilers, lambda c: c.once(args), args, results)
        sys.stdout.buffer.write(answer["out"].encode("utf-8", "surrogateescape"))
        sys.stderr.buffer.write(answer["err"].encode("utf-8", "surrogateescape"))
        return answer["code"]
    for line in sys.stdin.buffer:
        line = line.rstrip(b"\n")
        if line.strip():
            answer = compare(compilers, lambda c: c.request(line), json.loads(line), results)
            if "code" in answer:
                compilers[0].close()
            # The runner may end this process as soon as it has the answer.
            sys.stderr.buffer.write(answer["err"].encode("utf-8", "surrogateescape"))
            sys.stderr.flush()
            sys.stdout.buffer.write(answer["answer"].encode("utf-8", "surrogateescape"))
            sys.stdout.flush()
            if "code" in answer:
                return answer["code"]
    ends = [(compiler.close(), compiler.errors()) for compiler in compilers if compiler.server]
    if any(end != (0, "") for end in ends):
        raise ValueError(f"The servers ended with {ends}")
    return 0


def servers_end(proxy, scratch, stdlib):
    """The Kotlin suites' runner kills its servers. See here that they end well when their input does."""
    source = scratch / "A.kt"
    source.write_text("fun a() = 1\n")
    line = json.dumps(["-d", str(scratch / "a"), "-cp", str(stdlib), str(source)]) + "\n"
    answers = subprocess.run([proxy, "-serve"], input=line * 5, stdout=subprocess.PIPE, text=True, check=True).stdout
    if answers.count("\n") != 5:
        raise ValueError(f"The servers ended early: {answers}")


def modules(folders, compilers, results, scratch, jobs):
    """Compile the recorded app modules again, away from the app's own classes."""
    def one(record):
        saved = json.loads(record.read_text())
        args, cwd = saved["args"], Path(saved["cwd"])
        with tempfile.TemporaryDirectory(dir=scratch) as out:
            destination(args)
            args[args.index("-d") + 1] = out
            missing = [a for a in args if a.endswith((".kt", ".java")) and not (cwd / a).is_file()]
            missing += [entry for flag, value in zip(args, args[1:]) if flag == "-cp"
                        for entry in value.split(":") if not (cwd / entry).exists()]
            if missing:
                raise ValueError(f"{record} needs {missing[0]}")
            compare(compilers, lambda c: c.once(args, cwd), args, results)
    records = []
    for folder in folders:
        found = sorted(folder.glob("failed-*.json"))
        if not found:
            raise ValueError(f"No recorded modules in {folder}")
        records += found
    with ThreadPoolExecutor(jobs) as pool:
        list(pool.map(one, records))


def summary(results):
    """Print each difference and return whether there was one."""
    rows = [json.loads(line) for f in sorted(results.glob("compiles-*.jsonl")) for line in f.read_text().splitlines()]
    broken = sorted(results.glob("broken-*.txt"))
    if broken or not rows:
        raise ValueError(broken[0].read_text() if broken else "Nothing was compiled")
    different = [row for row in rows if "kept" in row]
    for row in different:
        print(f"{row['kept']}  {row['name']}: {'messages or exit code, ' if row['answers'] else ''}"
              f"{len(row['different'])} files {row['different'][:5]}")
    print(f"{len(rows)} compiles wrote {sum(row['files'] for row in rows)} files, "
          f"{sum(not row['files'] for row in rows)} wrote none. {len(different)} differ.")
    return bool(different)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("old", type=Path, help="Build to compare with")
    parser.add_argument("new", type=Path, help="Build to check")
    parser.add_argument("--kotlin", type=Path, help="Pinned JetBrains source checkout, to run its suites")
    parser.add_argument("--modules", type=Path, nargs="+", default=[], help="Folders of recorded app compiles")
    parser.add_argument("-j", "--jobs", type=int, default=4, help="Compiles at a time (default: 4)")
    args = parser.parse_args()
    old, new, work = args.old.resolve(strict=True), args.new.resolve(strict=True), workspace()
    env = test_environment(work)
    # For the cases and the modules, with the cache of kotlinc outputs that the caller chose.
    os.environ.update(env, KC_KOTLINC_CACHE=os.environ.get("KC_KOTLINC_CACHE", env["KC_KOTLINC_CACHE"]))
    (work / "results").mkdir(exist_ok=True)
    results = Path(tempfile.mkdtemp(prefix="outputs-", dir=work / "results"))
    digests = digest(old), digest(new)
    print(f"{results}\nold {digests[0]}\nnew {digests[1]}", flush=True)
    if args.kotlin:
        kotlin, lib = pinned_inputs(args.kotlin, env)
    with tempfile.TemporaryDirectory(dir=env["TMPDIR"]) as scratch:
        # The runners find the compiler and the verifier here.
        pair = Path(scratch) / "pair"
        (pair / "bin").mkdir(parents=True)
        proxy = pair / "bin" / COMPILER
        command = [sys.executable, Path(__file__).resolve(), "--stand-in", old, new, results]
        proxy.write_text(f'#!/bin/sh\nexec {shlex.join(map(str, command))} "$@"\n')
        proxy.chmod(0o700)
        cases = subprocess.run([sys.executable, Path(__file__).with_name("compare_cases.py"), "--compiler", proxy,
                                "-j", str(args.jobs)], stdout=subprocess.PIPE, text=True)
        print("\n".join(line for line in cases.stdout.splitlines() if not line.startswith("ok ")), flush=True)
        if args.modules:
            modules(args.modules, [Compiler(old), Compiler(new)], results, scratch, args.jobs)
        if args.kotlin:
            (pair / "bin" / VERIFIER).symlink_to(work / "bin" / VERIFIER)
            jobs = max(1, args.jobs // len(CASES))
            with ThreadPoolExecutor(min(args.jobs, len(CASES))) as pool:
                list(pool.map(lambda mode: run_suite(mode, pair, env, lib, kotlin, Path(scratch), results, jobs), CASES))
        different = summary(results)
        servers_end(proxy, Path(scratch), Path(env["KOTLIN_HOME"]) / "lib/kotlin-stdlib.jar")
    if digests != (digest(old), digest(new)):
        raise ValueError("A build changed during the comparison")
    if args.kotlin:
        compare_reports(BASELINE, results)
    raise SystemExit(different or cases.returncode != 0)


if __name__ == "__main__":
    os.umask(0o077)
    if sys.argv[1:2] == ["--stand-in"]:
        sys.exit(stand_in(*map(Path, sys.argv[2:5]), sys.argv[5:]))
    main()
