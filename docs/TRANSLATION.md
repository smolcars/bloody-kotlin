# Translating kc

Use the [pinned tools](PLAN.md#inputs), a mounted external work folder
and the same clean source and environment as the [Go build](GO.md).
Set the tool caches, home and temporary directories under
`BLOODY_KOTLIN_WORK` before running Blood. Keep each generated workspace
there. Python 3.9 or later is required.

The [translator](../tools/go2blood) and [runtime](../rt) start at the
bloody-tsc revision in the plan. Only standard library overlays are needed.
[The design at that revision](https://github.com/smolcars/bloody-tsc/blob/c59089960f0240dcc98a32bc10d7ecee98e83ffc/docs/DESIGN.md)
explains the heap, stack frames and type layout. Most pointers in the Go heap use 32-bit handles in
units of eight bytes. Some point inside a string or a packed slice at a
different offset. The top 2^24 handle values index an atomic table of
these addresses in the last 128 MiB of the reserved heap. Claims use
compare and swap. Equal addresses receive equal handles across threads.
The table never evicts an entry and the runtime stops if it fills up.

## Check packages

Run from the repository root. Set `GO_RESULTS` to the complete JSON lines
from `go test -count=1 -json -timeout 30m ./...` on the same patched tree.
The Gate 1 reference is `$BLOODY_KOTLIN_WORK/logs/go-check-0039.jsonl`.

```sh
set -eu
set -- internal/intbits internal/jvmstring internal/cmap
ws=$(python3 tools/translate.py "$@")
(cd "$ws" && blood test && blood check)
(cd "$ws" && blood build app.main --opt 0 -o "$ws/main")
python3 tools/compare_packages.py "$GO_RESULTS" "$ws/main" "$@"
```

Run `(cd "$ws" && blood lint)` separately and inspect the warnings. It exits
nonzero on the initial three-package build with 62 unused generated locals
and four sleeps in runtime tests. The runtime tests, check, binary build
and six translated tests all passed. Two translations produced identical
generated sources and escape records.

Each invocation writes a fresh directory. The translator uses the Go
compiler's escape diagnostics with inlining disabled, the pure Go build
tags and the same library source selection as go2blood. It refuses an
existing output directory. Unsupported translations fail before generation
is published. No tests can be excluded by name during translation. The
comparison checks starts, exits, skips, subtest names and outcomes.
Run `python3 tools/test_compare_packages.py` for its negative cases and
`(cd tools/go2blood && go test .)` for translator checks. Run
`python3 tools/test_translation.py` to build and run a fresh Go and Blood
fixture for reflection, byte and slice pointers, file offsets, call frames
and recovery across threads. The runner defaults to the work folder's
temporary directory and accepts a nested case-sensitive test volume.

Omit the package list to translate the compiler entry point. The library source
selection favors pure Go. A build tag supplies the host architecture
constant that Go code needs at compile time. Generate on the same
architecture that will run the Blood binary. Map keys include the
four-element arrays kc uses for type unions. The name mangler uses Blood's
standard MD5 function on the original bytes. The Go test compares its
output with the names kotlinc assigns to value classes.

For the larger test packages, use the same case-sensitive temporary
storage, JDK, libraries and tools as the Go suite. Pass JVM properties
as command arguments. The JVM prints environment options to standard
error, which some tests compare. Test binaries run in the original
package directories to locate their fixtures.

## Compiler packages

Use the commands above with this package list. The first complete run
matched Go on 3,078 passes and 33 skips. The skips are the same 31
lowering corpus exclusions and two opt-in metadata dumps. The tests
include 851 checker results, 237 parser results, JVM name mangling and
bytecode verification. Two generations produced identical sources.
Blood passed 17 runtime tests and the workspace check. Lint reported
540 unused generated locals and four sleeps in runtime tests.

```sh
set -- internal/intbits internal/jvmstring internal/cmap internal/syntax \
    internal/langfeat internal/types internal/classfile internal/classpath \
    internal/check internal/codegen internal/lower internal/inline \
    internal/javasrc internal/kcabi internal/kcabi/wire internal/kmeta
```

The file overlay serializes positioned reads and writes while it moves
and restores a file's cursor. This includes seekable descriptors wrapped
with NewFile. Pipes can still block without holding the cursor lock.
Reflection allows exported fields of an
unexported embedded struct and uses the same handles as direct pointer
operations. The runtime records kc function and closure names and their
Go definition locations. Each goroutine has a logical ID for the checker's
reentrant inference lock. A recovery helper runs on a different thread
but shares that ID and the waiting caller's frames. PrintStack writes
the trace to standard error.

shortcut: stack traces include the current goroutine's translated kc frames
only, extend them if kc needs Go library frames or all goroutines.

The compiler command, driver, conformance harness, analysis, analysis/ka,
kaops and psi test packages are part of the full suite in phase 2b.
