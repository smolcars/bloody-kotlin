# Replacing the copies of Go's Printf and string builder

`run_messages.sh` rewrites messages like `c.errorf(at, name, rt.text("no %s"), ...)` to `c.report(at, "NAME", "no ${...}")`, those of the
tests to `t.report().error("...")`, and `text.Writer` to `str`. The commit needs #212 and #223 to #226 in it.

```
git fetch origin
S=$(mktemp -d); git archive origin/scripts/messages | tar -x -C "$S"
bash "$S/run_messages.sh"                               # a few seconds, in the root of a clean checkout
git add -A && git commit -m "Write messages with string interpolation"
blood check
```

It prints what it doesn't change:

- `FILE CALL REASON` in the list of `messages.py`: no rule covers the call. `messages_hand.py` does most of them.
- `NOT FOUND`, `NO FILE`, `FN`, `LEFT OUT`: an edit by hand whose place is gone. Fine if somebody rewrote the place.

Then this must only show the calls in `compiler/display`, `kmeta`, `driver_test_` and `constintrinsic_test_`:

```
grep -rnE "display\.(format|failure|join)|errorf\(|warnf\(|text\.Writer|Fatalf\(|Errorf\(" compiler
```

## What to write now

- `c.report(at, "NAME", "text ${name.to_str()}")` for an error, `c.warning(at, "NAME", "text")`, `c.unsupported(at, "feature", "text")`.
- `${c.shown(type)}` for a Kotlin type in an error of the checker: builder inference may name it later.
- `c.refuse(at, problem.error(), [value, ...])` for an error of a table in `checks` with `%s` in it. The values are `str`.
- `failures.about("reading $path", error)` and `failures.extended(error, " in $path")` for an error with a cause.
- In tests `t.report().error("...")`, `fatal`, `note` and `skip`, and `harness.text_of(error)`, `harness.listed(texts)`.

## A branch from before

Merge main as it was just before the scripts, run the scripts there too, commit, then
`git merge -s ours <the commit on main with the scripts>`. `git diff main --stat` must only show your own changes.
