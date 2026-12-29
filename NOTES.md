# From nil handles to Option by script

    python3 nil_to_option.py syntax.BlockPtr [-v] [--dry] [--real syntax.While.body]... [--must syntax.Lambda.body=code]...

Run it in a clean checkout, one type at a time (20 seconds to a minute), then commit what it did and work through the list it prints.
`-v` also says which fields, parameters and results may be nil and why, and which of them the listed places come from.
`--real FIELD` says that a field is always there. The handle becomes `std.NonZeroU32`, so making one from nothing stops at once.

`--must FIELD=NAME`, as in `--must check.Callee.f=function`, is for a field that has a value wherever it is read without a check.
It makes `Callee.function()`, which stops and names the field if there is none, and puts it into those places. `rt.known` does the
same for one place. Only use it for a field that you looked at.

A local that gets such a field takes the accessor only if the next thing done with it is a read that always runs. If it is asked for
a value first, read in a branch or passed on, it stays an Option: an accessor there would stop for programs that are fine.
`--must FIELD=NAME!` puts it there all the same, for a field that every record has once it is declared, such as `syntax.FunDecl.sym`.

Which results, parameters and tuple parts may be nil it finds by itself: what is tested or goes to an Option starts as one, and what
only ever gets values that are there goes back. `--maybe NAME` (or `NAME#1` for a part of a tuple) says that one may be missing.
`--plan FILE` stores these decisions, and takes them from there the next time. Delete the file after a new base.
A lookup in a table of handles becomes `find`.

To repeat it on a new base: keep what you do by hand as a script of exact replacements that says which of them no longer fit.

It changes what is nil somewhere: given `T {}`, left out where a record is made, or tested while a value that may be nil goes there.
A field that is only left out while its record is made keeps T and loses its default: give it when the record is made.
A parameter that is only passed on takes an Option, one that never gets a nil keeps T.

It lists and never changes: `.get()` and `.update()` without a check in sight, a value that is set between its check and its use,
an Option where the handle is wanted, tests of values that are never nil. The checker refuses all of these, as `Option.get` fails with
`NotFound`, so none of them can read zeros. It shows one or a few errors per function, so go by the printed list.

A test that looks needless is listed too, unless a pattern gives the value or `--real` names its field: a nil can come from a
result, a branch or a list that the script doesn't follow, and then the test matters. The checker refuses it, as `is_nil` is gone.

The handle isn't `@repr(transparent)`: its Option would take 8 bytes and not 4.

`T.as_node()` of an Option becomes `T.node_of(...)`: no node, where it used to be a node of that kind without a record.

Not seen by the script: branches of a different type after a guard, `.Some` with no type to go by, results of closures.
`python3 test_nil_to_option.py` checks it.
