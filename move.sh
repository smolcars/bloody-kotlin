#!/bin/bash
# move.sh : moves the branch that is checked out over the two renames (#512 and #508) and then to the newest proof/train5.
# It stops at a conflict: solve it with the names your branch has, `git commit`, and start it again. It goes on where it was.
set -e
S=$(cd "$(dirname "$0")"; pwd); cd "$(git rev-parse --show-toplevel)"; export PYTHONDONTWRITEBYTECODE=1
BEFORE_RUNTIME=cdc8b673e0fbe0a06bc9fa3ea7160e9e1d9021e4; RUNTIME=694e3c135884b72dc00211c084a31ceb71781a5f
RENAME=2f1b30690100703ae71159f60ffbce9bd3cf6463
[ -z "$(git status --porcelain --untracked-files=no)" ] || { echo "commit your changes first"; exit 1; }
git fetch -q origin
has() { git merge-base --is-ancestor "$1" HEAD; }
save() { git diff --quiet HEAD || git commit -qam "$1"; }
if ! has $RUNTIME; then
  has $BEFORE_RUNTIME || git merge -q --no-edit $BEFORE_RUNTIME
  python3 "$S/runtime_names.py" > /dev/null; save "Give the runtime's functions their new names"
  git merge -q --no-edit -X ours $RUNTIME
fi
if ! has $RENAME; then
  has $RENAME^ || git merge -q --no-edit $RENAME^
  python3 "$S/runtime_names.py" > /dev/null; python3 "$S/go_names.py" | tail -1; save "Name functions, fields and variables as Blood does"
  git merge -q -s ours --no-edit $RENAME
fi
has origin/proof/train5 || git merge -q --no-edit origin/proof/train5
echo "Moved. Read this diff, it should only have your own changes:"; git diff --shortstat origin/proof/train5 HEAD
