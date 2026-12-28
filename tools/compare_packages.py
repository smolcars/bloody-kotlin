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

# Heavy driver tests whose subtests invoke kotlinc/JVM. An odd shard count for
# TestRun balances alternating withLib=false/true pairs across shards.
_MIN_SHARDS = {
    ("internal/driver", "TestRun"): 21,
    ("internal/driver", "TestKotlincLibrary"): 8,
    ("internal/driver", "TestJavaNullabilityWarnings"): 6,
    ("internal/driver", "TestCompose"): 6,
    ("internal/driver", "TestLibrary"): 6,
    ("internal/driver", "TestSerialization"): 4,
}
_ODD_SHARD_TESTS = frozenset({("internal/driver", "TestRun")})
_DRIVER_SHARD_WEIGHTS = {
    "TestRun": 185,
    "TestErrors": 36,
    "TestProgramsWithExtraWarnings": 34,
    "TestKotlincLibrary": 32,
    "TestJavaNullabilityWarnings": 26,
    "TestProgramsWithoutJDK": 24,
    "TestLibrary": 22,
    "TestCompose": 16,
    "TestSerialization": 12,
    "TestMetro": 10,
    "TestErrorsWithLibrary": 9,
    "TestErrorsWithoutJDK": 8,
    "TestLibraryErrors": 8,
    "TestJavaInteropResolution": 8,
    "TestRecoveredErrorNames": 7,
    "TestParcelize": 7,
}


def parse_shard(spec):
    match = re.fullmatch(r"(\d+)/(\d+)", spec)
    if not match:
        raise ValueError(f"Invalid shard {spec!r}: expected INDEX/COUNT")
    index, count = int(match[1]), int(match[2])
    if count < 1 or not (0 <= index < count):
        raise ValueError(f"Invalid shard {spec!r}: expected 0 <= INDEX < COUNT")
    return index, count


