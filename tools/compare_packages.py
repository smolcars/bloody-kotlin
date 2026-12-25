#!/usr/bin/env python3
"""Compare the Blood package tests and subtests with the frozen migration baseline."""
import argparse
from collections import Counter
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import shutil
import tempfile

from apps.artifacts import ROOT, VERIFIER, digest, verified_origin, workspace

BASELINE = ROOT / "tests/baseline"
FIXTURES = ROOT / "tests/fixtures"


def package_results(lines):
    """Read the frozen per-test outcomes. Treat repeats and malformed rows as errors."""
    packages = {}
    for line in lines:
        package, status, case = line.rstrip("\r\n").split("\t")
        if (not re.fullmatch(r"[a-z0-9_-]+(?:/[a-z0-9_-]+)*", package)
                or status not in {"pass", "skip"} or not case):
            raise ValueError("Invalid package test record")
        results = packages.setdefault(package, {})
        if case in results:
            raise ValueError(f"Duplicate test {package} {case}")
        results[case] = status
    if not packages:
        raise ValueError("Empty package test inventory")
    return packages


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


def plan_tests(expected, listed):
    """Run every top-level test in a fresh process and bound large corpus runs."""
    counts = Counter(case.partition("/")[0] for case in expected)
    if sorted(listed) != sorted(counts):
        raise ValueError("Test inventory differs from the baseline")
    # Up to 80 outcomes per process kept the largest driver suite near 1 GiB.
    return [(name, (counts[name] + 79) // 80) for name in listed]


def merge_shards(name, shards):
    merged = {}
    for part in shards:
        if name not in part or part[name] != merged.get(name, part[name]):
            raise ValueError(f"Inconsistent or missing parent {name}")
        for case, status in part.items():
            if case != name and (not case.startswith(name + "/") or case in merged):
                raise ValueError(f"Unexpected or repeated subtest {case}")
            merged[case] = status
    return merged


def run_tests(binary, directory, env, expected):
    def run(name, shard):
        result = subprocess.run([binary, name], cwd=directory, env=dict(env, TEST_SHARD=shard),
                                stdout=subprocess.PIPE, text=True, errors="replace")
        if result.returncode:
            raise SystemExit(f"{env['TEST_PACKAGE']} {name} {shard} exited with {result.returncode}\n"
                             f"{result.stdout[-2000:]}")
        return result.stdout.splitlines()

    actual = {}
    for name, count in plan_tests(expected, run("list", "0/1")):
        parts = (blood_results(run(name, f"{i}/{count}")) for i in range(count))
        actual.update(merge_shards(name, parts))
    return actual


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
    env = dict(os.environ, TMPDIR=str(tmp), TMP=str(tmp), TEMP=str(tmp),
               HOME=str(work / "home"), KC_KOTLINC_CACHE=str(tmp.parent / "kotlinc-cache"))
    for key in ("TEST_PACKAGE", "TEST_SHARD", "BK_NESTED_GC", "KC_UPDATE_WRAPCONTINUATION"):
        env.pop(key, None)
    return env


def identity(work):
    return dict(binary=verified_origin(work, VERIFIER), packages=digest(BASELINE / "packages.tsv"),
                interop=digest(BASELINE / "interop.tsv"))


def check_interop(binary, directory, env, expected):
    env = dict(env, TEST_PACKAGE="interop")
    # A callback cannot collect across a suspended frame without roots.
    nested = subprocess.run([binary, "TestGCThroughCallback"], cwd=directory,
                            env=dict(env, BK_NESTED_GC="1"), capture_output=True, text=True)
    if not nested.returncode or "unrooted caller" not in nested.stderr + nested.stdout:
        raise ValueError("Collection across an unrooted caller was not rejected")
    name = "TestShardNames"
    parts = []
    for shard in ("0/2", "1/2"):
        result = subprocess.check_output([binary, name], cwd=directory,
                                         env=dict(env, TEST_SHARD=shard), text=True)
        parts.append(blood_results(result.splitlines()))
    subset = {k: v for k, v in expected.items() if k.split("/")[0] == name}
    compare("sharded", subset, merge_shards(name, parts))
    compare("interop", expected, run_tests(binary, directory, env, expected))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("packages", nargs="*", help="Default to all packages and interop tests")
    args = parser.parse_args()
    work = workspace()
    env = test_environment(work)
    binary = work / "bin" / VERIFIER
    inputs = identity(work)
    print(json.dumps(inputs, sort_keys=True), file=sys.stderr, flush=True)
    expected = package_results((BASELINE / "packages.tsv").read_text().splitlines())
    # Additional Blood-only integration checks have no upstream result.
    expected["filetree"] = {
        "TestEnvironment": "pass",
        "TestHandles": "pass",
        "TestPaths": "pass",
        "TestProcess": "pass",
        "TestArchives": "pass",
        "TestProtocol": "pass",
        "TestNumbers": "pass",
        "TestInputs": "pass",
        "TestFormatting": "pass",
        "TestInspection": "pass",
        "TestWalkAndCopy": "pass",
    }
    interop = package_results((BASELINE / "interop.tsv").read_text().splitlines())["interop"]
    with tempfile.TemporaryDirectory(dir=env["TMPDIR"]) as tmp:
        root = Path(tmp) / "fixtures"
        shutil.copytree(FIXTURES, root)
        for package in args.packages or ["interop", *sorted(expected)]:
            if package == "interop":
                check_interop(binary, root, env, interop)
                continue
            if package not in expected:
                parser.error("Unrecognized package")
            directory = root / package
            directory.mkdir(parents=True, exist_ok=True)
            actual = run_tests(binary, directory, dict(env, TEST_PACKAGE=package), expected[package])
            compare(package, expected[package], actual)
    if identity(work) != inputs:
        raise ValueError("Package inputs changed during comparison")


if __name__ == "__main__":
    os.umask(0o077)
    main()
