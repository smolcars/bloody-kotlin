#!/bin/bash
# move.sh CHECKOUT: rewrites the branch in CHECKOUT, which has BEFORE merged in and nothing uncommitted. It commits, it never pushes.
set -euo pipefail
BEFORE=588d2257e3cb519617a4c6968ef4e030f5cc8cc5 WITH=1fe8d837dde55d272622d7ea06aee0ef58cf9df1
S=$(cd "$(dirname "$0")" && pwd); cd "$1"
stop() { echo "stopped: $*" >&2; exit 1; }
git merge-base --is-ancestor $BEFORE HEAD || stop "merge $BEFORE first"
! git merge-base --is-ancestor $WITH HEAD || stop "this branch has been moved already"
[ -z "$(git status --porcelain)" ] || stop "commit your changes first"
[ -f "$S/map.tsv" ] || gunzip -k "$S/map.tsv.gz"
git diff --name-only --no-renames $BEFORE HEAD | sort > "$S/mine"
blood load . --db "$S/db" > "$S/load.log" 2>&1 || { tail -20 "$S/load.log"; stop "blood can't load the branch"; }
python3 "$S/ask.py" . "$S/db" "$S/mine.tsv" --known "$S/map.tsv" $BEFORE > "$S/ask.log" 2>&1 || { tail -20 "$S/ask.log"; stop "ask.py failed"; }
tail -1 "$S/ask.log"
python3 "$S/reads.py" "$S/mine.tsv" --strict
git add -A compiler rt; git commit -qm "Read fields through the whole record"
git diff --name-only --no-renames $WITH HEAD | sort > "$S/now"
if [ -n "$(comm -13 "$S/mine" "$S/now")" ]; then
    comm -13 "$S/mine" "$S/now"; echo "Look at these files: they differ from the line, and your branch hadn't changed them (git diff $WITH -- FILE)."
fi
echo "Now run blood check, fix and commit what it rejects, and only then: git merge -s ours $WITH"
