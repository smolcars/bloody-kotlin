# Maintaining the compiler in Blood

Start with the [build instructions](../README.md#build-the-compiler).
The only compiler sources are [compiler](../compiler) and [rt](../rt).
There is no regeneration step. The old [translator, patches and Go test
workflow](https://github.com/smolcars/bloody-kotlin/tree/bfdb101) remain in
history for comparison.

## Where to edit

| Area | Source |
| --- | --- |
| Command line and compile requests | [cmd/kc](../compiler/cmd/kc), [options](../compiler/options) and [driver](../compiler/driver) |
| Syntax, types, checking and lowering | [syntax](../compiler/syntax), [types](../compiler/types), [check](../compiler/check) and [lower](../compiler/lower) |
| JVM output | [codegen](../compiler/codegen), [classfile](../compiler/classfile) and [inline](../compiler/inline), which copies inline function bodies into their callers |
| Libraries on the class path | [classpath](../compiler/classpath) indexes JARs and the JDK. [kmeta](../compiler/kmeta) reads and writes Kotlin metadata. [javasrc](../compiler/javasrc) reads Java source files. |
| Language settings | [langfeat](../compiler/langfeat) lists language features and their versions. [mavenver](../compiler/mavenver) orders Maven versions. |
| Analysis for tools | [analysis](../compiler/analysis), its [Kotlin API](../compiler/analysis/ka) and [syntax trees](../compiler/psi). [kaops](../compiler/kaops) serves them through the binary interface in [kcabi](../compiler/kcabi). |
| Numeric literals and diagnostics | [numeric](../compiler/numeric) parses and prints both JVM float widths and reports conversion errors. [numbers](../rt/numbers) handles integer bounds, separators, JVM math and diagnostic positions. |
| Formatting | [display](../compiler/display) formats arguments and keeps the causes of wrapped errors. [quoted](../rt/quoted) shares printable ranges between diagnostics and test fixtures. |
| Value-class method names | [types](../compiler/types/value.blood) assembles the mangling input. [Binary keys](../rt/binary/keys.blood) encode the five-byte digest prefix. |
| Unicode and text I/O | [text](../compiler/text) owns readers and writers. [Unicode](../compiler/text/unicode) defines identifier categories, whitespace, case mapping and simple folding. [Byte operations](../rt/text.blood) work on the runtime string representation. |
| Compiler patterns | [Pattern matching](../rt/pattern) handles fixed compiler and verifier expressions. [Test selection](../compiler/harness/runner.blood) checks literal name filters separately. |
| Byte buffers and input | [byteio](../compiler/byteio) owns buffers and cursors. [Scanning](../rt/scan.blood) and [UTF-8](../rt/utf8.blood) operate on borrowed bytes. |
| Errors and streams | [failures](../compiler/failures) owns messages, joined errors and typed lookup. [streams](../compiler/streams) owns buffered I/O, line scanning and bounded reads from borrowed sources. |
| Files | [Directory walks](../compiler/files/walk.blood) take borrowed visitors. A callback receives the path, entry and error directly. [Directory copies](../compiler/files/copy.blood) and [file information](../compiler/files/info.blood) share the same entry and errors. |
| Time and cancellation | [Clock values](../rt/clock) keep calendar and elapsed time separate. [Durations](../rt/duration) read and print intervals. [Timers and cancellation tokens](../compiler/schedule) govern deadlines and child processes. |
| Shared state | [Locks and atomic cells](../rt/shared) refer to state in the traced heap. [Worker groups and caches](../compiler/parallel) coordinate publication, reuse and cleanup on panic. |
| Host integration | [Paths](../rt/paths), [descriptors](../compiler/host/descriptors.blood), [environment snapshots](../compiler/host/environment.blood) and [child processes](../compiler/host/process.blood) |
| Classpath archives | [ZIP and DEFLATE](../compiler/archive) read JARs and JDK images using [binary operations](../rt/binary). |
| Server protocol | [protocol](../compiler/protocol) reads and writes JSON lines. The verifier owns [analysis record encoding](../compiler/analysis/records_test_.blood). |
| Values of a type known only while running | [inspect](../compiler/inspect) reads the shared type tables. Tree copies, syntax comparison, printing and the tests use it. |
| Cache keys and profiles | [fingerprint](../compiler/fingerprint) digests cache keys and incremental signatures. [profile](../compiler/profile) writes CPU and memory profiles. |
| Shared tables | [typeid](../compiler/typeid) names the type tags. [gen](../compiler/gen) holds startup data and maps callback numbers and interface methods to functions. [lit](../compiler/lit) locates string literals. [anon](../compiler/anon) declares unnamed struct types. |
| Memory and host operations | [rt](../rt) implements handles, roots, goroutines, strings, maps and slices. |
| Package tests and Kotlin harness | Tests live beside the package they exercise. [cmd/unittest](../compiler/cmd/unittest) selects a package. The [runner](../compiler/harness) executes it. [bench/conformance](../compiler/bench/conformance) runs Kotlin test data. |

The [builder](../tools/build_blood.py) copies the workspace to a fresh
directory. Only [the entry point](../compiler/entry.blood) changes for the
[verification target](../tools/verification/entry.blood). The CLI initializes
production packages. The test executable can also initialize test code.
Both builds include shared static data and dispatch tables. Source paths,
file contents, Blood version, build script, entry point, Gradle hook and
executable are covered by the build records in `bin` under the work folder.
The checks reject a stale executable. Rebuild both after a compiler edit.

The `Go:` comments and trace labels give the original locations. Callback
numbers restart for each signature, so the same number means different
functions in different dispatchers. Removing a type, literal or callback
leaves a gap and the numbers and offsets of the rest stay the same. The
[type table](../compiler/gen/data.blood) describes each layout. Keep
both in step when changing a type. To find code without callers, run
`blood show --callers` and start from both entry points. A function
used only by the tests looks unused from the CLI.
A function can allocate or call other code while holding references, so
preserve its stack roots and deferred cleanup. The [runtime notes](TRANSLATION.md)
explain the memory model. The app and conformance checks still use a
new compiler process for each compile. Test the long-running server
separately with the [Phase 4 workload](NATIVE.md#server-checks).

For a new Kotlin bug, reduce it to a small input and establish the expected
diagnostic or JVM behavior with JetBrains 2.5.0. Write a failing CLI regression in
`tools/test_*.py` that runs the built executable in a temporary directory.
Run it again after the fix. Keep new cases outside `tests/fixtures`. The
driver discovers those files automatically and the comparison requires
the exact frozen inventory. Adding a package function alone would also
leave it out of the [named case registry](../compiler/harness/cases.blood).
The registry selects entries for a package and maps each case to a direct
call. The verifier owns the root report and shard counter. Child reports
share the session, keep their own cleanup stacks and run on workers.
Nested callbacks and fuzz signatures still use the shared dispatch tables.

## Verification

Use the [pinned versions](PLAN.md#inputs) and a case-sensitive work
filesystem. Set `JAVA_HOME` to a JDK 21 with sources and `KOTLIN_HOME` to
the [Kotlin 2.5.0 distribution](BASELINES.md). Put both `bin` directories
on `PATH`. Keep a private home, temporary files, JVM and tool caches on
the external volume. Kotlin fixture classes with names differing only in
case must remain distinct. The test runner sets the kotlinc fixture cache
beside the temporary directory. It uses the work folder's `home` for tests.

The driver tests need these classpaths. Paths in each list use the host
path separator. The tests also look in the private home's Gradle cache.

| Variable | JARs |
| --- | --- |
| `KC_SERIALIZATION_CP` | kotlinx.serialization core and JSON for JVM 1.9.0 |
| `KC_COMPOSE_CP` | The classes JARs from runtime-android and runtime-annotation-android 1.9.2, collection-jvm 1.5.0 and kotlinx-coroutines-core-jvm 1.8.1 |
| `KC_METRO_CP` and `KC_METRO_PLUGIN` | Metro runtime-jvm and compiler 1.6.0 respectively |
| `KC_METRO_INTEROP_CP` | javax.inject 1, jakarta.inject-api 2.0.1, Dagger 2.57 and Metro 1.6.0 interop-javax, interop-jakarta and interop-dagger |
| `KC_ANVIL_JAR` | Anvil annotations 2.5.1 |

Run the following from the repository root after building the CLI. Set
`KOTLIN_SOURCE` to a clean JetBrains Kotlin checkout at the pinned commit
on case-sensitive storage. The test data must be present. No Kotlin
compiler build from that checkout is needed.

```sh
set -eu
export PYTHONDONTWRITEBYTECODE=1
blood test
blood check
python3 -m unittest discover -s tools
python3 -m unittest discover -s tools/apps
python3 tools/build_blood.py --tests
python3 tools/compare_packages.py
python3 tools/compare_kotlin.py "${KOTLIN_SOURCE:?}"
```

Run `blood lint` separately and inspect all warnings. To focus on a
package, use a command such as `python3 tools/compare_packages.py cmd/kc`.
Run `python3 tools/compare_packages.py filetree` to check directory
traversal, wildcard expansion, links, copies, file handles, environment
snapshots, JVM child processes, ZIP and zlib streams and JSON messages.
The full run includes these tests in addition to the 23 original packages.
It also tests
interop, sharding and rejection of collection
through an unrooted caller. A missing dependency that causes another
skip fails the comparison. The [frozen results](../tests/baseline)
preserve each package outcome and all eight Kotlin reports from
[Gate 2](GATE2.md#compiler-checks). The reports contain known differences
from JetBrains. See the [app instructions](APPS.md) for the fallback,
generator and Android tests. Leave the two held-out trials closed.

### Optional analysis dumps

The normal inventory has two `TestDumpFacts` skips when `KC_FACTS_DUMP`
is unset. Run them separately to exercise the [project generator](../compiler/analysis/project_test_.blood).
It fills the original Kotlin templates with 200 numbered files and a
checksum program. The two dumps use different analysis APIs. Both used
to invoke `go run` for this input.

Use a private copy of the fixtures. Keep `KC_RETAIN_N` unset for the
standard size and allow about 1 GiB of temporary output.

```sh
set -eu
work=${BLOODY_KOTLIN_WORK:?}
out=$(mktemp -d "${TMPDIR:?}/facts.XXXXXXXX")
cp -R tests/fixtures "$out/fixtures"
mkdir -p "$out/fixtures/analysis/ka" "$out/analysis"
for pkg in analysis analysis/ka
do
  (
    cd "$out/fixtures/$pkg"
    export TEST_PACKAGE="$pkg" KC_FACTS_DUMP="$out/$pkg-out"
    "$work/bin/verify-kotlin" TestDumpFacts >"$out/$pkg.log"
    grep -qx -- '--- PASS: TestDumpFacts' "$out/$pkg.log"
  )
done
```

Both tests passed in the sandbox without Go. The six nonempty outputs
included the full set of 201 source names in each generated project.
Neither run substitutes for the frozen package comparison.

## Independence results

The migration used Blood 0.0.22 and Kotlin 2.5.0 on Apple Silicon.
The build started from the files in Git and an empty work folder.
A restricted search path excluded Go. A process sandbox also denied
access to the old checkout, tools and Go execution during both native
builds and the compiler suites. The host still has Go installed.
The example in the README printed `OK` under full JVM verification. The staged and
committed source fingerprints matched for both targets.

| Local check | Wall seconds | Peak MiB | Result |
| --- | ---: | ---: | --- |
| Native compiler | 94.43 | 6,791 | Reports Kotlin 2.5.0 |
| Verification executable | 104.02 | 6,732 | Exposes the compiler package tests |
| Package and compatibility tests | 244.08 | 1,707 | 5,730 passes and the same 489 skips across 23 packages, 22 interop passes and four sharding passes |
| Box and diagnostics | 240.20 | 1,551 | All eight reports matched byte for byte |

Measurements are single local runs. Peak memory is the largest sum of
process-tree RSS sampled at 350 ms intervals, including shared pages.
The combined export increases build memory and executable size. The new
CLI occupied 39,928,202 bytes. No speedup is claimed.

In a disposable copy of the first combined build, changing only `printVersion` in
[cmd/kc/main.blood](../compiler/cmd/kc/main.blood) made the CLI print
a different prefix. The existing `TestPrintVersion` reported that exact
prefix and failed. The original CLI and test still passed. The test
expectation was unchanged.

The Kotlin report covers 7,329 box passes, 411 box skips, 5,181 accepted
valid inputs, 5,719 rejected invalid inputs and 708 diagnostics skips.
The comparison includes 37,902 diagnostic marks and every detailed
warning and error report. It preserves the [known differences](BASELINES.md#jetbrains-test-data).
All 18 runtime tests, Blood check and 42 Python checks passed. Blood lint
reported 762 unused locals and four sleeps in tests. Those warnings remain.
An early sandbox rule also blocked the temporary shell server used by
`TestKcPool` because its name is `kc`. After limiting that block to the
archived compiler and retaining the Go execution ban, all 29 conformance
harness tests passed.

| Artifact | SHA-256 |
| --- | --- |
| Compiler | `c84256addc391d18d54d3bf736c368b75dbe8f09c3adb22a1540b54324b5ffc2` |
| Verification executable | `9b52266586ec1e23195b11d70d1f6c682ab0cf4b5abc2db7fdc9690ee1808758` |
| Compiler sources | `912996afa5a1581d8f545bc7a0f40ca4017f05d24423a5fe2aa95977fe64e871` |
| Verification sources | `fb2819b089067fcb0ab432f9ad65f24f0a1719faa5083c7e60f157f817fcd5a1` |

## Android results

We ran the [pinned debug variants](apps.tsv) with fresh Kotlin class
outputs, the usual code generators and the same compiler that passed
conformance. The sandbox denied Go execution. Every Kotlin task had
a matching successful invocation from that binary. The [Gradle checks](APPS.md#run)
also rejected a successful build that had fallen back to kotlinc twice,
stale classes, active KSP processor options and active Redacted masking.

The table counts Kotlin compile tasks and source inputs. Files compiled
for multiple targets count each time. Times and memory cover the entire
local Gradle invocation including packaging and unit tests. Each row
reflects a single run.

| App | Kotlin tasks | Inputs | Pass | Skip | Fail | Seconds | MiB | Android 16 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | --- |
| noah | 2 | 661 | 4,504 | 0 | 0 | 65.00 | 5,257 | Wallet welcome |
| Mihon | 20 | 1,323 | 151 | 0 | 0 | 51.23 | 4,574 | Theme setup |
| Wikipedia | 4 | 1,100 | 514 | 0 | 0 | 99.39 | 5,003 | Onboarding |
| LibreTube | 2 | 504 | 9 | 0 | 0 | 31.21 | 3,832 | Sync setup |
| Tasks | 18 | 2,507 | 4,757 | 3 | 2 | 164.61 | 5,640 | Account setup |
| Fossify Gallery | 1 | 121 | 0 | 0 | 0 | 25.31 | 3,739 | Permission prompt |
| Now in Android | 49 | 268 | 170 | 0 | 3 | 98.97 | 4,603 | Topic picker |
| Element X | 371 | 4,781 | 5,031 | 16 | 0 | 597.37 | 6,957 | Sign-in options |
| Blixt Wallet | 19 | 789 | 8 | 0 | 0 | 168.90 | 6,989 | Regtest peer prompt |

All 486 compilations, 12,054 file inputs, 207 unit-test tasks and
15,168 individual test outcomes matched the previous run. We verified
17 APK outputs including splits and checked the installed APK against
its own build report. We opened one APK per app, selecting ARM64 for
split builds. Each displayed its first screen with an empty startup
crash log. We did not proceed through setup or exercise later screens.

There were 15,144 passes and the same 19 skips and five failures as
JetBrains Kotlin 2.5.0. The two [Tasks](BASELINES.md#tasks) timestamp
assertions matched the reference exceptions and messages. All three
[Now in Android](BASELINES.md#now-in-android) images matched the original
failure images byte for byte. Gallery has no local unit tests.

Wikipedia used its explicit main activity. Blixt initially stopped
during React Native project discovery because the isolated path lacked
`bunx`. Supplying that existing executable let Gradle find the linked
modules. We reinstalled only the regtest test APK through ADB after the
device helper reported a session conflict. The app reached the peer
prompt. No wallet was created. We left the two one-time held-out trials closed.

The comparison checks behavior and split names. APK bytes can vary
between builds. For example, Mihon's APK hashes changed. Its debug build
includes the current time in `BUILD_TIME`. The other eight apps had the
same APK hashes as Gate 2, including Blixt Wallet.

## Review

Claude Opus 5.6 and Gemini 4 Neon reviewed the migration on high.
Both approved the first version with minor findings. We followed up on
the optional dump dependency and reviewed the revised code separately.

| Finding | Decision |
| --- | --- |
| A-1 | Documented a place for new CLI regressions outside the frozen fixture inventory. |
| A-2, G-2 | Restricted parser test flags to the verification executable. Other shared package data still initializes in both builds. |
| A-3, G-1 | Used a NUL after each source path in the digest and rebuilt both executables. |
| A-4 | Replaced references to retired translator files with the runtime rules or current source locations. |
| G-3 | Deferred hashing the helper that computes the build record itself. Changes to the resolved sources or hook already invalidate the record. A change confined to environment setup in that helper requires a manual rebuild. |
| G-4 | Corrected the Gradle comment. The ignored plugin list defaults to empty. |
| A-5, G-5 | Deferred remaining historical wording in runtime comments to future edits of those files. The source guide identifies the current owners of the layout and tables. |
| G-6 | No change to the optional generator's GC guards. Both callers already protect the full call and the generator cannot collect. Recheck that guarantee before adding callers. |

Both reviewers approved the revised implementation at `7a0efff`.
They reviewed the source. The local runs above establish the results.

Verification ran locally and consumed zero CI runner minutes. The
repository had no CI workflow to migrate. Linux and Windows remain
unchecked. Native refactoring and performance work remain separate.
