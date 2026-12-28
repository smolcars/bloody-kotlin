# Names for the letters of `types.Type`

```
git fetch origin
S=$(mktemp -d); git archive origin/scripts/type-names | tar -x -C "$S"
python3 "$S/type_names.py"                           # four seconds, in the root of a clean checkout
git add -A && git commit -m "Name the fields of a type, and make an enum of its kinds"
blood check
```

It runs before or after the scripts for lists (`rows`) and texts (`bytes`). It prints `NOT FOUND` for an edit by hand
(`BY_HAND`) whose place is gone. `blood check` finds the rest: a wrong or a missed name doesn't compile.

| Before | Now | |
| --- | --- | --- |
| `K` | `kind` | a `types.Kind`: `t.kind == .Class`, and `types.Kind.Class` where the compiler can't tell the enum |
| `N` | `is_nullable` | |
| `P` | `is_platform` | from Java, with unknown nullness |
| `D` | `is_not_null` | `T & Any` |
| `E` | `has_receiver` | the first parameter of a function type |
| `X` | `contexts` | how many of a function type's parameters are context parameters |
| `B` | `is_boxed` | |
| `M` | `markers` | the number of its set of DSL markers |
| `F` | `may_be_mutable` | a Java collection of known nullness: `(Mutable)List<T>` |
| `Q` | `is_mutable` | a Java collection that an annotation made mutable |
| `C`, `A` | `class`, `args` | |

It also makes enums of the numbers in `const.blood`: `types.Kind`, `types.Variance` (`types.Inv` is `.Invariant`, and `Arg.V` is `variance`),
`types.VariableKind` (`VarSym.Kind`) and `types.Builtin` (`types.NotBuiltin` is `.None`).

`x.index()` gives the number of one, for a text or a record that knows nothing of `types`. A `match` that names all the
variants has no `_` arm.

## A branch from before

The result is `42f44ef7f` (#317), and `29dc43496` is the commit just before it. Don't merge the result first: the script
stops on a checkout that has it already.

```
git merge 29dc43496
python3 "$S/type_names.py"
git add -A && git commit -m "Name the fields of a type, and make enums of its kinds"
git merge -s ours 42f44ef7f
git diff 42f44ef7f --stat                            # must only show your own changes
git merge origin/proof/train5                        # and then what came after
```
