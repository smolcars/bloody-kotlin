"""Identify the exact Blood sources used by each native executable."""
import hashlib
import json
import os
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]
HOOK = ROOT / "tools/apps/use-kc.init.gradle.kts"
COMPILER = "bloody-kotlin"
VERIFIER = "verify-kotlin"
LTO_MODES = ("thin", "off")


def lto_mode(mode=None):
    value = os.environ.get("BLOODY_KOTLIN_LTO", "thin") if mode is None else mode
    if value not in LTO_MODES:
        raise ValueError(f"Unsupported LTO mode: {value}")
    return value


def digest(file):
    return hashlib.sha256(file.read_bytes()).hexdigest()


def sources(root, target):
    """Map paths in the build to their originals. Only the entry point differs."""
    if target not in (COMPILER, VERIFIER):
        raise ValueError("Unknown Blood target")
    files = {Path("workspace.blood"): root / "workspace.blood"}
    for folder in ("compiler", "rt"):
        for file in (root / folder).rglob("*.blood"):
            files[file.relative_to(root)] = file
    if target == VERIFIER:
        files[Path("compiler/entry.blood")] = root / "tools/verification/entry.blood"
    for path, file in files.items():
        if not file.is_file() or file.resolve() != file:
            raise ValueError(f"Expected a regular source file for {path}")
    return files


def fingerprint(files):
    h = hashlib.sha256()
    for path, file in sorted(files.items()):
        h.update(path.as_posix().encode() + b"\0")
        h.update(bytes.fromhex(digest(file)))
    return h.hexdigest()


def inputs(target, lto=None):
    version = subprocess.check_output(["blood", "--version"], text=True).strip()
    if not version.startswith("blood 0.0.25 "):
        raise ValueError("Use Blood 0.0.25")
    return dict(target=target, blood=version, sources=fingerprint(sources(ROOT, target)),
                builder=digest(ROOT / "tools/build_blood.py"), hook=digest(HOOK), lto=lto_mode(lto))


def verified_origin(work, target=COMPILER):
    binary = work / "bin" / target
    actual = dict(inputs(target), sha256=digest(binary))
    if json.loads(binary.with_suffix(".json").read_text()) != actual:
        raise ValueError(f"{target}, its sources, toolchain, build options or Gradle hook changed since the build")
    return actual


def git(path, *args):
    return subprocess.check_output(["git", *args], cwd=path, text=True).strip()


def workspace():
    work = Path(os.environ["BLOODY_KOTLIN_WORK"])
    if not work.is_absolute() or not work.is_dir() or work.resolve() != work:
        raise ValueError("Need an existing absolute work folder")
    if not any(folder.is_mount() and folder.parent != folder for folder in work.parents):
        raise ValueError("Work folder must be on a mounted external volume")
    return work


def isolate(work):
    # The CLI runs third-party Gradle builds. Only forward the toolchain
    # and locale, never the caller's credentials, Git settings or JVM flags.
    keep = {"PATH", "LANG", "LC_ALL", "LC_CTYPE", "JAVA_HOME", "JAVA21_HOME", "JAVA25_HOME",
            "BLOODY_KOTLIN_WORK", "BLOODY_KOTLIN_LTO", "PYTHONDONTWRITEBYTECODE"}
    for key in set(os.environ) - keep:
        del os.environ[key]
    os.environ.update(HOME=str(work / "home"), TMPDIR=str(work / "tmp"),
                      TEMP=str(work / "tmp"), TMP=str(work / "tmp"),
                      XDG_CACHE_HOME=str(work / "cache"), GIT_TERMINAL_PROMPT="0",
                      GIT_CONFIG_NOSYSTEM="1", GIT_CONFIG_GLOBAL=os.devnull)
