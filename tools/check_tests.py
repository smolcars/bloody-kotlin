#!/usr/bin/env python3
"""Fail when a test of COMMIT is gone, or skipped now, unless removed.tsv names it.

compare_packages.py sees that the tests and their list agree. This sees that a test doesn't leave both
without notice, as in a merge that went wrong. A line `package<TAB>test` in tests/baseline/removed.tsv
stands for the test and its subtests, and a third column says what tests the same now. The programs in FOLDERS are tests too, as `tests/cases<TAB>name`.
"""
from pathlib import PurePosixPath
import re
import subprocess
import sys

from apps.artifacts import ROOT, git
from compare_packages import package_results

LISTS = ("tests/baseline/packages.tsv", "tests/baseline/interop.tsv")
# Each file in one of these, or in a folder there, is a program or part of one, or belongs to the one that has its name.
FOLDERS = ("tests/cases", "tests/fixtures/checks", "tests/fixtures/testdata/*")
REMOVED = ROOT / "tests/baseline/removed.tsv"


def expected(texts):
    return {(package, case): status for text in texts for package, results in package_results(text.splitlines()).items()
            for case, status in results.items()}


def programs(files):
    """The programs and their parts that files are or belong to, as tests that pass."""
    found = {}
    for file in map(PurePosixPath, files):
        for path in (file, *file.parents):
            if any(path.parent.match(folder) and len(path.parts) == folder.count("/") + 2 for folder in FOLDERS):
                found[str(path.parent), str(file.relative_to(path.parent).with_suffix(""))] = "pass"
    return found


def several(*commit):
    """The cases of files that have several, as tests/cases<TAB>file/case."""
    lines = subprocess.run(["git", "grep", "-E", "^// CASE: ", *commit, "--", "tests/cases"], cwd=ROOT, stdout=subprocess.PIPE, text=True).stdout.splitlines()
    return {("tests/cases", re.sub(r"^(?:.*:)?tests/cases/(.*)\.kt:// CASE: ", r"\1/", line)): "pass" for line in lines}


def lost(before, now, removed):
    """The tests that are gone or don't pass any more, without those whose removal is named."""
    parts = lambda case: case.split("/")
    return sorted((package, case) for (package, case), status in before.items()
                  if now.get((package, case)) not in (status, "pass")
                  and not any((package, "/".join(parts(case)[:n])) in removed for n in range(1, len(parts(case)) + 1)))


def main(commit):
    before = expected(subprocess.check_output(["git", "show", f"{commit}:{name}"], cwd=ROOT, text=True) for name in LISTS)
    before.update({**programs(git(ROOT, "ls-tree", "-r", "--name-only", commit, "tests").splitlines()), **several(commit)})
    now = expected((ROOT / name).read_text() for name in LISTS)
    now.update({**programs(git(ROOT, "ls-files", "tests").splitlines()), **several()})
    removed = {tuple(line.split("\t")[:2]) for line in REMOVED.read_text().splitlines()}
    missing = lost(before, now, removed)
    print(f"{len(now)} tests, {len(now.keys() - before.keys())} of them new. {len(lost(before, now, set()))} are gone or skipped now, {len(missing)} without notice.")
    for package, case in missing:
        print(f"{package}\t{case}")
    if missing:
        sys.exit("Bring them back or add these lines to tests/baseline/removed.tsv")


if __name__ == "__main__":
    main(*sys.argv[1:])
