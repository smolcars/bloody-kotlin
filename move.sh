#!/bin/bash
# move.sh CHECKOUT: rewrites the changes of the branch in CHECKOUT, which has BEFORE merged in and nothing uncommitted. It commits, it never pushes.
set -euo pipefail
BEFORE=ad98146d87a2c9c0f9468d7175db46a0d044b21c WITH=cca582f31486c4b51bf211c76d218a2e0cdb337b TITLE="Change fields of records in place"
S=$(cd "$(dirname "$0")" && pwd); cd "$1"
stop() { echo "stopped: $*" >&2; exit 1; }
git merge-base --is-ancestor $BEFORE HEAD || stop "merge $BEFORE first"
! git merge-base --is-ancestor $WITH HEAD || stop "this branch has been moved already"
! git log --format=%s $BEFORE..HEAD | grep -qxF "$TITLE" || stop "move.sh has run here already; go on with step 3"
[ -z "$(git status --porcelain)" ] || stop "commit your changes first"
[ -f "$S/map.tsv" ] || gunzip -k "$S/map.tsv.gz"
git diff --name-only --no-renames $BEFORE HEAD | sort > "$S/mine"
blood load . --db "$S/db" > "$S/load.log" 2>&1 || { tail -20 "$S/load.log"; stop "blood can't load the branch"; }
python3 "$S/ask.py" . "$S/db" "$S/mine.tsv" --known "$S/map.tsv" $BEFORE > "$S/ask.log" 2>&1 || { tail -20 "$S/ask.log"; stop "ask.py failed"; }
tail -1 "$S/ask.log"
python3 "$S/changes.py" "$S/mine.tsv" --left "$S/left.tsv"; cut -c1-200 "$S/left.tsv"
python3 "$S/places.py"
git add -A compiler rt; git commit -qm "$TITLE"
git diff --name-only --no-renames $WITH HEAD | sort > "$S/now"
if [ -n "$(comm -13 "$S/mine" "$S/now")" ]; then
    comm -13 "$S/mine" "$S/now"; echo "Look at these files: they differ from the line, and your branch hadn't changed them (git diff $WITH -- FILE)."
fi
echo "Now run blood check, fix and commit what it rejects, and then: bash $S/finish.sh ."
