#!/bin/bash
# finish.sh CHECKOUT: marks the line's change as merged in a branch that move.sh has rewritten. It refuses if that would undo a part of the change.
export LC_ALL=C
set -euo pipefail
BEFORE=ad98146d87a2c9c0f9468d7175db46a0d044b21c WITH=cca582f31486c4b51bf211c76d218a2e0cdb337b TITLE="Change fields of records in place"
cd "$1"
stop() { echo "stopped: $*" >&2; exit 1; }
[ -z "$(git status --porcelain)" ] || stop "commit your changes first"
! git merge-base --is-ancestor $WITH HEAD || stop "the change is merged already"
moved=$(git log --format='%H %s' $BEFORE..HEAD | awk -v title="$TITLE" 'substr($0, 42) == title { print $1; exit }')
[ -n "$moved" ] || stop "move.sh has not committed its result here"
# What the branch had changed before, and what was fixed by hand after move.sh.
allowed=$( (git diff --name-only --no-renames $BEFORE "$moved^"; git diff --name-only --no-renames "$moved" HEAD) | sort -u)
others=$(comm -13 <(echo "$allowed") <(git diff --name-only --no-renames $WITH HEAD | sort))
[ -z "$others" ] || { echo "$others"; stop "these files differ from the line, but this branch has not changed them"; }
setters() { git grep -hoE "fn \w+Ptr\.set_\w+\(" "$1" -- compiler rt | sort -u; }
old=$(comm -12 <(comm -23 <(setters $BEFORE) <(setters $WITH)) <(setters HEAD))
[ -z "$old" ] || { echo "$old"; stop "these functions are gone in the line"; }
! git grep -n "rt\.Field<" HEAD -- compiler rt || stop "the constants for places of fields are gone in the line"
git merge -q -s ours $WITH -m "Merge the line's change of fields in place"
echo "merged; now: git merge origin/proof/train5"
