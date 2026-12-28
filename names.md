# The runtime's functions have the names of Blood's own library

`has_prefix` is `starts_with` now, `rune` is `char`, `rt.go` is `rt.start_work`. The full list is at the top of `rename.py`.

## Move your branch

`877f3dcba` is the commit with the new names, and `27081a029` the one before it.

1. `git fetch origin && git merge 27081a029`. Solve the conflicts as usual and commit.
2. `git show origin/scripts/runtime-names:rename.py > /tmp/rename.py && python3 /tmp/rename.py`, and commit. It takes a second and prints the files that it changed.
3. `git merge -X ours 877f3dcba`. Your files already have the new names, so this only adds what was changed by hand on other lines.
4. `git merge origin/proof/train5`, run the script once more, then `blood check`.

You may run the script as often as you like: it changes nothing that has its new name.
