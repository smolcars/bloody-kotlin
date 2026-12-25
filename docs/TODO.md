# Work log

[Gate 3 passed](INDEPENDENCE.md). Blood is the maintained source.
The [plan](PLAN.md) defines the scope and
pass criteria. All paths below the work folder are relative to
`$BLOODY_KOTLIN_WORK`.

## 0 · Reference builds

- [x] Record project rules, pins, gates and concurrency limits.
- [x] Check out all ten [app commits](apps.tsv) independently and verify
  their remotes, revisions and Gradle roots. Use a project-owned SDK copy.
- [x] Record licenses and third-party notices.
- [x] Check the unmodified kc suite and [document skips and failures](BASELINES.md).
- [x] Build the [reference runner](APPS.md). Prove compiler coverage and
  test comparison with successful runs, a real fallback and negative tests.
- [x] Save kotlinc 2.5.0 builds and per-test baselines for the eight apps.
- [x] Verify the two held-out reference builds. Confirm all ten builds are
  independent of earlier temporary copies and notify their owner.
  Checked all ten APK sets and XML totals. Saved private reports in
  `results/<app>-reference.json` and [published the counts](BASELINES.md).
  Reported that the old copies are no longer needed. Removed verified app
  build outputs. The work folder measured 41 GiB with caches and SDK.
  No CI was configured or triggered. Billed runner minutes were zero.
- [x] Review the phase, report resource use and clean up. Both reviewers
  approved the expanded graph in round three. The ten app inventories
  matched, including the additional Tasks and Element X compilations.
  All 22 runner tests and the Gradle fallback fixture passed. The work
  folder measured 42 GiB after cleanup. Keep kc tests on case-sensitive
  storage and recheck there if app class names ever collide.

## 1a · Unmodified Go compiler

- [x] Run pinned kc on each of the eight apps. [Failures by cause](SURVEY.md)
  include the strict Gradle refusals on seven apps and a serialization
  reproducer for Wikipedia. Check `logs/<app>-go-verified` for the private
  run directory under `results/`. The eight builds all failed. The 42
  completed compilations and 48 test passes match the reference inputs
  and results for the tasks that ran.
- [x] Both reviewers approved the survey in round one. Removed generated
  builds and the reduced Wikipedia request. The work folder used 42 GiB
  after cleanup. CI used zero runner minutes.

## 1b · Gate 1

- [x] Fix the [extra Compose getter](BASELINES.md) and verify it on case-sensitive storage.
- [x] Apply [patches 0001–0005](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches/) in a separate kc checkout.
  With the compiler test dependencies present, the full Go run passed
  5,592 tests and subtests with 489 skips and no regressions. The strict
  Gradle probe caught both deliberately forced fallbacks. All four apps
  now get past the initial failures. Wikipedia analytics compiles but
  eight of its 24 tests fail. Gate 1 remains open.
- [x] Patches 0006–0009 compile noah’s 445 production sources, including
  the callback that failed JVM verification in isolation. The unit-test
  compilation still has 12 errors. The Go suite passed 5,601 checks with
  489 existing skips and no missing cases. All 7,329 box passes and all
  diagnostic results matched the unmodified kc reports.
- [x] Patches 0010–0012 address noah’s test compilation and Mihon’s
  domain module. The first candidate built noah’s debug APK and ran all
  4,504 tests, with 57 failing. Mihon reached the data and source-local
  modules. Corrected a duplicate overload found by KT-82683 before
  publishing. Rechecked all 7,329 box passes and diagnostic reports
  against the baseline. Go passed 5,611 checks with 489 existing skips.
- [x] First full noah pass with the Go candidate through 0014. Both
  Kotlin tasks ran without fallback, with 661 distinct source inputs.
  The debug APK assembled and all 4,504 tests passed. Run it again on
  the Gate 1 compiler. After adding the split-surrogate case and 0015,
  Go passed 5,621 checks with 489 existing skips. All box and diagnostics
  reports matched the baseline. The LibreTube replay now gets past
  Parcelize, with nine errors left at 0015.
- [x] Patches 0016–0017 unblock the data and source-local modules of
  Mihon. The app module has six errors left in the first full retry.
  The Wikipedia replay no longer rejects the inherited private type.
  Go passed 5,627 checks with 489 existing skips. The first candidate
  misnamed six companion-extension diagnostics. After narrowing the
  change, all JetBrains reports matched the baseline.
- [x] Patches 0018–0020 build LibreTube debug with both Kotlin tasks,
  504 source inputs and all nine tests passing. A first attempt at
  Java callbacks lost unsafe-call diagnostics. The corrected candidate
  matches all eight JetBrains reports, with 5,631 Go tests passing,
  489 existing skips and no missing tests. Repeat on the final compiler.
- [x] Patches 0021–0023 fix Mihon import and extension priority,
  deferred Metro dependencies and member injection. Go passed 5,635
  tests with 489 existing skips. All eight JetBrains reports matched.
  The app still needs a provider with a runtime-only type and inference
  inside nested calls. A successful app build and tests remain open.
- [x] Patches 0024–0025 build Mihon debug with 20 Kotlin tasks, 1,323
  source inputs and all 151 tests passing. The Go suite passed 5,637
  tests with 489 existing skips. The eight JetBrains reports matched.
  Rerun with noah and LibreTube once Wikipedia passes.
- [x] Patches 0026–0027 reduce the Wikipedia app compilation from
  32 errors to 14 on replay. Go passed 5,645 tests with 489 existing
  skips and no JetBrains report changed. Remaining groups include
  inference in two view models and the analytics assertions.
- [x] Patches 0028–0029 fix return and member inference in Wikipedia
  and restore the JSON keys that its analytics filters expect. All 514
  Wikipedia tests passed. The [local patch list](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches/README.md)
  records the focused tests and potential upstream contributions.