def shard_selection(selected, expected, interop, shard):
    """Partition selected packages (splitting internal/driver by top-level test) into shard buckets.

    Returns (shard_selected, test_filters) where shard_selected preserves the order
    of selected and test_filters maps split packages to the exact set of top-level
    tests owned by this shard. Raises ValueError if the requested shard is empty.
    """
    index, count = shard
    selected = list(dict.fromkeys(selected))
    units = []
    for package in selected:
        if package == "interop":
            units.append((3, "interop", None))
        elif package == "internal/driver":
            counts = Counter(case.partition("/")[0] for case in expected[package])
            for name in sorted(counts):
                weight = _DRIVER_SHARD_WEIGHTS.get(name, max(1, (counts[name] + 2) // 3))
                units.append((weight, package, name))
        else:
            weight = max(2, min(35, (len(expected[package]) + 29) // 30))
            units.append((weight, package, None))

    loads = [0] * count
    buckets = [[] for _ in range(count)]
    for weight, package, name in sorted(units, key=lambda item: (-item[0], item[1], item[2] or "")):
        bucket = min(range(count), key=lambda i: (loads[i], i))
        loads[bucket] += weight
        buckets[bucket].append((package, name))

    assigned = buckets[index]
    if not assigned:
        raise ValueError(f"Empty shard {index}/{count}")

    whole = {package for package, name in assigned if name is None}
    filters = {}
    for package, name in assigned:
        if name is not None:
            filters.setdefault(package, set()).add(name)
    shard_selected = [package for package in selected if package in whole or package in filters]
    return shard_selected, filters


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


def _check_expected(package, expected, actual):
    if expected != actual:
        diff = [f"{case} {expected.get(case)} -> {actual.get(case)}"
                for case in sorted(expected.keys() | actual.keys()) if expected.get(case) != actual.get(case)]
        raise ValueError(f"{package} has {len(diff)} differences, first five {diff[:5]}")


def compare(package, expected, actual):
    _check_expected(package, expected, actual)
    counts = Counter(actual.values())
    print(f"{package}  {counts['pass']} passed, {counts['skip']} skipped", flush=True)


def plan_tests(expected, listed, package=None):
    """Run every top-level test in a fresh process and bound large corpus runs."""
    counts = Counter(case.partition("/")[0] for case in expected)
    if sorted(listed) != sorted(counts):
        raise ValueError("Test inventory differs from the baseline")
    direct_subs = {}
    for case in expected:
        head, sep, rest = case.partition("/")
        if sep:
            direct_subs.setdefault(head, set()).add(rest.partition("/")[0])
    plan = []
    for name in listed:
        # Up to 80 outcomes per process kept the largest driver suite near 1 GiB.
        shards = (counts[name] + 79) // 80
        if package is not None:
            key = (package, name)
            target = max(shards, _MIN_SHARDS.get(key, 1))
            if key in _ODD_SHARD_TESTS and target > 1 and target % 2 == 0:
                target += 1
            shards = min(target, max(1, len(direct_subs.get(name, ()))))
        plan.append((name, shards))
    return plan


def _merge_shard_into(name, merged, part, require_child=False):
    if name not in part or part[name] != merged.get(name, part[name]):
        raise ValueError(f"Inconsistent or missing parent {name}")
    if require_child and not any(case != name for case in part):
        raise ValueError(f"Empty subtest shard for {name}")
    for case, status in part.items():
        if case != name and (not case.startswith(name + "/") or case in merged):
            raise ValueError(f"Unexpected or repeated subtest {case}")
        merged[case] = status


def merge_shards(name, shards):
    merged = {}
    for part in shards:
        _merge_shard_into(name, merged, part)
    return merged


def _run_shard(binary, directory, env, name, shard):
    result = subprocess.run([binary, name], cwd=directory, env=dict(env, TEST_SHARD=shard),
                            stdout=subprocess.PIPE, text=True, errors="replace")
    if result.returncode:
        lines = result.stdout.splitlines()
        started = [line for line in lines if line.startswith("=== RUN")][-1:]
        failures = "\n".join([line for line in lines if not line.lstrip().startswith(("=== ", "--- PASS"))]
                             + started)
        raise SystemExit(f"{env['TEST_PACKAGE']} {name} {shard} exited with {result.returncode}\n{failures[-4000:]}")
    return result.stdout.splitlines()


def _filter_expected(expected, only_tests):
    if only_tests is None:
        return expected
    return {case: status for case, status in expected.items() if case.partition("/")[0] in only_tests}


def _select_plan(plan, only_tests, package):
    if only_tests is None:
        return plan
    known = {name for name, _ in plan}
    unknown = set(only_tests) - known
    if unknown:
        raise ValueError(f"Unknown test selection for {package or 'package'}: {sorted(unknown)}")
    selected = [(name, count) for name, count in plan if name in only_tests]
    if not selected:
        raise ValueError(f"Empty test selection for {package or 'package'}")
    return selected


def run_tests(binary, directory, env, expected, jobs=1, only_tests=None):
    listed = _run_shard(binary, directory, env, "list", "0/1")
    package = env.get("TEST_PACKAGE")
    plan = _select_plan(plan_tests(expected, listed, package=package), only_tests, package)
    counts = Counter(case.partition("/")[0] for case in expected)
    shard_counts = dict(plan)
    tasks = []
    for name, count in plan:
        weight = (counts[name] + count - 1) // count
        for i in range(count):
            tasks.append((weight, name, f"{i}/{count}"))
    # Longest-first ordering avoids straggler shards at the tail when parallel.
    if jobs > 1:
        tasks.sort(key=lambda item: -item[0])

    merged_by_name = {name: {} for name, _ in plan}
    if jobs <= 1 or len(tasks) <= 1:
        for _, name, shard in tasks:
            _merge_shard_into(name, merged_by_name[name], blood_results(_run_shard(binary, directory, env, name, shard)),
                              require_child=shard_counts[name] > 1)
    else:
        with ThreadPoolExecutor(min(jobs, len(tasks))) as pool:
            futures = {}
            try:
                for _, name, shard in tasks:
                    futures[pool.submit(_run_shard, binary, directory, env, name, shard)] = name
                for future in as_completed(futures):
                    name = futures[future]
                    _merge_shard_into(name, merged_by_name[name], blood_results(future.result()),
                                      require_child=shard_counts[name] > 1)
            except BaseException:
                for future in futures:
                    future.cancel()
                raise

    actual = {}
    for name, _ in plan:
        actual.update(merged_by_name[name])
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
    subset = {k: v for k, v in expected.items() if k.split("/")[0] == name}
    merged = {}
    for shard in ("0/2", "1/2"):
        _merge_shard_into(name, merged, blood_results(_run_shard(binary, directory, env, name, shard)),
                          require_child=len(subset) > 2)
    compare("sharded", subset, merged)
    compare("interop", expected, run_tests(binary, directory, env, expected, jobs=jobs))


def run_packages(binary, root, env, selected, expected, interop, jobs=4, test_filters=None):
    """Run all selected packages concurrently on a shared bounded worker pool."""
    selected = list(dict.fromkeys(selected))
    if not selected:
        return {}
    test_filters = test_filters or {}
    regular = [pkg for pkg in selected if pkg != "interop"]
    has_interop = "interop" in selected

    if jobs <= 1 or (len(regular) <= 1 and not has_interop):
        results = {}
        for package in selected:
            if package == "interop":
                check_interop(binary, root, env, interop, jobs=jobs)
                results["interop"] = interop
                continue
            directory = root / package
            directory.mkdir(parents=True, exist_ok=True)
            only = test_filters.get(package)
            actual = run_tests(binary, directory, dict(env, TEST_PACKAGE=package), expected[package],
                               jobs=jobs, only_tests=only)
            target = _filter_expected(expected[package], only)
            compare(package, target, actual)
            results[package] = actual
        return results

    with ThreadPoolExecutor(jobs) as pool:
        list_futures = {}
        work_futures = {}
        try:
            # Prepare directories and fetch every package's test list concurrently.
            pkg_dirs = {}
            pkg_envs = {}
            for package in regular:
                directory = root / package
                directory.mkdir(parents=True, exist_ok=True)
                pkg_dirs[package] = directory
                pkg_envs[package] = dict(env, TEST_PACKAGE=package)
                fut = pool.submit(_run_shard, binary, directory, pkg_envs[package], "list", "0/1")
                list_futures[fut] = package
            if has_interop:
                pkg_dirs["interop"] = root
                pkg_envs["interop"] = dict(env, TEST_PACKAGE="interop")
                fut = pool.submit(_run_shard, binary, root, pkg_envs["interop"], "list", "0/1")
                list_futures[fut] = "interop"

            plans = {}
            shard_counts = {}
            targets = {}
            tasks = []
            for fut in as_completed(list_futures):
                package = list_futures[fut]
                exp = interop if package == "interop" else expected[package]
                only = test_filters.get(package)
                plan = _select_plan(plan_tests(exp, fut.result(), package=package), only, package)
                plans[package] = plan
                shard_counts[package] = dict(plan)
                targets[package] = _filter_expected(exp, only)
                counts = Counter(case.partition("/")[0] for case in exp)
                for name, count in plan:
                    weight = (counts[name] + count - 1) // count
                    for i in range(count):
                        tasks.append((weight, "shard", package, name, f"{i}/{count}"))

            interop_subset = {}
            if has_interop:
                interop_subset = {k: v for k, v in interop.items() if k.split("/")[0] == "TestShardNames"}
                sharded_weight = max(1, (len(interop_subset) + 1) // 2)
                tasks.append((1, "interop_gc", "interop", "TestGCThroughCallback", "0/1"))
                tasks.append((sharded_weight, "interop_shard", "interop", "TestShardNames", "0/2"))
                tasks.append((sharded_weight, "interop_shard", "interop", "TestShardNames", "1/2"))

            # Global longest-first scheduling across all shards and interop checks.
            tasks.sort(key=lambda item: (-item[0], 0 if item[1] != "shard" else 1))
            merged_by_pkg = {
                package: {name: {} for name, _ in plans[package]}
                for package in selected
            }
            remaining = {
                package: sum(count for _, count in plans[package])
                for package in selected
            }
            actuals = {}
            interop_gc_ok = not has_interop
            interop_sharded_merged = {}
            interop_sharded_remaining = 2 if has_interop else 0

            for _, kind, package, name, shard in tasks:
                if kind == "interop_gc":
                    fut = pool.submit(
                        subprocess.run, [binary, name], cwd=root,
                        env=dict(pkg_envs["interop"], BK_NESTED_GC="1"), capture_output=True, text=True,
                    )
                else:
                    fut = pool.submit(_run_shard, binary, pkg_dirs[package], pkg_envs[package], name, shard)
                work_futures[fut] = (kind, package, name)

            ready = set()
            for package, rem in remaining.items():
                if rem == 0:
                    _check_expected(package, targets[package], {})
                    actuals[package] = {}
                    if package != "interop" or (interop_gc_ok and interop_sharded_remaining == 0):
                        ready.add(package)

            next_idx = 0

            def flush_ready():
                nonlocal next_idx
                while next_idx < len(selected) and selected[next_idx] in ready:
                    package = selected[next_idx]
                    if package == "interop":
                        compare("sharded", interop_subset, interop_sharded_merged)
                    compare(package, targets[package], actuals[package])
                    next_idx += 1

            flush_ready()
            for fut in as_completed(work_futures):
                kind, package, name = work_futures[fut]
                if kind == "interop_gc":
                    nested = fut.result()
                    if not nested.returncode or "unrooted caller" not in nested.stderr + nested.stdout:
                        raise ValueError("Collection across an unrooted caller was not rejected")
                    interop_gc_ok = True
                    if remaining["interop"] == 0 and interop_sharded_remaining == 0:
                        ready.add("interop")
                        flush_ready()
                elif kind == "interop_shard":
                    _merge_shard_into(name, interop_sharded_merged, blood_results(fut.result()),
                                      require_child=len(interop_subset) > 2)
                    interop_sharded_remaining -= 1
                    if interop_sharded_remaining == 0:
                        _check_expected("sharded", interop_subset, interop_sharded_merged)
                        if remaining["interop"] == 0 and interop_gc_ok:
                            ready.add("interop")
                            flush_ready()
                else:
                    _merge_shard_into(name, merged_by_pkg[package][name], blood_results(fut.result()),
                                      require_child=shard_counts[package][name] > 1)
                    remaining[package] -= 1
                    if remaining[package] == 0:
                        actual = {}
                        for test_name, _ in plans[package]:
                            actual.update(merged_by_pkg[package][test_name])
                        _check_expected(package, targets[package], actual)
                        actuals[package] = actual
                        if package != "interop" or (interop_gc_ok and interop_sharded_remaining == 0):
                            ready.add(package)
                            flush_ready()
            flush_ready()
            return actuals
        except BaseException:
            for fut in (*list_futures, *work_futures):
                fut.cancel()
            raise


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("packages", nargs="*", help="Default to all packages and interop tests")
    parser.add_argument("-j", "--jobs", type=int, default=4, help="Concurrent test processes (default: 4)")
    parser.add_argument("--shard", help="Run only deterministic slice INDEX/COUNT of the selected packages")
    args = parser.parse_args()
    if args.jobs < 1:
        parser.error("--jobs must be at least 1")
    shard = None
    if args.shard is not None:
        try:
            shard = parse_shard(args.shard)
        except ValueError as err:
            parser.error(str(err))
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
        "TestFindProgram": "pass",
        "TestArchives": "pass",
        "TestProtocol": "pass",
        "TestNumbers": "pass",
        "TestInputs": "pass",
        "TestFormatting": "pass",
        "TestInspection": "pass",
        "TestWalkAndCopy": "pass",
    }
    expected["internal/check"]["TestLibraryKeepsNoSyntax"] = "pass"
    for name in ("TestErrorsWithLibrary", "TestErrorsWithoutJDK", "TestProgramsWithoutJDK",
                 "TestProgramsWithExtraWarnings", "TestBracketedAnnotationErrorNames",
                 "TestWarningsBesideSyntaxErrors", "TestJavaMembersOfMissingTypes",
                 "TestRun/stdlibExpectActualKinds/stdlib"):
        expected["internal/driver"][name] = "pass"
    expected["internal/driver"]["TestRun/stdlibExpectActualKinds"] = "skip"
    for name in ("common.kt", "main.kt"):
        expected["internal/lower"][f"TestDifferential/run/stdlibExpectActualKinds/{name}"] = "pass"
    interop = package_results((BASELINE / "interop.tsv").read_text().splitlines())["interop"]
    selected = args.packages or ["interop", *sorted(expected)]
    for package in selected:
        if package != "interop" and package not in expected:
            parser.error("Unrecognized package")
    test_filters = None
    if shard is not None:
        selected, test_filters = shard_selection(selected, expected, interop, shard)
    with tempfile.TemporaryDirectory(dir=env["TMPDIR"]) as tmp:
        root = Path(tmp) / "fixtures"
        shutil.copytree(FIXTURES, root)
        actuals = run_packages(binary, root, env, selected, expected, interop,
                               jobs=args.jobs, test_filters=test_filters)
    if identity(work) != inputs:
        raise ValueError("Package inputs changed during comparison")
    if shard is not None:
        totals = Counter(status for outcomes in actuals.values() for status in outcomes.values())
        print(f"shard {shard[0]}/{shard[1]}: {totals['pass']} passed, {totals['skip']} skipped "
              f"({sum(totals.values())} outcomes)", flush=True)


if __name__ == "__main__":
    os.umask(0o077)
    main()
