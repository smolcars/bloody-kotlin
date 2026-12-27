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

from apps.artifacts import (COMPILER, LTO_MODES, ROOT, VERIFIER, digest, fingerprint, inputs,
                            isolate, lto_mode, sources, workspace)


def _reject_symlink(path):
    if path.is_symlink():
        raise ValueError(f"Refusing symlinked stage path: {path}")


def _remove_path(path):
    _reject_symlink(path)
    if path.is_dir():
        shutil.rmtree(path)
    elif path.exists():
        path.unlink()


@contextmanager
def _stage_lock(path):
    # shortcut: POSIX flock only; add msvcrt locking if Windows builds run concurrently
    _reject_symlink(path.parent)
    path.parent.mkdir(parents=True, exist_ok=True)
    _reject_symlink(path)
    with path.open("a+") as handle:
        fd = handle.fileno()
        if fcntl is not None:
            fcntl.flock(fd, fcntl.LOCK_EX)
        # Closing handle releases the flock only once every inheriting child exits too.
        yield fd


def _up_to_date_sha(work, target, record):
    binary = work / "bin" / target
    receipt = binary.with_suffix(".json")
    if not (binary.is_file() and not binary.is_symlink() and os.access(binary, os.X_OK) and receipt.is_file()):
        return None
    try:
        saved = json.loads(receipt.read_text())
        sha = digest(binary)
    except (OSError, ValueError, RecursionError):
        return None
    return sha if saved == dict(record, sha256=sha) else None


def _read_stamp(path):
    if not path.is_file() or path.is_symlink():
        return None
    try:
        data = json.loads(path.read_text())
    except (OSError, ValueError, RecursionError):
        return None
    return data if isinstance(data, dict) else None


def _sync_stage(stage, file_map):
    """Mirror file_map into stage while preserving untouched files' mtimes and .blood/."""
    _reject_symlink(stage.parent)
    _reject_symlink(stage)
    if stage.exists() and not stage.is_dir():
        stage.unlink()
    stage.mkdir(parents=True, exist_ok=True)
    _reject_symlink(stage / ".blood")
    expected = set(file_map)
    visited_dirs = []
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
            else:
                visited_dirs.append(full)
    for cur_path in reversed(visited_dirs):
        if cur_path.is_dir() and not any(cur_path.iterdir()):
            cur_path.rmdir()
    for dest, src in file_map.items():
        dst = stage / dest
        if dst.is_symlink():
            dst.unlink()
        elif dst.is_dir():
            shutil.rmtree(dst)
        elif dst.is_file():
            st = dst.stat()
            if st.st_nlink > 1:
                dst.unlink()
            elif st.st_size == src.stat().st_size and dst.read_bytes() == src.read_bytes():
                continue
        dst.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(src, dst)


def build(work, target, clean=False, lto=None):
    if target not in (COMPILER, VERIFIER):
        raise ValueError(f"Unsupported build target: {target}")
    selected_lto = lto_mode(lto)
    stage_root = work / "stage"
    _reject_symlink(stage_root)
    for name in ("home", "tmp", "bin", "stage"):
        (work / name).mkdir(exist_ok=True)
    isolate(work)
    # rt/trace.blood reads the names of functions after a panic. --symbols would add the debug
    # information, which makes the build much slower. BLOOD_KEEP_SYMS is in Blood 0.0.23 but not in
    # its documentation. TestFrames fails if it stops working.
    os.environ.update(BLOOD_JOBS="4", BLOOD_KEEP_SYMS="1", BLOOD_CACHE_DIR=str(work / "cache/blood"),
                      CLANG_MODULE_CACHE_PATH=str(work / "cache/clang"), BLOODY_KOTLIN_LTO=selected_lto)
    stage = stage_root / target
    stamp_path = stage_root / f"{target}.stamp"
    with _stage_lock(stage_root / f"{target}.lock") as lock_fd:
        _reject_symlink(stage)
        _reject_symlink(stage / ".blood")
        _reject_symlink(stamp_path)
        record = inputs(target, lto=selected_lto)
        if not clean:
            sha = _up_to_date_sha(work, target, record)
            if sha is not None:
                if inputs(target, lto=selected_lto) != record:
                    raise ValueError("Inputs changed while checking the build")
                print(f"{target} {sha}, sources {record['sources']} (up to date)")
                return
        want_stamp = {"blood": record["blood"], "builder": record["builder"], "lto": selected_lto}
        if clean:
            _remove_path(stage)
        elif (stage / ".blood").exists():
            if _read_stamp(stamp_path) != want_stamp or not (stage / ".blood").is_dir():
                _remove_path(stage / ".blood")
        # Invalidate the stamp before compiling so a failed or mismatched run cannot leave a valid stamp.
        _remove_path(stamp_path)
        _sync_stage(stage, sources(ROOT, target))
        # The staged entry already matches the chosen target.
        if fingerprint(sources(stage, COMPILER)) != record["sources"]:
            raise ValueError("Sources changed while staging the build")
        with tempfile.TemporaryDirectory(dir=work / "tmp") as tmp:
            tmp_root = Path(tmp)
            child_tmp = tmp_root / "child-tmp"
            child_tmp.mkdir()
            binary = tmp_root / target
            child_env = dict(os.environ, TMPDIR=str(child_tmp), TMP=str(child_tmp), TEMP=str(child_tmp))
            run_kwargs = {"cwd": stage, "check": True, "env": child_env}
            if fcntl is not None:
                run_kwargs["pass_fds"] = (lock_fd,)
            # Keep one persistent .blood cache per target so incremental edits reuse unchanged modules.
            subprocess.run(["blood", "build", "compiler.main", "--release", "--lto", selected_lto,
                            "--db", ".blood", "-o", binary], **run_kwargs)
            if inputs(target, lto=selected_lto) != record or fingerprint(sources(stage, COMPILER)) != record["sources"]:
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
            if (stage / ".blood").is_dir() and not (stage / ".blood").is_symlink():
                stamp_path.write_text(json.dumps(want_stamp, sort_keys=True) + "\n")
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
    parser.add_argument("--lto", choices=LTO_MODES, default=None,
                        help="Link-time optimization mode (default: BLOODY_KOTLIN_LTO or thin)")
    args = parser.parse_args()
    build(workspace(), VERIFIER if args.tests else COMPILER, clean=args.clean, lto=args.lto)
