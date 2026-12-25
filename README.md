# bloody-kotlin

A native Kotlin/JVM compiler for Kotlin 2.5.0, written in
[Blood](https://github.com/anomalyco/blood). It turns Kotlin source into JVM
class files without running on the JVM itself.

We started with [kotlin-compiler-go](https://github.com/barteo/kotlin-compiler-go)
(`kc`), fixed it on real Android apps and translated it to Blood.
The [compiler](compiler/) is now maintained directly in Blood. Building
and testing it requires no Go installation or separate kc checkout.

> [!WARNING]
> **This is an experiment. Do not use it for production or release builds.**
>
> - **Expect new projects to fail.** It builds the nine apps we fixed it
>   against. The two apps we held back as a surprise test both failed.
> - **Limited platform coverage.** The full suite ran on Apple Silicon.
>   Linux x86-64 passed [a subset of checks](docs/NATIVE.md#4d-verification).
>   Windows remains untested.
> - **Kotlin 2.5.0 for the JVM and Android only.** No Kotlin/Native, JS or Wasm.
> - **Server mode is experimental.** Use a fresh process per compile for Android.
>   See [the server checks and limits](docs/NATIVE.md#server-checks).

## Status

| Check | Result |
| --- | --- |
| Target Android apps | ✅ 9 of 9 build, and open on an Android 16 emulator |
| Unit tests in those apps | ✅ All 15,168 outcomes match JetBrains Kotlin |
| Compiler tests | ✅ All 6,219 outcomes match the Gate 2 baseline |
| Kotlin conformance reports | ✅ All 8 match the Gate 2 baseline |
| Held-out Android apps | ❌ 0 of 2 build |

"Match" includes tests that are skipped or fail on both sides. The Go compiler
has [known differences from JetBrains Kotlin](docs/BASELINES.md#jetbrains-test-data),
and this one shares them. See the [independence checks](docs/INDEPENDENCE.md) and [Gate 2 report](docs/GATE2.md).

## How it works

```mermaid
flowchart LR
    blood["Blood source<br/>compiler/ and rt/"] --> compiler["bloody-kotlin"]
    blood --> tests["verify-kotlin"]
    kt[".kt files"] --> compiler
    compiler --> classes[".class files"]
    tests --> reports["Test results"]
```

Edit the same [Blood source](compiler/) for the CLI and tests. The
[build script](tools/build_blood.py) selects the entry point in a private
copy and records the source and executable hashes.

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

We tried two more apps once each and made no fixes for them:

| Held-out app | Result | Why |
| --- | --- | --- |
| [Home Assistant](https://github.com/home-assistant/android) | ❌ Failed | Nine compiler errors in one module, and four lint tests failed |
| [StreetComplete](https://github.com/streetcomplete/StreetComplete) | ❌ Failed | Needs Kotlin's All-open plugin, which is not supported |

## Speed and memory

These measurements are from [Gate 2](docs/GATE2.md#warm-compiler-measurements),
before the move to a shared source tree.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/benchmark-dark.svg">
  <img src="docs/images/benchmark-light.svg" width="760" alt="Bar charts. Compile time: Blood 114 ms, Go 100 ms, JetBrains 1,775 ms. Peak memory: Blood 724 MiB, Go 162 MiB, JetBrains 962 MiB.">
</picture>

| Compiler | Compile time | CPU time | Peak memory |
| --- | ---: | ---: | ---: |
| **Blood** | 114 ms | 359 ms | 724 MiB |
| Go (kc) | 100 ms | 303 ms | 162 MiB |
| JetBrains 2.5.0 | 1,775 ms | 5,207 ms | 962 MiB |

These are medians of six runs on a small generated program with 31 files. All
three compilers were already warmed up and stayed running between compiles.
At Gate 2 Blood's memory rose from 278 to 925 MiB over nine compiles.
The current server reclaims request storage. See [the latest measurements
and tradeoffs](docs/NATIVE.md#server-checks). The numbers above describe
the earlier compiler and do not predict full Android build times.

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
strict mode, the Gradle integration stops the build when it finds a plugin
it does not support.

## Build the compiler

Put [Blood 0.0.22](https://github.com/anomalyco/blood/releases/tag/v0.0.22),
Clang and Python 3.9 or later on `PATH`. Set `BLOODY_KOTLIN_WORK` to an
existing absolute directory on a mounted external volume. From this
checkout run the following commands.

```sh
set -eu
work=${BLOODY_KOTLIN_WORK:?}
export PYTHONDONTWRITEBYTECODE=1
PYTHONPATH=tools/apps python3 -c 'from artifacts import workspace; workspace()'
export TMPDIR="$work/tmp"
mkdir -p "$TMPDIR"
python3 tools/build_blood.py
"$work/bin/bloody-kotlin" -kotlin-version
```

The expected result is `2.5.0`. See the [verification guide](docs/INDEPENDENCE.md)
for the test executable and its dependencies.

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
| [Independent build](docs/INDEPENDENCE.md) | Current source layout, checks and results |
| [Gate 2](docs/GATE2.md) | Original app, compiler and speed results |
| [Archived patches](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches) | Every fix to the Go compiler and how to test it |
| [Translation](docs/TRANSLATION.md) | How we translated the compiler, and the runtime's limits |
| [Android apps](docs/APPS.md) | How to rebuild the tested apps |
| [Reference results](docs/BASELINES.md) | JetBrains' results and known failures |
| [Plan](docs/PLAN.md) | Pinned versions and acceptance criteria |

## Credits and license

This project builds on [kc](https://github.com/barteo/kotlin-compiler-go) by its
authors and contributors. Our own work is under the [MIT license](LICENSE). Code
that comes from kc, including our patches and the translated compiler, stays
under Apache 2.0. See [NOTICE.md](NOTICE.md) for all sources and terms.

This is an independent project, not affiliated with JetBrains, Go or Blood.
