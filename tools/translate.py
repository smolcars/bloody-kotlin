#!/usr/bin/env python3
"""Create a fresh Blood workspace for kc, or for the named packages' tests."""
import argparse
import os
import re
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile

TOOLS = Path(__file__).resolve().parent
sys.path.insert(0, str(TOOLS / "apps"))
from patches import source
from run import isolate, workspace


def valid_package(kc, package):
    folder = kc / package
    return (re.fullmatch(r"[a-z0-9_-]+(?:/[a-z0-9_-]+)*", package)
            and folder.resolve() == folder and folder.is_dir())


def setup():
    work = workspace()
    isolate(work)
    os.environ.update(GOENV="off", GOTOOLCHAIN="local", GOTELEMETRY="off", GOWORK="off",
                      CGO_ENABLED="0", GOMAXPROCS="4", GOCACHE=str(work / "cache/go"),
                      GOPATH=str(work / "cache/gopath"), GOMODCACHE=str(work / "cache/mod"),
                      BLOOD_JOBS="4", CLANG_MODULE_CACHE_PATH=str(work / "cache/clang"))
    kc = source(work, create=True)
    if subprocess.check_output(["go", "env", "GOVERSION"], cwd=kc, text=True).strip() != "go1.27.2":
        raise SystemExit("Use Go 1.27.2")
    return work, kc


def escapes(kc, stays):
    # Match go2blood's source selection. Disable inlining so Go reports
    # the original call frames, including every instance of generic code.
    env = dict(os.environ, GOOS="linux", GOARCH="mips64le")
    root = subprocess.check_output(["go", "env", "GOROOT"], cwd=kc, env=env, text=True).strip()
    with tempfile.TemporaryFile(dir=stays.parent) as report:
        subprocess.run(["go", "build", "-buildvcs=false", "-tags", "math_big_pure_go,purego",
                        "-gcflags=all=-m -l", "-o", os.devnull, "./..."],
                       cwd=kc, env=env, stderr=report, check=True)
        report.seek(0)
        with stays.open("xb") as out:
            subprocess.run([sys.executable, "-I", TOOLS / "escapes.py", kc, Path(root) / "src",
                            env["GOMODCACHE"]], stdin=report, stdout=out, check=True)
    if not any(line.startswith("internal/check/") for line in stays.read_text().splitlines()):
        raise RuntimeError("Missing kc escape analysis")


def translate(work, kc, packages):
    root = work / "blood"
    root.mkdir(exist_ok=True)
    if root.resolve() != root:
        raise ValueError("Expected a real directory for Blood builds")
    mode = "tests" if packages else "kc"
    folder = Path(tempfile.mkdtemp(prefix=mode + "-", dir=root))
    translator = TOOLS / "go2blood"
    try:
        shutil.copytree(TOOLS / "blood", folder, dirs_exist_ok=True)
        shutil.copytree(TOOLS.parent / "rt", folder / "rt")
        with tempfile.TemporaryDirectory(dir=folder) as tmp:
            binary = Path(tmp) / "go2blood"
            subprocess.run(["go", "build", "-o", binary, "."], cwd=translator, check=True)
            stays = folder / "stays.txt"
            escapes(kc, stays)
            subprocess.run([binary, "-src", kc, "-overlay", translator / "overlay",
                            "-skip", translator / "skip.txt", "-stays", stays,
                            "-out", folder / "app/gen", "-tests", ",".join(packages)],
                           cwd=kc, check=True)
    except BaseException:
        shutil.rmtree(folder)
        raise
    return folder


if __name__ == "__main__":
    os.umask(0o077)
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("packages", nargs="*")
    args = parser.parse_args()
    work, kc = setup()
    for package in args.packages:
        if not valid_package(kc, package):
            parser.error("Expected a kc package path")
    print(translate(work, kc, args.packages))
