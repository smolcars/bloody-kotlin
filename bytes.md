# Replacing Go's strings

`bytes.py` rewrites everything that uses `rt.Str`. Texts are `arena.Bytes` now, which native code already used for
names. It has the 8 bytes of `rt.Str`.

```
git fetch origin
S=$(mktemp -d); git archive origin/scripts/bytes | tar -x -C "$S"
python3 "$S/bytes.py"                                # five seconds, in the root of a clean checkout
git add -A && git commit -m "Keep texts in the arena instead of Go's strings"
blood check
```

## What to write now

| Before | Now |
| --- | --- |
| `rt.Str`, `rt.Str.empty()`, `rt.Str { v: 0 }` | `arena.Bytes`, `arena.Bytes {}` |
| `rt.text("...")` | `arena.text("...")` |
| `rt.Str.of(x)`, `rt.Str.copy_bytes(x)` | `arena.Bytes.of(x)` |
| `rt.Str.from_bytes(list)` | `arena.Bytes.of(list.view())` |
| `rt.Str.unsafe_of(list)` | `list.finished()`, and nobody may change the list anymore |
| `rt.Str.eq(a, b)`, `rt.Str.has_prefix(a, b)`, … | `a.eq(b)`, `a.has_prefix(b)`, … |
| `rt.Str.eq(a, rt.text("..."))`, `rt.Str.eq(a, rt.Str {})` | `a.is("...")`, `a.is_empty()` |
| `x.raw()`, also of an `arena.Row<u8>` | `x.view()` |
| `x.unsafe_bytes()` | `x.shared()` |

Where native code had an `arena.Bytes` before:

| Before | Now |
| --- | --- |
| `a.same(b)` | `a.eq(b)` |
| `arena.Bytes.of_text(x)`, `x.text()` | `x` |
| `x.part(from, to)`, counted with `u64` | `x.sub(from, to)` or `x.from(from)`, counted with `i64` |
| `x.len()`, a `u64` | `x.len()`, an `i64`, or `x.view().len()` |
| `arena.Bytes.lasting("...")` | `arena.text("...")` |

- `arena.text` is for literals only. It finds the copy of a text by the address of the literal, so another text can get
  the wrong one. Use `arena.Bytes.of` for all others.
- `arena.Bytes.lasting(x)` uses bytes of the arena where they are, and copies all others. Before, it never copied.
- A text has at most 256 MiB - 1 byte. More ends the compile with an error.
- A text that only one function uses is better as Blood's own `str`.

## A branch from before

Merge the line as it was just before the script, run the script there too, commit, then
`git merge -s ours <the commit with the script's result>`. `git diff <that commit> --stat` must only show your own changes.
