# Plan

Maintain one Kotlin/JVM compiler for Kotlin 2.5.0 in Blood. Phases 0 to 4
are complete. They fixed the Go compiler on real apps, translated it to
Blood and then replaced the translated library code. Their plans, reports
and evidence are in the [archived docs](https://github.com/smolcars/bloody-kotlin/tree/de06aa2/docs).

## Inputs

| Input | Pin |
| --- | --- |
| [JetBrains Kotlin](https://github.com/JetBrains/kotlin) | `v2.5.0`, commit `9e595e8c8769c928d75875e38cf9daa27f10105e` |
| Blood / test JDK | 0.0.23 / 21 |
| [App copies](apps.tsv) | Each row gives the name, GitHub repository, commit, Gradle root and variant |
| [kc](https://github.com/barteo/kotlin-compiler-go), the original compiler | `a7c399348f5bd04eb8757572908e6fdac9b75885` |
| [go2blood and runtime](https://github.com/smolcars/bloody-tsc), used for the translation | `c59089960f0240dcc98a32bc10d7ecee98e83ffc` |
| [Go](https://go.dev/), source of the adapted library code | 1.27.2 |

Keep pins stable within a phase. Review upstream changes separately. The
[patch list](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches)
records the fixes to kc that are worth contributing upstream.

## Remaining work

Phase 5 is under way. Phase 6 needs a go-ahead first.

**Phase 5 · Kotlin compatibility.** Compare language behavior, diagnostics
and plugin support directly with JetBrains. Define new acceptance cases
before changing the pinned behavior.

- [x] Build seven more apps to see what breaks: DuckDuckGo, Signal,
  Thunderbird, WordPress, bitchat, Bluesky and Mattermost. Ours built 701 of
  their 844 modules. JetBrains built the rest, so the later modules could be
  tried too.
- [x] Fix the code that compiled but then crashed or did something else, and
  the seven causes behind most of the valid code ours rejected. The small
  programs that showed these bugs are in [tests/cases](../tests/cases).
  [compare_cases.py](../tools/compare_cases.py) runs them with both compilers.
- [x] Build the seven apps again and list what is left. No app builds with
  ours alone yet.

  | App | Before | Now | Modules |
  | --- | ---: | ---: | ---: |
  | DuckDuckGo | 288 | 313 | 322 |
  | Mattermost | 30 | 33 | 36 |
  | Signal | 79 | 86 | 96 |
  | Thunderbird | 265 | 288 | 322 |
  | bitchat | 9 | 9 | 12 |
  | WordPress | 7 | 8 | 11 |
  | Bluesky | 23 | 23 | 45 |
  | Total | 701 | 760 | 844 |

  No test that JetBrains passes failed. DuckDuckGo's 7,952 app tests didn't
  run, because the Metro plugin in JetBrains' compiler rejects modules that
  ours built.
- [ ] Fix the smaller causes, about 40. Needs a go-ahead. bitchat has two left:
  `?:` between two number types, and a quote inside a name in backticks.
  Mattermost has four. The ones that several apps share are a private Java
  field chosen over its public getter, smart casts and `Unit?`, type
  inference, line breaks the parser misses and an object called like a
  function.
- [ ] Support more compiler plugins. Needs a go-ahead. Pika blocks all 22
  modules left in Bluesky, kapt and All-open block WordPress, and Thunderbird
  has a plugin of its own.
- [ ] Fix the older bugs that the reviews found. Needs a go-ahead.
  - An error found while an argument is only being tried is lost, so a private
    function can be called.
  - A generic call as an argument, `add(mutableListOf(1))`, is judged without
    its expected type and can pick another function.
  - A number for a `Comparable<Long>`, or `1u` for a `Comparable<UByte>`, is
    rejected or picks another function.
  - A library class that overrides an extension function with default values
    has to be given all of them.
- [ ] Reject version annotations that go backwards. JetBrains 2.5.0 rejects
  the example below because the second version is lower than the first. Ours
  accepts it. Pin the diagnostic, cover the opposite order and recheck the
  generated descriptors for valid lists.

  ```kotlin
  @file:OptIn(ExperimentalVersionOverloading::class)
  class PairProbe(
      @IntroducedAt("1-sp") first: Int = 1,
      @IntroducedAt("1.0-alpha") second: Boolean = false
  )
  ```

**Phase 6 · Performance.** Measure incremental builds, persistent workers,
parallel compilation and Android builder integration.

Known limits outside both phases:

- The compiler has never run on Windows.
- The code still uses the translated [memory model](RUNTIME.md), shared
  type tables and numbered callbacks, because Blood can't store a closure.
- Smaller limits are marked `shortcut:` in the source.

## What counts

Choose one debug variant per app. Include every Android and JVM module in
that build and the corresponding local unit tests, including shared Kotlin
sources. Leave iOS, desktop, instrumented tests and releases outside the run.
Gradle runs the app's generators, including KSP, as usual. Build logic and
precompiled dependencies are inputs. Our compiler must compile **all** of the
app's Kotlin, including generated files and test sources, without fallback.

For each compiler, start from the same source tree and build settings with
fresh class outputs and no build cache. Record the binary identity, task
graph, source inventory and successful compiler invocations. Check them
against each other and the reference. A successful Gradle exit alone proves
nothing. Document any compatibility adjustment and apply it to both sides.

Save test identities and outcomes. Investigate every baseline failure on the
same JetBrains compiler before classifying it as pre-existing. List failures
and skips. A missing test, a newly skipped test or a new failure blocks the
change. A broken build or test runner cannot establish a baseline.

Home Assistant and StreetComplete were tried once as a surprise test. Don't
run them again and never use their results to tune the compiler.

## Checks for each delivery

Run focused tests during development. Before shipping a change to shared
compiler behavior, run everything in the [verification guide](INDEPENDENCE.md#verification):
native tests, workspace check, lint, both builds, all 23 packages, the
eight Kotlin reports, the [small programs](../tests/cases) and the
[server checks](RUNTIME.md#server-checks). Then build the
[nine apps](APPS.md) and compare each test with the
[reference](BASELINES.md). Open the apps again if the change can affect
generated code.

## Resources and delivery

Use at most **two sub-agents** at once, including reviewers. Allow one heavy
build or suite at a time on the 24 GiB host. Use four Blood build workers.
Give editing agents separate worktrees on the external drive.

Push small locally verified commits to main. At each phase boundary review
the entire phase with Claude Opus 5.6 on high and Gemini 4 Neon on high.
Resolve findings before the closing push, with a maximum of four rounds.

The [Linux workflow](../.github/workflows/ci.yml) runs the native tests,
the workspace check and the Python tests. Changes to documentation alone
don't start it. Keep the job under 56 seconds. The last run took 56 seconds
(0.93 runner minutes), 46 of them for the tests and the check. Release builds, comparisons, server measurements and
app tests stay local.
