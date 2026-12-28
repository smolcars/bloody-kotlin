#!/usr/bin/env python3
"""Run the test programs with a build of our compiler and record everything that it writes.

The programs are tests/cases, those of `proof compare-programs` and compare_generated.py, and JetBrains' two suites. Each suite
passes or fails as it does without a record. The record in FOLDER has the exit code, the messages and
the class files of every compile. Compare two of them with `proof compare-records`.

For a build from another commit, --compiler takes it and --any-result ignores what it gets wrong.
"""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shlex
import subprocess
import sys
import tempfile
import time

from apps.artifacts import COMPILER, ROOT, digest, git, test_environment, verified_origin, workspace
from compare_kotlin import BASELINE, REPORTS, compare_reports, pinned_inputs, run_suite
from compare_outputs import destination, read_tree, text

TOOLS = Path(__file__).resolve().parent
PROGRAMS, CHECKS = ROOT / "tests/fixtures/testdata", ROOT / "tests/fixtures/checks"
# What each tool prints at its end, also when results are wrong. Without it the suite broke.
ENDS = {"cases": r"\d+ of \d+ cases match$", "programs": r"\d+ of \d+ programs are right$",
        "generated": r"\d+ programs in .* known ones changed\.$"}
SUITES = (*ENDS, "box", "diagnostics")
# How many programs run at a time. CI sets it to the number of processors.
JOBS = int(os.environ.get("BLOODY_KOTLIN_JOBS", 4))


def format_key(commit):
    """Names, together with the compiler's sources, the programs of a commit's tests and everything in this checkout that decides how they run and are recorded."""
    h = hashlib.sha256()
    files = [TOOLS / name for name in ("record_outputs.py", *(f"proof/{name}.blood" for name in ("case_files", "compare_cases", "compare_programs", "compilers", "program_shapes", "programs", "server", "trees", "work")),
                                       "compare_cases.py", "compare_generated.py", "compare_kotlin.py", "kotlin_suites.py",
                                       "kotlin_tests.py", "compare_outputs.py",
                                       "CaseWorker.java", "inputs.tsv")]
    for file in files:
        h.update(file.name.encode() + b"\0" + hashlib.sha256(file.read_bytes()).digest())
    # An older commit may not have all of them.
    h.update(git(ROOT, "ls-tree", commit, "tests/cases", "tests/generated/Prelude.kt", "tests/fixtures/bench/conformance", "tests/fixtures/testdata",
                 "tests/fixtures/checks").encode())
    return h.hexdigest()[:16]


def without_temporary_names(value, tmp):
    """Leave out the random part of a temporary folder's name, which differs in each run."""
    value = re.sub(re.escape(str(tmp)) + r"/\.(\w+)\.blood-tmp-[a-z0-9]+-[a-z0-9]+", r"$TMP/\1", value)
    return re.sub(re.escape(str(tmp)) + r"/([\w.-]*?)[a-z0-9_]{8}(?![\w.-])", r"$TMP/\1", value)


class Writer:
    """Append what one process sees to files of its own, because several run at a time."""

    def __init__(self, folder, suite, tmp):
        self.suite, self.tmp, self.known = suite, tmp, {}
        name = f"{suite}-{os.getpid()}"
        self.rows = (folder / f"{name}.jsonl").open("ab", buffering=0)
        self.data = (folder / f"{name}.bin").open("ab")

    def clean(self, value):
        return without_temporary_names(value.replace(f"{ROOT}/", ""), self.tmp)

    def write(self, row):
        self.rows.write(json.dumps(row).encode() + b"\n")

    def begin(self, args):
        """Write down which program is compiled, which stays the last word if this process gets killed."""
        sources = [Path(arg) for arg in args if arg.endswith((".kt", ".kts", ".java"))]
        # Everything beside a program's sources belongs to it too, as the library of one of tests/cases.
        roots = {next((p for p in s.parents if p.name == "src" or p.parent == CHECKS or p.parent.parent == PROGRAMS), s) for s in sources}
        content = [(self.clean(str(file)), hashlib.sha256(file.read_bytes()).hexdigest())
                   for root in sorted(roots) for file in (sorted(root.rglob("*")) if root.is_dir() else [root]) if file.is_file()]
        program = dict(suite=self.suite, name=self.clean(next(map(str, sources), " ".join(args))).removeprefix("$TMP/").removeprefix("tmp/"),
                       id=hashlib.sha256(json.dumps([[self.clean(arg) for arg in args], content]).encode()).hexdigest())
        self.write(program)
        return program

    def end(self, program, args, answer, cpu, peak):
        files = {}
        for name, data in read_tree(destination(args)).items():
            if data is not None:
                sha = hashlib.sha256(data).hexdigest()
                if sha not in self.known:
                    self.known[sha] = self.data.tell()
                    self.data.write(data)
                files[name] = [sha, self.known[sha], len(data)]
        self.data.flush()
        self.write(dict(program, **{key: self.clean(value) if isinstance(value, str) else value for key, value in answer.items()},
                        files=files, cpu=round(cpu, 4), peak=peak))