- [x] Verify the first four successful app builds and compiler checks on one
  executable. All 5,178 app tests passed, 5,648 Go tests and subtests
  passed, and no JetBrains report changed. For private evidence, use
  `logs/<app>-gate1-0029` to find each run, `results/kc-0029` for the
  conformance reports and `logs/go-check-0029.jsonl` for the Go suite.
- [x] Patches 0030–0033 resolve serialization constants in scope, read
  named enum entries in dependencies and hash string switch keys as JVM
  code units. The serialization and escaped string tests passed. Keep
  the new dependency separate from the 1,848-file parser corpus. Its
  original reference trees still match.
- [x] Patches 0034–0036 preserve named and protected Metro injection
  across modules and reject eager cycles through a set first requested
  lazily. Both library compilers passed the injection checks. The lazy
  set ran and the additional eager dependency was rejected.
- [x] Patches 0037–0039 preserve nullable callback inputs in branches,
  infer delegate factory results and retain parent scopes in debug
  tables. The focused driver checks passed, including the comparison
  with kotlinc for three nested inline calls through a library.
- [x] Repeat the [app and compiler checks](GO.md) on the full patch
  series after review fixes. All 5,178 app tests and 5,650 compiler
  tests and subtests passed. Reference reports and existing skips were
  unchanged. Use `logs/<app>-gate1-0039`, `results/kc-0039` and
  `logs/go-check-0039.jsonl` as the comparison point for Blood.
- [x] Gate 1 passed. Both reviewers approved the code in round two.
  The [patch notes](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches/README.md) record two remaining limits
  for constant expressions in SerialName and nested debugger scopes.
  Removed generated app outputs, old test binaries and obsolete compiler
  trees. The work folder measured 56 GiB including the SDK and caches.
  Local checks only, zero CI runner minutes. Start phase 2a from the
  patched tree in [the Go report](GO.md).

## 2a · Package translation

- [x] Import the pinned translator and runtime, regenerate escape data
  and [compare six package tests](TRANSLATION.md) against Gate 1.
  Blood ran all 16 runtime tests. Lint warnings are recorded there.
- [x] Translate the complete kc entry point after adding array keys of
  length four and providing the host architecture as a Go constant.
  Both new regression checks failed on the initial import and now pass.
- [x] Build a test program including kc's backend. Resolve reserved names,
  indexed array literals and the [interior pointers](TRANSLATION.md) used
  for JDK and class file reads. All 17 runtime tests passed. Thirteen
  packages matched 2,202 passes and 33 skips, including syntax, lowering,
  class files, metadata and code generation. The seven-package lint run
  reported 504 unused generated locals and four sleeps in tests.
- [x] Fix concurrent class path reads, promoted fields, interior pointers
  reached through reflection and stack traces. Reject unmapped native
  functions before writing any generated files.
