#!/usr/bin/env python3
"""Fetch JetBrains' compiler, the libraries and, with --sources, the test data that the checks need.

Everything goes to `inputs` in the work folder and is checked against tools/inputs.tsv or the pinned
commit on every run, so a cached copy is safe to reuse. Prints the variables the checks read, for
`vars=$(python3 tools/fetch_inputs.py) && eval "$vars"`.
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import os
from pathlib import Path
import shlex
import shutil
import subprocess
import tempfile
import urllib.request
import zipfile
import zlib

from apps.artifacts import ROOT, digest, git, workspace
from compare_kotlin import KOTLIN

# What the box and diagnostics suites read from JetBrains' repository.
SOURCES = ["/compiler/testData/codegen/box/", "/compiler/testData/diagnostics/", "/compiler/**/*Errors.kt",
           "/core/language.version-settings/", "/third-party/"]


def pinned():
    header, *rows = [line.split("\t") for line in (ROOT / "tools/inputs.tsv").read_text().splitlines()]
    return [dict(zip(header, row)) for row in rows]


def download(row, folder):
    """Return the verified file, fetching it unless a good copy is there."""
    path = folder / row["file"]
    if path.is_file() and digest(path) == row["sha256"]:
        return path
    part = path.with_name(path.name + ".part")
    for attempt in range(3):
        try:
            with urllib.request.urlopen(row["url"], timeout=60) as source, part.open("wb") as target:
                shutil.copyfileobj(source, target)
            break
        except OSError:
            if attempt == 2:
                raise
    if digest(part) != row["sha256"]:
        raise ValueError(f"{row['file']} does not have the pinned hash")
    part.replace(path)
    return path


def unpack(path, sha256, folder):
    """Return what the checks use: a JAR, an Android library's classes or the compiler's folder."""
    if path.suffix == ".jar":
        return path
    out = folder / sha256
    library = path.suffix == ".aar"
    content = f"{path.stem}.jar" if library else "kotlinc"
    with zipfile.ZipFile(path) as archive:
        if library:
            files = {content: archive.getinfo("classes.jar")}
        else:
            files = {info.filename: info for info in archive.infolist() if not info.is_dir()}
        # An earlier copy counts only while every file still has the archive's checksum.
        if all((out / name).is_file() and zlib.crc32((out / name).read_bytes()) == info.CRC for name, info in files.items()):
            return out / content
        shutil.rmtree(out, ignore_errors=True)
        with tempfile.TemporaryDirectory(dir=folder) as tmp:
            part = Path(tmp) / "part"
            for name, info in files.items():
                (part / name).parent.mkdir(parents=True, exist_ok=True)
                (part / name).write_bytes(archive.read(info))
            if not library:
                for tool in (part / content / "bin").iterdir():
                    tool.chmod(0o755)
            part.rename(out)
    return out / content


def fetch_sources(folder):
    """A sparse checkout of the pinned commit. compare_kotlin.py checks that it is clean."""
    def state(*command):
        return subprocess.run(["git", *command], cwd=folder, capture_output=True, text=True).stdout.split()

    if (folder / ".git").is_dir() and state("rev-parse", "HEAD") == [KOTLIN] and state("sparse-checkout", "list") == SOURCES:
        return
    shutil.rmtree(folder, ignore_errors=True)
    folder.mkdir()
    git(folder, "init", "-q")
    git(folder, "remote", "add", "origin", "https://github.com/JetBrains/kotlin")
    git(folder, "config", "remote.origin.promisor", "true")
    git(folder, "config", "remote.origin.partialclonefilter", "blob:none")
    git(folder, "sparse-checkout", "set", "--no-cone", *SOURCES)
    git(folder, "fetch", "-q", "--depth", "1", "--filter=blob:none", "origin", KOTLIN)
    git(folder, "checkout", "-q", KOTLIN)


def fetch(work, sources):
    """Fetch what is missing and return the variables."""
    root = work / "inputs"
    downloads, unpacked = root / "downloads", root / "unpacked"
    downloads.mkdir(parents=True, exist_ok=True)
    unpacked.mkdir(exist_ok=True)
    rows = pinned()
    variables = {}
    with ThreadPoolExecutor(4) as pool:
        for row, path in zip(rows, pool.map(lambda r: unpack(download(r, downloads), r["sha256"], unpacked), rows)):
            variables.setdefault(row["variable"], []).append(str(path))
    if sources:
        fetch_sources(root / "kotlin")
        variables["KOTLIN_SOURCE"] = [str(root / "kotlin")]
    return {name: os.pathsep.join(paths) for name, paths in variables.items()}


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--sources", action="store_true", help="Also fetch JetBrains' test data")
    args = parser.parse_args()
    for name, value in fetch(workspace(), args.sources).items():
        print(f"export {name}={shlex.quote(value)}")


if __name__ == "__main__":
    os.umask(0o077)
    main()