def usage(pid):
    """The processor seconds and the highest memory in MB so far of a running process, on Linux."""
    try:
        fields = Path(f"/proc/{pid}/stat").read_text().rpartition(")")[2].split()
        peak = re.search(r"VmHWM:\s+(\d+)", Path(f"/proc/{pid}/status").read_text())
    except OSError:
        return 0, 0
    return (int(fields[11]) + int(fields[12])) / os.sysconf("SC_CLK_TCK"), int(peak[1]) // 1024 if peak else 0


def serve(binary, writer):
    """Pass compiles on to a server and write down each before its answer, after which the caller may end this process."""
    with tempfile.TemporaryFile() as stderr:
        server = subprocess.Popen([binary, "-serve"], stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=stderr,
                                  preexec_fn=end_with_parent)
        read, used = 0, 0
        for line in sys.stdin.buffer:
            code, reply = None, b""
            program = writer.begin(json.loads(line)) if line.strip() else None
            try:
                server.stdin.write(line)
                server.stdin.flush()
                if program is None:
                    continue
                reply = server.stdout.readline()
            except BrokenPipeError:
                pass
            cpu, peak = usage(server.pid)
            try:
                answer = json.loads(reply) if reply else {}
                seen = dict(code=answer["code"], out=answer["out"]) if reply else None
            except (ValueError, KeyError, TypeError):
                answer, seen = {}, dict(code="no valid answer", out=text(reply))
            if not reply or answer.get("exit"):
                try:
                    server.stdin.close()
                except BrokenPipeError:
                    pass
                code = server.wait()
            err = os.pread(stderr.fileno(), os.fstat(stderr.fileno()).st_size - read, read)
            read += len(err)
            # Whether the server goes on isn't a result: it may leave to give its memory back.
            seen = seen or dict(code=f"server ended with {code}", out="")
            writer.end(program, json.loads(line), dict(seen, err=text(err)), max(0, cpu - used), peak)
            used = cpu
            sys.stderr.buffer.write(err)
            sys.stderr.flush()
            sys.stdout.buffer.write(reply)
            sys.stdout.flush()
            if code is not None:
                return code if code >= 0 else 128 - code
        server.stdin.close()
        return server.wait()


def once(binary, args, writer):
    program = writer.begin(args)
    with tempfile.TemporaryFile() as out, tempfile.TemporaryFile() as err:
        process = subprocess.Popen([binary, *args], stdout=out, stderr=err, preexec_fn=end_with_parent)
        _, status, use = os.wait4(process.pid, 0)
        code = process.returncode = os.waitstatus_to_exitcode(status)
        out.seek(0)
        err.seek(0)
        printed, errors = out.read(), err.read()
    peak = use.ru_maxrss // (1024 if sys.platform == "linux" else 1 << 20)
    writer.end(program, args, dict(code=code, out=text(printed), err=text(errors)), use.ru_utime + use.ru_stime, peak)
    sys.stdout.buffer.write(printed)
    sys.stderr.buffer.write(errors)
    return code if code >= 0 else 128 - code


def end_with_parent():
    """A compile that takes too long gets killed. On Linux, see that it doesn't go on without this process."""
    if sys.platform == "linux":
        import ctypes
        import signal
        ctypes.CDLL(None).prctl(1, signal.SIGKILL)


