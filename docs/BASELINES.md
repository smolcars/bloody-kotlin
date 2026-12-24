# Reference results

These are observations on the [pinned inputs](PLAN.md). The Kotlin compiler
used for reference builds is the JetBrains 2.5.0 embeddable compiler. Its JAR
has SHA-256 `16f389272d6bfd2a02dde9b2f5b99048de8a55ffa03877accb45ec46fba15b81`.
The Kotlin CLI used in kc's tests comes from the 2.5.0 compiler distribution
with ZIP SHA-256 `eed3e0c994d7588d27f74e80c5623a97118006d78ed2c5bb756af97903815a27`.

## Unmodified kc

The first `go test -count=1 -json ./...` on Go 1.27.2 and JDK 21 took
228.54 s, with 3,112 MiB peak sampled process-tree RSS. It recorded 5,468
passes, 497 skips and one failure, counting tests and subtests separately.
None skipped for a missing JDK, Kotlin compiler or Kotlin standard library.

- 450 skips were the no-stdlib half of cases requiring the standard library.
  The corresponding cases run with it. The parser's differential suite
  skipped 31 inputs. Eight more skips were opt-in dumps and experiments.
- Eight Metro tests needed Metro 1.6.0. All eight passed in a focused rerun
  with that version and the injection, Dagger and Anvil fixtures present.
- `TestCompose` failed at runtime on a case-insensitive volume. Its two
  classes named `DefaultsKt$widened$1` and `DefaultsKt$Widened$1` collided.
  With temporary class outputs on a case-sensitive volume, the example ran
  and matched its expected output. The next check, `TestCompose/shapes`,
  exposed an extra `getArea()I` on `OpenWrappedOutline`, `ValueOutline` and
  `WrappedOutline`. JetBrains emits only the Compose form of this getter.
  This test remains red and blocks Gate 1.

Keep the test temp directory and kotlinc fixture cache on a case-sensitive
filesystem. To repeat the targeted check after setting up those inputs, run
`go test -count=1 ./internal/driver -run '^(TestCompose|TestMetro.*)$'`.

## Android reference checks

These are local builds of the [pinned variants](apps.tsv) with JetBrains
Kotlin 2.5.0. Count Kotlin input paths once per compilation. A shared source
compiled for two targets counts twice. Each APK hash and every test task's
verdict totals were checked against the APK files and Gradle XML reports.

| App | Kotlin tasks | Kotlin inputs | APKs | Pass | Skip | Fail |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| noah | 2 | 661 | 1 | 4,504 | 0 | 0 |
| Mihon | 20 | 1,323 | 5 | 151 | 0 | 0 |
| Wikipedia | 4 | 1,100 | 1 | 514 | 0 | 0 |
| LibreTube | 2 | 504 | 1 | 9 | 0 | 0 |
| Fossify Gallery | 1 | 121 | 1 | 0 | 0 | 0 |
| Tasks | 17 | 2,454 | 1 | 4,757 | 3 | 2 |

### Setup observations

The initial noah build ran both Kotlin tasks, assembled the regtest debug
APK and passed all 4,504 tests in 223 XML reports with no skips. Wall time
was 155.47 s with 5,924 MiB peak sampled process-tree RSS. A second run with
task auditing also recorded 4,504 passes. Treat both as setup measurements.
They are different workloads from compiler-only benchmarks.

Gallery's FOSS debug build compiled 121 Kotlin sources including seven
generated files. Its test compile and test task both returned `NO-SOURCE`.
This is the only app expected to have no unit tests.

Mihon passed 151 tests across the app (32), core common (26) and domain
(93). The audit matched 20 Kotlin compilations with 1,323 source inputs.
The first audit miscounted an option ending in a Kotlin filename on
`:i18n:compileAndroidMain`. Replaying the recorded events with the corrected
parser matched the two actual sources. The XML reports confirmed the total.

LibreTube assembled with the [two explicit return types](APPS.md) and
passed its nine tests. Both Kotlin tasks together compiled 504 Kotlin inputs.

Wikipedia assembled its development debug variant. Both the app and the
analytics module compiled with their unit tests. All 514 tests passed.

### Tasks

Two full reference builds produced the same 4,762 results across six
nonempty test tasks. Both runs failed
`VTodoTest.parsesAllDayTaskAndReadsFloatingTimestampsAsUtc` on the
`kmp` module's JVM and Android targets. The parsed timestamp was five hours
later than expected. Keep the time zone the same across runs.

The project marks three tests with `@Ignore`.

- `ThunderbirdTests.dontCrashOnMultipleTasks`
- `VTodoFieldFidelityTest.rewritesADateDueWhenTheStartIsATime`
- `VTodoFieldFidelityTest.rewritesADateStartWhenTheDueIsATime`

## Fallback check

A two-task Gradle fixture compiled with kotlinc 2.5.0 and then with kc.
Both runs passed the same JUnit test. In a third run, deliberately leaving
the production task with kotlinc still gave a successful Gradle build and
a passing test. The independent audit rejected it for missing evidence on
`:compileKotlin`. The [runner](APPS.md) removes inherited compiler overrides
before building an app.
