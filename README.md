<h1>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/images/wordmark-dark.svg">
    <img src="docs/images/wordmark.svg" width="400" alt="bloody-kotlin">
  </picture>
</h1>

A native Kotlin/JVM compiler for Kotlin 2.5.0, written in
[Blood](https://github.com/anomalyco/blood). It turns Kotlin source into JVM
class files without running on the JVM itself.

We started with [kotlin-compiler-go](https://github.com/barteo/kotlin-compiler-go)
(`kc`), fixed it on real Android apps and translated it to Blood. The
[compiler](compiler/) is now maintained directly in Blood and needs no Go.

> [!WARNING]
> **This is an experiment. Do not use it for production or release builds.**
>
> - **Expect new projects to fail.** It builds the nine apps we fixed it
>   against. The two apps we held back as a surprise test both failed.
> - **Tested on Apple Silicon.** Linux x86-64 passed the native tests, some of
>   the compiler tests and the unit tests of ten projects, six of them compiled
>   only in part. On Windows it has only compiled a few small programs.
> - **Kotlin 2.5.0 for the JVM and Android only.** No Kotlin/Native, JS or Wasm.
> - **[Server mode](docs/RUNTIME.md#server-mode) is experimental.** Use a fresh
>   process per compile for Android.

## Status

| Check | Result |
| --- | --- |
| Target Android apps | ✅ 9 of 9 build, and open on an Android 16 emulator |
| Unit tests in those apps | ✅ All 15,168 outcomes match JetBrains Kotlin |
| Kotlin conformance reports | ✅ All 8 match the recorded ones |
| Two other apps we made no fixes for | ❌ Neither builds |

"Match" includes tests that are skipped or fail on both sides. The recorded
outcomes are those of `kc` with our fixes, just before the move to Blood. They have a few
[known differences from JetBrains Kotlin](docs/BASELINES.md#jetbrains-test-data).

## Tested apps

Each app is a debug build with every Kotlin file compiled by bloody-kotlin and
no fallback to JetBrains' compiler. "Opens" means the first screen appeared
without a crash. We did not test the apps beyond that.

| App | Kotlin files | Tests passed | Skipped | Failed | Opens |
| --- | ---: | ---: | ---: | ---: | :---: |
| [Element X](https://github.com/element-hq/element-x-android) | 4,781 | 5,031 | 16 | 0 | ✅ |
| [Tasks](https://github.com/tasks/tasks) | 2,507 | 4,757 | 3 | 2 | ✅ |
| [Mihon](https://github.com/mihonapp/mihon) | 1,323 | 151 | 0 | 0 | ✅ |
| [Wikipedia](https://github.com/wikimedia/apps-android-wikipedia) | 1,100 | 514 | 0 | 0 | ✅ |
| [Blixt Wallet](https://github.com/smolcars/blixt-wallet) | 789 | 8 | 0 | 0 | ✅ |
| [noah](https://github.com/smolcars/noah) | 661 | 4,504 | 0 | 0 | ✅ |
| [LibreTube](https://github.com/libre-tube/LibreTube) | 504 | 9 | 0 | 0 | ✅ |
| [Now in Android](https://github.com/android/nowinandroid) | 268 | 170 | 0 | 3 | ✅ |
| [Fossify Gallery](https://github.com/FossifyOrg/Gallery) | 121 | 0 | 0 | 0 | ✅ |

The five failures also happen with JetBrains Kotlin. Gallery has no unit
tests. A file compiled for two targets counts twice. Some apps needed small
[build adjustments](docs/APPS.md#adjustments-applied-equally), applied to both compilers.

We also test against six projects that aren't apps, and against two more apps,
Pocket Casts and Nextcloud. bloody-kotlin compiles all of them but ktlint, where
five modules need the compiler plugin Poko. It refused 12 modules in five of
the others when we ran the unit tests, so JetBrains' compiler built those then,
as it did with ktlint's. Since then we have only compiled the 12 on their own.
Every unit test we ran ends as with JetBrains Kotlin, including ktlint's one
failure. In OkHttp, 3,744 of the passed tests are in a module that JetBrains'
compiler built, with the tests themselves.

| Project | Kotlin files by bloody-kotlin | Tests passed | Skipped | Failed |
| --- | ---: | ---: | ---: | ---: |
| [Pocket Casts](https://github.com/Automattic/pocket-casts-android/tree/ef481eefe27cb4cf81060fc5fc1b9e3a773c508e) | all 2,726 | 4,494 | 0 | 0 |
| [Suwayomi](https://github.com/Suwayomi/Suwayomi-Server/tree/c10e0a66367bf4053de972d4f55dfeaa27f5ac41) | all 712 | 624 | 11 | 0 |
| [Maestro](https://github.com/mobile-dev-inc/Maestro/tree/0d4114241c437a476bd0ae873bc3d219842cc225) | all 559 | 1,539 | 8 | 0 |
| [ktlint](https://github.com/pinterest/ktlint/tree/cfb5f4de1e8ae2ead7de1aab2ac652c872ea2664) | 326 of 411 | 4,972 | 9 | 1 |
| [OkHttp](https://github.com/square/okhttp/tree/2fe847b8d81f538f6429486df6c45169db230617) | all 727 | 4,686 | 207 | 0 |
| [KotlinPoet](https://github.com/square/kotlinpoet/tree/eddf56c2dc83409693b3281a6f7e57ee2feea7e4) | all 122 | 1,150 | 67 | 0 |
| [ktfmt](https://github.com/facebook/ktfmt/tree/4bfb4059f2ff3435c1ef92290baffadab5efc7f4) | all 89 | 1,642 | 0 | 0 |
| [Nextcloud](https://github.com/nextcloud/android/tree/68d622f22c7ee649741c16c9b8a14fcc85f774d9) | all 1,184 | 807 | 3 | 0 |

We also tried two apps once each as a surprise test, without fixing anything
for them. [Both failed](docs/BASELINES.md#held-out-apps).
[Home Assistant](https://github.com/home-assistant/android) hit nine compiler
errors in one module. [StreetComplete](https://github.com/streetcomplete/StreetComplete)
needs Kotlin's All-open plugin.

## Speed and memory

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/benchmark-dark.svg">
  <img src="docs/images/benchmark-light.svg" width="760" alt="Bar charts. Seconds with Blood and with JetBrains. Kotlin alone: Tasks 7.0 and 45.8, noah 2.7 and 20.9, Wikipedia 2.7 and 19.7, Mihon 3.3 and 16.9, LibreTube 0.88 and 5.2, Now in Android 1.2 and 4.0, Fossify Gallery 0.39 and 2.5. Whole clean build: Tasks 30.2 and 51.7, noah 8.1 and 22.6, Wikipedia 15.0 and 31.4, Mihon 12.8 and 25.7, LibreTube 6.3 and 11.1, Fossify Gallery 6.0 and 7.5.">
</picture>

### Android apps on an Apple M4

| App | Kotlin alone: JetBrains | Blood | Peak memory: JetBrains | Blood | Clean build: JetBrains | Blood |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Tasks | 45.8 s | **7.0 s** | 5,193 MiB | **1,531 MiB** | 51.7 s | **30.2 s** |
| noah | 20.9 s | **2.7 s** | 3,775 MiB | **1,118 MiB** | 22.6 s | **8.1 s** |
| Wikipedia | 19.7 s | **2.7 s** | 4,293 MiB | **1,645 MiB** | 31.4 s | **15.0 s** |
| Mihon | 16.9 s | **3.3 s** | 3,591 MiB | **1,240 MiB** | 25.7 s | **12.8 s** |
| LibreTube | 5.2 s | **0.88 s** | 2,404 MiB | **559 MiB** | 11.1 s | **6.3 s** |
| Now in Android | 4.0 s | **1.2 s** | 4,198 MiB | **173 MiB** | – | – |
| Fossify Gallery | 2.5 s | **0.39 s** | 3,816 MiB | **353 MiB** | 7.5 s | **6.0 s** |

"Kotlin alone" compiles all Kotlin of the app and its unit tests again, and next
to nothing else. JetBrains' compiler was warmed up in Kotlin's daemon, with the
heap that the app gives it. Ours started fresh for each task, as our Gradle hook
does by default. Its memory was looked at every 0.2 seconds, so the real peak
can be higher where many short tasks overlap, as in Now in Android and OkHttp.

A clean build gains less, as much of it is other work. Those of Now in Android
took between 11 and 50 seconds, too random to compare. The times of Tasks are
medians of three runs, with less time to warm up than the others had.

Everything was compiled each time. We didn't measure builds after a small
change, where JetBrains' compiler only compiles a part again.

### Apps, libraries and tools on a Ryzen 9 7900X

| Project | Kotlin alone: JetBrains | Blood | Peak memory: JetBrains | Blood | Clean build: JetBrains | Blood |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Element X | 40.5 s | **11.4 s** | 6,264 MiB | **628 MiB** | – | – |
| Pocket Casts, 74 of 78 tasks | 40.1 s | **6.45 s** | 5,858 MiB | **506 MiB** | – | – |
| Maestro, 19 of 20 tasks | 20.0 s | **11.4 s** | 2,406 MiB | **251 MiB** | 26.9 s | **18.9 s** |
| Suwayomi, 6 of 8 tasks | 9.53 s | **1.35 s** | 3,706 MiB | **814 MiB** | 26.4 s | **18.5 s** |
| Blixt Wallet | 4.35 s | **0.95 s** | 4,742 MiB | **182 MiB** | 19.2 s | **16.0 s** |
| ktlint, 29 of 34 tasks | 3.79 s | **0.58 s** | 3,626 MiB | **355 MiB** | 9.95 s | **7.81 s** |
| OkHttp, 38 of 42 tasks | 2.64 s | **0.70 s** | 4,050 MiB | **104 MiB** | 20.0 s | **17.2 s** |
| KotlinPoet | 2.60 s | **0.37 s** | 2,796 MiB | **286 MiB** | 3.12 s | **0.93 s** |
| Nextcloud, 2 of 3 tasks | 1.96 s | **0.62 s** | 3,251 MiB | **192 MiB** | – | – |
| ktfmt | 1.95 s | **0.24 s** | 2,350 MiB | **133 MiB** | 4.43 s | **2.85 s** |

Where the table names a part of the compile tasks, ours couldn't compile the
others at the measured commit, `f90baa115`. Now it can, except for ktlint's.
They aren't in the numbers for Kotlin alone. JetBrains' compiler built them both
times, which counts in the clean build. The two tasks of Nextcloud have only 81
of its 1,184 files, so we leave out its clean build. Those of
Element X and Pocket Casts reached the memory limit of 18 GB that we had set.

About ten of Maestro's 20.0 and 11.4 seconds aren't compiling: a task that packs
a jar runs in between. Compiling alone took 9.98 seconds with JetBrains'
compiler and 1.23 with ours. Element X and Pocket Casts have three runs, with
less time to warm up. Blixt's C++ and JavaScript aren't built again in its clean
builds. OkHttp's unit tests pass with a fix that our compiler got after these
measurements.

### Generated programs, without Gradle

| Program | Compiler | Compile time | CPU time | Peak memory |
| --- | --- | ---: | ---: | ---: |
| 31 files, started fresh | **Blood** | 0.09 s | 0.28 s | 123 MiB |
| | JetBrains 2.5.0 | 6.83 s | 28.7 s | 919 MiB |
| 31 files, kept running | **Blood** | 0.08 s | 0.25 s | 279 MiB |
| | JetBrains 2.5.0 | 1.27 s | 3.5 s | 1,263 MiB |
| 301 files, started fresh | **Blood** | 0.76 s | 2.30 s | 826 MiB |
| | JetBrains 2.5.0 | 21.2 s | 89.6 s | 2,122 MiB |
| 301 files, kept running | **Blood** | 0.75 s | 2.32 s | 828 MiB |
| | JetBrains 2.5.0 | 10.5 s | 21.3 s | 2,598 MiB |

These ran on the Apple M4 too, with four threads (in JetBrains' compiler for its
backend) and a heap limit of 2 GiB for it. Each program ran correctly
afterwards.

All numbers were measured on 29 December 2026 at `f90baa115`. They are medians,
except the memory of "kept running", which is the highest of all its compiles.
[docs/BENCHMARKS.md](docs/BENCHMARKS.md) has the runs of all projects, the
settings and what limits these numbers, and [docs/APPS.md](docs/APPS.md#measure)
how to repeat them.

## Compiler plugins

| Plugin | Supported |
| --- | :---: |
| Jetpack Compose | ✅ |
| kotlinx.serialization | ✅ |
| Parcelize | ✅ |
| Metro | ✅ |
| KSP | ✅ Runs separately, and we compile the code it generates |
| All-open | ❌ |

Support covers what the tested apps use, so some options may be missing. In
strict mode, the Gradle hook stops the build when it finds a plugin it does
not support.

## Build the compiler

Put [Blood 0.0.28](https://github.com/anomalyco/blood/releases/tag/v0.0.28),
and Clang on `PATH`. Set `BLOODY_KOTLIN_WORK` to an
existing private directory with an absolute path and enough disk space. Then run this
from the checkout.

```sh
set -eu
work=${BLOODY_KOTLIN_WORK:?}
export TMPDIR="$work/tmp"
export BLOOD_CACHE_DIR="$work/cache/blood"
test -d "$work"
mkdir -p "$TMPDIR" "$work/bin"
(cd tools/proof && blood build -o "$work/bin/proof")
"$work/bin/proof" build
"$work/bin/bloody-kotlin" -kotlin-version
```

It should print `2.5.0`. To run the tests, see the
[maintainer guide](docs/INDEPENDENCE.md#verification).

## Compile a Kotlin program

You also need JDK 21, and `KOTLIN_HOME` set to a Kotlin 2.5.0 distribution for
its standard library. This example prints `OK`.

```sh
set -eu
work=${BLOODY_KOTLIN_WORK:?}
export TMPDIR="$work/tmp"
demo=$(mktemp -d "$TMPDIR/demo.XXXXXXXX")
stdlib="$KOTLIN_HOME/lib/kotlin-stdlib.jar"
echo 'fun main() = println(listOf("O", "K").joinToString(""))' > "$demo/Main.kt"
"$work/bin/bloody-kotlin" -cp "$stdlib" -d "$demo/out" "$demo/Main.kt"
java -Xverify:all -cp "$demo/out:$stdlib" MainKt
```

To build an Android app, follow the [app instructions](docs/APPS.md).

## Documentation

| Document | What's in it |
| --- | --- |
| [Maintainer guide](docs/INDEPENDENCE.md) | Where the code lives and how to test it |
| [Review rounds and handoffs](docs/REVIEWS.md) | How many reviews a change gets and what to leave for the next agent |
| [Runtime and server](docs/RUNTIME.md) | How memory works, server mode and its limits |
| [Android apps](docs/APPS.md) | How to rebuild the tested apps |
| [Reference results](docs/BASELINES.md) | JetBrains' results and known failures |
| [Plan](docs/PLAN.md) | Pinned versions, remaining work and what a change must pass |

The reports from the original port and the move to Blood are in the
[archived docs](https://github.com/smolcars/bloody-kotlin/tree/de06aa2/docs).

## Credits and license

This project builds on [kc](https://github.com/barteo/kotlin-compiler-go) by its
authors and contributors. Our own work is under the [MIT license](LICENSE). Code
that comes from kc, including our patches and the translated compiler, stays
under Apache 2.0. See [NOTICE.md](NOTICE.md) for all sources and terms.

This is an independent project, not affiliated with JetBrains, Go or Blood.
