# Reference results

These are observations on the [pinned inputs](PLAN.md). The Kotlin compiler
used for reference builds is the JetBrains 2.5.0 embeddable compiler. Its JAR
has SHA-256 `16f389272d6bfd2a02dde9b2f5b99048de8a55ffa03877accb45ec46fba15b81`.
The Kotlin CLI used in kc's tests comes from the 2.5.0 compiler distribution
with ZIP SHA-256 `eed3e0c994d7588d27f74e80c5623a97118006d78ed2c5bb756af97903815a27`.

## Compiler tests

The [frozen results](../tests/baseline) come from the Go compiler with our
fixes, just before the move to Blood. All 23 packages together have 5,730
passes and 489 skips, counting tests and subtests separately. Our compiler
last matched all of them, and the eight Kotlin reports, after the update to
Blood 0.0.23.

- 450 skips are the half of a case that runs without the standard library.
  The other half runs with it.
- 31 are inputs excluded from the lowering comparison.
- Eight are optional dumps and experiments.

Keep the test temp directory and kotlinc fixture cache on a case-sensitive
filesystem. `TestCompose` writes `DefaultsKt$widened$1` and
`DefaultsKt$Widened$1`, which collide elsewhere.

### JetBrains test data

| Suite | Results | Skipped |
| --- | --- | ---: |
| Box | 7,329 passed | 411 |
| Diagnostics | 5,181 valid accepted, 5,719 invalid rejected | 708 |

Accepting or rejecting the same input does not mean identical diagnostics.
The reports list two missed errors, one missed warning, two misnamed errors
and seven unexpected errors compared with JetBrains.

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
| Blixt Wallet | 19 | 789 | 1 | 8 | 0 | 0 |
| Total | 486 | 12,054 | 17 | 15,144 | 19 | 5 |

The nine builds run 207 unit-test tasks including empty ones. Our compiler
last matched every one of these tests at `a9e927d`, and all nine apps
opened on Android 16. Gallery has no unit tests.

The Gradle JVM was 21.0.11 for the nine apps and 25.0.5.1 for both
held-out apps.

### Tasks

The `composeApp` Android target has no generic flavor, so the run adds its
F-Droid debug unit task. Its desktop tests are outside the Android scope.

Both reference builds failed
`VTodoTest.parsesAllDayTaskAndReadsFloatingTimestampsAsUtc` on the
`kmp` module's JVM and Android targets. The parsed timestamp was five hours
later than expected in the pinned `America/New_York` zone.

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

The run covers all 106 modules with Kotlin unit tests. It also requests the
six debug libraries outside the F-Droid APK, which have no unit-test tasks.
Eight media tests fail unless the [media fixtures](APPS.md#element-x) are present.

The project marks 16 cases with `@Ignore`.

| Class | Skipped cases |
| --- | --- |
| `DefaultDirectLogoutViewTest` | Back callback |
| `TimelineViewTest` | Scroll to trigger prefetch |
| `RoomDetailsEditViewTest` | Choose, remove and take an avatar photo |
| `MessageEventTypeKtTest` | Rust to Kotlin type mapping |
| `StateEventTypeTest` | Rust type mapping |
| `AndroidMediaPreProcessorTest` | GIF, JPEG, PNG and video processing, JPEG and PNG with deletion, JPEG, PNG and video without compression |

## Held-out apps

JetBrains 2.5.0 built both apps.

| App | Kotlin tasks | Kotlin inputs | APKs | Pass | Skip | Fail |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Home Assistant | 15 | 1,838 | 1 | 3,695 | 0 | 0 |
| StreetComplete | 3 | 1,670 | 1 | 2,479 | 1 | 0 |

We tried each once with our compiler and made no changes for either.
Neither produced an APK.

**Home Assistant** completed eight of 15 compilations. Its `common` module
failed with nine errors: three unresolved references in `EntityDisplay.kt`,
two type mismatches in `WebSocketCoreImpl.kt` and `NotificationDeleteReceiver.kt`,
and four serialization errors for `List<CameraStreamType>` and `NextNamePart?`.
Four tests in `CoroutineDaoFunctionsIssueTest` failed, starting with
`NoSuchFieldError` for `Category$Companion.CORRECTNESS`.

**StreetComplete** stopped before any Kotlin compilation because it needs
the All-open compiler plugin.
