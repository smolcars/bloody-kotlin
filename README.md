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
> - **Tested on Apple Silicon.** Linux x86-64 passed the native tests and some
>   of the compiler tests. It has never run on Windows.
> - **Kotlin 2.5.0 for the JVM and Android only.** No Kotlin/Native, JS or Wasm.
> - **[Server mode](docs/RUNTIME.md#server-mode) is experimental.** Use a fresh
>   process per compile for Android.

## Status

| Check | Result |
| --- | --- |
| Target Android apps | ✅ 9 of 9 build, and open on an Android 16 emulator |
| Unit tests in those apps | ✅ All 15,168 outcomes match JetBrains Kotlin |
| Compiler tests | ✅ All 6,219 outcomes match the recorded ones |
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

We also test against two projects that aren't apps. Their main and test code is
compiled in full by bloody-kotlin, and every test ends as with JetBrains Kotlin.

| Project | Kotlin files | Tests passed | Skipped | Failed |
| --- | ---: | ---: | ---: | ---: |
| [KotlinPoet](https://github.com/square/kotlinpoet/tree/eddf56c2dc83409693b3281a6f7e57ee2feea7e4) | 122 | 1,150 | 67 | 0 |
| [ktfmt](https://github.com/facebook/ktfmt/tree/4bfb4059f2ff3435c1ef92290baffadab5efc7f4) | 89 | 1,642 | 0 | 0 |

We also tried two apps once each as a surprise test, without fixing anything
for them. [Both failed](docs/BASELINES.md#held-out-apps).
[Home Assistant](https://github.com/home-assistant/android) hit nine compiler
errors in one module. [StreetComplete](https://github.com/streetcomplete/StreetComplete)
needs Kotlin's All-open plugin.

## Speed and memory

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/benchmark-dark.svg">
  <img src="docs/images/benchmark-light.svg" width="760" alt="Bar charts for 301 files. Compile time: Blood 1.7 s started fresh and 2.5 s kept running, JetBrains 21.6 s and 16.2 s. Peak memory: Blood 1,000 MiB and 3,249 MiB, JetBrains 1,872 MiB and 2,559 MiB.">
</picture>

| Program | Compiler | Compile time | CPU time | Peak memory |
| --- | --- | ---: | ---: | ---: |
| 31 files, started fresh | **Blood** | 0.21 s | 0.40 s | 280 MiB |
| | JetBrains 2.5.0 | 6.23 s | 22.8 s | 676 MiB |
| 31 files, kept running | **Blood** | 0.32 s | 0.58 s | 717 MiB |
| | JetBrains 2.5.0 | 1.36 s | 3.9 s | 1,066 MiB |
| 301 files, started fresh | **Blood** | 1.74 s | 2.97 s | 1,000 MiB |
| | JetBrains 2.5.0 | 21.6 s | 77.5 s | 1,872 MiB |
| 301 files, kept running | **Blood** | 2.52 s | 4.65 s | 3,249 MiB |
| | JetBrains 2.5.0 | 16.2 s | 55.9 s | 2,559 MiB |

Our Gradle hook starts a fresh compiler for each task by default. JetBrains'
compiler normally stays running between builds. Ours collected garbage between
compiles when these numbers were measured. Now it
[ends when its memory is large](docs/RUNTIME.md#server-mode) and starts again.

These are medians of 4 to 10 runs on an Apple M4 with 24 GB of memory,
measured on 25 December 2026 at `a9e927d`. The programs are generated, both
compilers used four threads, and JetBrains had a 2 GiB heap limit. Every
result ran correctly on the JVM. Full Android builds gain much less, because
they spend most of their time on other work.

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

Put [Blood 0.0.26](https://github.com/anomalyco/blood/releases/tag/v0.0.26),
and Clang on `PATH`. Set `BLOODY_KOTLIN_WORK` to an
existing absolute directory on a mounted external volume. Then run this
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
