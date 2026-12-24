# Plan

Maintain one Kotlin/JVM compiler for Kotlin 2.5.0 in Blood. Use the
[independence guide](INDEPENDENCE.md) to build and test current sources.
The [task list](TODO.md) records where to resume.

## Inputs

| Input | Pin |
| --- | --- |
| [kc](https://github.com/barteo/kotlin-compiler-go) | `a7c399348f5bd04eb8757572908e6fdac9b75885` |
| [JetBrains Kotlin](https://github.com/JetBrains/kotlin) | `v2.5.0`, commit `9e595e8c8769c928d75875e38cf9daa27f10105e` |
| [go2blood and runtime](https://github.com/smolcars/bloody-tsc) | `c59089960f0240dcc98a32bc10d7ecee98e83ffc` |
| Go / Blood / test JDK | 1.27.2 / 0.0.22 / 21 |
| [App copies](apps.tsv) | Each row gives the name, GitHub repository, commit, Gradle root and variant |

Keep pins stable within phases. Review upstream changes separately.
The kc, Go and translator pins describe the original port through Gate 2.
The [patch list](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches)
records the changes worth contributing upstream.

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
nothing. Set `KC_STRICT=1`. The pinned script's `KC_ANY_KOTLIN=1` lets older
build plugins use the same 2.5.0 rules. Keep app libraries where possible.
Document any identical compatibility adjustment on both sides.

Save test identities and outcomes. Investigate every baseline failure on the
same JetBrains compiler before classifying it as pre-existing. List failures
and skips. A missing test, a newly skipped test or a new failure blocks the
gate. A broken build or test runner cannot establish a baseline. Gallery
has no unit tests. Record zero, verify its build and open it at Gate 2.

## Phases and exit checks

| Phase | Work and evidence required to close it |
| --- | --- |
| 0 | Set up independent app copies. Build the eight apps with kotlinc 2.5.0 and save their per-module compile and test results. Check that the harness detects a missing compile, fallback and lost tests. Establish independent reference builds for the two held-out apps as well. |
| 1a | Try unchanged kc on all eight. Group every failure by cause with a command to reproduce it. Keep infrastructure failures separate from compiler failures. |
| 1b · Gate 1 | Reproduce bugs in small tests, fix them in Go, rerun kc's tests and verify builds and unit tests on noah, Mihon, Wikipedia and LibreTube. Only then start translating. |
| 2a | Adapt go2blood and the runtime. Generate the stack allocation list for kc. Compare Go and translated package tests, starting with small packages, then parsing, checking and code generation. Fail translation on unsupported constructs. |
| 2b | Build a standalone Blood compiler. Match Go's results per test and subtest on kc's suite and per case on the Kotlin box and diagnostics suites. Check diagnostics, warnings and skips. Check regeneration from the pins. |
| 2c · Gate 2 | Retain compiler parity, build and test all nine apps with Blood, then install and open each APK on the designated emulator. Verify the first screen and check for startup crashes. Try Home Assistant and StreetComplete once with Blood at the end and report separately. Stop here. |
| 3 · [Independence](INDEPENDENCE.md) | Maintain one Blood compiler, shared with its tests. Build from a fresh checkout without Go or a kc checkout. Match the frozen Gate 2 compiler, conformance and nine-app results, including startup. Retire the translator and patches from the active tree. |
| 4 · [Native Blood](NATIVE.md) | Bound server memory, migrate compiler operations and tests to native Blood, then retire unused compatibility code. Preserve compiler, app and launch results. |
| 5 · Kotlin compatibility | Compare language behavior, diagnostics and plugin support directly with JetBrains. Define new acceptance cases before changing the pinned behavior. |
| 6 · Performance | Measure incremental builds, persistent workers, parallel compilation and Android builder integration against the Phase 4 baseline. |

The original eight are the Gate 1 set plus Tasks, Fossify Gallery, Now in
Android and Element X. Blixt Wallet joined at Gate 2. Use its regtest debug
variant with the regular native library and a Kotlin 2.5.0 reference.
Only run the JetBrains reference on held-out apps during setup.
Never use their results to tune the compiler.

Phase 3 adopted a final combined export so test and production code share
function bodies, type identities and layouts. Keep the compatibility
runtime. Fix Kotlin behavior in Blood.
Use JetBrains Kotlin 2.5.0 for new regression cases. Changes to Kotlin
semantics, runtime redesign and speed work are separate projects.

## How to verify the original port at `bfdb101`

- In a clean kc checkout, set `JAVA_HOME`, `KOTLIN_HOME` and put both
  `bin` directories on `PATH`. Check `kotlinc -version` and `kc -kotlin-version`.
  Run `go test -json -count=1 ./...` and examine each skip for missing tools,
  libraries or JDK sources. Keep raw output outside the repository.
- Compare against kc's conformance baselines with `bench/kotlin-tests.sh box`
  and `bench/kotlin-tests.sh diagnostics`. Redirect reports outside the
  checkout. The scripts rebuild Go. Run the harness with an explicit
  `-kc` for Blood and verify the executable used. Record all exclusions.
- Keep private evidence under `$BLOODY_KOTLIN_WORK/results`, build logs in
  `logs`, checkouts in `apps` and `src`, disposable tools in `tools` and
  caches in `cache`. Publish only sanitized summaries and reproductions.
- Report warm median time and memory for comparable runs of all three
  compilers. Speed is measured, never a gate. The original
  sources and translator remain available at that revision.

## Resources and delivery

Use at most **two sub-agents** at once, including reviewers. Allow one heavy
build or suite at a time on the 24 GiB host. Use four Blood build workers.
For comparison, these were the measurements from the original port.
A cold `go build ./cmd/kc` took 9.25 s and peaked at 1,282 MiB. A separate
`go test -count=1 ./psi` took 1.84 s and peaked at 106 MiB. These are sums
of sampled process-tree RSS at 350 ms intervals, including shared pages.
Recheck headroom on full suites and large apps. Give editing agents separate
worktrees on the external drive. Use a second host only if needed.

Push small locally verified commits to main. At each phase boundary review
the entire phase with Claude Opus 5.6 on high and Gemini 4 Neon on high.
Resolve findings before the closing push, with a maximum of four rounds.
Record the checks, limits, work folder size and next step. Keep app tests
local. Add cross-platform CI only when there is a portable check worth
running. Record wall time and runner minutes for every such push.
