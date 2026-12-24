# Gate 2 verification

**Gate 2 is open.** The [compiler checks](#compiler-checks) and
[measurements](#warm-compiler-measurements) cover patch 0079. Blixt
Wallet joined after the original eight apps. Five apps have passed
the new build, test and launch checks so far. Home Assistant and
StreetComplete remain held out. Their [reference results](BASELINES.md#held-out-reference-builds)
use only JetBrains Kotlin. This phase used zero CI runner minutes.

## Blixt Wallet

The regtest debug APK built in 64.31 seconds and peaked at 6,400 MiB.
Blood compiled 789 inputs in 19 invocations, including 772 files from
linked Android libraries. The audit found 31 local test tasks and
matched all eight tests against JetBrains Kotlin and the Gradle XML.
Both Room implementations, the JavaScript bundle and the native library
were present. See [the compatibility adjustments](APPS.md#blixt-wallet).

The Blood APK matched the Go APK byte for byte. Both opened at the
regtest peer prompt on first launch. Installing over the previous
unfinished setup skipped the prompt and reported a missing network
setting. A clean install of the same APK restored the prompt. No peer
was entered and no wallet was created.

## Original eight apps at patch 0075

All eight opened. The device helper failed to start Wikipedia by package
name. Launching its explicit activity worked. At 0079, Mihon, Wikipedia,
LibreTube and noah have passed the repeat checks and opened again.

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

[Changes 0041 through 0079](../patches/README.md) fix Kotlin resolution,
coroutines, JVM code generation and plugin behavior on top of the
[first complete translation](TRANSLATION.md). Build the [pinned inputs](PLAN.md)
using the [Go](GO.md#reproduction) and [Blood](TRANSLATION.md) instructions.
The patched kc Git tree is `20c694b5d64bd0dabfdc942d13cf092a602d5bf8`.

All 23 packages matched Go by test and subtest. Both runs recorded 5,727
passes and 489 existing skips. The 6,141 outcomes from patch 0040 stayed
unchanged and the 75 added cases passed. See the [skip inventory](BASELINES.md#unmodified-kc).
The eight Metro tests ran. All 18 runtime tests and Blood check passed.
Lint reported 693 unused generated locals and four sleeps in tests.

The standalone build took 88.45 s and peaked at 6,342 MiB. It generated
identical sources twice, including the stack allocation list. The test
executable includes kc's tests and is a separate translation. These
SHA-256 digests identify the local artifacts.

| Artifact | SHA-256 |
| --- | --- |
| Go compiler | `7562854bf50dc722b594558246ac590609f8eaa060926ed8310075f5cbc560d3` |
| Blood compiler | `52874b186126ae4dad11fb9e6de446763e7df0822e9f4769f926995018e8a32a` |
| Compiler generation | `9e6f0cc532268c1f75d36fc62f1082d5c2ccf69b208b18a0ca652a3faf1f090d` |
| Go package results | `e695537f1a36793a41698f1f17ab44460d4b22872a329c5ab3beedfb337034c5` |
| Blood package test executable | `a3791b4d3ee03ff968d12bb20dfc791cc48142de7e02a252676da7bf3c1988b1` |
| Package test generation | `e173f84cadf7e3f6c5dd6a8f8626afed45fd2d437511cad0d521ca54cbd41467` |

In the [Kotlin 2.5.0 harness](TRANSLATION.md#kotlin-conformance), Go first
reproduced the Gate 1 reports. The standalone Blood executable then matched
all eight fresh reports byte for byte, including individual diagnostics.
The comparison took 225.35 s and peaked at 1,812 MiB.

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
27 unit tests, the 11 translation and comparison tests, the translator's
Go tests, four sharding cases and 22 Go/Blood interop cases passed.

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
| Blood | 101.6 ms | 329.5 ms | 726.9 MiB |
| Go | 84.1 ms | 258.0 ms | 158.1 MiB |
| JetBrains 2.5.0 | 1,554.6 ms | 4,972.1 ms | 1,248.8 MiB |

All 27 verified programs printed `checksum: 83958`. Blood's measured
peak grew from 279.6 MiB on the first request to 927.0 MiB on the ninth.
Use a fresh compiler process per invocation. The [runtime](TRANSLATION.md#explicit-collection)
does not automatically reclaim unused allocations between requests.
The short benchmark does not establish sustained server performance
or predict Android build times.
