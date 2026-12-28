# Changes happen in place

`p.set_Name(v)` is `p.update { it => it.Name = v }` now (#430). `it` is the record where it lies, and only the fields that you assign are stored.

## Move your branch

`ad98146d8` is the line just before the script, `cca582f31` is the same with nothing but the script's result.

1. ```bash
   git fetch origin && git merge ad98146d87a2c9c0f9468d7175db46a0d044b21c
   ```
   Solve the conflicts as usual and commit.
2. ```bash
   S=$(mktemp -d) && git archive origin/scripts/changes | tar -x -C "$S" && bash "$S/move.sh" .
   ```
   It takes about a minute, commits the result, and lists calls where Blood couldn't tell the type (change these by hand) and files that it changed
   although you hadn't. There should be none of both.
3. `blood check`, and commit what you had to fix.
4. When `blood check` passes:
   ```bash
   bash "$S/finish.sh" . && git merge origin/proof/train5
   ```
   `finish.sh` merges `cca582f31` with `-s ours`, which takes your files as they are. So it first makes sure that nothing of the change is missing in them.
   Don't do this merge by hand.
5. Build once with `python3 tools/build_blood.py --clean`. Blood needs 8 minutes on one thread to update a database from before this change, a clean build about
   one. The same goes for your own `--db` folders: delete them.

## Write now

| Before | Now |
| --- | --- |
| `p.set_Name(v)` | `p.update { it => it.Name = v }` |
| `p.set_nest(p.get().nest + 1)` | `p.update { it => it.nest += 1 }` |
| `d.set_Final(true)`, a field of a record inside of the record | `d.update { it => it.Modifiers.Final = true }` |
| a new `fn XPtr.set_Name(p: XPtr, v: T) { X_Name.write(p.h, v) }` | nothing, change the field |
| `rows.at(i)` changed with `X_Name.slot(rows, i).set(v)` | `rows.update(i) { it => it.Name = v }` |
| `rt.shared.Mutex { h: X_lock.embedded(p.h) }` | `rt.shared.Mutex { h: p.part { it => rt.place(mut it.lock) } }` |
| `parallel.cache(X_known, p.h)` | `p.part { it => parallel.cache(mut it.known) }` |
| a new `const X_Name: rt.Field<..>` | nothing, `rt.Field` is gone |

**Nothing else may read or change this record before the block ends.** Blood takes `it` for the only way to the record, so it may move a read or a
change behind it. So if a value comes from a call that can reach the record, get it before the block:

```blood
s.update { it => it.Args = it.Args.with(c.argument(s)) }     // wrong if `argument` reads or changes `s`
let argument = c.argument(s)                                 // right
s.update { it =>
    it.Args = it.Args.with(argument)
    it.Resolved = true
}
```

A variable for the value also helps if the value leaves the function (`?`, `return`), and if a function calls itself for it: Blood can't build that.

Build once before you push. `blood check` accepts some code that `blood build` refuses with "BIR ownership rule UseUninit". That means that the
function is too long for blocks: Blood gives up on it somewhere after a few hundred lines. Move a part of it into a function of its own.

A record whose type has no `update` or `part` yet gets one next to its `get`, like the others.

## The files here

- `move.sh`: step 2. `finish.sh`: step 4.
- `ask.py`, `survey.py`: ask `blood lsp` which setter a call means if several types have one of that name for different fields. `map.tsv.gz` has the
  answers for the files that you didn't change.
- `changes.py`: rewrites the calls, puts changes that follow each other into one block, and deletes the setters and the constants that nothing uses.
- `places.py`: runs after it, and replaces the constants for the places of fields. `blood_text.py` has what both need.
- `hints.tsv`: calls that Blood couldn't tell, with the type.
