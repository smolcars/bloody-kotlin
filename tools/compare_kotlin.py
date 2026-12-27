#!/usr/bin/env python3
"""Run the pinned Kotlin suites in Blood and compare all eight reference reports."""
import argparse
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


def inventory(lines, count):
    if (not lines or lines[0] != "path\tcategory\tkey\tdetail" or len(lines) != count + 1
            or len({line.split("\t")[0] for line in lines[1:]}) != count):
        raise ValueError("Incomplete or duplicate conformance results")


def compare_reports(reference, blood):
    for name in REPORTS:
        if (reference / name).read_bytes() != (blood / name).read_bytes():
            raise ValueError(f"Blood differs from the baseline in {name}")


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
    with (out / f"{mode}.log").open("wb") as log:
        subprocess.run(cmd, cwd=FIXTURES, env=env, check=True, stdout=log, stderr=subprocess.STDOUT)
    inventory((out / f"{mode}.tsv").read_text().splitlines(), CASES[mode])
    print(f"Completed {mode}", flush=True)


def pinned_inputs(kotlin, env):
    """Return the test sources and the folder of JetBrains' libraries, after checking their versions."""
    kotlin = kotlin.resolve(strict=True)
    if (git(kotlin, "rev-parse", "HEAD") != KOTLIN or git(kotlin, "diff", "HEAD", "--name-only")
            or git(kotlin, "ls-files", "--others", "--", "compiler/testData")):
        raise ValueError("Expected clean Kotlin 2.5.0 test data")
    home = Path(env["KOTLIN_HOME"]).resolve(strict=True)
    if (home / "build.txt").read_text().strip() != "2.5.0":
        raise ValueError("Expected the Kotlin 2.5.0 distribution")
    return kotlin, home / "lib"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("kotlin", type=Path, help="Pinned JetBrains source checkout")
    args = parser.parse_args()
    work = workspace()
    env = test_environment(work)
    kotlin, lib = pinned_inputs(args.kotlin, env)
    for mode, count in CASES.items():
        inventory((BASELINE / f"{mode}.tsv").read_text().splitlines(), count)
    records = compilers(work)
    baseline = {name: digest(BASELINE / name) for name in REPORTS}
    (work / "results").mkdir(exist_ok=True)
    out = Path(tempfile.mkdtemp(prefix="kotlin-", dir=work / "results"))
    print(out, flush=True)
    (out / "compilers.json").write_text(json.dumps(records, sort_keys=True) + "\n")
    with tempfile.TemporaryDirectory(dir=env["TMPDIR"]) as scratch:
        for mode in CASES:
            run_suite(mode, work, env, lib, kotlin, Path(scratch), out)
    if compilers(work) != records or baseline != {name: digest(BASELINE / name) for name in REPORTS}:
        raise ValueError("Compiler or baseline changed during conformance tests")
    compare_reports(BASELINE, out)
    print(f"All {len(REPORTS)} reports matched with {records[COMPILER]['sha256']}")


if __name__ == "__main__":
    os.umask(0o077)
    main()
