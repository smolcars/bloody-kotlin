# Local kc patches

These changes to the [pinned Apache-2.0 compiler](../NOTICE.md) are
candidates for upstream discussion. Keep them local. Run
`python3 tools/apps/build_go.py` to apply the numbered series in filename
order to a separate checkout. The directory name records the expected
Git tree. Run the checks below from that directory with the
[compiler test prerequisites](../docs/BASELINES.md) available.

## 0001 · Delegated Compose properties

A temporary getter used to select bridges lacked the Compose parameters.
The resulting extra zero-argument getter could call itself. Carry over the
Compose calling convention. Check the existing delegated property and
a second property against JetBrains' JVM signatures on case-sensitive
storage with `go test -count=1 ./internal/driver -run '^TestCompose$'`.

## 0002 · Serialization of collections and literal names

The serializer for a declared `Collection<T>` needs that type at generated
call sites even though it decodes to a list. Escape dollar signs in serial
names when generating Kotlin. Check set input, missing and null fields,
generic elements and JSON round trips with
`go test -count=1 ./internal/driver -run '^TestSerialization$'`.

## 0003 and 0005 · Numbered inline scopes

Forward `-Xuse-inline-scopes-numbers` to the JVM backend and assign scope
numbers after local variable ranges are known. Replace dependency scope
numbers when inlining across modules. Compare the JVM local variable
tables with the reference for nested calls and both kinds of dependency
with `go test -count=1 ./internal/driver -run '^(TestNumberedInlineScopes|TestNumberedInlineLibrary|TestSMAP)$'`.

## 0004 · Metro plugin order

Forward repeated `-Xcompiler-plugin-order` arguments. Accept the two
orders the driver implements, Metro before Compose or serialization.
Reject other orders. Run `go test -count=1 ./cmd/kc -run '^TestOptionFlags$'`.
