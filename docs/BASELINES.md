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
  This failed on unmodified kc. The [patched compiler](GO.md) fixes it.

Keep the test temp directory and kotlinc fixture cache on a case-sensitive
filesystem. To repeat the targeted check after setting up those inputs, run
`go test -count=1 ./internal/driver -run '^(TestCompose|TestMetro.*)$'`.

### JetBrains test data

Ran kc's `bench/kotlin-tests.sh` on the pinned Kotlin 2.5.0 test data with
four compiler workers and two JVMs. Use case-sensitive scratch space. Put
the output reports outside the checkout with the harness output flags to
preserve the checked-in results. All six tracked TSV files matched byte for
byte, including the four files tracking differences in diagnostics.

| Suite | Results | Skipped | Wall time | Sampled peak RSS |
| --- | --- | ---: | ---: | ---: |
| Box | 7,329 passed | 411 | 11.86 s | 1,712 MiB |
| Diagnostics | 5,181 valid accepted, 5,719 invalid rejected | 708 | 35.36 s | 1,066 MiB |

Matching accept or reject decisions does not imply identical diagnostics.
The harness lists two missed errors, one missed warning, two misnamed errors
and seven unexpected errors. Keep the individual results for comparison
after patches and translation.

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
| Tasks | 18 | 2,507 | 1 | 4,757 | 3 | 2 |
| Now in Android | 49 | 268 | 1 | 170 | 0 | 3 |
| Element X | 371 | 4,781 | 5 | 5,031 | 16 | 0 |
| Total | 467 | 11,265 | 16 | 15,136 | 19 | 5 |

The eight builds scheduled 176 unit-test tasks including empty ones.
The task inventory check found 45 other flavor tasks and one desktop
task. The included Gradle builds supply conventions and plugins.

The Gradle JVM was 21.0.11 for the eight apps and 25.0.5.1 for both
held-out apps. The original reports predate automatic environment
recording. For those reports, the JDK comes from the matching Gradle
daemon and the test inventory and local time zone from a separate
configuration of the same pinned checkout. The expanded Tasks and Element X
runs recorded these values directly.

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

The initial run missed the separate `composeApp` Android target. It offers
no generic flavor. Adding its F-Droid debug unit task compiled 53 more
Kotlin files and one Java file. Gradle reported `NO-SOURCE` for unit tests
on this target. Its desktop tests are outside the Android scope.

Two expanded reference builds produced the same 4,762 results across six
nonempty test tasks. Both runs failed
`VTodoTest.parsesAllDayTaskAndReadsFloatingTimestampsAsUtc` on the
`kmp` module's JVM and Android targets. The parsed timestamp was five hours
later than expected in the pinned `America/New_York` zone. The two exception
types and messages matched the original builds.

The project marks three tests with `@Ignore`.

- `ThunderbirdTests.dontCrashOnMultipleTasks`
- `VTodoFieldFidelityTest.rewritesADateDueWhenTheStartIsATime`
- `VTodoFieldFidelityTest.rewritesADateStartWhenTheDueIsATime`

### Now in Android

Two builds passed 170 tests. Both reported the same three Roborazzi
differences in `ForYouScreenScreenshotTests` on the phone layout.
The failing methods were `forYouScreenPopulatedAndLoading`,
`forYouScreenPopulatedAndLoading_dark` and `forYouScreenPopulatedFeed`.
The two sets of actual PNGs were byte-for-byte identical. The original
golden images remain unchanged.

If a comparison still fails, check the actual render in
`feature/foryou/impl/build/outputs/roborazzi` against the corresponding
JetBrains output below. Investigate any change before accepting the result.

| File | SHA-256 |
| --- | --- |
| `ForYouScreenPopulatedAndLoading_phone_actual.png` | `40eb0d592860b55b03342cc70375d61610cadc9072917aba912c2801ec4258d1` |
| `ForYouScreenPopulatedAndLoading_phone_dark_actual.png` | `17413a5a2b7a9bbeed75dcc85b1a552de8fdafbc102feeec74cd9e470e0eab20` |
| `ForYouScreenPopulatedFeed_phone_actual.png` | `18a0999023fab47de8bf368150d54f9e747cfa828a1a1129c936be3191ae5e3b` |

### Element X

The runner scheduled 109 test tasks, covering all 106 modules containing
Kotlin unit tests. After fetching the [seven media fixtures](APPS.md#element-x),
eight media failures became passes. The Kotlin inputs, test identities and
all 5,039 other outcomes stayed the same.

An independent Gradle task inventory found six debug libraries without
unit-test tasks outside the F-Droid APK dependency graph. Explicitly
requesting their production compilations added one Kotlin file each from
`features:callnative:posthog` and `features:ftue:test`, plus two from
`libraries:cachestore:test`. The remaining three reported `NO-SOURCE`.
The new build preserved all prior inputs, all 5,047 test outcomes and
all five APK splits. It took 503.17 s with 7,538 MiB peak process-tree RSS.

The project marks 16 cases with `@Ignore`.

| Class | Skipped cases |
| --- | --- |
| `DefaultDirectLogoutViewTest` | Back callback |
| `TimelineViewTest` | Scroll to trigger prefetch |
| `RoomDetailsEditViewTest` | Choose, remove and take an avatar photo |
| `MessageEventTypeKtTest` | Rust to Kotlin type mapping |
| `StateEventTypeTest` | Rust type mapping |
| `AndroidMediaPreProcessorTest` | GIF, JPEG, PNG and video processing, JPEG and PNG with deletion, JPEG, PNG and video without compression |

## Held-out reference builds

These checks use only the JetBrains compiler. Run the finished Blood
compiler on each of these apps once at the end of Gate 2.

| App | Kotlin tasks | Kotlin inputs | APKs | Pass | Skip | Fail |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Home Assistant | 15 | 1,838 | 1 | 3,695 | 0 | 0 |
| StreetComplete | 3 | 1,670 | 1 | 2,479 | 1 | 0 |

Home Assistant passed tests in six modules. Its wake-word module has
instrumented tests only. The local compile reported `NO-SOURCE` and the
empty test task succeeded, as its build file specifies. The first audit
flagged the empty task. Rechecking the full run against the pinned module's
rules accounted for all nine test tasks and matched the XML results.

StreetComplete's Android-only run matched the 2,480 individual results
from the initial build that also compiled the desktop executable.
`TracksApiClientImplTest.create works without error` has an upstream
`@Ignore` because it would upload a track.

## Fallback check

A two-task Gradle fixture compiled with kotlinc 2.5.0 and then with kc.
Both runs passed the same JUnit test. In a third run, deliberately leaving
the production task with kotlinc still gave a successful Gradle build and
a passing test. The independent audit rejected it for missing evidence on
`:compileKotlin`. The repeatable fixture now fails the candidate on both
compilations and checks that a successful Gradle fallback is rejected.
The [runner](APPS.md) removes inherited compiler overrides before building
an app.
