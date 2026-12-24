# Gate 2 verification

This report describes the original port. Use [the archived checkout](https://github.com/smolcars/bloody-kotlin/tree/bfdb101)
for the old tooling and the [independence guide](INDEPENDENCE.md) for current builds.

**Gate 2 passed.** The Blood compiler built all nine debug apps with no
fallback or unit-test regressions. All nine opened on Android 16.
These results cover patch 0082 and Blood 0.0.22. All checks ran
locally, using zero CI runner minutes.

## App results

The [app matrix](apps.tsv) pins one debug variant per checkout. The
[runner](APPS.md) kept each project's generators, including KSP, and
used the same [compatibility changes](APPS.md#adjustments-applied-equally)
on both sides. The scope includes Android and JVM production, generated
and test Kotlin. Build logic and precompiled libraries stayed with Gradle.
No release, desktop, iOS or instrumented tests ran.

The audit matched each compiler invocation to fresh class output, the
expected Kotlin sources, and the same Blood binary. It found 486 Kotlin
compilations with 12,054 inputs, counted once per compilation. Gradle
produced 17 APKs and ran 207 unit-test tasks including empty ones.
All 15,168 individual test outcomes matched JetBrains Kotlin 2.5.0.
Of these, 15,144 passed, 19 were skipped and five failed on both.

Run time includes Gradle, generators, compilation, packaging, tests and
the audit. Memory is the highest observed sum of process-tree RSS, sampled
every 350 ms. It can count shared pages more than once or miss short peaks.
Each row is one local build. The compiler-only benchmark below uses repeated
warm requests instead.

| App | Kotlin tasks | Inputs | Pass | Skip | Fail | Seconds | MiB | Android 16 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | --- |
| noah | 2 | 661 | 4,504 | 0 | 0 | 65.45 | 5,793 | Wallet welcome |
| Mihon | 20 | 1,323 | 151 | 0 | 0 | 49.56 | 4,371 | Theme setup |
| Wikipedia | 4 | 1,100 | 514 | 0 | 0 | 98.40 | 5,484 | Onboarding |
| LibreTube | 2 | 504 | 9 | 0 | 0 | 30.95 | 3,712 | Sync setup |
| Tasks | 18 | 2,507 | 4,757 | 3 | 2 | 165.92 | 5,953 | Account setup |
| Fossify Gallery | 1 | 121 | 0 | 0 | 0 | 24.45 | 4,044 | Folders and permission prompt |
| Now in Android | 49 | 268 | 170 | 0 | 3 | 124.12 | 4,435 | Topic picker |
| Element X | 371 | 4,781 | 5,031 | 16 | 0 | 492.93 | 8,362 | Sign-in options |
| Blixt Wallet | 19 | 789 | 8 | 0 | 0 | 151.74 | 7,517 | Regtest peer prompt |

The two [Tasks failures](BASELINES.md#tasks) were the JVM and Android
copies of the same timestamp assertion. Both exception types and messages
matched. The three [Now in Android failures](BASELINES.md#now-in-android)
produced byte-identical PNGs on both compilers. The 19 ignored tests came
from Tasks and [Element X](BASELINES.md#element-x). Gallery has no unit tests.

For each app we checked the selected APK's SHA-256 against its build
report, installed it, checked the first screen and read the Android
crash log. We used ARM64 when the build produced splits. All nine
startup crash logs were empty. This covers startup only.

Wikipedia opened through its explicit main activity. Launching by
package name had failed twice in the device helper.

Blixt Wallet used the [regtest debug variant](APPS.md#blixt-wallet).
The 789 inputs include 772 from linked Android libraries. The runner
removed all 30 linked build directories before each build. KSP generated
both Room implementations again. We verified the JavaScript bundle,
native library and Kotlin coroutine helper in the APK. The six NFC
tests and two hash library tests matched the Gradle XML.

The Go and Blood Blixt APKs matched byte for byte at 0079 and again
at 0082. Installing over an unfinished regtest setup at 0079 skipped
the peer prompt and reported a missing network setting. A clean
installation of that same APK restored the prompt. We also used a clean
install for the final check. No peer was entered and no wallet was created.

For the same Blixt variant, Go took 155.72 s with 6,939 MiB peak RSS.
The [JetBrains reference](BASELINES.md#blixt-wallet) took 172.41 s
with 6,586 MiB. Each compiler ran once on freshly cleared build outputs.
These measurements include React Native packaging, Gradle and tests.

The initial run through patch 0074 had identical unit-test results, yet
Mihon crashed on startup. On recomposition it received a lambda where
it expected a navigation decorator. [Patch 0075](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches/README.md#0075--closures-created-inside-compose-cache-calculations)
preserves the cache entry. The JVM regression checks the wrapper's
identity on repeated frames and a change of key. Mihon then reached
its welcome screen under both Go and Blood.

## Held-out trials

We tried each additional app once after all nine launches, using the
same compiler and strict Gradle hook. Both [JetBrains builds](BASELINES.md#held-out-reference-builds)
had succeeded. Neither Blood trial produced an APK. We made no changes
based on either trial. These results are separate from the gate totals.

| App | Variant | Completed Kotlin tasks | Tests passed | Tests failed | Seconds | MiB |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| Home Assistant | `minimalDebug` | 8 of 15 | 114 | 4 | 76.29 | 4,906 |
| StreetComplete | `debug` | 0 of 3 | 0 | 0 | 27.33 | 3,370 |

**Home Assistant** completed eight compilations covering 57 inputs.
The 355-input `:common:compileDebugKotlin` failed with nine diagnostics.

- Three unresolved references in `EntityDisplay.kt` concerned
  `position`, `fanControls` and `lightControls`.
- Two type mismatches occurred in `WebSocketCoreImpl.kt` and
  `NotificationDeleteReceiver.kt`.
- Four serialization errors involved `List<CameraStreamType>` and
  `NextNamePart?` in response models.

Gradle continued with independent tasks. Four cases in
`CoroutineDaoFunctionsIssueTest` failed. The first reported
`NoSuchFieldError` for `Category$Companion.CORRECTNESS`. Three more
could not initialize the issue class. Only 118 of the 3,695 reference
tests ran.

**StreetComplete** stopped before Kotlin compilation. The Gradle hook
rejected `org.jetbrains.kotlin:kotlin-allopen-compiler-plugin-embeddable`
on `:app:compileAndroidMain`. That task has 1,374 Kotlin inputs. No unit
tests ran. The hook kept fallback and plugin suppression disabled.

## Compiler checks

[Changes 0041 through 0082](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches/README.md) fix Kotlin resolution,
coroutines, JVM code generation and plugin behavior on top of the
[first complete translation](TRANSLATION.md). Build the [pinned inputs](PLAN.md)
using the [Go](GO.md#reproduction) and [Blood](TRANSLATION.md) instructions.
The patched kc Git tree is `d8ce13ccf7e8e145bbb81567aaca642cdddbcabb`.

All 23 packages matched Go by test and subtest. Both runs recorded 5,730
passes and 489 existing skips. The 6,141 outcomes from patch 0040 stayed
unchanged and the 78 added cases passed. See the [skip inventory](BASELINES.md#unmodified-kc).
The eight Metro tests ran. All 18 runtime tests and Blood check passed.
Lint reported 693 unused generated locals and four sleeps in tests.

The standalone build took 101.75 s and peaked at 6,203 MiB. It generated
identical sources twice, including the stack allocation list. The test
executable includes kc's tests and is a separate translation. These
SHA-256 digests identify the local artifacts.

| Artifact | SHA-256 |
| --- | --- |
| Go compiler | `9dfc914ef22c73d584fcada3e6c90a28098d61a485ab8403e49222d60e6cba59` |
| Blood compiler | `e5f9cb5c74c9ebe5aacd0a5139665c2a1655ee29df5c5ce66a13ac587c1420e6` |
| Compiler generation | `fccf2c90ee2175f805330f6b4d27933b17082a6927adb205108744dcdf6e8be2` |
| Go package results | `e01410a6edf67648d92fcf2e04395d5c39ea0407fc306e4941ac688fd577c20a` |
| Blood package test executable | `c6f552ed17a5a880399dca43ee706298cb16618754c48e7eb6ad5fcfcc972fad` |
| Package test generation | `1abf180bfa1d1275e045a2013c2d2cf49f62a12cc19e543fd3eb8f9b36481ca0` |

In the [Kotlin 2.5.0 harness](TRANSLATION.md#kotlin-conformance), Go first
reproduced the Gate 1 reports. The standalone Blood executable then matched
all eight fresh reports byte for byte, including individual diagnostics.
The comparison took 265.78 s and peaked at 1,797 MiB.

- Box had 7,329 passes and 411 existing skips.
- Diagnostics accepted 5,181 valid cases and rejected 5,719 invalid ones,
  with 708 existing skips. The [known differences from JetBrains](BASELINES.md#jetbrains-test-data)
  remain. Matching kc does not imply full language conformance.

Run `python3 tools/apps/check_redacted.py go` and repeat with `blood`.
Both compilers produced the expected unmasked output for the explicitly
disabled plugin and rejected the build when masking was enabled.
Run `python3 tools/apps/check_ksp.py go` and repeat with `blood`. Both
compiled the generated input, ran the program and rejected the plugin
when given active processor options or no separately generated input.

The audit also rejected a deliberately successful Gradle build that used
kotlinc for both tasks. Reproduce it with
`python3 tools/apps/check_reference.py --candidate blood`. The runner's
28 unit tests, the 11 translation and comparison tests, the translator's
Go tests, four sharding cases and 22 Go/Blood interop cases passed.

### Review

Claude Opus 5.6 and Gemini 4 Neon, both on high, each approved the code
at `aaea741` in round four. The fixes cover overload resolution, source
locations across files during Compose inlining and cleanup of linked
Gradle outputs. No blocking findings remained.

We declined proposed changes to accept two backing-field examples and
calls lacking enough type information for `apply`. JetBrains Kotlin 2.5.0
rejected the same examples. We checked the suggested negated type test
separately. All three compilers reported `NO_ELSE_IN_WHEN`, so we left it
out of the permanent suite. Some additional kc diagnostics still differ.

## Warm compiler measurements

Run `go run ./bench/gen -n 30 -o "$scratch/bench"` from the patched kc
module with a fresh scratch directory. Compile the 30 generated source
files and their main program to a new directory each time. Use the
same Kotlin 2.5.0 standard library, JVM target 17 and four requested
workers in all three cases. The Go and Blood executables use `-serve`
for this bounded comparison. The JetBrains JVM stays up and creates a
fresh `K2JVMCompiler` for each request. It has a 2 GiB maximum Java heap.

Rotate the order after each round. Discard three warm-ups per compiler
and take the median of the next six wall times, process CPU times and
per-request RSS peaks. Time the request through the compiler's reply.
Sample resident memory every 5 ms and at the request boundaries. This
includes memory retained from earlier requests, particularly for Blood.
Run each output separately with `java -Xverify:all` and compare all 27
checksums outside the timed intervals.

The results describe a small generated JVM program. Gradle timings
include other build work and use fresh compiler processes.

| Compiler | Wall time | Process CPU | Peak RSS |
| --- | ---: | ---: | ---: |
| Blood | 114.2 ms | 359.2 ms | 724.4 MiB |
| Go | 100.2 ms | 302.8 ms | 162.3 MiB |
| JetBrains 2.5.0 | 1,774.6 ms | 5,207.1 ms | 962.0 MiB |

All 27 verified programs printed `checksum: 83958`. Blood's measured
peak grew from 278.0 MiB on the first request to 924.5 MiB on the ninth.
Use a fresh compiler process per invocation. The [runtime](TRANSLATION.md#explicit-collection)
does not automatically reclaim unused allocations between requests.
The short benchmark does not establish sustained server performance
or predict Android build times.