def stand_in(binary, folder, suite, tmp, *args):
    """Act as the compiler."""
    writer = Writer(Path(folder), suite, tmp)
    return serve(binary, writer) if args == ("-serve",) else once(binary, list(args), writer)


def run_tool(suite, proxy, env):
    """Run one of our comparisons. Return whether it passed."""
    end = ""
    tool = [sys.executable, TOOLS / "compare_generated.py"] if suite == "generated" else ["proof", f"compare-{suite}"]
    command = [*tool, "--compiler", proxy, "--jobs", str(JOBS)]
    with subprocess.Popen(command, cwd=ROOT, env=env, stdout=subprocess.PIPE, text=True) as tool:
        for line in tool.stdout:
            end = line.rstrip("\n")
            print(end, flush=True)
    if not re.search(ENDS[suite], end):
        raise SystemExit(f"{suite} broke. Its record isn't complete")
    return tool.returncode == 0


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("folder", type=Path, nargs="?", help="Where the record goes. It may have other suites already")
    parser.add_argument("suites", nargs="*", help=f"Among {', '.join(SUITES)} (default: all)")
    parser.add_argument("--compiler", type=Path, help="Another build of our compiler")
    parser.add_argument("--any-result", action="store_true", help="Succeed also when a suite's results are wrong")
    parser.add_argument("--format", metavar="COMMIT", help="Only print a name for this commit's programs and the way they are recorded")
    args = parser.parse_args()
    if args.format:
        return print(format_key(args.format))
    suites = args.suites or SUITES
    if args.folder is None or set(suites) - set(SUITES):
        parser.error(f"Expected a folder and suites among {', '.join(SUITES)}")
    work = workspace()
    binary = args.compiler.resolve(strict=True) if args.compiler else work / "bin" / COMPILER
    if not args.compiler:
        verified_origin(work)
    env = test_environment(work)
    folder = args.folder.absolute()
    folder.mkdir(parents=True, exist_ok=True)
    # As compare_kotlin.py does, see that nothing replaces a build or the reports while they are in use.
    used = [binary, *([BASELINE / name for name in REPORTS] if {"box", "diagnostics"} & set(suites) else [])]
    digests = [digest(file) for file in used]
    wrong = []
    with tempfile.TemporaryDirectory(dir=env["TMPDIR"]) as scratch:
        for suite in suites:
            if (folder / f"{suite}.done").exists():
                parser.error(f"{folder} has {suite} already")
            start = time.monotonic()
            proxy = Path(scratch) / f"{suite}-compiler"
            command = [sys.executable, Path(__file__).resolve(), "--stand-in", binary, folder, suite, env["TMPDIR"]]
            proxy.write_text(f'#!/bin/sh\nexec {shlex.join(map(str, command))} "$@"\n')
            proxy.chmod(0o700)
            if suite in ENDS:
                passed = run_tool(suite, proxy, dict(os.environ, TMPDIR=env["TMPDIR"]))
            else:
                out = folder / "reports"
                out.mkdir(exist_ok=True)
                kotlin, lib = pinned_inputs(Path(os.environ["KOTLIN_SOURCE"]), env)
                run_suite(suite, proxy, env, lib, kotlin, Path(scratch), out, JOBS)
                try:
                    compare_reports(BASELINE, out, [name for name in REPORTS if name.startswith(suite)])
                    passed = True
                except ValueError as error:
                    print(error)
                    passed = False
            if digests != [digest(file) for file in used]:
                raise SystemExit(f"A build or the baseline changed during {suite}")
            (folder / f"{suite}.done").touch()
            print(f"{suite} {'passed' if passed else 'FAILED'} after {time.monotonic() - start:.0f} s", flush=True)
            if not passed:
                wrong.append(suite)
    if wrong and not args.any_result:
        raise SystemExit(f"Wrong results in {', '.join(wrong)}")


if __name__ == "__main__":
    os.umask(0o077)
    if sys.argv[1:2] == ["--stand-in"]:
        sys.exit(stand_in(*sys.argv[2:]))
    main()