- [x] [Compare 16 packages](TRANSLATION.md#compiler-packages) through
  parsing, type checking and JVM output. The first complete run is
  in `logs/core3-*`. The fresh rerun in `logs/core4-compare` agreed.
- [x] Preserve identity across recovery and worker reuse, support interior
  pointers through SetPointer, unsafe.Slice and SliceData, and check the
  test runner's temporary folder. Fix PrintStack and protect seekable
  NewFile descriptors against concurrent cursor changes. All eight
  boundary fixtures passed on macOS. Windows truncation is untested.
- [x] Phase 2a closed. Both reviewers approved the fixes in round two.
  The final clean run in `logs/core6-*` matched 3,078 passes and 33
  existing skips again. The 17 runtime tests, workspace check, build,
  translator and comparator tests passed. Lint still reports 540 unused
  generated locals and four sleeps. Use a subfolder of the linked
  case-sensitive volume for test scratch. Check Windows pipe handling
  before claiming Windows validation. Removed disposable workspaces.
  The work folder measured 58 GiB. Local checks used zero CI minutes.

## 2b · Compiler parity

- [x] Translate the parser corpus digest and analysis hash keys, and avoid
  naming Go source files as Blood manifests. The ten boundary fixtures
  and all 1,848 reference trees matched. Bound large test runs by
  comparing the top-level inventory before splitting subtests. Six
  comparator tests passed, including missing and duplicate cases.
- [x] Implement [explicit collection and weak references](TRANSLATION.md#explicit-collection).
  The driver initially retained 105 MB across eight compilations. All
  four memory tests passed in a focused build. The unchanged 4 MiB
  growth limit passed ten more runs. Check `logs/managed13-repeat-*`.
  The final boundary suite matched all 15 results, including a retained
  buffer large enough to fail that threshold. Check `logs/weak-after2`.
- [x] Verify the [standalone release build](TRANSLATION.md#standalone-compiler).
  Two independent generations matched. The compiler reported 2.5.0.
  Check `logs/release01` and `bin/bloody-kotlin.json`. All 26 app
  harness tests and the generated source digest test passed.
- [x] Compare all 23 packages against the Gate 1 Go JSON. The release test
  binary matched 5,650 passes and 489 existing skips with zero differences
  across 799 top-level tests and their subtests. See `logs/full01-compare`.
  All 17 runtime tests and the workspace check passed. Lint reported 693
  unused generated locals and four sleeps in tests. The test build used
  7,709 MiB peak sampled process-tree RSS and took 98.65 seconds.
- [x] Reproduce the first Blood box difference on both runtimes and
  [fix the suspended inline stack](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches/README.md#0040--inline-returns-after-a-lambda)
  in Go. See `logs/kotlin01`, `logs/before-0040` and
  `logs/before-0040-bridge`. Both JVM regressions and three related
  checks passed on the fix in `logs/after-0040-bridge`.
- [x] Verify Go on patch 0040. `logs/go-check-0040.jsonl` retains every
  earlier outcome plus the two new passes. All eight Kotlin reports in
  `results/kc-0040` matched the Gate 1 versions byte for byte.
- [x] Rebuild Blood from patch 0040. The release test binary in
  `logs/full02-*` matched all 6,141 results from 23 packages, with
  5,652 passes and 489 existing skips. All 17 runtime tests passed.
  Check passed. Lint still reports 693 unused generated locals and
  four sleeps. Build time was 97.65 s with peak sampled RSS of 7,057 MiB.
- [x] [Match the eight Kotlin reports](TRANSLATION.md#kotlin-conformance)
  with patch 0040 on both compilers. `logs/release02` records the new
  generation and binary digests. `logs/kotlin02` names the directory
  compared against `results/kc-0040`. No case or diagnostic changed.
- [x] Rebuild the four Go apps on 0040. All 28 Kotlin tasks and all
  5,178 tests passed again. Check the four `logs/*-gate1-0040` runs.
  The Blood integration rejected stale outputs and both forced fallbacks.
- [x] Fix the first review's lost range operand, unsafe callback, sparse
  map clearing and duplicate names in sharded tests. All 22 interop
  outcomes matched, including a second comparison of four outcomes
  across two shards. A callback crossing an unrooted frame failed
  explicitly. See `logs/after-sharding` and `logs/after-map-clear`.
  The collector change matched 6,141 results in `logs/full03-compare`.
- [x] Recheck all 23 packages after the map and sharding fixes.
  All 5,652 passes and 489 existing skips matched in `logs/full04-compare`.
  All 18 runtime tests passed. See `logs/full04-*` and `results/full04-build.json`.
- [x] Check executable, generated source and reference digests around
  the package comparison. Run the verified Go compiler as part of
  Kotlin comparison. Seven package and three Kotlin comparator tests
  passed. Keep the records in the private results directory.
- [x] [Rebuild after review fixes](TRANSLATION.md#after-the-phase-2b-review-fixes).
  The generation digest stayed the same. The executable changed. The
  new comparison verified both builds before and after the run and
  matched all eight reports. See `logs/release03`, `logs/kotlin03`
  and the two compiler records in `results/kotlin-wn2wxiqv`.
- [x] Both reviewers approved the compiler comparison. Removed the
  generated test projects. The work folder measured 59 GiB. All
  checks ran locally with zero CI runner minutes. Next, verify the
  eight Blood builds and open their APKs.

## 2c · Gate 2

- [x] Reproduce Now in Android's copy visibility flag and Tasks' Compose
  and Redacted settings. Patches 0041–0043 passed the JVM, CLI and
  strict Gradle checks in `logs/after-keys-interface` and
  `logs/redacted-0043-go`. Ten Compose spans matched kotlinc 2.5.0.
- [x] Verify a first Blood build of noah on 0040. All 4,504 tests
  passed and the installed APK reached onboarding. Retain the report
  and launch capture in `results/noah-blood-jlobdwje`.
- [x] Fix the Gallery smart cast and the generated extension declarations
  in Now in Android. Replayed both failing compilations. On the Go
  build through 0046, Gallery built with zero tests and Now in Android
  compiled the protobuf module. Its app test module still failed.
  See `logs/when-*`, `logs/nl-*` and `logs/{gallery,nia}-go2-0046`.
- [x] Forward extra Parcelize markers and emit wide JVM jumps. Check
  `logs/parcel-add-green` and `logs/long-final`. Replaying Tasks'
  JVM data module produced 770 classes. Its Android data module still
  needs aliased raw values. The certificate UI selected the wrong
  overload and Element X has errors in four modules.
- [x] Resolve aliased raw values. On 0048 both Tasks data modules
  compiled in isolation. The Blood release passed the disabled and
  enabled Redacted probes. Gallery built with Blood, ran zero tests
  and opened its folder view and permissions dialog. Check
  `logs/release04`, `logs/redacted-0048-blood` and
  `results/gallery-blood-2kev6hvv`.
- [x] Fix unqualified calls. All six JVM programs passed on Kotlin
  2.5.0 and Go. On 0049 Now in Android built with Go. All 49 compile
  tasks matched, 170 tests passed and the three existing failures
  produced identical images. See `results/nia-go-_xtbxwkc/renders`.
- [x] Preserve inline function parameters in local copies. All four
  previously failing Element X modules compiled in isolation. The
  suspension and control-flow tests passed in `logs/alias-arg-green`
  and `logs/alias-inline`. Check subsequent modules separately.
- [x] Fix long coroutine branch layout and annotation companion fields.
  The Tasks rerun passed the schema validator compilation and resolved
  the missing constants. Both KMP compilations still have seven errors
  each in `results/tasks-go-59z9uhar`. See `logs/partial-0054.jsonl` for
  the Go suite including the next two fixes.
- [x] Resolve local calls and inline suspend defaults. Of the 14 failed
  compilations in `results/element-go-5ervyxtf`, six now compile in
  isolation. At 0054 the full Go suite passed 5,672 tests in 23 packages
  with 489 skips. The Kotlin reference and kc both ran the resume test.
- [x] Compile both shared Tasks modules (662 Android and 612 JVM files).
  The next Go build in `results/tasks-go-pp7gf3wo` exposed four later
  compile failures, two DEX issues and three test crashes. The name and
  dispatch fixtures pass. Three of the four compilations passed in replay.
  The full Tasks build still needs another run.
- [x] Infer sibling branch types and resolve imported enum entries. Eight
  of the 14 Element X failures now compile in replay.
- [x] Repair two box regressions and a missed nullable suspend diagnostic
  detected at 0058. At 0062 all eight reports in `results/kc-0062` matched
  `results/kc-0039` byte for byte. The Go suite had 5,690 passes and 489
  skips in `logs/go-check-0062.jsonl`.
- [x] Rebuild Tasks under Go at 0065. All 18 Kotlin compilations ran
  (2,507 inputs). The test comparison found 4,757 passes, three skips and
  the same two timestamp failures as the reference, with no regressions.
  See `results/tasks-go-hjcgpo5a`. Removed the app build outputs.
- [x] Fix the Metro map key and three more Element X compilation failures.
  At 0066 all eight Kotlin reports matched the Gate 1 Go reference. The
  Go suite had 5,703 passes and 489 skips in `logs/go-check-0066.jsonl`.
- [x] Resolve the remaining extension overloads and builder inference.
  All 14 Element X failures from `results/element-go-5ervyxtf` passed
  on replay. A clean 0067 run reached 356 successful compilations, three
  further compile failures and 51 test failures in two test tasks.
  See `results/element-go-3q0ra3go`.
- [x] Reproduce callback inference, constructor arguments across suspension,
  resume frames, delegated defaults and a listener capturing a suspend
  receiver. The first frame fix also changed unrelated coroutine shapes.
  Narrow it to temporaries inside the copied suspension markers. Keep the
  original golden file. See `logs/precise-frame` and `logs/receiver-object-green`.
- [x] At 0070 all 6,141 prior Go results from 0040 stayed unchanged and 62
  new cases passed. See `logs/go-check-0070.jsonl` for 5,714 passes and
  489 existing skips. All eight Kotlin reports in `results/kc-0070`
  matched `results/kc-0039` byte for byte.
- [x] Run Element X on 0070. The three earlier compilation failures
  and 51 test failures cleared. The app module exposed more Metro and
  field assignment errors. Seven newly reached click tests failed.
  See `results/element-go-4jevfs97`.
- [x] Check the new Metro classpath cases and callback invocation.
  The original JVM listener test failed with a dropped callback. Both it
  and the Metro probes now run. The Go suite at 0072 has 5,720 passes,
  489 existing skips and no changed outcomes from 0040. See
  `logs/go-check-0072.jsonl`. All eight reports in `results/kc-0072`
  match Gate 1. Recheck the app after fixing the imported field and
  the dependencies used by generated Metro code.
- [x] Preserve the imported field owner for assignment and forward missing
  library types for the generated graph and its assisted factories. A
  three-module example runs with the implementation only on the runtime
  classpath. Source code using that dependency directly still fails.
  Both compilers checked the example. All Metro tests, the listener and
  field tests passed in `logs/assisted-after`. All 19 Kotlin inputs in
  the Element X app module compiled on replay.
- [x] Build Element X with Go at 0074. Check all five APKs and all 371
  compiler records for 4,781 inputs. All 109 test tasks matched the
  reference, with 5,031 passes and 16 existing skips. See
  `results/element-go-w6ug8hsi`. Cleaned the app outputs.
- [x] At 0074 the Go suite passed 5,722 cases with the same 489 skips,
  including all 6,141 unchanged results from 0040. See
  `logs/go-check-0074.jsonl`. All eight reports in `results/kc-0074`
  match `results/kc-0039` byte for byte.
- [x] Rebuild Blood from 0074. `logs/full05-compare` matched Go on all
  23 packages, with 5,722 passes and 489 existing skips. Verified the
  three input digests before removing the temporary workspace. All 18
  runtime tests and check passed. Lint reported 693 unused generated
  locals and four test sleeps. See `logs/full05-*` and `logs/release05`.
  The standalone compiler had two identical source generations and passed
  the [JVM example](../README.md#compile-a-kotlin-program).
- [x] Run all eight apps with the 0074 Blood executable. All 467 Kotlin
  compilations and 15,160 test outcomes matched. The three Now in Android
  images matched byte for byte. Six apps opened. Mihon showed a crash
  screen and the device helper failed to launch Wikipedia. See the
  `logs/*-gate2-0074` records. Unit tests alone missed this regression.
- [x] Reproduce Mihon's cache corruption with a Kotlin driver that
  recomposes a wrapper containing a captured composable. Both the runtime
  case and a forbidden call failed before 0075 and passed afterwards.
  Kotlin 2.5.0 confirmed the same cache identities, four visits and
  diagnostic. See `logs/cache-before-v2`, `logs/cache-after-v2` and
  `logs/kt-cache-03`. A Go build with the fix passed 151 tests and opened
  the welcome screen in `results/mihon-go-kk9rjv0x`. Keep the regression
  fixtures under the driver. The first attempt changed the parser corpus
  inputs and failed its hash check. Restored the corpus unchanged.
- [x] At 0075 Go passed 5,724 cases with 489 existing skips. All 6,211
  previous results matched 0074. Both new tests passed and the eight
  reports matched Gate 1 byte for byte. See `logs/go-check-0075a.jsonl`
  and `results/kc-0075a`. The patched source tree is
  `0de0d0e3e82303282d241be9be35ccef6a8e0f29`.
- [x] Translate 0075 and compare all 23 packages in `logs/full06-compare`.
  Blood matched Go on 5,724 passes and 489 skips including both new
  Compose cases. All 18 runtime tests and check passed. Lint reported
  the same 693 unused generated locals and four sleeps in tests. Verified
  the executable, generation and reference digests, then removed the
  temporary workspace.
- [x] Build the standalone compiler at 0075 after comparing two fresh
  source generations. Both matched. All eight
  Kotlin reports matched the fresh Go run and Gate 1. Both plugin probes
  passed with masking disabled and rejected enabled masking. See
  `logs/release06`, `results/kotlin-7ltm0rmg` and
  `logs/redacted-0075a-*`. Use the same executable for every app.
- [x] Build all eight apps with the same 0075 Blood executable. The
  [report](GATE2.md) covers 467 verified invocations, 15,136 passes,
  19 skips and five identical baseline failures. Compared all three
  Now in Android image hashes. See `logs/*-gate2-0075a` for the private
  report directories. Each includes `report.json`. All seven confirmed
  launches have screenshots, APK digests, snapshots and crash logs.
- [x] Check fallback rejection in `logs/no-fallback-0075a` and the tool
  and interop suites in `logs/tools-final-0075a`. Record the warm
  benchmark in `results/bench02/runs.json` and [Gate 2](GATE2.md).
- [x] Reproduce the review finding on smart-cast properties. Kotlin
  2.5.0 ran the extended Smart fixture. The old compiler rejected three
  calls and the first fix left a stale invocation in code generation.
  Patch 0076 passed all ten focused cases. See `logs/r1-c2-before`,
  `logs/r1-c2-trace` and `logs/r1-c2-after2`. Go's 6,213 test outcomes
  matched 0075 and all eight Kotlin reports matched Gate 1. See
  `logs/go-check-0076.jsonl` and `results/kc-0076`. The patched tree is
  `342246cd45a5e572ea61442689fd92e91e01b943`.
- [x] Match all 23 Blood packages and all 18 runtime tests, check and
  lint at 0076. Verified the package and generation digests before
  removing the test workspace. See `logs/full07-compare`. Two fresh
  standalone generations matched in `logs/release07`. Both executables
  passed the review examples under full JVM verification.
- [x] Launch Wikipedia's installed APK by explicit activity on Android
  16. The onboarding screen opened and the crash log was empty. See
  `results/wikipedia-blood-et1wk1kh`. All eight 0075 builds opened.
- [x] Compare all eight Kotlin reports at 0076 in
  `results/kotlin-0n7075nt`. Before starting another full app run, add
  the ninth app to the same gate.
- [x] Pin Blixt Wallet and include the Android modules linked from
  `node_modules`. Kotlin 2.5.0 rejected two Nitro checks and the hash
  library did not provide Jupiter in a linked build. The adjusted
  reference at `results/blixt-reference-u1dyjgb_` ran 31 JVM test tasks
  and passed all eight tests. Keep the original baseline.
- [x] Repeat the reference with Kotlin 2.5.0 on Blixt's app runtime
  classpaths. Forcing that version in the linked libraries broke the
  old KSP reader in `logs/blixt-reference-03`. With the change scoped
  to the app, `results/blixt-reference-lvi_3_kx` matched all 789 inputs
  and eight test outcomes. Verified the XML, JS bundle, native library
  and one definition of the coroutine helper. All 27 runner tests passed.
- [x] Adapt the hook for older Gradle plugin options and separately
  generated KSP inputs. See `logs/blixt-go-0076` and
  `logs/blixt-go-0077`. Verify that both generated implementations are
  present. Both standalone probes rejected active or missing generation
  and verified the generated function under the JVM. See
  `logs/ksp-0079-go` and `logs/ksp-0079-blood`.
- [x] Reproduce three compiler bugs in Blixt's dependencies and activity.
  Run the callback fixtures with JetBrains Kotlin 2.5.0, including
  the three rejection cases. Patches 0078 and 0079 fix the reduced tests
  and the original compilations. See `logs/before-78`, `logs/before-79`
  and `logs/after-79`.
- [x] Run Blixt on Go at 0079. All 19 Kotlin compilations and eight
  tests matched the baseline, including the Gradle XML. Startup in
  `results/blixt-go-26_s904f` showed an initialization error. The APK
  referenced a missing coroutine helper in five DEX files.
- [x] Verify all previous Go test results and three new passes at
  0079. See `logs/go-check-0079.jsonl`. All eight reports in
  `results/kc-0079` matched Gate 1. The patched tree is
  `20c694b5d64bd0dabfdc942d13cf092a602d5bf8`.
- [x] Verify the release test translation at 0079 against all 23 Go
  packages in `logs/full08-compare`. Both recorded 5,727 passes and
  489 existing skips. All 18 runtime tests and Blood check passed.
  Lint found 693 unused locals and four sleeps in tests. Verified the
  generation, executable and reference digests before cleanup.
- [x] Run Go with the APK runtime adjustment. All 19 compilations and
  eight tests matched. One DEX file defined the helper. The app opened
  on the regtest peer prompt with an empty crash log. Check
  `results/blixt-go-34e5xa3m` and the prompt in `src/state/index.ts`.
- [x] Build the standalone release twice through source generation and
  compare the results. Both generations matched. The binary in
  `logs/release08` verified the README example. Both compilers passed
  the three review probes and rejected active Redacted settings.
- [x] Compare both compilers at 0079 to the Gate 1 Kotlin reports.
  All eight files matched for each compiler. Verified the binary and
  build records in `results/kotlin-hbks3gsk`. The 27 app tests, 11
  comparison and translation tests, translator, four sharding checks
  and 22 interop tests passed. The audit rejected two deliberate
  fallbacks. See `logs/tools-final-0079` and `logs/no-fallback-0079`.
- [x] Repeat the warm compiler benchmark before running Gradle.
  All 27 programs passed full JVM verification with the same output.
  See `results/bench03/runs.json`, `logs/bench03` and
  [the measurements](GATE2.md#warm-compiler-measurements).
- [x] Compare the Blixt Blood build with the reference and Go. All
  eight XML cases matched. The APK in `results/blixt-blood-7vkkjuwa`
  matched Go byte for byte. The installation over unfinished setup
  showed a missing network setting. See `from-go-prompt` in that run.
  A clean install reached the same peer prompt as Go with no crash.
- [x] Verify the 0079 rebuilds and launches of Mihon, Wikipedia,
  LibreTube and noah. Each matched its earlier startup controls with
  an empty crash log. See `logs/<app>-gate2-0079` for the run directory.
- [x] Verify 170 passes and the three reference PNGs for Now in
  Android at 0079. See `results/nia-blood-8oqsmtqa`. Stop the run
  before launch to address two confirmed review findings first.
- [x] Reproduce shadowed callable references at 0079. JetBrains Kotlin
  called the function. Go and Blood silently dropped the call in one
  case and accepted a wrong arity in another. Patch 0080 covers both
  with a JVM test and a compile failure. See `logs/before80`,
  `logs/trial80b` and `results/phase2c-review.md`.
- [x] Reproduce a cross-file Compose failure in `logs/before81`.
  Verify the lambda offsets in JetBrains class files with `javap`.
  Patch 0081 uses the declaration file. The original and new Compose
  and listener tests passed under the race detector. See
  `logs/after81-race` and `results/phase2c-review.md`.
- [x] Run the Go suite through 0081. All 6,216 previous outcomes
  matched, both new tests passed, and all eight Kotlin reports matched
  Gate 1. All 23 Blood packages matched the 6,218 Go outcomes and
  the 18 runtime tests passed. See `logs/go-check-0081.jsonl`,
  `results/kc-0081` and `logs/full09-compare`.
- [x] Reproduce the next review case from an inline function returning
  an object in a different file. The method failed at 32:44. Patch
  0082 keeps its declaration file and verifies the JetBrains offsets
  in the caller. See `logs/before82`, `logs/trial82` and
  `logs/after82-race`. Five focused tests passed with the race detector.
- [x] Run Go at 0082. All 6,218 previous results were unchanged,
  the new inline object regression passed, and all eight Kotlin reports
  matched Gate 1. See `logs/go-check-0082.jsonl` and `results/kc-0082`.
- [x] Update the Blood workspace and build identity check to 0.0.22.
  Verify the manifest in a fresh translation, acceptance of the pinned
  toolchain and rejection of the previous version. See `logs/blood22-old`.
  All 18 runtime tests and Blood check passed. Lint reported 693 unused
  generated locals and four sleeps in tests.
- [x] Verify tree `d8ce13ccf7e8e145bbb81567aaca642cdddbcabb`
  with Blood 0.0.22. All 23 packages matched, with 5,730 passes and
  489 existing skips. Check `logs/full10-compare` for the generation,
  test binary and reference digests.
- [x] Generate the standalone sources twice with identical results.
  See `logs/release09`. The binary reported Kotlin 2.5.0, passed
  the README example with JVM verification and matched the review
  examples, including both sets of caller offsets.
- [x] Verify the standalone release against all eight fresh Kotlin
  reports with `results/kotlin-va7m48ac`. Both compilers matched
  Gate 1 byte for byte. All plugin probes and the deliberate double
  fallback check passed. See `logs/ksp-0082-*`, `logs/redacted-0082-*`,
  `logs/no-fallback-0082` and `logs/tools-final-0082`.
- [x] Verify 27 JVM outputs under full verification. Record six
  measured requests per compiler after three warm-ups. See
  `results/bench04/runs.json` and `logs/bench04`.
- [x] Resolve the remaining source-location and linked-build findings
  with both reviewers in round three. Both also approved the requested
  toolchain upgrade at `aaea741` in round four. The review record is in
  `results/phase2c-review.md`.
- [x] Remove ignored Gradle output from Blixt's linked libraries.
  The earlier cleanup left the library builds intact. See the failing
  `logs/before-clean-linked` and 28 passing tests in `logs/clean-linked2`.
  Verified removal and regeneration of all 30 linked outputs. The
  fresh JetBrains run `results/blixt-reference-emt04sxd` executed
  KSP again and recreated both Room sources. The 789 inputs and eight
  XML cases matched, and the APK contained the runtime helper.
- [x] Rebuild, test and open all nine apps on the same compiler.
  See [Gate 2](GATE2.md#app-results), `logs/<app>-gate2-0082` and the
  matching run directories under `results`. All 486 fresh Kotlin
  compilations used the same binary and covered 12,054 inputs.
  All 15,168 test outcomes and five baseline assertions matched.
  The three differing screenshots matched the JetBrains renders
  byte for byte. All nine installed APK digests matched the build
  reports. First screens matched and startup crash logs were empty.
  Blixt used a clean regtest install. Its APK matched the Go build
  in `results/blixt-go-fk_t7i3o` byte for byte.
- [x] Try each held-out app once with the final compiler. See the
  [separate results](GATE2.md#held-out-trials). The Home Assistant
  common module and four lint tests failed. StreetComplete stopped
  at the unsupported All-open plugin. No APKs, retries or fixes.
  See `logs/ha-gate2-0082`, `logs/streetcomplete-gate2-0082` and
  the corresponding build logs in `results/ha-blood-2liv1tm9`
  and `results/streetcomplete-blood-uf4o2ivd`.
- [x] Close Gate 2 after the [review](GATE2.md#review). Removed app build
  output, APK copies, temporary argument files, Blixt dependencies and
  local Go and Blood object caches. Kept the compiler binaries, pinned
  checkouts, SDK, dependency caches and private evidence. The work folder
  measured 51 GiB. Local verification used zero CI runner minutes.
  Stop here. Keep Go and the translator until a separate migration plan
  establishes Blood as the maintained source and preserves the test suite.

## 3 · Independent Blood source

Gate 2 is frozen at `bfdb101`. Its [compiler and Android results](GATE2.md)
are the migration baseline. Phase 3 authorizes one last export, then
direct edits to the Blood source. Keep prior inputs in Git history.
Kotlin stays at 2.5.0 and Blood at 0.0.22. No speed work here.

- [x] Check the saved Go and Blood binaries and package reference against
  the recorded digests. Keep the eight matching reports under the private
  work folder. Reuse the established limit of one heavy build or test
  run at a time and at most two reviewers.
- [x] Export a single compiler shared by the CLI and verification tools.
  Preserve the Gradle hook, Kotlin and Java fixtures, runtime coverage,
  source credits, and the existing package and conformance inventories.
  The two final exports matched before whitespace normalization. All 18
  runtime tests passed and Blood checked the shared compiler. The CLI
  compiled the README example with no kc checkout or Go on the path.
  The verification build passed all 22 interop and four sharding cases.
- [x] Build and verify the checked-in source without Go, kc, patches
  or the translator. Check that a controlled change to the shared
  compiler affects both the CLI and a test. A changed prefix showed up
  in the disposable CLI and failed the unchanged version test. The
  original passed. Review found two optional analysis dumps outside
  the default run that used Go to generate a synthetic Kotlin project.
  Without Go one failed and the other skipped. Both now pass with
  the Blood fixture generator. The two directly built targets report
  the expected versions or inventory with the old inputs denied.
- [x] Match all 6,219 outcomes across 23 packages, including 489 skips.
  Run the interop and sharding checks. Reproduce the eight Kotlin
  reports, including case identities and diagnostic details.
  The [final binaries](INDEPENDENCE.md#independence-results) passed all
  comparisons in a sandbox with Go execution denied.
- [x] Rebuild, test and open all nine Gate 2 apps. Check the exact
  executable, fallback detection and test outcomes. Leave the two
  one-time held-out trials closed. All 486 Kotlin tasks used the same
  Blood binary. The [Android report](INDEPENDENCE.md#android-results)
  records nine launches, zero new failures and no missing tests.
- [x] Retire Go-dependent tooling and document [direct maintenance](INDEPENDENCE.md).
  The three patch application tests retired with that system. Direct
  build tests cover isolation, input drift and failed installation.
  All 42 Python checks passed. There is no CI workflow on main.
- [x] Complete both reviews, publish evidence, clean up and stop.
  Both reviewers approved the revised implementation. Removed temporary
  exports, build copies, app outputs, APK copies and Blixt dependencies.
  The work folder measured 53 GiB including pinned checkouts, tools,
  dependency caches and private evidence. Zero CI runner minutes.
  No performance work or further held-out runs.

## Phase 4 · Native Blood

Use the [migration checklist](NATIVE.md) for individual tasks and evidence.

- [x] 4a · Bound server memory on repeated requests, migrate integer
  conversions and the classpath filter, and add Linux CI. Warm growth fell
  from 879.2 to 1.8 MiB. Median server time rose from 122 to 358 ms.
  [All comparisons and nine launches matched](NATIVE.md#4a-verification).
  Removed temporary builds, APKs, dependencies and Linux staging. The work
  folder measured 53 GiB after cleanup, including cached tools and evidence.
- [x] 4b · Migrate [values, strings and collections](NATIVE.md#4b--values-and-collection-ownership).
  [Compiler comparisons, nine builds and nine launches](NATIVE.md#4b-verification)
  matched the baseline. Removed the Linux staging folder, disposable app
  outputs, dependencies and comparison builds. The work folder measured
  53 GiB including tools, caches and private evidence.
- [x] 4c · Migrate compiler operations and tests across all 20
  [subsystem directories](NATIVE.md#4c--one-compiler-subsystem-at-a-time).
  [All comparisons, nine builds and launches](NATIVE.md#4c-verification)
  matched the baseline. Removed Linux staging, temporary compiler copies,
  app build outputs and installation packages. The work folder measured
  54 GiB including tools, caches and private evidence.
- [x] 4d · Migrate [collections, text, the test harness, command-line
  options, streams and directory operations](NATIVE.md#4d--retire-the-compatibility-layer).
  [Compiler checks](NATIVE.md#4d-verification) and all [nine app builds,
  test runs and launches](NATIVE.md#android-checks-on-the-first-4d-delivery)
  matched the baseline. Removed 42,014 lines of Blood including tests.
  Cleared staging, build outputs, app dependencies and installation
  copies. The work folder measured 54 GiB including caches and evidence.
- [x] 4d · Continue [library migration](NATIVE.md#remaining-library-work)
  with slash and host paths, globbing and symlink resolution. Check
  compiler inputs, errors and output on path lists and link cycles.
- [x] 4d · Migrate host operations, including environment snapshots,
  file handles, subprocesses and pipe lifetimes.
- [x] 4d · Replace byte order and text encodings for binary data.
- [x] 4d · Replace archive handling and checksums.
  Validate class files, JAR contents and rejection of damaged inputs.
- [x] 4d · Write JSON requests and replies directly.
- [x] 4d · Serialize the analysis dumps directly.
- [x] 4d · Read the server protocol and retire the reflective JSON library.
- [x] 4d · Verify the [second delivery](NATIVE.md#second-4d-delivery).
  Both reviewers approved `96acbaa` after the cancellation fix. All
  compiler comparisons and nine app builds, test comparisons and
  launches passed. The library has 33,630 lines left.
- [x] 4d · Replace integer and Boolean conversion and numeric error handling.
- [x] 4d · Replace floating-point parsing, formatting and decimal rounding.
- [x] 4d · Replace the math and bit operations used by both compiler builds.
- [x] 4d · Move seeded fixture generation and conformance sampling into the test harness.
- [x] 4d · Encode cache keys and JVM method names directly and retire the unused codecs (G-3).
- [x] 4d · Parse seeds and source positions directly and report runner errors without the logger.
- [x] 4d · Quote diagnostics and decode corpus literals with typed Unicode ranges.
- [x] 4d · Format diagnostics, test output and wrapped errors in Blood.
- [x] 4d · Verify the [third delivery](NATIVE.md#third-4d-delivery).
  Both reviewers approved `5fd4196`. Compiler results, all nine fresh
  builds, test comparisons and launches matched the baseline. The
  library has 22,764 lines left. Removed Linux staging, disposable
  builds, installation copies and app dependencies. The work folder
  measured 56 GiB including tools, caches and private evidence.
- [x] 4d · Replace Unicode classification, casing, property lookup and
  UTF-16 handling. Check recovery for a typed nil error receiver (G-1).
- [x] 4d · Migrate the regular expressions used by the compiler and tests.
  Compare captures and replacements against the previous engine, and
  compare selection by the verifier’s independent test-name filters.
- [x] 4d · Replace timestamps, duration parsing, timers and cancellation.
  Check local time on two platforms and clear stopped timers’ pending waits.
- [x] 4d · Replace shared maps, locks, atomic cells and worker groups.
  - [x] Signal completion only after the job returns. Test a panic that
    escapes the worker with recovery outside the job (A-1).
- [x] 4d · Verify the [fourth delivery](NATIVE.md#fourth-4d-delivery).
  Both reviewers approved `22bc90f` after the worker fix. All compiler
  comparisons and nine app builds, test comparisons and launches
  matched the baseline. Removed disposable builds, installation copies
  and app dependencies. The work folder measured 58 GiB including
  caches, tools and evidence.
- [x] 4d · Retire the [remaining library code](NATIVE.md#remaining-library-work).
  The inventory after synchronization covered 3,964 lines. `compiler/go` is gone.
  - [x] Replace hash wrappers (377 lines) with [native fingerprints](../compiler/fingerprint).
    Seeded cache keys, incremental signatures and cache digests kept their bytes.
  - [x] Remove runtime wrappers and profiling adapters (457 lines).
    Compare host selection, retention, stack output and profile records.
    - [x] Reject unsupported `-blockprofile` explicitly. On both the
      third and fourth deliveries a one-file compile exited successfully
      and wrote an empty file. It is now an unknown option with exit
      status 2 and no output file. CPU and memory profiles decode correctly.
  - [x] Retire internal helpers (356 lines). Check path handling,
    deterministic map output, error lookup and unused byte searches.
  - [x] Replace reflection (2,774 lines) with a [value inspector](../compiler/inspect).
    Cover serialization, property and lambda analysis, syntax equality,
    formatting and verifier comparisons. Retired 13 tags with no users
    in either the CLI or the verifier.
- [x] 4d · Retire the remaining [shared storage and runtime adapters](NATIVE.md#remaining-storage-and-runtime-work).
  Keep traced tables until their keys and values can survive collection
  without the old storage. Repeat full verification before closing Phase 4.
  - [x] Remove table entries, types and functions without users
    (about 22,000 lines). Numbers and offsets in use didn't change.
  - [x] Remove runtime operations without users. Compare signals and
    closed pipes with the fourth delivery.
  - [x] Check the formatter's recovery record against its trace mask
    (third review G-2). A native test fails if the record outgrows it.
  - [x] Move the optional lint benchmark to the normal worker path and
    remove callback 1019 (fourth review A-2). It completes three rounds
    on 60 generated files. The sharing test covers a failing worker.
  - [x] Replay a failed initializer's panic to every later reader
    (fourth review A-3). They used to get an empty result.
  - [x] Let the verifier report failure if a panic probe returns
    normally (fourth review G-3). It used to wait forever.
  - [x] Fix two reader sizes and a race between workers found in review
    (A-2 and G-1 to G-5), and a third reader from an earlier delivery.
- [x] 4d · Verify the [final delivery](NATIVE.md#final-4d-delivery).
  Both reviewers approved `a9e927d` in the third round. All compiler
  comparisons and nine app builds, test comparisons and launches
  matched the baseline. Removed disposable builds, installation copies
  and app dependencies. The work folder measured 59 GiB including
  caches, tools and evidence.
- [x] Reduce the [4c workspace check regression](NATIVE.md#phase-4c-ci).
  Inline selectors cut the local median from 20.56 to 16.02 seconds.
  The [first 4d CI run](NATIVE.md#first-4d-ci-run) checked the workspace
  in 33.7 seconds, down from 55.5 in 4c.
- [x] Check both steps on [the second 4d push](NATIVE.md#second-4d-ci-run).
  The 62-second job exceeded the budget. The combined check took one
  second longer in CI and less time in three paired local runs.
- [x] Check setup and native tests on the [third 4d push](NATIVE.md#third-4d-ci-run).
  The 64-second job included 13.6 seconds of native tests and a 37.8-second
  workspace check. Local profiles did not reproduce the large CI swing.
- [x] Measure the cost of the Unicode tables on the [fourth 4d push](NATIVE.md#fourth-4d-ci-run).
  All 91 tests ran. The job met the 56-second budget, and the median
  local workspace check fell from 14.92 to 14.36 seconds.
- [x] Measure the cost of the [final 4d push](NATIVE.md#final-4d-ci-run).
  All 93 tests ran. The job took 46 seconds, and the median local
  workspace check fell from 14.46 to 12.33 seconds.

## Phase 5 · Kotlin compatibility

- [ ] Add the [two-parameter version ordering case](NATIVE.md#phase-5-follow-up)
  and its inverse to the Kotlin 2.5.0 comparisons before changing the checker.
