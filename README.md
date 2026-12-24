# bloody-kotlin

A Kotlin/JVM compiler for Kotlin 2.5.0, written in
[Blood](https://github.com/anomalyco/blood) by translating a patched copy of
[kc](https://github.com/barteo/kotlin-compiler-go). The native executable
compiles Kotlin to JVM class files. Go is required to regenerate the compiler.

The [Go compiler](docs/GO.md) passed Gate 1. The [Blood compiler](docs/GATE2.md)
passed Gate 2 on Blood 0.0.22. It matched Go on 6,219 compiler test
outcomes and eight Kotlin conformance reports. All nine Android apps,
including Blixt Wallet, built without compiler fallback and opened on
Android 16. All 15,168 unit-test outcomes matched JetBrains Kotlin 2.5.0.

Two additional [held-out builds](docs/GATE2.md#held-out-trials) failed.
Home Assistant had compilation and lint test failures. StreetComplete
requires the unsupported Kotlin All-open plugin.

## Build the compiler

Use Python 3.9 or later, Git, Go 1.27.2, Clang and
[Blood 0.0.22](https://github.com/anomalyco/blood/releases/tag/v0.0.22).
Put the tools on `PATH`. Set `BLOODY_KOTLIN_WORK` to an
existing absolute directory on a mounted external volume. Start in the
repository root. For a new workspace, fetch just the compiler source.

```sh
set -eu
work=${BLOODY_KOTLIN_WORK:?}
export PYTHONDONTWRITEBYTECODE=1
PYTHONPATH=tools/apps python3 -c 'from run import workspace; workspace()'
export TMPDIR="$work/tmp"
mkdir -p "$TMPDIR" "$work/home" "$work/src"
git clone https://github.com/barteo/kotlin-compiler-go.git "$work/src/kc"
git -C "$work/src/kc" checkout --detach a7c399348f5bd04eb8757572908e6fdac9b75885
```

Build from the pinned checkout. The script applies the [patches](patches/README.md)
to a fresh copy, compares two generations and builds the native executable.

```sh
set -eu
export PYTHONDONTWRITEBYTECODE=1
python3 tools/build_blood.py
"$BLOODY_KOTLIN_WORK/bin/bloody-kotlin" -kotlin-version
```

## Compile a Kotlin program

Use JDK 21 and set `KOTLIN_HOME` to the Kotlin 2.5.0 distribution for its
standard library. This example prints `OK`. It uses a fresh output directory.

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

Use a fresh process per compile. The [runtime](docs/TRANSLATION.md#explicit-collection)
does not automatically collect unused memory between requests.

## Verification and source

- [Pinned inputs and acceptance criteria](docs/PLAN.md)
- [Compiler tests and translation details](docs/TRANSLATION.md)
- [Android build instructions and compiler verification](docs/APPS.md)
- [Reference results and known failures](docs/BASELINES.md)
- [Licenses and upstream credits](NOTICE.md)
