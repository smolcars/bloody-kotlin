#!/usr/bin/env python3
"""Run the pinned Kotlin suites with Blood and compare every report with Go."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import subprocess
import tempfile

from compare_packages import test_environment
from translate import source, workspace
from patches import git
from run import verified_origin

KOTLIN = "9e595e8c8769c928d75875e38cf9daa27f10105e"
CASES = {"box": 7740, "diagnostics": 11608}
DETAILS = {"missed": "missed", "missed-warnings": "missed-warnings", "misnamed": "misnamed",
           "errors": "stray", "warnings": "warnings", "marks": "marks"}
REPORTS = [f"{name}.tsv" for name in CASES] + [f"diagnostics-{s}.tsv" for s in DETAILS.values()]


def inventory(lines, count):
    if (not lines or lines[0] != "path\tcategory\tkey\tdetail" or len(lines) != count + 1
            or len({line.split("\t")[0] for line in lines[1:]}) != count):
        raise ValueError("Incomplete or duplicate conformance results")


def compare_reports(go, blood):
    for name in REPORTS:
        if (go / name).read_bytes() != (blood / name).read_bytes():
            raise ValueError(f"Blood differs from Go in {name}")


def compilers(work, kc):
    records = {}
    for compiler, name in (("go", "kc"), ("blood", "bloody-kotlin")):
        binary = work / "bin" / name
        digest = hashlib.sha256(binary.read_bytes()).hexdigest()
        records[compiler] = dict(binary=name, sha256=digest,
                                 build=verified_origin(work, kc, compiler, digest))
    return records


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("kotlin", type=Path, help="Pinned JetBrains source checkout")
    parser.add_argument("reference", type=Path, help="Directory of previously verified TSV reports")
    args = parser.parse_args()
    work = workspace()
    env = test_environment(work)
    kc = source(work)
    kotlin = args.kotlin.resolve(strict=True)
    if (git(kotlin, "rev-parse", "HEAD") != KOTLIN or git(kotlin, "diff", "HEAD", "--name-only")
            or git(kotlin, "ls-files", "--others", "--", "compiler/testData")):
        raise ValueError("Expected clean Kotlin 2.5.0 test data")
    home = Path(env["KOTLIN_HOME"]).resolve(strict=True)
    if (home / "build.txt").read_text().strip() != "2.5.0":
        raise ValueError("Expected the Kotlin 2.5.0 distribution")
    lib = home / "lib"
    for mode, count in CASES.items():
        inventory((args.reference / f"{mode}.tsv").read_text().splitlines(), count)
    records = compilers(work, kc)
    out = Path(tempfile.mkdtemp(prefix="kotlin-", dir=work / "results"))
    print(out, flush=True)
    with tempfile.TemporaryDirectory(dir=env["TMPDIR"]) as scratch:
        harness = Path(scratch) / "conformance"
        subprocess.run(["go", "build", "-o", harness, "./bench/conformance"], cwd=kc, env=env, check=True)
        # Reproduce the Go baseline with the verified Go executable. As in
        # bench/kotlin-tests.sh only Go uses the persistent compiler server.
        for compiler, record in records.items():
            binary = work / "bin" / record["binary"]
            serve = "true" if compiler == "go" else "false"
            folder = out / compiler
            folder.mkdir()
            for mode in CASES:
                cmd = [harness, "-kc", binary, f"-serve={serve}", "-mode", mode, "-j", "4", "-jvms", "2",
                       "-kotlin", kotlin, "-tag", "v2.5.0", "-work", Path(scratch) / compiler / mode,
                       "-stdlib", lib / "kotlin-stdlib.jar", "-test", lib / "kotlin-test.jar",
                       "-reflect", lib / "kotlin-reflect.jar", "-annotations", lib / "annotations-13.0.jar",
                       "-annotations-jvm", lib / "kotlin-annotations-jvm.jar",
                       "-o", folder / f"{mode}.md", "-tsv", folder / f"{mode}.tsv"]
                if mode == "diagnostics":
                    for flag, suffix in DETAILS.items():
                        cmd.extend(["-" + flag, folder / f"diagnostics-{suffix}.tsv"])
                with (folder / f"{mode}.log").open("wb") as log:
                    subprocess.run(cmd, cwd=kc, env=env, check=True, stdout=log, stderr=subprocess.STDOUT)
                print(f"Completed {compiler} {mode}", flush=True)
            (folder / "compiler.json").write_text(json.dumps(record, sort_keys=True) + "\n")
            if compiler == "go":
                compare_reports(args.reference, folder)
    if compilers(work, kc) != records:
        raise ValueError("Compiler changed while running conformance tests")
    compare_reports(out / "go", out / "blood")
    print(f"All {len(REPORTS)} reports match Go with Blood binary {records['blood']['sha256']}")


if __name__ == "__main__":
    os.umask(0o077)
    main()
