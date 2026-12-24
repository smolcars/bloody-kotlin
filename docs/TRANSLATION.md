# Translating kc

This report describes the original port. Use [the archived checkout](https://github.com/smolcars/bloody-kotlin/tree/bfdb101)
for the old tooling and the [independence guide](INDEPENDENCE.md) for current builds.

Use the [pinned tools](PLAN.md#inputs), a mounted external work folder
and the same clean source and environment as the [Go build](GO.md).
Set the tool caches, home and temporary directories under
`BLOODY_KOTLIN_WORK` before running Blood. Keep each generated workspace
there. Python 3.9 or later is required.

The [translator](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/tools/go2blood) and [runtime](../rt) start at the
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
The Phase 2b reference is `$BLOODY_KOTLIN_WORK/logs/go-check-0040.jsonl`.
The older Gate 1 run predates the two inline regressions. Generate a
fresh reference after changing the Go patches.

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

## Explicit collection

Four compiler tests use Go's explicit garbage collection to check object
lifetimes. The driver warms the class path, measures live allocations,
compiles another eight times and checks for growth over 4 MiB. The
analysis packages use weak references to detect retained syntax and
symbols. Counting resident pages or treating a weak pointer as an
ordinary reference gives the wrong answers on both checks.

A function containing a call to `runtime.GC`, including a call inside a
function literal, starts a traced scope. Its locals have addressable root
slots. Expression results use a separate linked list of temporary roots.
A statement saves the head and restores it when done. This keeps a
range operand alive across iterations and an earlier call argument alive
while a later one collects. The function restores the previous head on
return. An intervening translated function without root slots makes
nested collection unsafe, so the runtime stops with a diagnostic. The
guard includes library frames omitted from stack traces and is emitted
only for programs that reach `runtime.GC`.

New objects go in a separate non-moving arena. A collection waits
for workers to be idle or at known safe waits, then traces roots, changed
words in older storage and the objects they reach. Typed allocations
carry a layout so numeric fields such as ZIP checksums cannot keep
unrelated objects alive. Untyped storage is scanned conservatively.
The runtime follows both aligned and interior pointers. It clears dead
weak tokens before recycling blocks. A later allocation at the same
address gets a new identity.

`HeapAlloc` in a scope counts the original heap reservation in use at
entry plus live Go blocks rounded to their allocation sizes. Worker and
frame storage acquired during the scope stays outside this count. Use
external measurements for resident memory. The boundary tests retain a
6 MiB buffer and release it to check both directions. Other fixtures
cover cycles, global roots, maps, weak identity and interior pointers.

shortcut: the collector supports the explicit collection sites used by
kc. Extend root tracking before allowing arbitrary collection in nested
calls or during concurrent work. Current locals remain roots through the
scope and survivors stay pinned on return. A collecting subtest cannot
overlap a collecting parent on another goroutine. Abandoning a collecting
test through a panic, `SkipNow` or `FailNow` can leave a scope active.
These cases stop subsequent collection. Each top-level compiler test
runs in a new process.

All three analysis tests collect in standalone statements. The driver
collects in a zero-argument heap measurement function. These sites
do not collect during a map literal, an immediate closure call with
captures, a string concatenation or initialization of a named result
captured by a defer. Intermediate storage in those expressions can be
lost if a nested call collects. Condition temporaries can remain live
through an entire branch or loop. Extend lifetime tracking and add
fixtures for those forms before translating new collection sites.

A single invocation uses the bump allocator. Keep server mode off for the
app and conformance checks. Since Phase 4 the server opens a traced scope
before reading requests. The reader, encoder and library cache share a
session root. A temporary root protects the reply during collection, after
the compile returns and before encoding. The server discards that root
after writing the reply. A terminal compiler failure exits without another
collection. See [server checks and limits](NATIVE.md#server-checks).

## All compiler packages

Append the remaining seven packages to the sixteen listed above. For
the full test build, use the release settings and compare without a
package list. This checks every package with tests in the Go run. The
runner checks the translated inventory first. It splits large tests using
the harness's subtest sharding and requires the same parent result in
each shard. Every subtest must occur exactly once across the shards.

```sh
set -eu
set -- "$@" analysis analysis/ka bench/conformance cmd/kc internal/driver internal/kaops psi
ws=$(python3 tools/translate.py "$@")
(cd "$ws" && blood test && blood check)
(cd "$ws" && blood build app.main --release --lto thin -o "$ws/main")
python3 tools/compare_packages.py "$GO_RESULTS" "$ws/main"
```

The comparator prints SHA-256 digests of the test executable, its generated
sources including the escape list, and the reference JSON to standard error.
It checks them again after the run. Keep that record with the complete
Go results and per-package summaries. Delete each
generated workspace once the result has been checked. Run lint separately
as for the small build.

## Standalone compiler

Run `python3 tools/build_blood.py` at the repository root with the same
toolchain as the package tests. It creates two independent workspaces,
regenerates the stack allocation list and every Blood source, and
checks their paths and contents for equality. It compiles the first copy
with `blood build app.main --release --lto thin`, checks the inputs again,
and verifies the version with `-kotlin-version`. Find `bloody-kotlin` and
its JSON build record in the work folder's `bin` directory. No generated
source belongs in the repository.

The first build on the [Gate 1 source tree](GO.md) took 85.25 seconds
including both translations. Peak sampled process-tree RSS was 6,260 MiB.
The local executable had SHA-256
`17b5655d6ebdf18d8bf35fdfb2ad318cafdc0863d9114504c0a11ffcd4f526d6`.
The generated source and escape list digest was
`b1aa106be32057798a1e5f7df770fd1ce076859a2fb099af34f6ca9c2a11ca0b`.
The source check compares two generations on the same host. Executables
can differ across toolchains and hosts.

## Kotlin conformance

Use the Kotlin 2.5.0 sparse checkout and the eight TSV files from the
[Go comparison](GO.md#reproduction). Set `KOTLIN_HOME` to the Kotlin
distribution and `TMPDIR` to a case-sensitive scratch directory in the
work folder. Supply JDK 21 on `PATH` and the same JVM settings as the
Go run. Keep raw logs private.

```sh
python3 tools/compare_kotlin.py "$TMPDIR/kc-kotlin-tests" "$reports"
```

This verifies both installed compilers against their build records, builds
the harness from the patched tree and checks the pinned test checkout and
reference inventory. Four workers run the Go compiler with its usual
server mode, then run the Blood executable in fresh processes with
`-serve=false`. Both use absolute executable paths and leave `-kotlinc`
unset. Two JVMs execute box tests. The output directory contains a separate
build record and reports for each compiler. The fresh Go reports must
match the earlier reference. All eight fresh Blood reports must match the
fresh Go results byte for byte. Both compiler identities are checked again
after the run. This covers each case's classification and detail, diagnostic
marks, missed errors and warnings, misnamed errors, and unexpected errors
and warnings. Use `python3 tools/test_compare_kotlin.py` to check missing
reports, changed contents, missing cases and duplicate paths.

### Inline return regression

The first standalone compiler ran a value class and lambda example
under full JVM verification. It printed `sum=30` just like Go and
kotlinc. All three rejected the invalid companion example, which
returned a String from an Int function. On the full Kotlin run, all
seven diagnostics reports matched, but one box case failed during
code generation. The driver tests alone did not expose it.

In `controlStructures/tryCatchInExpressions/unmatchedInlineMarkers.kt`,
a call inside a copied lambda replaced a suspended inline function's
return label. The next return tried to jump back into unreachable
code. Nesting the calls more deeply exposed the same bug in Go.
[Patch 0040](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches/README.md#0040--inline-returns-after-a-lambda)
preserves the caller's stack across both direct and forwarded calls.
Its Git tree is `b32eaca6ac89ed029d9097299beb8ba26e86aca7`.
Repeat the Go suite and comparison on this tree. The two new tests
bring the Go reference to 5,652 passes and 489 skips.

The first executable built from patch 0040 had SHA-256
`af76f4a070b7cca03cc489d485786677698a844c08b2cd6829fdd8282eaa604f`.
Both regenerated source sets had digest
`33201bd32b3b7a567b993438c448b2ad766a1f3c0f4a686819fb36f8217b0d5f`.
The build took 85.84 seconds and peaked at 6,119 MiB. Go and Blood both
returned `OK` on the previously failing example under JVM verification.
The first Blood conformance run on this patch took 185.68 seconds and peaked at 1,221
MiB of sampled process-tree RSS. These times cover different work and
are separate from compiler performance measurements.

| Kotlin 2.5.0 suite | Outcomes identical to Go | Existing skips |
| --- | --- | ---: |
| Box | 7,329 passed | 411 |
| Diagnostics | 5,181 valid accepted and 5,719 invalid rejected | 708 |

All eight reports matched the patched Go reports byte for byte. This
preserves the [known diagnostic differences](BASELINES.md#jetbrains-test-data)
from JetBrains. It does not establish full Kotlin language conformance.

### After the Phase 2b review fixes

The standalone rebuild took 79.15 seconds with 6,117 MiB peak sampled
process-tree RSS. Its two independent generations matched. The fresh
comparison of both compilers took 229.27 seconds with 1,735 MiB peak
sampled RSS. Go first reproduced all eight prior reports on the same
patched tree. Blood then matched the fresh Go reports byte for byte.
The local records include these SHA-256 digests.

| Input | Digest |
| --- | --- |
| Go executable | `4885be13046ca4b0f2f39280331a5cedcddefc3bb75a3b95927ad96b77092596` |
| Blood executable | `3c6a4d810ce833354288f11812bb9e1fafa8966ebf361c59ffc2ecfc7761d418` |
| Compiler generation | `33201bd32b3b7a567b993438c448b2ad766a1f3c0f4a686819fb36f8217b0d5f` |
| Go package results | `933dd8967206fc9005fbff1a0c0f47409a59ba412a2e735c6dc6f8d58d0196c0` |
| Blood package test executable | `e0adf93dd6378b15fa675a9188531e049dbf47d3b36d09bead7e4a039644a751` |
| Package test generation | `691c269a10172ac0802e4a5deefc1e5bc15ea586481b597f57ac415cbf6fda27` |

The final release test build took 95.64 seconds with 6,841 MiB peak
sampled RSS. After the collector, map and test sharding fixes, Blood
matched Go on all 23 packages, including every subtest, with 5,652
passes and 489 existing skips. All 18 runtime tests passed. Blood
check passed. Lint reported 693 unused generated locals and four sleeps
in tests.
