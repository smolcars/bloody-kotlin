# Reproducing an app run

The [matrix](apps.tsv) pins one debug variant per checkout. Run this harness
locally. It needs [`proof`](INDEPENDENCE.md#tools-in-blood), Git, Git LFS, Bash, zip and unzip, the app's
normal build dependencies and JDKs. The Android builds and tests can execute arbitrary code. Use an
isolated environment without credentials. Raw reports, logs and APKs stay
in the private work folder.

## Setup

1. Set `BLOODY_KOTLIN_WORK` to the absolute path of a private work directory
   with room for the app copies. Set `TMPDIR` to its `tmp` subdirectory.
   Run `proof fetch-apps` from the repository root to fetch or check the
   source pins.
2. Place a separate Android SDK in `tools/sdk` under the work folder. Provide
   JDK 21 through `JAVA_HOME` and `JAVA21_HOME`. List additional toolchain
   paths in the private `cache/gradle/gradle.properties` if needed. Match the
   exact Gradle JVM version in the baseline. Use the
   SDK and build tools requested by each pinned app. SDK downloads by the
   Android plugin are disabled.
3. The runner uses `cache/gradle` as its Gradle home. Run
   `proof check-gradle --reference` before building any app. It
   resolves the [compiler, plugins and their libraries](../tools/apps/reference-jars.gradle)
   from Maven Central in a separate Gradle project, then runs the check below.
   The reference hook checks the [JAR hashes](../tools/apps/reference.sha256)
   before using the pinned compiler, libraries and Kotlin plugins.
   A private copy of a populated cache can avoid downloading artifacts again.
4. For Blood, follow the [standalone build](../README.md#build-the-compiler).
   The runner verifies the executable, Blood toolchain, source, build script
   and [Gradle hook](../tools/apps/use-kc.init.gradle.kts) against the saved
   build record before and after each app. Rebuild after changes. The
   JetBrains reference needs no Blood executable.

### Blixt Wallet dependencies

Use Node 24 and Bun 1.4.2 on the build host. Include `node`, `bun` and
`bunx` on the build path. Gradle calls `bunx` for React Native module
discovery. Prepare the pinned copy once.
Use the app's lockfile and the Android target of its native library
downloader. The downloader verifies the archive against its checksum.
The Android SDK needs NDK 28.2.13676358 and CMake 3.22.1.

```sh
set -eu
work=${BLOODY_KOTLIN_WORK:?}
cd "$work/apps/blixt"
export HOME="$work/home" TMPDIR="$work/tmp" TMP="$work/tmp" TEMP="$work/tmp"
export XDG_CACHE_HOME="$work/cache" BUN_INSTALL_CACHE_DIR="$work/cache/bun"
export BUN_RUNTIME_TRANSPILER_CACHE_PATH="$work/cache/bun-transpiler"
export npm_config_cache="$work/cache/npm"
bun install --frozen-lockfile --ignore-scripts
node node_modules/react-native-turbo-lnd/fetch-lnd.js --targets=android
```

## Run

```sh
proof check-gradle
proof build-app noah reference
proof build-app noah blood
```

`proof check-gradle` builds [small projects](../tools/apps/projects) with a
pinned Gradle 9.3.1. The first one has an older Kotlin Gradle plugin, two
repeated compiler flags and a module that names itself in them. JetBrains' 2.5.0
has to compile both of its modules and its JUnit test has to pass, then the same
with our compiler. After that it makes builds that Gradle finds good but the
audit must reject: with the classes of an earlier build, without one of the
compile tasks, with a test task that nobody asked for and with Gradle's own
compiler. The other projects check what the hook does with KSP and the Redacted
plugin.

Home Assistant and StreetComplete were [tried once](BASELINES.md#held-out-apps).
`proof` refuses to build them. The runner that built them, with what it had to
change and to except, is `tools/apps/run.py` in
[an older commit](https://github.com/smolcars/bloody-kotlin/tree/38adecf79/tools/apps).

Each invocation records its own directory in `results`. It contains the
private Gradle log and task events. Successful runs also save an inventory of
Kotlin sources, compiler and APK hashes, JVM test tasks and individual test
outcomes. The first successful reference sets the app's baseline. Later
runs compare against that file. Preserve failed runs for diagnosis. Do not
replace a baseline to resolve a mismatch.

On a failed candidate compilation, the wrapper saves the working directory
and exact arguments in a private `failed-*.json` file beside the log. Use it
to reproduce that module while the generated sources and dependencies still
exist. Redirect `-d` to a fresh work directory for each reproduction. These
files can contain sensitive app data. Never print, commit or share them.
Delete them once the failure is reduced to a test.

If Gradle fails only on test assertions, a first reference run saves a
pending report and exits unsuccessfully. Repeat the reference on the same
checkout. Both runs must still produce the APK and finish all compilations
and test tasks. The failing test identities, exception types and assertion
messages must agree. Candidate runs must match these failures or improve on
them. A broken test runner or unrelated Gradle error always blocks the run.

## Measure

```sh
proof bench-app mihon
proof bench-app FOLDER --task :library:compileKotlin --task :library:compileTestKotlin
```

`proof bench-app` compares the build of a project with JetBrains' Kotlin 2.5.0
and with ours. First see with `proof build-app` that everything compiles and
that the tests pass, as this command runs none. For a project that isn't in the
matrix, put a Git checkout in `apps` under the work folder and name its tasks.
`--root` is the folder of its Gradle build. `--skip` leaves a compile task to
the project's own compiler, with both, and `--ignore-plugin` leaves out a
compiler plugin that only those tasks need. `--init` adds a Gradle init script that
the project needs, and `--exclude` leaves out a task, also with both.
`--once` runs a task only in the first build, which doesn't count, such as one that
compiles C++. `--keep` names the folder in a module's `build` where it writes, so
that it stays for the clean builds.

Each compiler gets a fresh copy of the checkout, and both use one Gradle daemon
with 4 workers and a heap of 4 GB, unless `--workers` and `--heap` say
otherwise. The build cache, the configuration cache and incremental compilation
are off. JetBrains' compiler runs in Kotlin's daemon,
with the heap that the project sets for it. Ours starts for each task, as the
[hook](../tools/apps/use-kc.init.gradle.kts) does by default. After one full
build with each, which starts the daemons, the two take turns:

1. **Kotlin alone**, five times: all Kotlin of the app and its unit tests
   compiles again, and nothing else has to. The time is from the start of the
   first compile task to the end of the last one, with a few small tasks
   between them that Gradle repeats with both. The table also has the time
   while a compile task ran, which leaves those out.
2. **The clean build**, three times: the APK, or the named tasks, after the
   outputs were removed. The time is that of the whole Gradle call. Here a lot
   of other work falls between the first and the last compile task, so compare
   the time while a compile task ran.

JetBrains' daemon gets faster over the first builds. So the two take more
turns, up to twice as many, until the last five or three runs of each differ by
at most 10%, or by what `--within` says. The command tells when they still
don't. A small app then needs more `--rounds`. The CPU time of the daemon can
still be falling when the times agree. The medians are those of the last runs.
The command prints each run and the medians, and keeps the runs in `runs.jsonl`
in its folder under `results`.

CPU time and peak memory are those of the compiler alone: Kotlin's daemon, or
all our processes that run at the same time. The daemon keeps its heap, so its
memory grows over the rounds up to the limit that the project sets. Ours is
looked at every 0.2 seconds. Where many short tasks run at once, the real peak
can be higher.

Before each run, other programs have to use less than one of the computer's
cores, or than `--others` says for a computer where one is always busy. A run
during which they use half a core more than that is repeated. On Linux, the
files of both copies are dropped from the cache of files before each run.

## What the runner does

- Gradle configures all modules. Request the Android and JVM production
  compilation tasks even in projects without a test task or a dependency
  from the APK. The app's generators run normally. Build
  logic and the Kotlin DSL run with Gradle's toolchain. They do not supply
  app classes.
- The runner sets `America/New_York` for the build and tests. It records
  the Gradle JVM version, zone, available test tasks and included builds.
  A change blocks comparison. Every unselected task must be an alternate
  flavor of a covered module or a listed desktop task. Tasks uses F-Droid
  debug in `composeApp` and generic debug in `app`.
- The reference hook invokes JetBrains' 2.5.0 compiler in an isolated class
  loader after source generation. It uses Gradle's arguments, libraries,
  Java sources and plugins, with matching 2.5.0 Kotlin compiler plugins.
- Candidate runs use the checked-in Gradle hook in strict mode, once per
  module. A wrapper records the executable hash, output directory and input
  files only on success. The independent Gradle audit checks the expected
  inputs. A fallback or unaccounted compilation fails the comparison.
- The runner clears ignored Gradle build directories in disposable copies
  before starting, disables build-cache reuse and forces the Kotlin and
  unit-test tasks to run. Each candidate launch requires an empty class
  destination and writes a separate private record. The audit rejects a
  task that continues through Gradle's built-in compiler. It verifies the
  APK split set and checks each APK for a manifest and DEX.
  The audit compares test identities with multiplicities, including repeated
  names. A newly skipped or failing test blocks the run.

## Adjustments applied equally

- noah keeps warnings as errors. Use `-Xreturn-value-checker=disable` on
  both compilers to retain its earlier return-value policy.
- In LibreTube's disposable copy, Kotlin 2.5 requires explicit return types
  on two expression-bodied functions with early returns. The runner spells
  out the existing `Unit` return type on `addAsNext` and `addToQueueAsync`.
  The unmodified 2.5.0 reference first failed at those two returns. With the
  adjustment it assembled the APK and passed all nine unit tests.
- Now in Android has the same early return in `postNewsNotifications`.
  Spell out the interface's `Unit` return type in the disposable copy. Its
  Kotlin 2.3.0 standard library lacks `TailCallAsyncStackTraceEntryKt`.
  Both network deserialization tests failed to load that class. Resolve the
  2.5.0 standard library on this app's runtime classpaths.
- Tasks targets Java 25 in its two JVM test suites. Include a JDK 25 in
  Gradle's local toolchains. Its Android targets remain unchanged. Hilt's
  annotation processors in Tasks and Now in Android use Kotlin's 2.5.0
  metadata reader. The older reader rejected 2.5.0 class files in Tasks.
  This override is confined to the Hilt processor configuration.

### Tasks on Apple Silicon

The build hardcodes Intel protoc. Select the native artifact of the same
4.33.2 release in the disposable copy. The macOS arm64 artifact of gRPC's
Java generator 1.73.0 is itself an Intel executable. Build the generator
from the [same release](https://github.com/grpc/grpc-java/tree/7f28d46c1083db30af5001888a33e1867c53d474/compiler/src/java_plugin/cpp)
and put it at `tools/protoc-gen-grpc-java` under the work folder.

The following command uses C++17, protobuf 34.0 and Abseil 20260107.1.
Set `PROTOBUF` and `ABSEIL` to their library prefixes, and `ABSEIL_DEV` to
the prefix containing the Abseil headers. Run it from the pinned gRPC Java
source checkout on the work volume.

```sh
test "$(git rev-parse HEAD)" = 7f28d46c1083db30af5001888a33e1867c53d474 || exit 1
clang++ -std=c++17 -I"$PROTOBUF/include" -I"$ABSEIL_DEV/include" \
  -L"$PROTOBUF/lib" -L"$ABSEIL/lib" -DGRPC_VERSION=1.73.0 \
  compiler/src/java_plugin/cpp/*.cpp -lprotoc -lprotobuf -labsl_strings \
  -labsl_log_internal_check_op -labsl_log_internal_message -labsl_base \
  -labsl_raw_hash_set -labsl_hash -labsl_raw_logging_internal \
  -o "$BLOODY_KOTLIN_WORK/tools/protoc-gen-grpc-java"
```

The runner changes only the two generator selections in the pinned
`wear-datalayer` build file and rejects unrelated edits. Verify the output
with the module's `generateDebugProto` task.

### Element X

`proof fetch-apps` fetches seven media fixtures with Git LFS. Keep
`git-lfs` on `PATH` for subsequent builds. The runner verifies every size
and SHA-256 against the corresponding pointer stored in the pinned commit.
Leaving the pointer files in place caused eight media test failures.

The pinned project separates Paparazzi screenshot tests from ordinary unit
tests. Its [unit-test configuration](https://github.com/element-hq/element-x-android/blob/b77ba320351bfc0bfd0f1c79e5d23ac6d8afea40/plugins/src/main/kotlin/extension/CommonConventions.kt#L204-L210)
excludes the screenshot packages. The [UI module](https://github.com/element-hq/element-x-android/blob/b77ba320351bfc0bfd0f1c79e5d23ac6d8afea40/tests/uitests/build.gradle.kts#L23-L26)
has only those six test classes and their provider file. Require compilation
of all seven files and successful execution of
`:tests:uitests:testDebugUnitTest` with zero discovered unit tests. A missing
or skipped task fails the run. All other suites retain the usual checks.

### Blixt Wallet

The runner uses `chainregtestNormalDebug` for Android ARM64. Its packaging
adjustment removes this variant from the React Native plugin's list of
variants that skip JavaScript bundling. The APK can then load the app
without a running Metro server. The Android build type stays debug.

Kotlin 2.5.0 rejects two always-false interface checks in Vision Camera
5.2.3. The runner verifies the hashes of the packaged Nitro view managers
and declares the two local variables with the views' abstract spec types.
Both compilers see the same objects and recycling checks. The app's Kotlin
sources stay unchanged.

Kotlin inputs are relative to the checkout because the app links Android
modules under `node_modules` alongside `android`. Include their compilation
and local test tasks in the audit. Before each build remove the ignored
Android Gradle outputs in these linked modules too. This reruns KSP
even when the input files have not changed. The included React Native
Gradle plugin is build logic.

The linked `react-native-hash` library only declares its JUnit 5
dependencies in a standalone build. Supply Jupiter 5.13.4 and its
launcher to that module's tests and select the JUnit Platform on both
builds. Keep the app on its declared JUnit 4 runner.

Use Kotlin 2.5.0 on the application module's runtime classpaths. Keep
the linked modules' runtimes unchanged so AsyncStorage's KSP task can
read the library metadata. With the original APK runtime, the eight
JVM tests passed but AsyncStorage failed to initialize on Android.
Five DEX files referenced
`TailCallAsyncStackTraceEntryKt` and none supplied its definition.

For the launch check use a clean test installation. The regtest build
asks for a Neutrino peer on first launch. Stop at that prompt. The app
sets its first-run flag before prompting and writes the network config
afterward. Restarting midway can skip the prompt and fail with missing
network settings, even when reinstalling a byte-identical APK. Use
`aapt2 dump badging` to check the activity. The older `aapt` aborted
while reading this APK.
