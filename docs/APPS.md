# Reproducing an app run

The [matrix](apps.tsv) pins one debug variant per checkout. Run this harness
locally. It needs Python 3, Git, Git LFS, Bash, the app's normal build dependencies
and JDKs. The Android builds and tests can execute arbitrary code. Use an
isolated environment without credentials. Raw reports, logs and APKs stay
in the private work folder.

## Setup

1. Set `BLOODY_KOTLIN_WORK` to an existing absolute directory on the
   external volume. Verify the mount. Set `TMPDIR` to its `tmp` subdirectory
   and set `PYTHONDONTWRITEBYTECODE=1`. Run `python3 tools/apps/checkout.py`
   from the repository root to fetch or check the source pins.
2. Place a separate Android SDK in `tools/sdk` under the work folder. Provide
   JDK 21 through `JAVA_HOME` and `JAVA21_HOME`. List additional toolchain
   paths in the private `cache/gradle/gradle.properties` if needed. Match the
   exact Gradle JVM version in the baseline. Both held-out builds ran Gradle
   on 25.0.5.1. StreetComplete needs JDK 25 as `JAVA_HOME` to load build logic.
   Home Assistant selects JDK 25 through its Gradle daemon settings and needs
   NDK 29.0.14206865 and CMake 4.1.2 in the private SDK. Use the
   SDK and build tools requested by each pinned app. SDK downloads by the
   Android plugin are disabled.
3. The runner uses `cache/gradle` as its Gradle home. Run
   `python3 tools/apps/check_reference.py` before building any app. It
   resolves the [compiler, plugins and their libraries](../tools/apps/reference-jars.gradle)
   from Maven Central in a separate Gradle project, then runs the check below.
   The reference hook checks the [JAR hashes](../tools/apps/reference.sha256)
   before using the pinned compiler, libraries and Kotlin plugins.
   A private copy of a populated cache can avoid downloading artifacts again.
4. For the Go candidate, put Go 1.27.2 on `PATH` and run
   `python3 tools/apps/build_go.py`. It applies the [patches](../patches/)
   in order to an isolated copy and checks the embedded Git revision and
   modification flag before installing `bin/kc` in the work folder.
   The runner verifies the patched Git tree, binary and Gradle script
   hashes. Rebuild after any patch change. Use revision `b5741cd` of this
   repository to repeat the [unmodified Go survey](SURVEY.md).
   The reference run requires neither binary.
5. For the Blood candidate, follow the [standalone build](TRANSLATION.md#standalone-compiler)
   on the same patched tree. Use `blood` in place of `go` in the two
   candidate commands below. The app runner verifies the executable,
   toolchain version, translator inputs, patched tree and Gradle hook
   against the saved build record before invoking Gradle.

### Blixt Wallet dependencies

Use Node 24 and Bun 1.4.2 on the build host. Prepare the pinned copy once.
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
python3 -m unittest discover -s tools/apps
python3 tools/apps/check_reference.py
python3 tools/apps/check_reference.py --candidate go
python3 tools/apps/run.py noah reference
python3 tools/apps/run.py noah go
```

The integration check uses the pinned Mihon Gradle wrapper with a tiny
Kotlin/JVM project, the older 2.3.0 Gradle plugin and two repeated compiler
flags. It requires 2.5.0 for both compilations and a passing JUnit test.
With a candidate installed, the second command repeats the test on that
compiler, then forces fallback on both tasks. The audit must reject the
successful Gradle build.

Use `blood` in place of `go` after the port. Keep Home Assistant and
StreetComplete on `reference` until the final held-out run. Only that run
uses `blood --held-out`.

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

## What the runner does

- Gradle configures all modules. Request the Android and JVM production
  compilation tasks even in projects without a test task or a dependency
  from the APK. The app's generators run normally. Build
  logic and the Kotlin DSL run with Gradle's toolchain. They do not supply
  app classes.
- The runner sets `America/New_York` for the build and tests. It records
  the Gradle JVM version, zone, available test tasks and included builds.
  A change blocks comparison. Every unselected task must be an alternate
  flavor of a covered module, a listed desktop task or a standalone Home
  Assistant screenshot task. Tasks uses F-Droid debug in `composeApp` and
  generic debug in `app`.
- StreetComplete's Android host task includes its shared tests. Its separate
  desktop executable and the desktop variant of the shared library are
  outside the Android build. The desktop test task had no test sources on
  the pinned revision.
- The reference hook invokes JetBrains' 2.5.0 compiler in an isolated class
  loader after source generation. It uses Gradle's arguments, libraries,
  Java sources and plugins, with matching 2.5.0 Kotlin compiler plugins.
- Candidate runs use the candidate's kc Gradle script in strict mode, once per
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
- Home Assistant uses its own [debug setup](https://github.com/home-assistant/android/blob/f90307c61e8ec6316155ca01911018d12d203817/.github/actions/setup-build-env/action.yml#L18-L24).
  The runner copies the public mock Google Services configuration to the
  app, wear and automotive modules. A different local file blocks the run.
  The [wake-word module](https://github.com/home-assistant/android/blob/f90307c61e8ec6316155ca01911018d12d203817/microwakeword/build.gradle.kts#L47-L50)
  has only instrumented tests. Require its local test compilation to report
  `NO-SOURCE` and its unit-test task to execute successfully with zero tests.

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

The checkout script fetches seven media fixtures with Git LFS. Keep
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
