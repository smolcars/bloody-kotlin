#!/usr/bin/env python3
"""Run the pinned Kotlin suites in Blood and compare all eight reference reports."""
import argparse
from collections import Counter
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile

from apps.artifacts import COMPILER, VERIFIER, digest, git, verified_origin, workspace
from compare_packages import BASELINE, FIXTURES, test_environment

KOTLIN = "9e595e8c8769c928d75875e38cf9daa27f10105e"
CASES = {"box": 7740, "diagnostics": 11608}
DETAILS = {"missed": "missed", "missed-warnings": "missed-warnings", "misnamed": "misnamed",
           "errors": "stray", "warnings": "warnings", "marks": "marks"}
REPORTS = [f"{name}.tsv" for name in CASES] + [f"diagnostics-{s}.tsv" for s in DETAILS.values()]
_MAIN_HEADER_REPORTS = frozenset({"diagnostics-missed.tsv", "diagnostics-misnamed.tsv", "diagnostics-missed-warnings.tsv"})
_TSV_HEADER_REPORTS = frozenset(f"{name}.tsv" for name in CASES)


# The folders the suites read. An extra file there would change a result.
READ = ("compiler/testData", "core/language.version-settings", "third-party")


def parse_shard(spec):
    match = re.fullmatch(r"(\d+)/(\d+)", spec)
    if not match:
        raise ValueError(f"Invalid shard {spec!r}: expected INDEX/COUNT")
    index, count = int(match[1]), int(match[2])
    if count < 1 or not (0 <= index < count):
        raise ValueError(f"Invalid shard {spec!r}: expected 0 <= INDEX < COUNT")
    return index, count


def shard_suite_paths(reference, mode, shard):
    """Return the deterministic non-empty slice of baseline paths owned by shard."""
    lines = (reference / f"{mode}.tsv").read_text().splitlines()
    inventory(lines, CASES[mode])
    all_paths = [line.split("\t", 1)[0] for line in lines[1:]]
    index, count = shard
    selected = all_paths[index::count]
    if not selected:
        raise ValueError(f"Empty shard {index}/{count} for {mode}")
    return selected, set(all_paths)


def expected_report_bytes(reference, name, all_paths, shard_paths):
    """Build the exact report bytes expected for shard_paths from the full baseline."""
    raw = (reference / name).read_bytes()
    lines = raw.splitlines()
    all_bytes = {p.encode("utf-8") for p in all_paths}
    shard_bytes = {p.encode("utf-8") for p in shard_paths}
    if name in _TSV_HEADER_REPORTS or name in _MAIN_HEADER_REPORTS:
        if not lines:
            raise ValueError(f"Missing header in {name}")
        header, data_lines = lines[0], [line for line in lines[1:] if line]
    else:
        header, data_lines = None, lines
    for line in data_lines:
        if line.split(b"\t", 1)[0] not in all_bytes:
            raise ValueError(f"Baseline row in {name} is missing from suite inventory")
    rows = [line for line in data_lines if line.split(b"\t", 1)[0] in shard_bytes]
    if name in _TSV_HEADER_REPORTS:
        return b"\n".join([header, *rows]) + b"\n"
    if name in _MAIN_HEADER_REPORTS:
        # Matches bench/conformance/main.blood: header + "\n" + join(rows, "\n") + "\n".
        return header + b"\n" + b"\n".join(rows) + b"\n"
    return (b"\n".join(rows) + b"\n") if rows else b""


def inventory(lines, count):
    if (not lines or lines[0] != "path\tcategory\tkey\tdetail" or len(lines) != count + 1
            or len({line.split("\t")[0] for line in lines[1:]}) != count):
        raise ValueError("Incomplete or duplicate conformance results")


def compare_reports(reference, blood, names=REPORTS, suite_subsets=None):
    """Fail on any row that differs, better or worse, and show it."""
    different = []
    for name in names:
        if suite_subsets is not None:
            mode = "box" if name.startswith("box") else "diagnostics"
            all_paths, shard_paths = suite_subsets[mode]
            expected = expected_report_bytes(reference, name, all_paths, shard_paths)
        else:
            expected = (reference / name).read_bytes()
        actual = (blood / name).read_bytes()
        if expected != actual:
            different.append(name)
            old, new = (Counter(data.split(b"\n")) for data in (expected, actual))
            rows = sorted([(row, "-") for row in (old - new).elements()] + [(row, "+") for row in (new - old).elements()])
            print(f"{name}: {len(rows)} rows differ from the baseline",
                  *(f"{sign} {row.decode(errors='replace')[:300]}" for row, sign in rows[:60]), sep="\n", flush=True)
    if different:
        raise ValueError(f"Blood differs from the baseline in {', '.join(different)}")


def compilers(work):
    return {name: verified_origin(work, name) for name in (COMPILER, VERIFIER)}


