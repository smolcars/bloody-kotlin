#!/usr/bin/env python3
"""Build the compiler or its test runner directly from the checked-in Blood."""
import argparse
from contextlib import contextmanager
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile

try:
    import fcntl
except ImportError:  # pragma: no cover - Windows fallback
    fcntl = None

from apps.artifacts import (COMPILER, ROOT, VERIFIER, digest, fingerprint, inputs,
                            isolate, sources, workspace)


@contextmanager
def _stage_lock(path):
    # shortcut: POSIX flock only; add msvcrt locking if Windows builds run concurrently
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("a+") as handle:
        if fcntl is not None:
            fcntl.flock(handle.fileno(), fcntl.LOCK_EX)
        try:
            yield
        finally:
            if fcntl is not None:
                fcntl.flock(handle.fileno(), fcntl.LOCK_UN)


def _is_up_to_date(work, target, record):
    binary = work / "bin" / target
    receipt = binary.with_suffix(".json")
    if not (binary.is_file() and receipt.is_file()):
        return False
    try:
        saved = json.loads(receipt.read_text())
    except (OSError, json.JSONDecodeError):
        return False
    return saved == dict(record, sha256=digest(binary))


def _sync_stage(stage, file_map):
    """Mirror file_map into stage while preserving untouched files' mtimes and .blood/."""
    stage.mkdir(parents=True, exist_ok=True)
    expected = set(file_map)
    for current, dirs, files in os.walk(stage, topdown=True):
        cur_path = Path(current)
        if cur_path == stage and ".blood" in dirs:
            dirs.remove(".blood")
        for name in files:
            full = cur_path / name
            rel = full.relative_to(stage)
            if rel not in expected:
                full.unlink()
        for name in list(dirs):
            full = cur_path / name
            if full.is_symlink():
                full.unlink()
                dirs.remove(name)
    for current, dirs, files in os.walk(stage, topdown=False):
        cur_path = Path(current)
        if cur_path == stage or ".blood" in cur_path.relative_to(stage).parts:
            continue
        if not any(cur_path.iterdir()):
            cur_path.rmdir()
    for dest, src in file_map.items():
        dst = stage / dest
        if dst.is_symlink():
            dst.unlink()
        elif dst.is_dir():
            shutil.rmtree(dst)
        if dst.is_file() and dst.stat().st_size == src.stat().st_size and dst.read_bytes() == src.read_bytes():
            continue
        dst.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(src, dst)


def build(work, target, clean=False):
    for name in ("home", "tmp", "bin", "stage"):
        (work / name).mkdir(exist_ok=True)
    isolate(work)
    os.environ.update(BLOOD_JOBS="4", CLANG_MODULE_CACHE_PATH=str(work / "cache/clang"))
    record = inputs(target)
    stage = work / "stage" / target
    with _stage_lock(work / "stage" / f"{target}.lock"):
        if not clean and _is_up_to_date(work, target, record):
            if inputs(target) != record:
                raise ValueError("Inputs changed while checking the build")
            sha = digest(work / "bin" / target)
            print(f"{target} {sha}, sources {record['sources']} (up to date)")
            return
        version_stamp = stage / ".blood" / ".blood-version"
        if clean and stage.exists():
            shutil.rmtree(stage)
        elif (stage / ".blood").exists():
            prev_ver = version_stamp.read_text() if version_stamp.is_file() else None
            if prev_ver != record["blood"]:
                shutil.rmtree(stage / ".blood")
        _sync_stage(stage, sources(ROOT, target))
        # The staged entry already matches the chosen target.
        if fingerprint(sources(stage, COMPILER)) != record["sources"]:
            raise ValueError("Sources changed while staging the build")
        with tempfile.TemporaryDirectory(dir=work / "tmp") as tmp:
            binary = Path(tmp) / target
            # Keep one persistent .blood cache per target so incremental edits reuse unchanged modules.
            subprocess.run(["blood", "build", "compiler.main", "--release", "--lto", "thin",
                            "--db", ".blood", "-o", binary], cwd=stage, check=True)
            if (stage / ".blood").is_dir():
                version_stamp.write_text(record["blood"])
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
    parser.add_argument("--clean", action="store_true", help="Discard the persistent stage and rebuild from scratch")
    args = parser.parse_args()
    build(workspace(), VERIFIER if args.tests else COMPILER, clean=args.clean)
