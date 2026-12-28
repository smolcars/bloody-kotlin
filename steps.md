# Carrying a branch over the scripted changes

Work in the root of a clean checkout of the branch, in this order. Skip a part that the branch already has.
Keep the scripts outside the checkout.

## 1. Numbered callbacks became closures (#174)

```
git fetch origin
git merge bd58c584851837d2b6e8d24038a87378f39f44bb      # main just before; resolve conflicts as usual
git show origin/scripts/callbacks:callbacks.py > "$TMPDIR/callbacks.py"
python3 "$TMPDIR/callbacks.py"                          # about 2.5 minutes
git add -A && git commit -m "Replace numbered callbacks by closures"
git merge -s ours 6861203a6bb57c34b0c611b5e6e32947408b58fb -m "Merge the closures"
```

## 2. The nodes of a syntax tree have a type of their own (#177)

```
git merge f8ee0bc8                                      # not an older main, not origin/main
git show origin/scripts/native-nodes:native_nodes.py > "$TMPDIR/native_nodes.py"
python3 "$TMPDIR/native_nodes.py" .                     # about 10 seconds
git add -A && git commit -m "Give the nodes of a tree a type of their own"
git merge -s ours 0945a39796080697472b356bf771a0e589f87ec9 -m "Merge the native nodes"
git diff 0945a397 --stat                                # must show only your own changes
```

By hand: only what the script prints as `to do by hand: FILE LINE`. If the diff shows files that you never
touched, those are helper names in `class`, `delegation` and `pcla` that the first script numbered the other
way round: `git checkout 0945a397 -- FILE`, then commit.

## 3. The basic types are constants (#181)

```
git merge b1419c26f2866217c8ecdc73c0854e6a6326bf85      # main just before, with #175; resolve conflicts as usual
git show origin/scripts/constants:constants.py > "$TMPDIR/constants.py"
python3 "$TMPDIR/constants.py"                          # a few seconds
git add -A && git commit -m "Turn the basic types into constants"
git merge -s ours a86d79a96f0ad0cdb4845304bb675a69f022d7fe -m "Merge the constants"
git diff a86d79a9 --stat                                # must show only your own changes
```

Never use `-s ours` without the merge in the first line, or your branch undoes #175. By hand: nothing in the known forms. `blood check` refuses
what is left: a field or a method on such a constant.

## 4. Go's deferred calls became `defer` blocks (#188)

Only needed if `git merge origin/main` has conflicts, or if your branch adds an `rt.defer_call`.

```
git fetch origin
git merge dbde462fd                                     # main just before, with #184; resolve conflicts as usual
git show origin/scripts/defers:defers.py > "$TMPDIR/defers.py"
python3 "$TMPDIR/defers.py"                             # a few seconds
git add -A && git commit -m "Use Blood's defer"
DEFERS=$(git log origin/main -1 --format=%H --fixed-strings --grep="Use Blood's defer instead of Go's deferred calls")
git diff --binary origin/scripts/defers~1 $DEFERS | git apply --3way --index   # what #188 changed by hand
git commit -m "Take over the changes by hand"
git merge -s ours $DEFERS -m "Merge the defer blocks"
git diff $DEFERS --stat                                 # must show only your own changes
```

The last line is only right if #188 came directly after `dbde462fd`. If another PR is between them, merge that one instead of `dbde462fd`.
By hand: what the script prints after its counts and that is in one of your own files.

## At the end

`git merge origin/main`, then build. `blood check` doesn't show `bad_callback` and `UseUninit`.

- "nil pointer" in every compile: a callback number lost its entry in `gen/call.blood`. Search for the numbers
  that your branch still makes with `rt.Func.of(N, ...)` and put the entry back from `bd58c584`.
- `bad_callback` or `UseUninit`: move the closure into a small function of its own, or use a loop.

## New code

| Before | Now |
| --- | --- |
| `rt.Func.of(N, env)` for a callback that is only passed on | `{ x => F(captures, x) }`, the parameter's type is `(X) -> Y`, called as `f(x)`; no new number in `gen/call.blood` |
| `x: rt.Iface` for a node, `rt.Slice<rt.Iface>`, `rt.Map<rt.Iface, ...>` | `x: syntax.Node`, `rt.Slice<syntax.Node>`, `rt.Map<syntax.Node, ...>` |
| `rt.Iface {}` for no node | `syntax.Node {}`, and `x.is_nil()` |
| `gen.m_Type(x)`, `gen.m_Pos(x)`, `gen.m_SetType(x, t)` | `syntax.node(x).Type()`, `.Pos()`, `.set_Type(t)` |
| `x.t == typeid.T_syntax_CallPtr` | `syntax.node(x) is .Call(_)`, or a `match` |
| `syntax.CallPtr { h: gen.expect(x, ...).d.to_u32() }` | `syntax.CallPtr.expect(x)`, or `.narrow(x)` for `(call, ok)` |
| `rt.Iface { t: typeid.T_syntax_CallPtr, d: ... }` | `call.as_node()` |
| `rt.iface_eq(a, b)` of nodes | `a == b` |
| `rt.defer_call(rt.Func.of(N, env))`, `rt.defer_mark()`, `rt.defer_end(mark)` | `defer { F(...) }` in the block that needs it. It doesn't run after a panic, and can't contain a `return` |
| the enum `syntax.Node` | `syntax.NodeKind` |
| `types.StringType.K` | `types.String` |
| `types.IntType.get_()`, `check.noWant.get_()` | `types.IntType`, `check.noWant` |
| `types.IntType.get_().Nullable()` | `types.Type.Nullable(types.IntType)` (Blood takes no method call on a constant of a package) |
| `Known: types.InvalidType` (a `types.TypePtr`) | `Known: types.TypePtr.new_(types.InvalidType)` |

A table that also has other keys than nodes stays `rt.Iface`; `x.any()` gives the key. Add no new ones.
