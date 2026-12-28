# From nil handles to Option by script (work in progress)

`uses.py TYPE`, run in a checkout, prints every use of a handle type and counts them.
`go_names.py` reads the types. The converter `nil_to_option.py` is not written yet.

Trial type: `syntax.BlockPtr` (get 253, as_node 195, is_nil 188, update 27, h 5).

## Design
- Site: an expression of type T. Slot: the field, parameter, result, local or payload it comes from.
- A slot can be nil when it is built as `T {}`, given a nil slot or tested with `is_nil` (until nothing changes).
  Receivers of methods and elements of lists stay T; tests on them are listed.
- Such a slot becomes `Option<T>` / `= .None`; a T that goes in becomes `.Some(e)`, `T {}` becomes `.None`.
- `!E.is_nil() && ...` -> `E is .Some(v) && ...`, with v used in what follows and in the block.
- `if E.is_nil() { leaves }` -> `let v = E ?? { leaves }`, joined with a `let v = E` right before it.
- `if P || E.is_nil() || R { leaves }` -> `if P {..}`, `let v = E ?? {..}`, `if R {..}`.
- `if E.is_nil() { A } else { B }` -> `if E is .Some(v) { B } else { A }`.
- Not needed afterwards: `is_none()` / `is_some()`.

## Listed for a person, never guessed
- `.get()` or `.update()` on an Option without a check in sight.
- E set again, or a call that may set it, between the check and the use (loops and closures count whole).
- `a.is_nil() || f(a)` as a value; guards of match arms; a bound name that is assigned later.
- `as_node()` on an Option: today a nil gives a Node of kind Block with h 0. Check what readers do with it first.
- Tables, `narrow`, `rt.Key` and rows made of zeros.

## Then
Handle becomes `std.NonZeroU32`, `is_nil` goes; `blood check` in Actions; compare the outputs.
