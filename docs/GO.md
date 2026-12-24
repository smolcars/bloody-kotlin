# Go compiler results

This report describes the original port. Use [the archived checkout](https://github.com/smolcars/bloody-kotlin/tree/bfdb101)
for the old tooling and the [independence guide](INDEPENDENCE.md) for current builds.

## App checks

Use the [pinned source copies and variants](apps.tsv), the
[common build settings](APPS.md#adjustments-applied-equally) and the
[2.5.0 reference results](BASELINES.md). In particular, both compilers
use noah's previous return-value warning policy and explicit Unit return
types on two LibreTube functions. The app project checkouts remain separate
from upstream. Each run starts with fresh output directories.

One executable built all four apps. All 5,178 tests passed, with the
same identities as the JetBrains reference. No tests were skipped.
The 28 Kotlin tasks produced 28 successful compiler records. There
were no missing tasks, fallback compilations or reused class outputs.

| App | Variant | Kotlin tasks | File inputs | Test suites | Passed | APKs | Wall time | Peak MiB |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| noah | regtestDebug | 2 | 661 | 1 | 4,504 | 1 | 62.80 s | 5,731 |
| Mihon | debug | 20 | 1,323 | 17 | 151 | 5 | 45.41 s | 4,597 |
| Wikipedia | devDebug | 4 | 1,100 | 2 | 514 | 1 | 97.70 s | 4,538 |
| LibreTube | debug | 2 | 504 | 1 | 9 | 1 | 26.80 s | 3,502 |

The patched kc Git tree was `b4de0841fb2ba0cc41d857ec79869f3c3185a9ec`.
The local binary's SHA-256 was
`273026a1d529033c65922a5063ea96d4dca70037a24f14ebfcf4bdf66aa06c32`.
This identifies the executable used in these runs. Local builds on other
machines can have different hashes.

The file counts sum inputs across Kotlin tasks. Test suites count Gradle
unit-test tasks. The APK count includes splits. Wall time covers the whole
local build and test invocation. Peak memory sums sampled process RSS
including shared pages. These single runs establish resource requirements.
They cannot establish a speedup.

For each app, the runner compares the actual compiler invocations against
Gradle's Kotlin task and source records. Each invocation must use the
selected compiler, consume the recorded sources and write fresh classes.
The reference comparison also checks the app revision, variant, test task
list, test identities and outcomes, environment and APK split names.
Raw invocation arguments and test events stay in the private work folder.

The [patch list](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches/README.md) links the failure groups to regression
checks. For example, Wikipedia first produced eight wrong event-filter
results in its analytics tests. Its generated JSON descriptor used field
names where the app supplied constants for wire names. A focused round trip
covers both constructor and body properties.

## Reproduction

Follow the [setup instructions](APPS.md#setup). Run the reference once
per pinned app before testing a candidate. Keep the compiler unchanged
across all four candidate builds.

```sh
set -eu
python3 -m unittest discover -s tools/apps
python3 tools/apps/build_go.py
for app in noah mihon wikipedia libretube
do
    python3 tools/apps/run.py "$app" go
done
```

Use case-sensitive temporary storage for JVM class outputs. Set up the
[compiler fixtures](BASELINES.md#unmodified-kc) with the Kotlin distribution,
standard library, JDK, Metro, Anvil and serialization dependencies available.
Run the compiler tests in the patched checkout named by the build script.
Verify the results against the unmodified checkout, including skips.
The conformance scripts build a helper binary in the checkout. Keep reports
outside it and remove the generated binary before another strict app run.

```sh
set -eu
reports=$(mktemp -d "$BLOODY_KOTLIN_WORK/results/checks.XXXXXX")
kc="$BLOODY_KOTLIN_WORK/bin/kc"
bash bench/kotlin-tests.sh box -j 4 -jvms 2 -kc "$kc" \
    -o "$reports/box.md" -tsv "$reports/box.tsv"
bash bench/kotlin-tests.sh diagnostics -j 4 -jvms 2 -kc "$kc" \
    -o "$reports/diagnostics.md" -tsv "$reports/diagnostics.tsv" \
    -missed "$reports/diagnostics-missed.tsv" \
    -missed-warnings "$reports/diagnostics-missed-warnings.tsv" \
    -misnamed "$reports/diagnostics-misnamed.tsv" \
    -errors "$reports/diagnostics-stray.tsv" \
    -warnings "$reports/diagnostics-warnings.tsv" \
    -marks "$reports/diagnostics-marks.tsv"
go test -count=1 -json -timeout 30m ./... > "$reports/go.jsonl"
```

## Compiler checks

The Go suite passed 5,650 tests and subtests with zero failures. Each
previous test still had an outcome. The 489 existing skips comprised
450 cases requiring the standard library, 31 differential parser inputs
and eight optional dumps or experiments. All 450 standard-library
counterparts passed. The Compose signature test that failed on the
original revision now passes. The full run took 105.63 seconds and
peaked at 1,982 MiB in sampled process-tree RSS.

The Kotlin 2.5.0 box suite passed 7,329 cases and skipped 411. The
diagnostics suite accepted 5,181 valid inputs and rejected 5,719 invalid
inputs, with 708 skips. All eight TSVs matched the unmodified compiler's
reports byte for byte. This includes its
[known diagnostic differences](BASELINES.md#jetbrains-test-data).

The app harness passed 25 local tests. A separate Gradle fixture forced
two fallback compilations and confirmed that the audit rejected the run
even though Gradle succeeded.
