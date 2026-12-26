#!/usr/bin/env python3
"""Compare the Blood package tests and subtests with the frozen migration baseline."""
import argparse
from collections import Counter
from concurrent.futures import ThreadPoolExecutor, as_completed
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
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


def _run_shard(binary, directory, env, name, shard):
    result = subprocess.run([binary, name], cwd=directory, env=dict(env, TEST_SHARD=shard),
                            stdout=subprocess.PIPE, text=True, errors="replace")
    if result.returncode:
        raise SystemExit(f"{env['TEST_PACKAGE']} {name} {shard} exited with {result.returncode}\n"
                         f"{result.stdout[-2000:]}")
    return result.stdout.splitlines()


def run_tests(binary, directory, env, expected, jobs=1):
    listed = _run_shard(binary, directory, env, "list", "0/1")
    plan = plan_tests(expected, listed)
    counts = Counter(case.partition("/")[0] for case in expected)
    tasks = []
    for name, count in plan:
        weight = (counts[name] + count - 1) // count
        for i in range(count):
            tasks.append((weight, name, count, i, f"{i}/{count}"))
    # Longest-first ordering avoids straggler shards at the tail.
    tasks.sort(key=lambda item: -item[0])

    parts_by_name = {name: [None] * count for name, count in plan}
    if jobs <= 1 or len(tasks) <= 1:
        for _, name, _, i, shard in tasks:
            parts_by_name[name][i] = blood_results(_run_shard(binary, directory, env, name, shard))
    else:
        with ThreadPoolExecutor(min(jobs, len(tasks))) as pool:
            futures = {
                pool.submit(_run_shard, binary, directory, env, name, shard): (name, i)
                for _, name, _, i, shard in tasks
            }
            try:
                for future in as_completed(futures):
                    name, i = futures[future]
                    parts_by_name[name][i] = blood_results(future.result())
            except BaseException:
                for future in futures:
                    future.cancel()
                raise

    actual = {}
    for name, _ in plan:
        actual.update(merge_shards(name, parts_by_name[name]))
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


def check_interop(binary, directory, env, expected, jobs=1):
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
    compare("interop", expected, run_tests(binary, directory, env, expected, jobs=jobs))


def run_packages(binary, root, env, selected, expected, interop, jobs=4):
    """Run all selected packages concurrently on a shared bounded worker pool."""
    selected = list(dict.fromkeys(selected))
    # First handle interop's special checks, then run all package test shards together.
    regular = [pkg for pkg in selected if pkg != "interop"]
    has_interop = "interop" in selected

    if jobs <= 1 or (len(regular) <= 1 and not has_interop):
        for package in selected:
            if package == "interop":
                check_interop(binary, root, env, interop, jobs=jobs)
                continue
            directory = root / package
            directory.mkdir(parents=True, exist_ok=True)
            actual = run_tests(binary, directory, dict(env, TEST_PACKAGE=package), expected[package], jobs=jobs)
            compare(package, expected[package], actual)
        return

    with ThreadPoolExecutor(jobs) as pool:
        # Prepare directories and fetch every package's test list concurrently.
        pkg_dirs = {}
        pkg_envs = {}
        list_futures = {}
        for package in regular:
            directory = root / package
            directory.mkdir(parents=True, exist_ok=True)
            pkg_dirs[package] = directory
            pkg_envs[package] = dict(env, TEST_PACKAGE=package)
            list_futures[package] = pool.submit(_run_shard, binary, directory, pkg_envs[package], "list", "0/1")
        if has_interop:
            pkg_dirs["interop"] = root
            pkg_envs["interop"] = dict(env, TEST_PACKAGE="interop")
            list_futures["interop"] = pool.submit(_run_shard, binary, root, pkg_envs["interop"], "list", "0/1")

        plans = {}
        tasks = []
        for package in selected:
            exp = interop if package == "interop" else expected[package]
            listed = list_futures[package].result()
            plan = plan_tests(exp, listed)
            plans[package] = plan
            counts = Counter(case.partition("/")[0] for case in exp)
            for name, count in plan:
                weight = (counts[name] + count - 1) // count
                for i in range(count):
                    tasks.append((weight, package, name, i, f"{i}/{count}"))

        # Submit interop's extra checks alongside all shards, longest shards first.
        extra_futures = []
        if has_interop:
            interop_env = pkg_envs["interop"]
            extra_futures.append(pool.submit(
                subprocess.run, [binary, "TestGCThroughCallback"], cwd=root,
                env=dict(interop_env, BK_NESTED_GC="1"), capture_output=True, text=True,
            ))
            for shard in ("0/2", "1/2"):
                extra_futures.append(pool.submit(
                    _run_shard, binary, root, interop_env, "TestShardNames", shard,
                ))

        tasks.sort(key=lambda item: -item[0])
        parts = {
            package: {name: [None] * count for name, count in plans[package]}
            for package in selected
        }
        remaining = {
            package: sum(count for _, count in plans[package])
            for package in selected
        }
        shard_futures = {
            pool.submit(_run_shard, binary, pkg_dirs[package], pkg_envs[package], name, shard): (package, name, i)
            for _, package, name, i, shard in tasks
        }

        ready = {package for package, rem in remaining.items() if rem == 0}
        next_idx = 0
        interop_extra_checked = not has_interop

        def flush_ready():
            nonlocal next_idx, interop_extra_checked
            while next_idx < len(selected) and selected[next_idx] in ready:
                package = selected[next_idx]
                if package == "interop" and not interop_extra_checked:
                    nested = extra_futures[0].result()
                    if not nested.returncode or "unrooted caller" not in nested.stderr + nested.stdout:
                        raise ValueError("Collection across an unrooted caller was not rejected")
                    shard_parts = [blood_results(extra_futures[1].result()),
                                   blood_results(extra_futures[2].result())]
                    subset = {k: v for k, v in interop.items() if k.split("/")[0] == "TestShardNames"}
                    compare("sharded", subset, merge_shards("TestShardNames", shard_parts))
                    interop_extra_checked = True
                exp = interop if package == "interop" else expected[package]
                actual = {}
                for name, _ in plans[package]:
                    actual.update(merge_shards(name, parts[package][name]))
                compare(package, exp, actual)
                next_idx += 1

        try:
            flush_ready()
            for future in as_completed(shard_futures):
                package, name, i = shard_futures[future]
                parts[package][name][i] = blood_results(future.result())
                remaining[package] -= 1
                if remaining[package] == 0:
                    ready.add(package)
                    flush_ready()
            flush_ready()
        except BaseException:
            for future in (*extra_futures, *shard_futures):
                future.cancel()
            raise


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("packages", nargs="*", help="Default to all packages and interop tests")
    parser.add_argument("-j", "--jobs", type=int, default=4, help="Concurrent test processes (default: 4)")
    args = parser.parse_args()
    if args.jobs < 1:
        parser.error("--jobs must be at least 1")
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
    selected = args.packages or ["interop", *sorted(expected)]
    for package in selected:
        if package != "interop" and package not in expected:
            parser.error("Unrecognized package")
    with tempfile.TemporaryDirectory(dir=env["TMPDIR"]) as tmp:
        root = Path(tmp) / "fixtures"
        shutil.copytree(FIXTURES, root)
        run_packages(binary, root, env, selected, expected, interop, jobs=args.jobs)
    if identity(work) != inputs:
        raise ValueError("Package inputs changed during comparison")


if __name__ == "__main__":
    os.umask(0o077)
    main()
