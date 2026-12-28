# Reads take the whole record

`p.Name()` is `p.get().Name` now (#381). Writes stay as they are for the moment: `p.set_Name(v)`.

## Move your branch

`588d2257e` is the line just before the script, `1fe8d837d` is the same with nothing but the script's result.

1. ```bash
   git fetch origin && git merge 588d2257e3cb519617a4c6968ef4e030f5cc8cc5
   ```
   Solve the conflicts as usual and commit.
2. ```bash
   S=$(mktemp -d) && git archive origin/scripts/reads | tar -x -C "$S" && bash "$S/move.sh" .
   ```
   It takes about a minute, commits the result and lists files that it changed although you hadn't. There should be none.
3. `blood check`, and commit what you had to fix. "No method `.Name`" or "no field" is a closure where Blood couldn't tell the type:
   write `.get().Name` there, or `.Name()` if it's a function that does more than read the field.
4. Only when `blood check` passes:
   ```bash
   git merge -s ours 1fe8d837dde55d272622d7ea06aee0ef58cf9df1 && git merge origin/proof/bundle22
   ```
   The first merge takes your files as they are, so whatever is missing in them by then would be lost for the line too.

## Write now

| Before | Now |
| --- | --- |
| `p.Name()` | `p.get().Name` |
| `p.get_()` | `p.get()` |
| `d.Final()`, a field of a record inside of the record | `d.get().Modifiers.Final` |
| a new `fn XPtr.Name(p: XPtr) -> T { X_Name.read(p.h) }` | nothing, read the field |

For several fields, read the record once: `let x = p.get()`. Don't use `x` after a call that may change the record.

## The files here

- `move.sh`: step 2.
- `ask.py`, `survey.py`: ask `blood lsp` which function each call means, only for the files that you changed. `map.tsv.gz` has the answers for the others.
- `reads.py`: rewrites the calls, deletes the functions and the constants that nothing uses anymore, and moves a function's comment to its field.
- `hints.tsv`: calls that Blood couldn't tell, with the type. `hints.py` adds to it from what `blood check` rejects.
