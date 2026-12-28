#!/usr/bin/env python3
"""Count what is left of the translated Go, for each package of the compiler and its runtime.

With --against COMMIT it fails when a package has more uses than in that commit. Moving code from one
package to another is fine as long as the whole doesn't grow.
"""
import argparse
from collections import Counter
import json
from pathlib import Path
import re
import subprocess
import sys
import tarfile

ROOT = Path(__file__).resolve().parent.parent
# A field is one of a record whose fields are read and written one by one, at their offsets. Wrapping
# arithmetic marks a function as translated: Go's integers wrap, and Blood's stop the program.
PATTERNS = {"Fields": r"(?:rt\.)?(?:first|after)_field\b", "Wrapping": r"@overflow\(wrap\)", "rt.Iface": r"rt\.Iface\b",
            "rt.Func": r"rt\.Func\b", "gen.*": r"gen\.\w+", "typeid.*": r"typeid\.\w+"}
USE = re.compile("|".join(rf"(?<![\w.])({pattern})" for pattern in PATTERNS.values()))
FOLDERS = ("compiler", "rt")


def measure(text):
    """Lines and uses of one file, without its comments."""
    uses = Counter(list(PATTERNS)[match.lastindex - 1] for match in USE.finditer(re.sub(r"^\s*//.*", "", text, flags=re.M)))
    return text.count("\n"), uses


def count(files):
    """Map each package to its lines, its lines in files without a use, and its uses."""
    packages = {}
    for path, text in files:
        lines, uses = measure(text)
        package = packages.setdefault(str(Path(path).parent), dict(lines=0, free=0, uses=Counter()))
        package["lines"] += lines
        package["free"] += 0 if uses else lines
        package["uses"] += uses
    return packages


def files_here():
    for folder in FOLDERS:
        for path in sorted((ROOT / folder).rglob("*.blood")):
            yield path.relative_to(ROOT).as_posix(), path.read_text()


def files_in(commit):
    process = subprocess.Popen(["git", "archive", commit, *FOLDERS], cwd=ROOT, stdout=subprocess.PIPE)
    with tarfile.open(fileobj=process.stdout, mode="r|") as archive:
        for member in archive:
            if member.name.endswith(".blood"):
                yield member.name, archive.extractfile(member).read().decode()
    if process.wait():
        raise ValueError(f"Can't read {commit}")


def uses_of(package):
    return sum(package["uses"].values())


def total(packages):
    return dict(lines=sum(p["lines"] for p in packages.values()), free=sum(p["free"] for p in packages.values()),
                uses=sum((p["uses"] for p in packages.values()), Counter()))


def table(packages):
    """A row per package, those with the most uses first."""
    rows = sorted(packages.items(), key=lambda item: (-uses_of(item[1]), -item[1]["lines"]))
    yield "| Package | Lines | Free of Go | Uses | " + " | ".join(PATTERNS) + " |"
    yield "| --- |" + " ---: |" * (len(PATTERNS) + 3)
    for name, p in [("**All**", total(packages)), *rows]:
        cells = [f"{p['lines']:,}", f"{100 * p['free'] / max(1, p['lines']):.1f}%", f"{uses_of(p):,}",
                 *(f"{p['uses'][key]:,}" for key in PATTERNS)]
        yield f"| {name} | " + " | ".join(cells) + " |"


def growth(old, new):
    """Packages with more uses than before, unless other packages lost as many."""
    before, after = uses_of(total(old)), uses_of(total(new))
    if after <= before:
        return {}
    uses = {name: (uses_of(old[name]) if name in old else 0, uses_of(p)) for name, p in new.items()}
    return {name: pair for name, pair in uses.items() if pair[1] > pair[0]}


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--against", metavar="COMMIT", help="Fail when a package has more uses than there")
    parser.add_argument("--json", action="store_true", help="Print the numbers as JSON instead of a table")
    args = parser.parse_args()
    packages = count(files_here())
    print(json.dumps(packages, indent=1) if args.json else "\n".join(table(packages)))
    if args.against:
        old = count(files_in(args.against))
        before, after = uses_of(total(old)), uses_of(total(packages))
        print(f"\n{before:,} uses in {args.against[:12]}, {after:,} now ({after - before:+,})")
        grown = growth(old, packages)
        for name, (was, now) in grown.items():
            print(f"{name} has {now:,} uses, {now - was} more than before. Use native Blood instead, or remove as many elsewhere.")
        sys.exit(bool(grown))


if __name__ == "__main__":
    main()
