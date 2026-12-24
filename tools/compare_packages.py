#!/usr/bin/env python3
"""Compare a translated test binary with per-test outcomes from go test -json."""
import argparse
from collections import Counter
import json
import os
from pathlib import Path
import re
import subprocess

from translate import source, valid_package, workspace

MODULE = "github.com/barteo/kotlin-compiler-go/"


def go_results(lines):
    packages = {}
    finished = set()
    for line in lines:
        event = json.loads(line)
        name = event.get("Package", "")
        if not name.startswith(MODULE):
            continue
        package = name[len(MODULE):]
        action = event["Action"]
        case = event.get("Test")
        if action == "start":
            if package in packages:
                raise ValueError(f"Duplicate package {package}")
            packages[package] = {}
        if action not in ("run", "pass", "fail", "skip"):
            continue
        if package in finished or package not in packages or action == "fail":
            raise ValueError(f"Unexpected Go result for {package} {case}")
        results = packages[package]
        if case:
            record(results, case, action)
        else:
            if bool(results) != (action == "pass") or "run" in results.values():
                raise ValueError(f"Incomplete Go results for {package}")
            finished.add(package)
    if not packages or finished != packages.keys():
        raise ValueError("Incomplete Go run")
    return {p: results for p, results in packages.items() if results}


def record(results, case, action):
    if (case in results if action == "run" else results.get(case) != "run"):
        raise ValueError(f"Duplicate or out-of-order event for {case}")
    results[case] = action


def blood_results(lines):
    results = {}
    ended = False
    for line in lines:
        line = line.rstrip("\r\n")
        match = re.fullmatch(r"=== RUN   (.+)|--- (PASS|SKIP|FAIL): (.+)", line)
        if match:
            if ended:
                raise ValueError("Result after package completion")
            case, status, sub = match.groups()
            record(results, case or sub, status.lower() if status else "run")
        if line in ("PASS", "FAIL"):
            if ended or line != "PASS":
                raise ValueError("Unexpected package result")
            ended = True
    if not ended or not results or "run" in results.values():
        raise ValueError("Incomplete Blood run")
    return results


def compare(package, expected, actual):
    if expected != actual:
        diff = [f"{case} {expected.get(case)} -> {actual.get(case)}"
                for case in sorted(expected.keys() | actual.keys()) if expected.get(case) != actual.get(case)]
        raise ValueError(f"{package} has {len(diff)} differences, first five {diff[:5]}")
    counts = Counter(actual.values())
    print(f"{package}  {counts['pass']} passed, {counts['skip']} skipped", flush=True)


def test_environment(work):
    # A case-sensitive test volume may be mounted through a link inside
    # the work folder. Reject paths outside it and links to the root disk.
    tmp = Path(os.environ.get("TMPDIR") or work / "tmp")
    real = tmp.resolve(strict=True)
    nested_mount = any(p != work and p.is_relative_to(work) and p.is_symlink()
                       and p.resolve().is_mount() and p.resolve().parent != p.resolve()
                       and real.is_relative_to(p.resolve()) for p in tmp.parents)
    if (not tmp.is_relative_to(work) or ".." in tmp.parts or not real.is_dir()
            or not (real.is_relative_to(work) or nested_mount)):
        raise ValueError("Test temporary folder must be on the work volume")
    return dict(os.environ, TMPDIR=str(tmp), TMP=str(tmp), TEMP=str(tmp),
                HOME=str(work / "home"), GOCACHE=str(work / "cache/go"),
                GOPATH=str(work / "cache/gopath"), GOMODCACHE=str(work / "cache/mod"),
                GOENV="off", GOTOOLCHAIN="local", GOTELEMETRY="off")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("reference", type=Path)
    parser.add_argument("binary", type=Path)
    parser.add_argument("packages", nargs="*", help="Default to all packages with tests")
    args = parser.parse_args()
    work = workspace()
    env = test_environment(work)
    kc = source(work)
    with args.reference.open() as stream:
        expected = go_results(stream)
    binary = args.binary.resolve(strict=True)
    for package in args.packages or sorted(expected):
        if package not in expected or not valid_package(kc, package):
            parser.error("Unrecognized package")
        result = subprocess.run([binary], cwd=kc / package, env=dict(env, TEST_PACKAGE=package),
                                stdout=subprocess.PIPE, text=True, errors="replace")
        if result.returncode:
            raise SystemExit(f"{package} exited with {result.returncode}\n{result.stdout[-2000:]}")
        compare(package, expected[package], blood_results(result.stdout.splitlines()))


if __name__ == "__main__":
    main()
