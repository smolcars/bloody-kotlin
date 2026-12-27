#!/usr/bin/env python3
"""Check that two builds of our compiler write the same classes, messages and exit codes.

Every compile that the Kotlin suites and tests/cases ask for runs with both builds, one after
the other in the same folder. Both servers collect garbage after every fifth compile, so a lost
root shows up early. Name folders to compile the app modules recorded there too, as the failed-*.json
files of tools/apps/run.py. The differing files of the first 100 differences are kept.
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import json
import os
from pathlib import Path
import shlex
import shutil
import subprocess
import sys
import tempfile
import traceback

from apps.artifacts import COMPILER, VERIFIER, digest, workspace
from compare_kotlin import BASELINE, CASES, compare_reports, run_suite
from compare_packages import test_environment

KEPT = 100


def destination(args):
    """The folder a compile writes to, or None for one that only prints something."""
    if "-d" in args:
        return Path(args[len(args) - 1 - args[::-1].index("-d") + 1])
    if any(arg.endswith(".kt") or arg.startswith("@") for arg in args):
        raise SystemExit("Expected -d in a compile")
    return None


def read_tree(root):
    return {p.relative_to(root).as_posix(): p.read_bytes() if p.is_file() else None
            for p in root.rglob("*")} if root.is_dir() else {}


class Compiler:
    """One build, which compiles in a process of its own or in a server that it keeps."""

    def __init__(self, binary):
        self.binary, self.server, self.stderr, self.served = binary, None, None, 0

    def once(self, args, cwd=None):
        done = subprocess.run([self.binary, *args], cwd=cwd, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
        return dict(code=done.returncode, out=done.stdout.decode(errors="replace"),
                    err=done.stderr.decode(errors="replace"))

    def request(self, line):
        """Return the server's answer, or how it ended."""
        if self.server is None:
            self.stderr = tempfile.TemporaryFile()
            self.server = subprocess.Popen([self.binary, "-serve"], stdin=subprocess.PIPE,
                                           stdout=subprocess.PIPE, stderr=self.stderr)
        self.served += 1
        try:
            self.server.stdin.write(line + (b"\n" if self.served % 5 else b"\n\n"))  # A blank line collects.
            self.server.stdin.flush()
        except BrokenPipeError:
            pass
        answer = self.server.stdout.readline()
        if answer and not json.loads(answer).get("exit"):
            return dict(answer=answer.decode())
        code = self.close()
        self.stderr.seek(0)
        return dict(answer=answer.decode(), code=code, err=self.stderr.read().decode(errors="replace"))

    def close(self):
        server, self.server = self.server, None
        if server is not None:
            try:
                server.stdin.close()
            except BrokenPipeError:
                pass
            server.stdout.close()
            return server.wait()


def compare(compilers, compile_one, args, results):
    """Compile with both builds, record what differs and leave what the new one wrote."""
    out = destination(args)
    before = Path(f"{out}.before")
    if out is not None and out.exists():
        shutil.copytree(out, before)
    answers, trees = [], []
    for i, compiler in enumerate(compilers):
        if i and out is not None:
            shutil.rmtree(out, ignore_errors=True)
            if before.exists():
                shutil.copytree(before, out)
        answers.append(compile_one(compiler))
        trees.append(read_tree(out) if out is not None else {})
    shutil.rmtree(before, ignore_errors=True)
    old, new = trees
    files = sorted(name for name in old.keys() | new.keys()
                   if name not in old or name not in new or old[name] != new[name])
    row = dict(name=next((a for a in args if a.endswith(".kt")), " ".join(args)), classes=len(new))
    if files or answers[0] != answers[1]:
        folder = Path(tempfile.mkdtemp(prefix="difference-", dir=results))
        row.update(files=files, answers=answers[0] != answers[1], kept=folder.name)
        if len(list(results.glob("difference-*"))) <= KEPT:
            (folder / "compile.json").write_text(json.dumps(dict(args=args, answers=answers), indent=1))
            for side, tree in zip(("old", "new"), trees):
                for name in files:
                    if tree.get(name) is not None:
                        (folder / side / name).parent.mkdir(parents=True, exist_ok=True)
                        (folder / side / name).write_bytes(tree[name])
    with (results / f"compiles-{os.getpid()}.jsonl").open("a") as rows:
        rows.write(json.dumps(row) + "\n")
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
        sys.stdout.write(answer["out"])
        sys.stderr.write(answer["err"])
        return answer["code"]
    for line in sys.stdin.buffer:
        line = line.rstrip(b"\n")
        if line.strip():
            answer = compare(compilers, lambda c: c.request(line), json.loads(line), results)
            sys.stdout.write(answer["answer"])
            sys.stdout.flush()
            if "code" in answer:
                sys.stderr.write(answer["err"])
                compilers[0].close()
                return answer["code"]
    for compiler in compilers:
        compiler.close()
    return 0


def modules(folders, compilers, results, scratch, jobs):
    """Compile the recorded app modules again, away from the app's own classes."""
    def one(record):
        saved = json.loads(record.read_text())
        args = saved["args"]
        with tempfile.TemporaryDirectory(dir=scratch) as out:
            args[args.index("-d") + 1] = out
            compare(compilers, lambda c: c.once(args, saved["cwd"]), args, results)
    records = [f for folder in folders for f in sorted(folder.glob("failed-*.json"))]
    if not records:
        raise ValueError("No recorded modules")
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
              f"{len(row['files'])} files {row['files'][:5]}")
    print(f"{len(rows)} compiles wrote {sum(row['classes'] for row in rows)} files. {len(different)} differ.")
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
    (work / "results").mkdir(exist_ok=True)
    results = Path(tempfile.mkdtemp(prefix="outputs-", dir=work / "results"))
    print(f"{results}\nold {digest(old)}\nnew {digest(new)}", flush=True)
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
            lib = Path(env["KOTLIN_HOME"]).resolve(strict=True) / "lib"
            kotlin = args.kotlin.resolve(strict=True)
            with ThreadPoolExecutor() as pool:
                list(pool.map(lambda mode: run_suite(mode, pair, env, lib, kotlin, Path(scratch), results, args.jobs), CASES))
    different = summary(results)
    if args.kotlin:
        compare_reports(BASELINE, results)
    raise SystemExit(different or cases.returncode != 0)


if __name__ == "__main__":
    os.umask(0o077)
    if sys.argv[1:2] == ["--stand-in"]:
        sys.exit(stand_in(*map(Path, sys.argv[2:5]), sys.argv[5:]))
    main()
