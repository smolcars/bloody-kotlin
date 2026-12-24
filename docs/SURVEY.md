# Unmodified Go compiler

This report describes the original port. Use [the archived checkout](https://github.com/smolcars/bloody-kotlin/tree/bfdb101)
for the old tooling and the [independence guide](INDEPENDENCE.md) for current builds.

None of the eight debug builds completed with the [pinned kc](PLAN.md).
These results cover the first errors Gradle reached. A blocked module can
hide further compiler errors. No candidate result counts toward Gate 1 yet.

## Reproduction

Use [the app setup](APPS.md) at revision `513c86501797277df1aa3fe8c8d4160eb5fe6ed2`.
Build the unmodified compiler and run each app in turn.

```sh
for app in noah mihon wikipedia libretube gallery tasks nia element
do
    python3 tools/apps/run.py "$app" go || echo "$app failed"
done
```

The executable had SHA-256
`86c9ab2a89562ffb5f56faed269d63e1356922cef253eae2529e93a3e7d4823b`.
Gradle used strict mode with version checks relaxed only for the app's
Kotlin plugin version. We supplied no argument or plugin exclusions.
The runner stops on build failure. We separately checked the saved
Gradle events and `compiled-*.json` records. Each completed Kotlin
compilation had a fresh destination, this binary hash and the reference
source list. No fallback was observed. All 48 tests that ran passed,
with no failures or skips. Their identities and outcomes matched the
corresponding reference entries.

The first seven runs used the runner at `b5d6797`, before the Element X
coverage fix in `9ca6563`.
Separate Gradle dry runs showed identical Kotlin and test task graphs for
those seven apps. The Element X result below is from the expanded graph.

## Observed failures

The two count columns are completed kc compilations and failed Kotlin tasks.
Many dependent tasks could not run. Wall seconds and peak sampled process
tree RSS include all Gradle work through failure. These are individual
failed runs, unsuitable for comparing compiler speeds.

| App | Completed | Failed | Seconds | MiB | Blocker |
| --- | ---: | ---: | ---: | ---: | --- |
| noah | 0 | 1 | 13.47 | 2,811 | Inline scope numbers |
| Mihon | 5 | 1 | 23.93 | 4,033 | Metro ordering |
| Wikipedia | 0 | 1 | 17.60 | 3,032 | Serialization |
| LibreTube | 0 | 1 | 17.18 | 2,875 | Inline scope numbers |
| Fossify Gallery | 0 | 1 | 14.98 | 3,095 | Inline scope numbers |
| Tasks | 1 | 4 | 24.27 | 3,845 | Compose metadata and Redacted |
| Now in Android | 2 | 7 | 31.62 | 4,555 | Data class copy visibility |
| Element X | 34 | 6 | 85.48 | 6,037 | Metro ordering |

Now in Android passed four tests. Element X passed 44. The remaining
apps reached no tests. JetBrains Kotlin built all eight with the
[recorded outcomes](BASELINES.md). Home Assistant and StreetComplete
remain held out.

### Strict Gradle hook

- noah, LibreTube and Gallery request `-Xuse-inline-scopes-numbers`.
  The hook refuses it before invoking kc. Comparing a nested inline
  call with and without this option on Kotlin 2.5.0 showed different
  function and lambda markers in the local variable table.
- Mihon and Element X require Metro before Compose and serialization.
  The hook rejects both `-Xcompiler-plugin-order` constraints.
- Tasks' Android and JVM `cert4android` compilations request the Compose
  option `generateFunctionKeyMetaAnnotations`. Both `data` targets need
  `dev.zacsweers.redacted:redacted-compiler-plugin`. The hook rejects
  both requirements.
- Seven Now in Android tasks request
  `-Xconsistent-data-class-copy-visibility`, which the hook rejects.

### Wikipedia serialization

The compiler rejected three serializable classes in `analytics:testkitchen`.
`CollectionCurationRules` and `PerformerData` expect nullable collections.
The generated serializers require lists. `Event` has a literal dollar sign
in a serial name. The compiler reports an invalid reference to the enclosing
class. These three cases reproduce independently with the 2.5.0 standard
library and kotlinx.serialization core 1.13.0. JetBrains' plugin accepts all
three. kc with `-serialization` rejects them.

```kotlin
import kotlinx.serialization.*

@Serializable class Record(var labels: Collection<String>? = null)
@Serializable class Metadata { @SerialName("\$schema") var schema: String = "" }
@Serializable class Generic<T> { var ids: Collection<T>? = null }
```

For the standalone check, save the example as `Cases.kt` in an empty
directory on the work drive. Set `SERIALIZATION_CORE` to the
`kotlinx-serialization-core-jvm` 1.13.0 JAR. Use a fresh output directory
for each compiler.

```sh
cp="$KOTLIN_HOME/lib/kotlin-stdlib.jar:$SERIALIZATION_CORE"
"$KOTLIN_HOME/bin/kotlinc" -cp "$cp" -d reference Cases.kt \
    -Xplugin="$KOTLIN_HOME/lib/kotlinx-serialization-compiler-plugin.jar"
"$BLOODY_KOTLIN_WORK/bin/kc" -serialization -cp "$cp" -d candidate Cases.kt
```

Start Gate 1 with the known Compose getter failure, then unblock the
Gradle hook and rerun noah, Mihon, Wikipedia and LibreTube.
Preserve the requested compiler behavior.
Reduce subsequent errors to focused tests before patching kc.
