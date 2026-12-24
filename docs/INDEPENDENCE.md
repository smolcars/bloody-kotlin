# Maintaining the compiler in Blood

Start with the [build instructions](../README.md#build-the-compiler).
The only compiler sources are [compiler](../compiler) and [rt](../rt).
There is no regeneration step. The old [translator, patches and Go test
workflow](https://github.com/smolcars/bloody-kotlin/tree/bfdb101) remain in
history for comparison.

## Where to edit

| Area | Source |
| --- | --- |
| Command line and compile requests | [cmd/kc](../compiler/cmd/kc) and [driver](../compiler/driver) |
| Syntax, types, checking and lowering | [syntax](../compiler/syntax), [types](../compiler/types), [check](../compiler/check) and [lower](../compiler/lower) |
| JVM output | [codegen](../compiler/codegen) and [classfile](../compiler/classfile) |
| Library compatibility | [go](../compiler/go) contains Blood implementations of the library functions the compiler uses. |
| Memory and host operations | [rt](../rt) implements handles, roots, goroutines, strings, maps and slices. |
| Package tests and Kotlin harness | Tests live beside the package they exercise. [cmd/unittest](../compiler/cmd/unittest) runs them. [bench/conformance](../compiler/bench/conformance) runs Kotlin test data. |

The [builder](../tools/build_blood.py) copies the workspace to a fresh
directory. Only [the entry point](../compiler/entry.blood) changes for the
[verification target](../tools/verification/entry.blood). The CLI initializes
production packages. The test executable can also initialize test code.
Both builds include shared static data and dispatch tables. Source paths,
file contents, Blood version, build script, entry point, Gradle hook and
executable are covered by the build records in `bin` under the work folder.
The checks reject a stale executable. Rebuild both after a compiler edit.

The final export combined the command line, all tests and the conformance
tool. The two independent exports matched. The `Go:` comments and trace
labels give the original locations. Names under `typeid` refer to shared
type tags. The tables in `gen` and `lit` encode method dispatch, initialization
data, literals and offsets. Preserve the layout when changing types.
A function can allocate or call other code while holding references, so
preserve its stack roots and deferred cleanup. The [runtime notes](TRANSLATION.md)
explain the memory model. Use a new compiler process for each compile.
The runtime still retains memory across server requests.

For a new Kotlin bug, reduce it to a small input and establish the expected
diagnostic or JVM behavior with JetBrains 2.5.0. Write a failing CLI regression in
`tools/test_*.py` that runs the built executable in a temporary directory.
Run it again after the fix. Keep new cases outside `tests/fixtures`. The
driver discovers those files automatically and the comparison requires
the exact frozen inventory. Adding a package function alone would also
leave it out of the static test dispatch table.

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
The full run also tests interop, sharding and rejection of collection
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
builds and the compiler suites. The host itself still has Go installed. The example in
the README printed `OK` under full JVM verification. The staged and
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
