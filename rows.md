# Replacing Go's slices

`rows.py` moves `compiler/arena` to `rt/arena`, adds the functions for lists there, and rewrites everything that uses
`rt.Slice`.

```
git fetch origin
S=$(mktemp -d); git archive origin/scripts/rows | tar -x -C "$S"
python3 "$S/rows.py"                                 # five seconds, in the root of a clean checkout
git add -A && git commit -m "Keep lists in the arena instead of Go's slices"
blood check
```

It fails if a call such as `list.with(value)` has a result that nobody uses: that loses the value, and Blood doesn't
report it. `tools/test_lost_values.py` looks for these from now on.

## What to write now

| Before | Now |
| --- | --- |
| `rt.Slice<T>`, `rt.Slice.nil<T>()` | `arena.Row<T>`, `arena.Row<T> {}` |
| `rt.slice_of<T>([a, b])` | `arena.Row.of<T>([a, b])` |
| `rt.Slice.make<T>(n, n)`, `make<T>(0, n)` | `arena.Row.zeros<T>(n)`, `with_room<T>(n)` |
| `x = x.push(v)` | `x.push(v)` |
| `x = x.push_all(y)`, `x = x.append_bytes(b)` | `x.push_all(y)`, `x.append(b)` |
| `y = x.push(v)`, `f(x.push(v))` | `x.with(v)`, also `with_all(y)` and `with_values(b)` |
| `x.push2(a, b)`, `x.push3(a, b, c)` | `x.append([a, b])`, or `x.with_values([a, b])` |
| `x.sub3(a, b, b)` | `x.clipped_part(a, b)` |
| `rt.push_str(x, text)` | `x.append(text.raw())` |

- `push`, `push_all` and `append` change the list in its variable. `with`, `with_all` and `with_values` return the
  longer one and leave the variable alone.
- Copies share their elements, as before. If two of them grow while there is room, both write to the same place. Use
  `clipped()` for one that must move first, or `duplicate()`.
- `len()`, `at(i)` and `set(i, v)` count with `i64`. `view()` gives a Blood slice, which counts with `u64`.
- A list that only one function uses is better as Blood's own `Vec`.

## A branch from before

Merge the line as it was just before the script, run the script there too, commit, then
`git merge -s ours <the commit with the script's result>`. `git diff <that commit> --stat` must only show your own changes.
