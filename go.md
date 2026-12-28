# Replacing `rt.Go` by `arena.Memory`

`rt.Go` was the need of every function of the translated program. It is the
same bundle as `arena.Memory`: `std.Unsafe`, `rt.C` and `rt.Thread`.

    git checkout COMMIT
    python3 go.py -v
    git apply tools.patch

The script

- renames every use, and deletes the bundle `rt.Go`.
- corrects the plan and the guide of inference. `tools.patch` lets
  `tools/go_left.py` count what is really left of Go instead.

No body changes, so no output can.

After it, `drop.py` takes the need from functions that call nothing which
needs memory; `-v` lists them. `blood check` decides whether that is right: it
rejects a function that lost a need it has.

To move a branch of your own across this change, rename `rt.Go` to
`arena.Memory` on both sides before you merge:

    git grep -l 'rt\.Go\b' -- '*.blood' | xargs sed -i 's/\brt\.Go\b/arena.Memory/g'

Code in the namespace `arena` calls it `Memory`.
