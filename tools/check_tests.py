#!/usr/bin/env python3
"""Fail when a program of COMMIT that is a test is gone, unless removed.tsv names it.

So none leaves without notice, as in a merge that went wrong. A line `folder<TAB>name` in tests/baseline/removed.tsv
stands for the program and its parts, and a third column says what tests the same now. FOLDERS has where they are.
"""
from pathlib import PurePosixPath
import re
import subprocess
import sys

from apps.artifacts import ROOT, git

# Each file in one of these, or in a folder there, is a program or part of one, or belongs to the one that has its name.
FOLDERS = ("tests/cases", "tests/fixtures/checks", "tests/fixtures/testdata/*")
REMOVED = ROOT / "tests/baseline/removed.tsv"


def programs(files):
    """The programs and their parts that files are or belong to."""
    found = set()
    for file in map(PurePosixPath, files):
        for path in (file, *file.parents):
            if any(path.parent.match(folder) and len(path.parts) == folder.count("/") + 2 for folder in FOLDERS):
                found.add((str(path.parent), str(file.relative_to(path.parent).with_suffix(""))))
    return found


def several(*commit):
    """The cases of files that have several, as tests/cases<TAB>file/case."""
    lines = subprocess.run(["git", "grep", "-E", "^// CASE: ", *commit, "--", "tests/cases"], cwd=ROOT, stdout=subprocess.PIPE, text=True).stdout.splitlines()
    return {("tests/cases", re.sub(r"^(?:.*:)?tests/cases/(.*)\.kt:// CASE: ", r"\1/", line)) for line in lines}


def lost(before, now, removed):
    """The programs that are gone, without those whose removal is named."""
    parts = lambda name: name.split("/")
    return sorted((folder, name) for folder, name in before - now
                  if not any((folder, "/".join(parts(name)[:n])) in removed for n in range(1, len(parts(name)) + 1)))


def main(commit):
    before = programs(git(ROOT, "ls-tree", "-r", "--name-only", commit, "tests").splitlines()) | several(commit)
    now = programs(git(ROOT, "ls-files", "tests").splitlines()) | several()
    removed = {tuple(line.split("\t")[:2]) for line in REMOVED.read_text().splitlines()}
    missing = lost(before, now, removed)
    print(f"{len(now)} tests, {len(now - before)} of them new. {len(lost(before, now, set()))} are gone now, {len(missing)} without notice.")
    for folder, name in missing:
        print(f"{folder}\t{name}")
    if missing:
        sys.exit("Bring them back or add these lines to tests/baseline/removed.tsv")


if __name__ == "__main__":
    main(*sys.argv[1:])
