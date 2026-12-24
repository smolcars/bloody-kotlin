# Reproducing an app run

The [matrix](apps.tsv) pins one debug variant per checkout. Run this harness
locally. It needs Python 3, Git, Bash, the app's normal build dependencies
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
   paths in the private `cache/gradle/gradle.properties` if needed. Use the
   SDK and build tools requested by each pinned app. SDK downloads by the
   Android plugin are disabled.
3. The runner uses `cache/gradle` as its Gradle home. It needs the JetBrains
   compiler and plugin JARs from Maven Central in that cache. See
   [reference.init.gradle](../tools/apps/reference.init.gradle) for the exact
   artifacts. An independent copy of a populated dependency cache and the
   Gradle wrapper distributions can save downloading them again.
4. Put the pinned Go compiler in `bin/kc` and, after Gate 1, the Blood
   executable in `bin/bloody-kotlin`. The reference run requires neither.

## Run

```sh
python3 -m unittest discover -s tools/apps
python3 tools/apps/check_reference.py
python3 tools/apps/run.py noah reference
python3 tools/apps/run.py noah go
```

The integration check uses the pinned Mihon Gradle wrapper with a tiny
Kotlin/JVM project, the older 2.3.0 Gradle plugin and two repeated compiler
flags. It requires 2.5.0 for both compilations and a passing JUnit test.

Use `blood` in place of `go` after the port. Keep Home Assistant and
StreetComplete on `reference` until the final held-out run.

Each invocation records its own directory in `results`. It contains the
private Gradle log and task events. Successful runs also save an inventory of
Kotlin sources, compiler and APK hashes, JVM test tasks and individual test
outcomes. The first successful reference sets the app's baseline. Later
runs compare against that file. Preserve failed runs for diagnosis. Do not
replace a baseline to resolve a mismatch.

If Gradle fails only on test assertions, a first reference run saves a
pending report and exits unsuccessfully. Repeat the reference on the same
checkout. Both runs must still produce the APK and finish all compilations
and test tasks. The failing test identities, exception types and assertion
messages must agree. Candidate runs must match these failures or improve on
them. A broken test runner or unrelated Gradle error always blocks the run.

## What the runner does

- Gradle configures all modules. The app's generators run normally. Build
  logic and the Kotlin DSL run with Gradle's toolchain. They do not supply
  app classes.
- The reference hook invokes JetBrains' 2.5.0 compiler in an isolated class
  loader after source generation. It uses Gradle's arguments, libraries,
  Java sources and plugins, with matching 2.5.0 Kotlin compiler plugins.
- Candidate runs use the pinned kc Gradle script in strict mode, once per
  module. A wrapper records the executable hash, output directory and input
  files only on success. The independent Gradle audit checks the expected
  inputs. A fallback or unaccounted compilation fails the comparison.
- The runner disables build-cache reuse and forces the Kotlin and unit-test
  tasks to run. It checks the chosen variant's APK for a manifest and DEX.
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