def run_suite(mode, work, env, lib, kotlin, scratch, out, jobs=4, paths=None):
    cmd = [work / "bin" / VERIFIER, "-kc", work / "bin" / COMPILER, "-serve=true",
           "-mode", mode, "-j", str(jobs), "-jvms", str(max(2, jobs // 3)), "-kotlin", kotlin, "-tag", "v2.5.0",
           "-work", scratch / mode, "-stdlib", lib / "kotlin-stdlib.jar",
           "-test", lib / "kotlin-test.jar", "-reflect", lib / "kotlin-reflect.jar",
           "-annotations", lib / "annotations-13.0.jar",
           "-annotations-jvm", lib / "kotlin-annotations-jvm.jar",
           "-o", out / f"{mode}.md", "-tsv", out / f"{mode}.tsv"]
    if paths is not None:
        if not paths:
            raise ValueError(f"Empty path list for {mode}")
        list_file = scratch / f"{mode}-shard.txt"
        list_file.write_text("\n".join(paths) + "\n")
        cmd.extend(["-list", list_file])
    if mode == "diagnostics":
        for flag, suffix in DETAILS.items():
            cmd.extend(["-" + flag, out / f"diagnostics-{suffix}.tsv"])
    log = out / f"{mode}.log"
    try:
        with log.open("wb") as stream:
            subprocess.run(cmd, cwd=FIXTURES, env=env, check=True, stdout=stream, stderr=subprocess.STDOUT)
    except subprocess.CalledProcessError as error:
        raise SystemExit(f"{mode} exited with {error.returncode}\n{log.read_text(errors='replace')[-3000:]}")
    expected_count = len(paths) if paths is not None else CASES[mode]
    inventory((out / f"{mode}.tsv").read_text().splitlines(), expected_count)
    print(f"Completed {mode} ({expected_count} tests)", flush=True)


def pinned_inputs(kotlin, env):
    """Return the test sources and the folder of JetBrains' libraries, after checking their versions."""
    kotlin = kotlin.resolve(strict=True)
    if (git(kotlin, "rev-parse", "HEAD") != KOTLIN or git(kotlin, "diff", "HEAD", "--name-only")
            or git(kotlin, "ls-files", "--others", "--", *READ)):
        raise ValueError("Expected clean Kotlin 2.5.0 test data")
    home = Path(env["KOTLIN_HOME"]).resolve(strict=True)
    if (home / "build.txt").read_text().strip() != "2.5.0":
        raise ValueError("Expected the Kotlin 2.5.0 distribution")
    return kotlin, home / "lib"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("kotlin", type=Path, help="Pinned JetBrains source checkout")
    parser.add_argument("--suite", choices=CASES, help="Run only this suite")
    parser.add_argument("--shard", help="Run only deterministic slice INDEX/COUNT of each selected suite")
    args = parser.parse_args()
    shard = None
    if args.shard is not None:
        try:
            shard = parse_shard(args.shard)
        except ValueError as err:
            parser.error(str(err))
    work = workspace()
    env = test_environment(work)
    kotlin, lib = pinned_inputs(args.kotlin, env)
    for mode, count in CASES.items():
        inventory((BASELINE / f"{mode}.tsv").read_text().splitlines(), count)
    suites = [args.suite] if args.suite else list(CASES)
    suite_paths = {}
    suite_subsets = None
    if shard is not None:
        suite_subsets = {}
        for mode in suites:
            selected, all_paths = shard_suite_paths(BASELINE, mode, shard)
            suite_paths[mode] = selected
            suite_subsets[mode] = (all_paths, selected)
    records = compilers(work)
    baseline = {name: digest(BASELINE / name) for name in REPORTS}
    (work / "results").mkdir(exist_ok=True)
    out = Path(tempfile.mkdtemp(prefix="kotlin-", dir=work / "results"))
    print(out, flush=True)
    (out / "compilers.json").write_text(json.dumps(records, sort_keys=True) + "\n")
    with tempfile.TemporaryDirectory(dir=env["TMPDIR"]) as scratch:
        for mode in suites:
            run_suite(mode, work, env, lib, kotlin, Path(scratch), out, paths=suite_paths.get(mode))
    if compilers(work) != records or baseline != {name: digest(BASELINE / name) for name in REPORTS}:
        raise ValueError("Compiler or baseline changed during conformance tests")
    names = [name for name in REPORTS if name.startswith(tuple(suites))]
    compare_reports(BASELINE, out, names, suite_subsets=suite_subsets)
    if shard is not None:
        counts = ", ".join(f"{mode}={len(suite_paths[mode])}" for mode in suites)
        print(f"Shard {shard[0]}/{shard[1]} ({counts}): all {len(names)} reports matched with {records[COMPILER]['sha256']}")
    else:
        print(f"All {len(names)} reports matched with {records[COMPILER]['sha256']}")


if __name__ == "__main__":
    os.umask(0o077)
    main()
