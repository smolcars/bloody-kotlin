#!/usr/bin/env python3
"""Turn what `blood check` rejects after reads.py into hints for its next run.

    python3 reads.py map.tsv --strict --left left.tsv
    blood check --all-errors > check.log
    python3 hints.py check.log left.tsv      # in the changed checkout; adds to hints.tsv
"""
from collections import defaultdict
from pathlib import Path
import re
import sys

OUT = Path(__file__).parent / "hints.tsv"
left = defaultdict(set)
for row in Path(sys.argv[2]).read_text().splitlines():
    name, now, before, called = row.split("\t")
    left[name, now, called].add(before)
found, other = defaultdict(set), 0
for m in re.finditer(r"no method `\.(?:r#)?(\w+)` on `([^`]+)`.*? at (\S+?):(\d+):\d+", Path(sys.argv[1]).read_text()):
    line = Path(m[3]).read_text().split("\n")[int(m[4]) - 1].strip()
    if (m[3], line, m[1]) in left:
        for before in left[m[3], line, m[1]]:
            found[m[3], before, m[1]].add(m[2])
    else:
        other += 1
        print("not among the unknown calls:", m[0][:200])
old = {tuple(row.split("\t")[:3]) for row in OUT.read_text().splitlines()} if OUT.exists() else set()
new = [key for key in found if len(found[key]) == 1 and key not in old]
with OUT.open("a") as out:
    for key in sorted(new):
        out.write("\t".join([*key, *found[key]]) + "\n")
for key, kinds in found.items():
    if len(kinds) > 1:
        print("several types:", *key, *kinds)
print(len(new), "new hints,", other, "other calls")
