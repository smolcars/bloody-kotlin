#!/usr/bin/env python3
"""Fail when a package test of COMMIT is gone, or skipped now, unless removed.tsv names it.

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


def expected(texts):
    return {(package, case): status for text in texts for package, results in package_results(text.splitlines()).items()
            for case, status in results.items()}


def lost(before, now, removed):
    """The tests that are gone or don't pass any more, without those whose removal is named."""
    parts = lambda case: case.split("/")
    return sorted((package, case) for (package, case), status in before.items()
                  if now.get((package, case)) not in (status, "pass")
                  and not any((package, "/".join(parts(case)[:n])) in removed for n in range(1, len(parts(case)) + 1)))


def main(commit):
    before = expected(subprocess.check_output(["git", "show", f"{commit}:{name}"], cwd=ROOT, text=True) for name in LISTS)
    now = expected((ROOT / name).read_text() for name in LISTS)
    removed = {tuple(line.split("\t")) for line in REMOVED.read_text().splitlines()}
    missing = lost(before, now, removed)
    print(f"{len(now)} tests, {len(now.keys() - before.keys())} of them new. {len(lost(before, now, set()))} are gone or skipped now, {len(missing)} without notice.")
    for package, case in missing:
        print(f"{package}\t{case}")
    if missing:
        sys.exit("Bring them back or add these lines to tests/baseline/removed.tsv")


if __name__ == "__main__":
    main(*sys.argv[1:])
