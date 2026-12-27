#!/usr/bin/env python3
"""Run the pinned Kotlin suites in Blood and compare all eight reference reports."""
import argparse
from collections import Counter
import json
import os
from pathlib import Path
import subprocess
import tempfile

from apps.artifacts import COMPILER, VERIFIER, digest, git, verified_origin, workspace
from compare_packages import BASELINE, FIXTURES, test_environment

KOTLIN = "9e595e8c8769c928d75875e38cf9daa27f10105e"
CASES = {"box": 7740, "diagnostics": 11608}
DETAILS = {"missed": "missed", "missed-warnings": "missed-warnings", "misnamed": "misnamed",
           "errors": "stray", "warnings": "warnings", "marks": "marks"}
REPORTS = [f"{name}.tsv" for name in CASES] + [f"diagnostics-{s}.tsv" for s in DETAILS.values()]


# The folders the suites read. An extra file there would change a result.
READ = ("compiler/testData", "core/language.version-settings", "third-party")


def inventory(lines, count):
    if (not lines or lines[0] != "path\tcategory\tkey\tdetail" or len(lines) != count + 1
            or len({line.split("\t")[0] for line in lines[1:]}) != count):
        raise ValueError("Incomplete or duplicate conformance results")


def compare_reports(reference, blood, names=REPORTS):
    """Fail on any row that differs, better or worse, and show it."""
    different = []
    for name in names:
        expected, actual = ((folder / name).read_bytes() for folder in (reference, blood))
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


def run_suite(mode, work, env, lib, kotlin, scratch, out, jobs=4):
    cmd = [work / "bin" / VERIFIER, "-kc", work / "bin" / COMPILER, "-serve=true",
           "-mode", mode, "-j", str(jobs), "-jvms", str(max(2, jobs // 3)), "-kotlin", kotlin, "-tag", "v2.5.0",
           "-work", scratch / mode, "-stdlib", lib / "kotlin-stdlib.jar",
           "-test", lib / "kotlin-test.jar", "-reflect", lib / "kotlin-reflect.jar",
           "-annotations", lib / "annotations-13.0.jar",
           "-annotations-jvm", lib / "kotlin-annotations-jvm.jar",
           "-o", out / f"{mode}.md", "-tsv", out / f"{mode}.tsv"]
    if mode == "diagnostics":
        for flag, suffix in DETAILS.items():
            cmd.extend(["-" + flag, out / f"diagnostics-{suffix}.tsv"])
    log = out / f"{mode}.log"
    try:
        with log.open("wb") as stream:
            subprocess.run(cmd, cwd=FIXTURES, env=env, check=True, stdout=stream, stderr=subprocess.STDOUT)
    except subprocess.CalledProcessError as error:
        raise SystemExit(f"{mode} exited with {error.returncode}\n{log.read_text(errors='replace')[-3000:]}")
    inventory((out / f"{mode}.tsv").read_text().splitlines(), CASES[mode])
    print(f"Completed {mode}", flush=True)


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
    args = parser.parse_args()
    work = workspace()
    env = test_environment(work)
    kotlin, lib = pinned_inputs(args.kotlin, env)
    for mode, count in CASES.items():
        inventory((BASELINE / f"{mode}.tsv").read_text().splitlines(), count)
    suites = [args.suite] if args.suite else list(CASES)
    records = compilers(work)
    baseline = {name: digest(BASELINE / name) for name in REPORTS}
    (work / "results").mkdir(exist_ok=True)
    out = Path(tempfile.mkdtemp(prefix="kotlin-", dir=work / "results"))
    print(out, flush=True)
    (out / "compilers.json").write_text(json.dumps(records, sort_keys=True) + "\n")
    with tempfile.TemporaryDirectory(dir=env["TMPDIR"]) as scratch:
        for mode in suites:
            run_suite(mode, work, env, lib, kotlin, Path(scratch), out)
    if compilers(work) != records or baseline != {name: digest(BASELINE / name) for name in REPORTS}:
        raise ValueError("Compiler or baseline changed during conformance tests")
    names = [name for name in REPORTS if name.startswith(tuple(suites))]
    compare_reports(BASELINE, out, names)
    print(f"All {len(names)} reports matched with {records[COMPILER]['sha256']}")


if __name__ == "__main__":
    os.umask(0o077)
    main()
