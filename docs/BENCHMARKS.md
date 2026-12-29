# Benchmarks of 29 December 2026

JetBrains' Kotlin 2.5.0 against our compiler at `f90baa115`, a release build
with thin LTO. [README](../README.md#speed-and-memory) has the short version.
The two computers aren't comparable with each other.

## Method

`proof bench-app` built each project with both compilers, from the same sources
and with the same options. [APPS.md](APPS.md#measure) describes what it does and
how to repeat it.

- **Before a number counts:** `proof build-app` built the Android app with ours,
  every Kotlin file, without a fallback, and each unit test ended as with
  JetBrains' compiler. Three tests in Now in Android and two in Tasks fail with
  both, and Gallery has none. The unit tests of the projects on the Ryzen are
  below.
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

## Libraries and tools on a Ryzen 9 7900X

12 cores and 24 threads, 29 GiB of memory, Linux 7.0, in a container with Ubuntu
24.04. The Gradle hook was that of
[#596](https://github.com/smolcars/bloody-kotlin/pull/596). Six more projects
are being measured there. Every single run follows with them.

| Project | Compiler | Kotlin compile tasks, s | CPU time, s | Peak memory, MiB | Clean build, s |
| --- | --- | ---: | ---: | ---: | ---: |
| ktlint, 29 of 34 modules | JetBrains 2.5.0 | 3.79 (3.71–3.88) | 12.2 | 3,626 | 9.9 (9.8–10.3) |
| | **Blood** | 0.58 (0.58–0.59) | 3.7 | 355 | 7.8 (7.7–8.4) |
| OkHttp, 38 of 42 modules | JetBrains 2.5.0 | 2.64 (2.55–2.83) | 9.8 | 4,050 | – |
| | **Blood** | 0.70 (0.67–0.75) | 2.8 | 104 | – |
| KotlinPoet, all 7 modules | JetBrains 2.5.0 | 2.60 (2.49–2.71) | 7.8 | 2,796 | 3.1 (3.1–3.2) |
| | **Blood** | 0.37 (0.36–0.38) | 1.9 | 286 | 0.9 (0.9–1.0) |
| ktfmt, all 3 modules | JetBrains 2.5.0 | 1.95 (1.85–2.05) | 4.9 | 2,350 | 4.4 (4.3–4.7) |
| | **Blood** | 0.24 (0.23–0.26) | 0.8 | 133 | 2.9 (2.6–3.3) |

- **OkHttp and ktlint are partial.** Only the modules that both compile are
  measured. The project's own compiler builds the others, both times.
- **OkHttp has no time for a clean build.** The four modules left out have 515
  of its 727 files. The build took 17 to 43 seconds with ours and 20 to 44 with
  JetBrains' compiler, at random.
- **ktlint** applies Poko's compiler plugin to every module. Ours leaves it out
  of the 29 measured ones, which don't use it. JetBrains' compiler loads it.
- **Not within 10% at the end:** the compile tasks of OkHttp (12%) and ktfmt
  (11%), and ktfmt's clean builds with ours (28%, still getting faster).
- **The desktop's file indexer** used one core at the lowest priority during all
  runs, with both compilers. So other programs could use two cores there before
  a run.

### Unit tests of these projects

They ended the same with both compilers, one by one, but with ours at
`741b4d031`. The only difference between the compiler there and at the measured
commit is [#600](https://github.com/smolcars/bloody-kotlin/pull/600), which
fixes a class in OkHttp's `:okhttp-testing-support` that the JVM refuses to
load. We didn't run the tests at the measured commit. Some of OkHttp's probably
fail there: with a `main` from an hour before it, 14 did, and one test process
hung.

| Project | Passed | Failed | Skipped |
| --- | ---: | ---: | ---: |
| OkHttp | 4,686 | 0 | 207 |
| KotlinPoet | 1,150 | 0 | 67 |
| ktfmt | 1,642 | 0 | 0 |
| ktlint | 4,972 | 1 | 9 |

- **OkHttp:** 942 of the passed tests and 28 of the skipped ones are in the
  measured modules. The rest are those of `:okhttp`. JetBrains' compiler built
  that module and its tests both times.
- **ktlint:** ours compiled all tests. They ran against the five modules left
  out as JetBrains' compiler built them. The one that fails does so with both.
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
