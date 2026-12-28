# Replacing Go's maps

`tables.py` moves `rt/map.blood` to `compiler/arena/table.blood` and rewrites everything that uses `rt.Map`.

```
git fetch origin
S=$(mktemp -d); git archive origin/scripts/tables | tar -x -C "$S"
python3 "$S/tables.py"                               # a second, in the root of a clean checkout
git add -A && git commit -m "Keep tables in the arena instead of Go's maps"
blood check
```

It prints the places to look at:

- `LEFT`: something of `rt.Map` is still there. This has to be done by hand.
- `LOOP`: a loop with another use of the entry's number. The same.
- `CHANGES ITSELF`, `STEPS FIRST`: a loop that may change its own table. It was rewritten. A `Walk` steps after the
  body, so this only differs if the old loop stepped first and then changed that table. The four on the first run are fine.
- `NOT FOUND`: an edit by hand whose place is gone.

## What to write now

- `arena.Table.new<K, V>()`, or `with_room(count)`. `Table {}` is none: it reads as empty, and adding to it is a crash.
- `if t.find(key) is .Some(value) { .. }` and `let .Some(value) = t.find(key) else { return }`. Also `t.has(key)`, and `t.get(key)`
  if zeros are right for a missing key. `t.read(key)` gives both `(value, is_there)`. It is for the translated code.
- `let walk = t.walk()` and `while walk.next() is .Some((key, value)) { .. }`. The order is that in which the keys came.
- `t.set(key, value)`, `remove`, `clear`, `set_all(other)`, `duplicate()`, `keys()`, `values()`, `sorted_keys()`.
- Blood's own `Map` or `Set` for a table that only one function or one record uses, if its key isn't an `rt.Str`.

## A branch from before

Merge the line as it was just before the script, run the script there too, commit, then
`git merge -s ours <the commit with the script's result>`. `git diff <that commit> --stat` must only show your own changes.
