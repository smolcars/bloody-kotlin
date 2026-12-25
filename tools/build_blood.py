#!/usr/bin/env python3
"""Build the compiler or its test runner directly from the checked-in Blood."""
import argparse
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile

from apps.artifacts import (COMPILER, ROOT, VERIFIER, digest, fingerprint, inputs,
                            isolate, sources, workspace)


def build(work, target):
    for name in ("home", "tmp", "bin"):
        (work / name).mkdir(exist_ok=True)
    isolate(work)
    os.environ.update(BLOOD_JOBS="4", CLANG_MODULE_CACHE_PATH=str(work / "cache/clang"))
    record = inputs(target)
    with tempfile.TemporaryDirectory(dir=work / "tmp") as tmp:
        stage = Path(tmp)
        for dest, file in sources(ROOT, target).items():
            (stage / dest).parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(file, stage / dest)
        # The staged entry already matches the chosen target.
        if fingerprint(sources(stage, COMPILER)) != record["sources"]:
            raise ValueError("Sources changed while staging the build")
        binary = stage / target
        # The default cache is keyed by path, so each temporary stage would leave one behind.
        subprocess.run(["blood", "build", "compiler.main", "--release", "--lto", "thin",
                        "--db", ".blood", "-o", binary], cwd=stage, check=True)
        if inputs(target) != record or fingerprint(sources(stage, COMPILER)) != record["sources"]:
            raise ValueError("Inputs changed during the build")
        if target == COMPILER:
            output = subprocess.check_output([binary, "-kotlin-version"], text=True)
            if output.strip() != "2.5.0":
                raise ValueError("Unexpected Kotlin version")
        else:
            output = subprocess.check_output([binary, "list"], text=True,
                                             env=dict(os.environ, TEST_PACKAGE="cmd/kc"))
            if "TestPrintVersion" not in output.splitlines():
                raise ValueError("Missing compiler test entry")
        record["sha256"] = digest(binary)
        receipt = binary.with_suffix(".json")
        receipt.write_text(json.dumps(record, sort_keys=True) + "\n")
        binary.replace(work / "bin" / binary.name)
        receipt.replace(work / "bin" / receipt.name)
    print(f"{target} {record['sha256']}, sources {record['sources']}")


if __name__ == "__main__":
    os.umask(0o077)
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--tests", action="store_true", help="Build the package and conformance runner")
    args = parser.parse_args()
    build(workspace(), VERIFIER if args.tests else COMPILER)
