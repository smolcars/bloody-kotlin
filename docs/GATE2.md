# Gate 2 verification

**Gate 2 is open.** This report records the run through patch 0075.
The same Blood executable built all eight original debug apps with no
fallback or unit-test regressions. All eight opened on Android 16.
The device helper failed to start Wikipedia by package name twice.
Launching the installed APK by explicit activity opened its onboarding
screen. The APK matched the rebuilt one byte for byte.

Repeat with the review fix and include Blixt Wallet in the app set.
Home Assistant and StreetComplete remain held out until then.
The [reference results](BASELINES.md#held-out-reference-builds)
use only JetBrains Kotlin. This phase used zero CI runner minutes.

## App results

The [app matrix](apps.tsv) pins one debug variant per checkout. The
[runner](APPS.md) kept each project's generators, including KSP, and
used the same [compatibility changes](APPS.md#adjustments-applied-equally)
on both sides. The scope includes Android and JVM production, generated
and test Kotlin. Build logic and precompiled libraries stayed with Gradle.
No release, desktop, iOS or instrumented tests ran.

The audit matched each compiler invocation to fresh class output, the
expected Kotlin sources, and the same Blood binary. It found 467 Kotlin
compilations with 11,265 inputs, counted once per compilation. Gradle
produced 16 APKs and ran 176 unit-test tasks including empty ones.
All 15,160 individual test outcomes matched JetBrains Kotlin 2.5.0.

Run time includes Gradle, generators, compilation, packaging, tests and
the audit. Memory is the highest observed sum of process-tree RSS, sampled
every 350 ms. It can count shared pages more than once or miss short peaks.
Each row is one local build. The compiler-only benchmark below uses repeated
warm requests instead.

| App | Kotlin tasks | Inputs | Pass | Skip | Fail | Seconds | MiB | Android 16 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | --- |
| noah | 2 | 661 | 4,504 | 0 | 0 | 65.60 | 5,846 | Wallet welcome |
| Mihon | 20 | 1,323 | 151 | 0 | 0 | 49.31 | 4,546 | Theme setup |
| Wikipedia | 4 | 1,100 | 514 | 0 | 0 | 100.04 | 5,474 | Onboarding |
| LibreTube | 2 | 504 | 9 | 0 | 0 | 29.80 | 3,762 | Sync setup |
| Tasks | 18 | 2,507 | 4,757 | 3 | 2 | 287.75 | 7,020 | Account setup |
| Fossify Gallery | 1 | 121 | 0 | 0 | 0 | 25.24 | 3,840 | Folders and permission prompt |
| Now in Android | 49 | 268 | 170 | 0 | 3 | 108.34 | 6,121 | Topic picker |
| Element X | 371 | 4,781 | 5,031 | 16 | 0 | 493.35 | 7,900 | Sign-in options |

The two [Tasks failures](BASELINES.md#tasks) were the JVM and Android
copies of the same timestamp assertion. Both exception types and messages
matched. The three [Now in Android failures](BASELINES.md#now-in-android)
produced byte-identical PNGs on both compilers. The 19 ignored tests came
from Tasks and [Element X](BASELINES.md#element-x). Gallery has no unit tests.

The launch check uses one APK per app, choosing the ARM64 split where
needed. Verify its SHA-256 against the build report before installing it.
Inspect the first screen and the Android crash log. Keep screen captures
and logs private. This covers startup only.

The initial run through patch 0074 had identical unit-test results, yet
Mihon crashed on startup. On recomposition it received a lambda where
it expected a navigation decorator. [Patch 0075](../patches/README.md#0075--closures-created-inside-compose-cache-calculations)
preserves the cache entry. The JVM regression checks the wrapper's
identity on repeated frames and a change of key. Mihon then reached
its welcome screen under both Go and Blood.

## Compiler checks

[Changes 0041 through 0075](../patches/README.md) fix Kotlin resolution,
coroutines, JVM code generation and plugin behavior on top of the
[first complete translation](TRANSLATION.md). Build the [pinned inputs](PLAN.md)
using the [Go](GO.md#reproduction) and [Blood](TRANSLATION.md) instructions.
The patched kc Git tree is `0de0d0e3e82303282d241be9be35ccef6a8e0f29`.

All 23 packages matched Go by test and subtest. Both runs recorded 5,724
passes and 489 existing skips. The 6,141 outcomes from patch 0040 stayed
unchanged and the 72 added cases passed. See the [skip inventory](BASELINES.md#unmodified-kc).
The eight Metro tests ran. All 18 runtime tests and Blood check passed.
Lint reported 693 unused generated locals and four sleeps in tests.

The standalone build took 85.81 s and peaked at 6,251 MiB. It generated
identical sources twice, including the stack allocation list. The test
executable includes kc's tests and is a separate translation. These
SHA-256 digests identify the local artifacts.

| Artifact | SHA-256 |
| --- | --- |
| Go compiler | `585da85e0a7e2558a4a229a9e54a0fe1dffe10a39b8450beb04592e9f994b51d` |
| Blood compiler | `a1be71f32898979a8bf4836b5cc26df42c66a0df2f7dd9613cc148e769e63278` |
| Compiler generation | `036699bfd288c4c720a15b1fa1515dfeb6cea3c5137cb3360ed76019b2b63a8c` |
| Go package results | `974c2a46072f90f40a9ecb5810cff4b9558836e4128d4e6741c2ba406042bb2f` |
| Blood package test executable | `5d0a5214a57055bd93fd5a7b38cbebfcbaf7a34516056c3014fb7f10a526626c` |
| Package test generation | `f00bb384c71406e41262f296c6ce74567d1ce4e06b263225e57fbca9c580b143` |

In the [Kotlin 2.5.0 harness](TRANSLATION.md#kotlin-conformance), Go first
reproduced the Gate 1 reports. The standalone Blood executable then matched
all eight fresh reports byte for byte, including individual diagnostics.
The comparison took 221.08 s and peaked at 1,810 MiB.

- Box had 7,329 passes and 411 existing skips.
- Diagnostics accepted 5,181 valid cases and rejected 5,719 invalid ones,
  with 708 existing skips. The [known differences from JetBrains](BASELINES.md#jetbrains-test-data)
  remain. Matching kc does not imply full language conformance.

Run `python3 tools/apps/check_redacted.py go` and repeat with `blood`.
Both compilers produced the expected unmasked output for the explicitly
disabled plugin and rejected the build when masking was enabled.

The audit also rejected a deliberately successful Gradle build that used
kotlinc for both tasks. Reproduce it with
`python3 tools/apps/check_reference.py --candidate blood`. The runner's
26 unit tests, the 11 translation and comparison tests, the translator's
Go tests and 22 Go/Blood interop cases passed.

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
| Blood | 150.5 ms | 299.5 ms | 722.6 MiB |
| Go | 136.3 ms | 258.3 ms | 162.1 MiB |
| JetBrains 2.5.0 | 1,566.0 ms | 5,035.4 ms | 1,104.3 MiB |

All 27 verified programs printed `checksum: 83958`. Blood's measured
peak grew from 277.1 MiB on the first request to 922.1 MiB on the ninth.
Use a fresh compiler process per invocation. The [runtime](TRANSLATION.md#explicit-collection)
does not automatically reclaim unused allocations between requests.
The short benchmark does not establish sustained server performance
or predict Android build times.
