#!/usr/bin/env python3
"""Fail when a package test that COMMIT expects to pass is gone or skipped, unless removed.tsv names it.

compare_packages.py sees that the tests and their list agree. This sees that a test doesn't leave both
without notice, as in a merge that went wrong. A line `package<TAB>test` in tests/baseline/removed.tsv
stands for the test and its subtests.
"""
import subprocess
import sys

from apps.artifacts import ROOT
from compare_packages import package_results

LISTS = ("tests/baseline/packages.tsv", "tests/baseline/interop.tsv")
REMOVED = ROOT / "tests/baseline/removed.tsv"


def passing(texts):
    return {(package, case) for text in texts for package, results in package_results(text.splitlines()).items()
            for case, status in results.items() if status == "pass"}


def lost(before, now, removed):
    """The tests that passed before and don't now, without those whose removal is named."""
    parts = lambda case: case.split("/")
    return sorted((package, case) for package, case in before - now
                  if not any((package, "/".join(parts(case)[:n])) in removed for n in range(1, len(parts(case)) + 1)))


def main(commit):
    before = passing(subprocess.check_output(["git", "show", f"{commit}:{name}"], cwd=ROOT, text=True) for name in LISTS)
    now = passing((ROOT / name).read_text() for name in LISTS)
    removed = {tuple(line.split("\t")) for line in REMOVED.read_text().splitlines()}
    missing = lost(before, now, removed)
    print(f"{len(now)} tests have to pass, {len(now - before)} of them new. {len(before - now)} are gone, {len(missing)} without notice.")
    for package, case in missing:
        print(f"{package}\t{case}")
    if missing:
        sys.exit("Bring them back or add these lines to tests/baseline/removed.tsv")


if __name__ == "__main__":
    main(*sys.argv[1:])
