# Benchmarks of 29 December 2026

JetBrains' Kotlin 2.5.0 against our compiler at `f90baa115`, a release build
with thin LTO. [README](../README.md#speed-and-memory) has the short version.
The two computers aren't comparable with each other.

## Method

`proof bench-app` built each project with both compilers, from the same sources
and with the same options. [APPS.md](APPS.md#measure) describes what it does and
how to repeat it.

- **Before a number counts:** `proof build-app` built each of the nine apps in
  [apps.tsv](apps.tsv) with ours, every Kotlin file, without a fallback, and
  each unit test ended as with JetBrains' compiler. Three tests in Now in
  Android and two in Tasks fail with both, and Gallery has none. The unit tests
  of the projects on the Ryzen are below.
- **Kotlin alone:** all Kotlin compile tasks of production, generated and unit
  test code run again, and nearly everything else is up to date. The time is
  from the start of the first one to the end of the last one. A few other tasks
  run again with both compilers: eight in Tasks, five in Mihon and three in Now
  in Android.
- **Clean build:** the time of the whole Gradle call that makes the APK, or the
  named tasks, after the outputs were removed. It has no unit tests.
- **JetBrains' compiler** ran in Kotlin's daemon, with the heap that the project
  sets for it. **Ours** started for each task.
- **Both** had one Gradle daemon with four workers and a heap of 4 GB, no build
  cache, no configuration cache and no incremental compilation.
- **CPU time and peak memory** are those of the compiler while it compiles
  Kotlin alone, without Gradle. For ours, the peak is the largest sum of its
  processes seen when looking every 0.2 seconds, or the largest single process
  if that is more. With many short tasks the real peak can be higher, as in Now
  in Android with 49 tasks in 1.2 seconds, and in OkHttp. A JVM takes memory up
  to its heap limit when it can, so JetBrains' compiler may need less than it
  took.
- **The two took turns.** They went on until the last runs of each were within
  10%, up to twice the planned number. The numbers are medians of the last five
  runs of Kotlin alone (three for Tasks) and the last three clean builds. In
  parentheses are the fastest and the slowest of these.
- **We didn't measure** builds after a small change. Incremental compilation
  gives JetBrains' compiler less to do there.

## Android apps on an Apple M4

Mac mini, 10 cores, 24 GB of memory, macOS 27.3. The apps are at the commits in
[apps.tsv](apps.tsv). Before each run, other programs used less than one core.

| App | Compiler | Kotlin compile tasks, s | CPU time, s | Peak memory, MiB | Clean build, s |
| --- | --- | ---: | ---: | ---: | ---: |
| Tasks | JetBrains 2.5.0 | 45.8 (45.3–48.1) | 90.5 | 5,193 | 51.7 (51.3–54.9) |
| | **Blood** | 7.0 (7.0–7.3) | 16.5 | 1,531 | 30.2 (24.1–31.5) |
| noah | JetBrains 2.5.0 | 20.9 (20.7–21.9) | 34.1 | 3,775 | 22.6 (21.4–22.8) |
| | **Blood** | 2.7 (2.6–2.8) | 6.4 | 1,118 | 8.1 (7.6–8.1) |
| Wikipedia | JetBrains 2.5.0 | 19.7 (19.2–20.0) | 33.5 | 4,293 | 31.4 (31.4–31.9) |
| | **Blood** | 2.7 (2.6–2.8) | 8.6 | 1,645 | 15.0 (14.2–15.8) |
| Mihon | JetBrains 2.5.0 | 16.9 (16.7–17.3) | 35.9 | 3,591 | 25.7 (25.0–26.0) |
| | **Blood** | 3.3 (3.2–3.4) | 7.2 | 1,240 | 12.8 (12.4–12.9) |
| LibreTube | JetBrains 2.5.0 | 5.2 (5.0–5.4) | 9.0 | 2,404 | 11.1 (10.9–11.2) |
| | **Blood** | 0.88 (0.87–0.89) | 2.4 | 559 | 6.3 (6.1–6.4) |
| Now in Android | JetBrains 2.5.0 | 4.0 (3.9–4.3) | 16.4 | 4,198 | 32.5 (15.0–49.6) |
| | **Blood** | 1.2 (1.2–1.3) | 3.4 | 173 | 27.1 (11.5–36.6) |
| Fossify Gallery | JetBrains 2.5.0 | 2.5 (2.5–3.0) | 5.0 | 3,816 | 7.5 (7.2–7.6) |
| | **Blood** | 0.39 (0.38–0.43) | 1.7 | 353 | 6.0 (6.0–6.3) |

- **Now in Android's clean builds** took between 11 and 50 seconds in 18 builds
  with each compiler, in three series. The table has all of them. The medians of
  all builds of a series were 35.8, 33.1 and 21.3 seconds with JetBrains'
  compiler and 27.4, 27.8 and 24.8 with ours, so don't compare them.
- **Tasks** has three runs each from an earlier series, so JetBrains' daemon had
  less time to warm up. Its runs of Kotlin alone were within 10% then. Its clean
  builds with ours weren't (31%). We stopped a second series when the computer
  ran low on memory.
- **The other six apps** ran in that earlier series too, always five times. Here
  is only the second one. Before, Kotlin alone took at most 10% longer with
  ours, and up to 45% longer with JetBrains' compiler, which was less warm.
  Wikipedia's clean builds took longer with both, 42.5 seconds with JetBrains'
  compiler and 24.0 with ours.
- **Not within 10% at the end:** Gallery's Kotlin alone with both compilers
  (JetBrains' 23%, it only settled in the last three of ten runs, ours 14%) and
  Wikipedia's clean builds with ours (11%).
- **The CPU time of JetBrains' compiler** was still falling in some apps when
  the runs ended. The median in the table is above that of the last run by 11%
  in noah and Mihon, 12% in LibreTube and 8% in Tasks. In Now in Android it is
  8% below, so a single run also varies by chance. Ours stayed the same, within
  2%. We only waited for the times to settle.
- **The heap of Kotlin's daemon** was 8 GB for Tasks and Gallery, 2 GB for
  LibreTube and 4 GB for the others.

### Every run

In the order in which they ran. The first ones show how JetBrains' daemon warms
up. The first full build with each compiler comes before them and isn't counted.

| App | Compiler | Kotlin compile tasks, s | Clean builds, s |
| --- | --- | --- | --- |
| Tasks | JetBrains 2.5.0 | 48.1, 45.3, 45.8 | 54.9, 51.3, 51.7 |
| Tasks | Blood | 7.0, 7.0, 7.3 | 24.1, 31.5, 30.2 |
| noah | JetBrains 2.5.0 | 23.3, 21.9, 20.9, 21.2, 20.9, 20.7 | 22.8, 22.6, 21.4 |
| noah | Blood | 2.7, 2.6, 2.8, 2.7, 2.8, 2.6 | 8.1, 7.6, 8.1 |
| Wikipedia | JetBrains 2.5.0 | 24.2, 20.0, 19.7, 19.8, 19.5, 19.2 | 46.1, 43.6, 47.6, 31.9, 31.4, 31.4 |
| Wikipedia | Blood | 2.7, 2.7, 2.7, 2.6, 2.8, 2.6 | 23.8, 25.5, 21.6, 15.8, 15.0, 14.2 |
| Mihon | JetBrains 2.5.0 | 21.3, 18.3, 17.3, 17.3, 16.9, 16.9, 16.7 | 32.2, 25.7, 25.0, 26.0 |
| Mihon | Blood | 3.3, 3.5, 3.4, 3.2, 3.3, 3.2, 3.3 | 12.8, 12.9, 12.8, 12.4 |
| LibreTube | JetBrains 2.5.0 | 8.8, 6.5, 5.9, 5.7, 5.2, 5.4, 5.1, 5.4, 5.0 | 12.7, 11.3, 10.9, 11.1, 11.2 |
| LibreTube | Blood | 0.89, 0.90, 0.90, 0.90, 0.88, 0.89, 0.87, 0.88, 0.89 | 7.7, 8.2, 6.3, 6.4, 6.1 |
| Now in Android | JetBrains 2.5.0 | 6.1, 4.5, 4.1, 3.9, 4.3, 4.0, 3.9, 4.2 | 20.4, 42.8, 35.8, 17.3, 22.6, 32.4, 32.9, 33.1, 36.4, 35.8, 35.3, 49.6, 23.3, 19.2, 15.0, 32.7, 31.1, 18.8 |
| Now in Android | Blood | 1.3, 1.4, 1.4, 1.2, 1.3, 1.2, 1.3, 1.2 | 29.8, 27.4, 27.1, 14.8, 13.5, 27.8, 28.7, 28.9, 30.8, 28.2, 19.0, 27.1, 24.1, 25.4, 11.5, 17.3, 36.6, 25.4 |
| Fossify Gallery | JetBrains 2.5.0 | 4.5, 3.7, 3.4, 3.2, 3.0, 2.8, 3.0, 2.5, 2.5, 2.5 | 11.0, 7.6, 7.2, 7.5 |
| Fossify Gallery | Blood | 0.40, 0.39, 0.46, 0.38, 0.40, 0.39, 0.43, 0.39, 0.40, 0.38 | 6.3, 6.3, 6.0, 6.0 |

## Apps, libraries and tools on a Ryzen 9 7900X

12 cores and 24 threads, 29 GiB of memory, Linux 7.0, in a container with Ubuntu
24.04. The Gradle hook was that of
[#596](https://github.com/smolcars/bloody-kotlin/pull/596). The compile tasks
are medians of the last five runs, or of three for Element X and Pocket Casts.
Clean builds are medians of the last three.

| Project | Compiler | Kotlin compile tasks, s | CPU time, s | Peak memory, MiB | Clean build, s |
| --- | --- | ---: | ---: | ---: | ---: |
| Element X, all 371 tasks | JetBrains 2.5.0 | 40.49 (39.40–41.52) | 249.6 | 6,264 | – |
| | **Blood** | 11.42 (11.19–11.55) | 50.9 | 628 | – |
| Pocket Casts, 74 of 78 tasks | JetBrains 2.5.0 | 40.13 (38.60–40.67) | 139.0 | 5,858 | – |
| | **Blood** | 6.45 (6.32–6.64) | 28.0 | 506 | – |
| Maestro, 19 of 20 tasks | JetBrains 2.5.0 | 19.99 (19.91–20.37) | 22.9 | 2,406 | 26.89 (26.84–27.16) |
| | **Blood** | 11.38 (11.21–11.45) | 5.1 | 251 | 18.92 (18.74–18.96) |
| Suwayomi, 6 of 8 tasks | JetBrains 2.5.0 | 9.53 (9.18–9.66) | 16.6 | 3,706 | 26.40 (26.28–26.73) |
| | **Blood** | 1.35 (1.34–1.40) | 4.7 | 814 | 18.51 (18.32–18.55) |
| Blixt Wallet, all tasks | JetBrains 2.5.0 | 4.35 (4.22–4.39) | 14.2 | 4,742 | 19.18 (18.62–20.01) |
| | **Blood** | 0.95 (0.91–1.23) | 3.6 | 182 | 16.02 (15.99–16.27) |
| ktlint, 29 of 34 tasks | JetBrains 2.5.0 | 3.79 (3.71–3.88) | 12.2 | 3,626 | 9.95 (9.82–10.30) |
| | **Blood** | 0.58 (0.58–0.59) | 3.7 | 355 | 7.81 (7.74–8.43) |
| OkHttp, 38 of 42 tasks | JetBrains 2.5.0 | 2.64 (2.55–2.83) | 9.8 | 4,050 | 20.00 (19.98–20.35) |
| | **Blood** | 0.70 (0.67–0.75) | 2.8 | 104 | 17.24 (15.47–17.43) |
| KotlinPoet, all 7 tasks | JetBrains 2.5.0 | 2.60 (2.49–2.71) | 7.8 | 2,796 | 3.12 (3.09–3.23) |
| | **Blood** | 0.37 (0.36–0.38) | 1.9 | 286 | 0.93 (0.93–0.95) |
| Nextcloud, 2 of 3 tasks | JetBrains 2.5.0 | 1.96 (1.88–2.25) | 4.1 | 3,251 | 60.72 (60.56–61.02) |
| | **Blood** | 0.62 (0.61–0.66) | 1.0 | 192 | 59.53 (58.82–62.05) |
| ktfmt, all 3 tasks | JetBrains 2.5.0 | 1.95 (1.85–2.05) | 4.9 | 2,350 | 4.43 (4.34–4.75) |
| | **Blood** | 0.24 (0.23–0.26) | 0.8 | 133 | 2.85 (2.59–3.33) |

- **Six projects are partial.** The table says how many of their Kotlin compile
  tasks are measured: those that ours compiled at the measured commit. In ktlint
  the others need the compiler plugin Poko, which ours doesn't have. In the rest
  ours refused valid code. The project's own version of JetBrains' compiler built
  them, both times. They aren't in the first three columns, but in the clean
  build.
- **Only ktlint is still partial.** With `main` at
  [#615](https://github.com/smolcars/bloody-kotlin/pull/615) we compiled the 12
  refused modules again, each on its own with the recorded arguments: four of
  OkHttp and of Pocket Casts, two of Suwayomi, one of Maestro and of Nextcloud,
  2,194 files. Ours takes them all, and the JVM verifies their classes. One class
  of Pocket Casts couldn't be loaded for that, as it needs one of a library that
  isn't on the class path of its module. We didn't measure again, build whole
  projects or run their tests with these classes.
- **Nextcloud** is measured with 81 of its 1,184 files, most of them the app's
  unit tests. Ours refused the app's production code, which has the other 1,103.
  So its clean build says little about the two compilers.
- **Maestro** packs a jar for about ten seconds between two Kotlin tasks, with
  both compilers. A compile task really ran for 9.98 seconds (9.92–10.36) with
  JetBrains' compiler and 1.23 (1.21–1.30) with ours. In Nextcloud such other
  work takes 0.3 of the 0.62 seconds with ours. In Element X and Pocket Casts
  it's at most 0.3 seconds. We didn't look at it in the others.
- **Element X and Pocket Casts** have only three runs, so JetBrains' daemon had
  less time to warm up, as in Tasks.
- **No time for a clean build** of Element X and Pocket Casts: those of Element
  X reached the container's memory limit of 18 GB, with either compiler. So did
  the only one of Pocket Casts, with JetBrains' compiler, and one of its runs of
  Kotlin alone with ours.
- **The heap of Gradle's daemon** was 5 GB for Element X and Pocket Casts and 8
  GB for OkHttp's clean builds, with both compilers. With 4 GB, Element X ran
  out of memory and OkHttp's clean builds took 17 to 53 seconds, at random with
  either compiler. We don't use those.
- **OkHttp's clean builds ended early**, after the three that count: JetBrains'
  compiler failed once in `:mockwebserver3-junit5`, with "Symbol is declared in
  an unnamed module which is not read by current module".
- **Blixt's clean builds** don't build its C++ and JavaScript again. A first
  build made those, with each compiler. The compile tasks and the clean builds
  of Blixt, Suwayomi, Nextcloud and OkHttp are from two series each.
- **ktlint** applies Poko's compiler plugin everywhere. Ours leaves it out of
  the 29 measured tasks, which don't use it. JetBrains' compiler loads it.
- **Not within 10% at the end:** the compile tasks of OkHttp (12%) and ktfmt
  (11%), of Nextcloud with JetBrains' compiler (20%, after 13 runs) and of Blixt
  with ours (35%, one run of five was slower), and the clean builds of ktfmt
  (29%, still getting faster) and OkHttp (13%) with ours.
- **The files of the other compiler** were dropped from Linux's cache of files
  before each run of Element X and of Blixt's clean builds, but not a compiler's
  own ones. A compiler that ran twice in a row could find them there. Those runs
  were at most 3% faster than the next fastest one. Later, for Pocket Casts,
  Nextcloud and OkHttp's clean builds, the files of both were dropped. Before,
  for the others, none were.
- **The desktop's file indexer** used about one core at the lowest priority
  during many runs, with both compilers. So other programs could use two cores
  there before a run.

### Runs of these series

In the order in which they ran, after a first full build. The medians are those
of the last five or three. Series that we repeated aren't here: some reached the
memory limit, OkHttp's clean builds varied at random with 4 GB, and others had
too few runs, were too far apart or didn't record how long Maestro was
compiling.

| Project | Compiler | Kotlin compile tasks, s | Clean builds, s |
| --- | --- | --- | --- |
| Element X | JetBrains 2.5.0 | 41.52, 40.49, 39.40 | – |
| Element X | Blood | 11.42, 11.19, 11.55 | – |
| Pocket Casts | JetBrains 2.5.0 | 40.67, 40.13, 38.60 | – |
| Pocket Casts | Blood | 6.64, 6.45, 6.32 | – |
| Maestro | JetBrains 2.5.0 | 22.62, 24.56, 23.28, 20.37, 20.27, 19.99, 19.91, 19.98 | 26.84, 27.16, 26.89 |
| Maestro | Blood | 11.68, 11.61, 14.07, 11.43, 11.45, 11.38, 11.30, 11.21 | 18.74, 18.96, 18.92 |
| Suwayomi | JetBrains 2.5.0 | 12.41, 10.05, 10.49, 9.66, 9.59, 9.34, 9.53, 9.18 | 25.81, 26.54, 26.73, 26.40, 26.28 |
| Suwayomi | Blood | 1.88, 1.38, 1.34, 1.34, 1.40, 1.35, 1.39, 1.35 | 18.34, 18.31, 18.32, 18.55, 18.51 |
| Blixt Wallet | JetBrains 2.5.0 | 6.21, 4.86, 4.77, 4.72, 4.19, 4.28, 4.39, 4.22, 4.37, 4.35 | 22.62, 19.18, 18.62, 20.01 |
| Blixt Wallet | Blood | 1.02, 0.93, 0.98, 0.91, 0.87, 1.23, 0.95, 1.05, 0.91, 0.91 | 17.78, 16.27, 16.02, 15.99 |
| ktlint | JetBrains 2.5.0 | 5.46, 4.46, 4.11, 3.85, 3.88, 3.79, 3.71, 3.71 | 13.24, 10.30, 9.95, 9.82 |
| ktlint | Blood | 0.64, 0.63, 0.59, 0.58, 0.59, 0.58, 0.58, 0.58 | 9.57, 8.43, 7.81, 7.74 |
| OkHttp | JetBrains 2.5.0 | 3.97, 3.32, 2.88, 3.03, 2.68, 2.64, 2.66, 2.83, 2.62, 2.55 | 36.89, 22.56, 20.00, 19.98, 20.35 |
| OkHttp | Blood | 0.72, 0.67, 0.80, 0.68, 0.69, 0.70, 0.75, 0.68, 0.70, 0.67 | 35.21, 32.89, 15.52, 17.24, 17.43, 15.47 |
| KotlinPoet | JetBrains 2.5.0 | 4.07, 3.04, 2.93, 2.70, 2.60, 2.71, 2.50, 2.49 | 3.12, 3.09, 3.23 |
| KotlinPoet | Blood | 0.38, 0.38, 0.37, 0.38, 0.37, 0.37, 0.36, 0.37 | 0.95, 0.93, 0.93 |
| Nextcloud | JetBrains 2.5.0 | 3.58, 2.76, 2.35, 2.77, 2.23, 2.92, 2.19, 2.24, 1.98, 1.96, 1.94, 2.25, 1.88 | 60.56, 60.72, 61.02 |
| Nextcloud | Blood | 0.75, 0.87, 0.63, 0.64, 0.65, 0.65, 0.62, 0.62, 0.62, 0.64, 0.66, 0.61, 0.62 | 62.99, 62.05, 58.82, 59.53 |
| ktfmt | JetBrains 2.5.0 | 3.34, 2.77, 2.30, 2.33, 2.06, 1.96, 1.92, 1.95, 1.85, 2.05 | 8.63, 4.84, 5.12, 4.75, 4.34, 4.43 |
| ktfmt | Blood | 0.23, 0.23, 0.24, 0.23, 0.23, 0.23, 0.24, 0.26, 0.23, 0.24 | 4.03, 3.61, 3.12, 3.33, 2.85, 2.59 |

### Adjustments, the same for both compilers

- **Suwayomi:** one cast in `DocumentationDsl.kt`, as JetBrains' 2.5.0 refuses
  the original. A generator gets one more module on its class path, and the task
  `ktlintFormat` is left out.
- **Blixt:** one line of the build, so that it packs the JavaScript.
- **OkHttp:** language and API version 2.2 instead of 2.1, which 2.5.0 doesn't
  take any more.
- **Suwayomi and Maestro:** the standard library 2.5.0 when they run.

### Unit tests of these projects

They ended the same with both compilers, one by one, but except in Element X and
Blixt with ours at `741b4d031`. The only difference between the compiler there
and at the measured commit is
[#600](https://github.com/smolcars/bloody-kotlin/pull/600), which fixes a class
in OkHttp's `:okhttp-testing-support` that the JVM refuses to load. We didn't
run these tests at the measured commit. Some of OkHttp's probably fail there:
with a `main` from an hour before it, 14 did, and one test process hung.

| Project | Passed | Failed | Skipped |
| --- | ---: | ---: | ---: |
| Element X | 5,031 | 0 | 16 |
| ktlint | 4,972 | 1 | 9 |
| OkHttp | 4,686 | 0 | 207 |
| Pocket Casts | 4,494 | 0 | 0 |
| ktfmt | 1,642 | 0 | 0 |
| Maestro | 1,539 | 0 | 8 |
| KotlinPoet | 1,150 | 0 | 67 |
| Nextcloud | 807 | 0 | 3 |
| Suwayomi | 624 | 0 | 11 |
| Blixt Wallet | 8 | 0 | 0 |

- **Partial projects:** JetBrains' compiler built what is left out here too. In
  Nextcloud that's the production code that the tests run against, and in
  Suwayomi the test code of `:server`.
- **OkHttp:** 942 of the passed tests and 28 of the skipped ones are in the
  measured modules. The rest are those of `:okhttp`. JetBrains' compiler built
  that module and its tests both times.
- **ktlint:** ours compiled all tests. They ran against the five modules left
  out as JetBrains' compiler built them. The one that fails does so with both.
- **Android apps:** only the debug variant that is measured.
- **Not run with either:** OkHttp's `java9Test`, ktlint's `testOnJdk17` and
  `testOnJdk21`, ktfmt's `traceNativeImageTests` and tests that need a device.

## Generated programs

Programs of 31 and 301 generated files, without Gradle, on the same Apple M4.
Both compilers had four threads, JetBrains' for its backend. It had a heap limit
of 2 GiB, and 600 MB for compiled code when it kept running. Without the latter
it drops compiled code again and again and takes much longer.

"Started fresh" is the median of 10 compiles of 31 files and 5 of 301. "Kept
running" is that of the later half of 20 and 10 compiles in a row, but its
memory is the highest of all of them. Ours starts a new process when its memory
is large, here after each compile of 301 files. So it gains nothing there from
running on. [README](../README.md#speed-and-memory) has the table.

The same script on a [free GitHub
runner](https://github.com/smolcars/bloody-kotlin/actions/runs/52493318970) with
four ARM cores, for anybody to repeat:

| Program | Compiler | Compile time | CPU time | Peak memory |
| --- | --- | ---: | ---: | ---: |
| 31 files, started fresh | **Blood** | 0.22 s | 0.58 s | 140 MiB |
| | JetBrains 2.5.0 | 20.0 s | 58.3 s | 906 MiB |
| 31 files, kept running | **Blood** | 0.19 s | 0.53 s | 304 MiB |
| | JetBrains 2.5.0 | 4.60 s | 7.56 s | 1,176 MiB |
| 301 files, started fresh | **Blood** | 1.84 s | 5.30 s | 849 MiB |
| | JetBrains 2.5.0 | 70.3 s | 176 s | 2,065 MiB |
| 301 files, kept running | **Blood** | 1.87 s | 5.43 s | 859 MiB |
| | JetBrains 2.5.0 | 40.8 s | 62.0 s | 2,466 MiB |

To repeat it, check out the branch `bench/finished-tree-readme`, set
`KOTLIN_HOME` to the folder of kotlinc 2.5.0 and `BLOODY_KOTLIN_WORK` to an
existing folder for what it writes, and run `python3 bench/readme.py COMPILER`.
