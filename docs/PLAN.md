# Plan

Maintain one Kotlin/JVM compiler for Kotlin 2.5.0 in Blood. Phases 0 to 4
are complete. They fixed the Go compiler on real apps, translated it to
Blood and then replaced the translated library code. Their plans, reports
and evidence are in the [archived docs](https://github.com/smolcars/bloody-kotlin/tree/de06aa2/docs).

## Inputs

| Input | Pin |
| --- | --- |
| [JetBrains Kotlin](https://github.com/JetBrains/kotlin) | `v2.5.0`, commit `9e595e8c8769c928d75875e38cf9daa27f10105e` |
| Blood / test JDK | 0.0.28 / 21 |
| [App copies](apps.tsv) | Each row gives the name, GitHub repository, commit, Gradle root and variant |
| [kc](https://github.com/barteo/kotlin-compiler-go), the original compiler | `a7c399348f5bd04eb8757572908e6fdac9b75885` |
| [go2blood and runtime](https://github.com/smolcars/bloody-tsc), used for the translation | `c59089960f0240dcc98a32bc10d7ecee98e83ffc` |

Keep pins stable within a phase. Review upstream changes separately. The
[patch list](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches)
records the fixes to kc that are worth contributing upstream.

## Remaining work

Our fixes to the checker kept breaking other Kotlin code. Of 64 regressions
we counted, reviewers found 30 and CI none, because CI compiled no Kotlin.
The main cause is the design of the first version: the checker tries a type,
drops the errors and tries again, while other state stays changed, and each
kind of branch and number literal has rules of its own. The work now goes in
this order:

1. [x] **Safety net.** CI runs Kotlin conformance, the small programs,
   native tests and generated programs on changes to code going to `main`.
   - [x] [Compare complete programs against the base](INDEPENDENCE.md#compiler-regression-gate).
     Replaying #725 against its parent found five new and ten changed
     differences in 430 programs. Replaying #740 found four new invalid
     acceptances in six programs. Both parents passed against themselves.
   - [x] See GitHub block a bad change. [#1357](https://github.com/smolcars/bloody-kotlin/pull/1357)
     first put the bug of #743 back. 20 cases of its test failed in CI, the
     required check failed, and GitHub let nobody merge it, admins included.
   - [x] [Limit the review rounds](REVIEWS.md) of a task and keep their record for the next agent.
2. [ ] **Native inference on K2's design.** Rebuild type inference in native
   Blood, following JetBrains' K2: `if`, `when`, `try` and `?:` are ordinary
   calls, number types stay open until the end and a failed attempt is undone
   in full. Start with a trial on literals and branches beside the old code.
   Switch only when it is no worse, then delete the old code.
   - [x] [The core](INFERENCE.md), with tests that kotlinc 2.5.0 agrees with.
   - [x] [Compare it](https://github.com/smolcars/bloody-kotlin/pull/22) with
     the old code and kotlinc on the test suites. It types branches of
     finished values at least as well in every category.
   - [x] Switch over the literals and branches whose parts have finished types.
     The old rules stay for those that hold a lambda, or a generic call that
     the core doesn't solve yet.
   - [ ] Solve calls in the core as well. The compiler uses it for calls of one
     generic function, with [some exceptions](INFERENCE.md#boundary-with-the-old-checker),
     also with lambdas, callable references, builders and collection literals.
     Left are its errors, the choice between overloads and deleting the old rules:
     [issue 675](https://github.com/smolcars/bloody-kotlin/issues/675).
3. [x] **One parser.** `psi` and `lower` replaced the old parser in `syntax`,
   which couldn't parse some valid code and accepted some invalid code.
4. [x] **Mechanical cleanup.** Trace calls, string tables, numbered callbacks,
   reflection, deferred calls and the setters of single fields are gone.
5. [ ] **Package-by-package rewrite**, from the leaves up.
6. [x] **Runtime.** The garbage collector, channels, timers, stack frames,
   deferred calls and recovery are gone. The server restarts instead of
   collecting, each piece of work runs on a thread of its own, and what is left
   of the heap is a typed arena.

All of this is approved. Fixes for plugins and apps, the installer and a first
release wait until it is done.

### Values in place of shared memory

Nothing is left of Go's runtime or of code from its library: the
last pieces were its tables of characters and its decoder of DEFLATE data. No code
has offsets of fields. Reads take the whole record, `p.get().name`, changes happen
in place, `p.update { it => it.name = name }`, and
`p.part { it => rt.place(mut it.lock) }` finds a lock or table inside of a record.
The functions with wrapping arithmetic that are left need it.

Most functions still need the shared memory of the arena, in `check`, `codegen`
and `lower` nearly all of them, and say so with `needs { arena.Memory }`. That
ends only where code works on values instead of places in memory.

### Speed

No change may get about twice as slow, run out of memory or get slow with the
size of the input. The first speed pass is done: with `f90baa115`, 251 files take
14% less time and 10% less memory than with `e0537ff46`, and 1,000 overloads of
one name half of both. A second one through the whole code comes next.

For later, not needed for a release: about 95 small records in
`compiler/check/types.blood`, such as `RvClass`, still have short names. Give them
clear ones and move each to the file that it belongs to.

Where time and memory go at `0fd9c76f5`, in percent of the CPU time and of the
memory, each with everything called from there. The rows overlap. The programs
are 251 files that call each other, 100 files of generic calls of the standard
library, 156 files with 6,200 uses of Java classes, and one file with 1,960
statements of all kinds:

| Part | 251 files | Generic | Java | Statements |
| --- | ---: | ---: | ---: | ---: |
| Checking bodies | 58, 41 | 66, 54 | 35, 17 | 68, 55 |
| `Resolution.complete`, which ends the inference of a call and checks its lambdas | 10, 4 | 45, 35 | 0, 0 | 20, 9 |
| `call_receiver`, which also checks what is before the dot | 10, 9 | 30, 24 | 10, 4 | 5, 3 |
| `ext_callees_for`, the search for extensions | 5, 9 | 8, 14 | 4, 4 | 3, 4 |
| `SystemPtr.clone_`, a copy of a system to try something | 0, 4 | 2, 12 | 0, 0 | 2, 19 |
| `syntax.inspect`, walks for warnings and labels | 8, 1 | 7, 2 | 9, 3 | 7, 1 |
| `load_class`, reading library classes | 0, 0 | 0, 1 | 21, 40 | 0, 1 |
| Writing class files | 17, 28 | 15, 21 | 9, 6 | 11, 14 |
| Parsing | 3, 3 | 2, 1 | 3, 0 | 3, 7 |

On the generic files, 34 of the 45% of the time in `complete` are for the bodies
of lambdas. No single function takes much time itself. The first are copies of
memory in libc (4 to 7%) and `syntax.kind_of`, which finds the kind of a node (3
to 5%).

Since then, calls with lambdas are solved twice. The new inference took them over
in `b6395a04b` (#588), and the older rules still do most of their work for the
same calls. That costs 15% of the CPU time on the generic files and 4% on 251
files. In a profile of `f90baa115`, in percent of the CPU time at `0fd9c76f5` and
without the arguments and the bodies of lambdas:

| Part, on the generic files | `0fd9c76f5` | `f90baa115` |
| --- | ---: | ---: |
| The new inference, `solve_for` | 5.5 | 19.1 |
| `SystemPtr.settle`, which writes its result into the older system | 1.3 | 6.2 |
| The older rules, `Resolution.infer` | 23.3 | 18.7 |

The bodies of the lambdas are checked only once there. The older rules still make
a system for each candidate and add the constraints of the arguments. `Solver.new`
starts without any class, so `declare_missing` declares the same classes for each
call, which takes 4% of the time at `f90baa115`.

What could be gained, the most worthwhile first. Gains marked "about" are
estimates, and those marked "earlier" are from `d77d43722` or a trial before it:

| Change | Cause | Gain |
| --- | --- | --- |
| Share the list of assigned locals between labels | Each label copies the list, which has a bit for every local that the method ever had. Those of a finished inlined call or handler give their slots back, but not their bits | Less memory and time for functions with hundreds of inlined calls |
| Build releases with a profile | | Earlier: 28% of the time on 251 files and 8% on a small program. Needs a profile for each platform |
| Finish moving calls to `infer`, then keep a variable's readiness until its constraints change | Calls are solved twice, as above. `next_ready` and `complete` go through all variables for each one that is solved | At most 21% of the time at `f90baa115` on generic code, the share of the older rules and of `settle`. Time no longer grows with the square of the size of `mapOf(...)` and `listOf(listOf(...), ...)`. Earlier: 2,000 entries took 5.0 and 3.0 s, where JetBrains' needed 41 and 16 |
| Undo a trial of a candidate instead of copying the system | `clone_`, and `copied` for each variable. `applicable`, `within_bounds` and `empty_uppers` ask for copies | Up to 12% of the memory on generic code and 19% on the statements. Comes with the row above |
| Collect the extensions of a name once for each call | `call_receiver`, `has_fun` and `hiding_exts` search again, up to 8 times | About 5% of the time and 10% of the memory on generic code |
| Keep less of each Java method | A class's load calls `JavaLoad.read_method` for all of its methods at once, and `OpenEntry.bytes` keeps the unpacked file | 27 and 13% of the memory go there with many Java classes |
| Walk through a function once for all warnings | `syntax.inspect` runs for each kind. `local_warnings` and `opt_in_errors` have the largest shares | About 3 to 5% of the time |
| Read fields before a call | `p.get().name` is a single load. But in `f(p.get().type)`, a function that isn't inlined gets the field's address, and the whole record is copied. There are about 5,000 such copies | Earlier: 3 to 5% of the time |
| Let a handle only name whole records, and give parts of records an address | `rt.addr` asks at each access whether the handle is one of the few that need the [table](RUNTIME.md#heap). About 110 places make a handle of a part | Not measured. A build without the question shows whether it is worth it |
| No box for `long ?: when { ... }` | It is unboxed at once | Smaller code |

The time still grows with the square of the number of overloads or extensions of
one name, if all are called. 1,000 overloads take 1.1 s and 1,061 MiB, and 1,000
extensions 0.7 s and 85 MiB. Half of the memory for overloads is a system and a
record for each candidate of each call (`Resolution.candidate`). A candidate that
can't take the types could be refused before that. Another 29% are the two lists
of candidates that `taking_arguments` makes for each call. It needs the second
one only if a candidate has context parameters. Thin LTO is right: full LTO saves 5% of the time for 6 more minutes
of build.

To measure again, check out the branch `bench/finished-tree-speed`. Write the
commits to compare into `bench/commits`, the base first, and push. A run takes
about 7 minutes on free runners, and 4 more if compilers have to be built. It
measures time and memory (`bench/run.py`) and profiles the last commit
(`bench/profile3.sh`). The artifact `bench-profile` has the stacks:
`zcat profile/large251.cpu.gz | python3 bench/callers.py syntax.kind_of` lists who takes
the time, and who calls `kind_of`. The files `*.mem.gz` have the same for memory.

CI runs on Linux only. After a change to files, streams or threads, run their tests
and compile a few programs on macOS and Windows too.

The test tools are in [Blood](INDEPENDENCE.md#tools-in-blood).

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
  [compare_cases.blood](../tools/proof/compare_cases.blood) runs them with both compilers.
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
- [x] Fix the smaller causes in bitchat and Mattermost: literals beside other
  number types, names in backticks inside a string, an enum's `name` behind
  another bound, `Unit?`, annotated calls and reified intersections. Ours
  alone now builds bitchat, and its 3,033 test results are the same as with
  JetBrains. Ours compiles all of Mattermost's Kotlin too, but its
  `expo-image` needs kapt. With Thunderbird's 289, that makes 767 of 844.
- [x] Fix the other smaller causes, about 35, such as a private Java field
  chosen over its public getter, smart casts, type inference, line breaks the
  parser missed and an object called like a function. Ours alone now builds
  Signal, DuckDuckGo and bitchat in full: 96, 322 and 12 modules. The other
  four need compiler plugins that ours doesn't have: 19 of Thunderbird's 322
  modules, 22 of Bluesky's 45, and a few in WordPress and Mattermost. Apart
  from those 19, ours compiles all their code when the plugins are left out.
  No test that JetBrains passes fails in any of the seven, except one each in
  DuckDuckGo and WordPress that mix UTC and local dates and fail in the
  evening.
- [ ] Support more compiler plugins. Paused, and then needs a go-ahead. Pika
  blocks all 22 modules left in Bluesky, kapt and All-open block WordPress,
  and Thunderbird has a plugin of its own.
- [x] Fix the older bugs that the reviews found: errors lost while an argument
  is only being tried, wrong functions called for numbers, generic calls,
  function values and references, default values that weren't inherited, nulls
  that should have thrown, what a class overrides through a raw Java class,
  the identity and class of boxed numbers, ambiguous references and properties
  that were accepted, number literals in branches, lambdas and `?:`, also
  where they choose an overload or are beside an operator, `in` or `+=`,
  branches whose last statement is never reached, Java methods that Kotlin
  hides, `vararg` arrays of the wrong class, and `reified` enum types that
  nothing but their bound gives.
- [x] Reject version annotations that go backwards, by the order Maven gives
  them, as JetBrains does.
- [x] Try three projects that aren't apps, ktfmt, KotlinPoet and ktlint, and
  fix the nine bugs they showed. Two were silent: `@Synchronized`, `@Strictfp`,
  `@Throws` and `@JvmSynthetic` on accessors, constructors and fields did
  nothing, and a repeated annotation crashed reflection. The rest was valid
  code that ours refused. ktfmt and KotlinPoet now build in full with ours and
  pass the same 1,642 and 1,150 tests as with JetBrains' compiler. With 29 of
  ktlint's 34 modules built by ours, its tests end as with JetBrains', 4,972
  passing. The other five need the Poko compiler plugin, which ours doesn't
  have. What is left is under [known gaps](#known-gaps).
- [x] Fix two errors that had stopped Mihon and noah from building: a lambda
  checked before the type arguments of a constructor reference in an earlier
  argument were known, and `else value` read as the modifier `value` when a
  declaration followed on the next line.

**Phase 6 · Performance.** Measure incremental builds, persistent workers,
parallel compilation and Android builder integration.

Known limits outside both phases:

- On Windows the compiler has only compiled a few small programs.
- Large modules take a lot of memory: DuckDuckGo's app module, 1,656 files,
  takes 9.3 GB.
- Most of the code keeps its data in one [heap](RUNTIME.md#heap) that is never freed.
- Smaller limits are marked `shortcut:` in the source.

### The checker

The checks of declarations, control flow, names and references are rewritten by
hand. Many of their rules live in [compiler/checks](../compiler/checks), which
works on plain values and can't reach the shared heap: `check` describes the
program to them and reports what they return. Other rules, such as those about
overriding, still work on the shared heap in `check` itself. `check` also makes
the symbols of libraries, describes the program to the plugins and holds the old
inference, which goes with step 2 above.

Still open is one definition of "overrides", which some checks of inheritance need.
The [known gaps](#known-gaps) name what goes wrong without it.

## Known gaps

Known differences from JetBrains Kotlin 2.5.0 are in [issue 629](https://github.com/smolcars/bloody-kotlin/issues/629) and its
sub-issues, sorted by what goes wrong and in the order to fix them. Open work on
speed and memory is in [issue 664](https://github.com/smolcars/bloody-kotlin/issues/664), and the rest of the inference in
[issue 675](https://github.com/smolcars/bloody-kotlin/issues/675).

A gap that a change finds but doesn't fix goes into the sub-issue that fits, as a
small program with what both compilers do, before the change is merged. After the
merge, tick what the change fixed.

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
compiler behavior, run everything in the [verification guide](INDEPENDENCE.md#verification)
except the app builds: native tests, workspace check, lint, the build, the
eight Kotlin reports, the [small programs](../tests/cases) and the
[server checks](RUNTIME.md#server-checks). A bug fix also needs a regression
test, and CI has to be green. No pull request has to build or open the real
apps, but a bug can still be reproduced in one.

### Final app sweep

When the project's bug backlog is fixed, check the [nine apps](APPS.md) once on
`main` with all fixes merged. Build each in full with JetBrains' compiler and with
ours, both fresh, and run its unit tests. Audit both builds as [described
above](#what-counts) and compare each test with that new reference and the
[recorded results](BASELINES.md). Then open all nine apps.

## Resources and delivery

Use at most **four sub-agents** at once for writing and testing, and up to
three reviewers beside them. Allow one heavy build or suite at a time on the
24 GiB host, and two on a host with 32 GiB. Use four Blood build workers.
Give editing agents separate worktrees in private work directories. Run
reviewers' programs, long comparisons and suites on another machine when there
is one, so that they don't slow down the writers.

Work goes through small pull requests. Follow [AGENTS.md](../AGENTS.md)
for publication and [Review rounds and handoffs](REVIEWS.md) for the limits of
the review loop. Give each shared compiler rule one writer at a time. Keep
each finding and its whole reproducer across rounds.

Many rounds went to programs that the writer didn't think of, and to changes
that did more than their issue asks. So:

- **Random programs first.** Before a change to a rule that programs combine in
  many ways, add a family for it to
  [`proof compare-generated`](INDEPENDENCE.md#program-and-class-reports) if none
  covers it. Before each review the writer runs it on new seeds against `main`,
  with no new or changed differences.
- **One rule for each change.** The brief names the rule and a limit for the
  lines of compiler code. The writer stops and asks at that limit. What the
  issue doesn't ask for stays as on `main`.
- **Small commits that can merge alone.** Each reviewer gives a verdict for each
  commit. One approved by all reviewers gets its pull request once the round
  ends and doesn't wait for the others.

The [Linux workflow](../.github/workflows/ci.yml) runs the native tests, the
workspace check and the tests of the tools on every pull request and on `main`. It
also builds the compiler and compares all 19,348 of JetBrains' cases, the
small programs and the generated ones with their baselines. A changed row fails the check, better or worse. Changes to
documentation alone run only path classification and the
[required check](INDEPENDENCE.md#compiler-regression-gate).

Before the regression gate, a run with a compiler change took about four minutes and a quarter
(24 runner minutes, measured on 2026-12-30), where one after another on one
machine took ten (13.5 runner minutes). The tests already use all four cores,
so only more machines make it faster. Up to eight jobs run together and 20 run at a
time, so the third pull request at the same moment has to wait for some. A
change to how the tools call JetBrains' compiler makes it compile every program
again once, 13 minutes in all. Release builds, server measurements and app tests stay
local.
