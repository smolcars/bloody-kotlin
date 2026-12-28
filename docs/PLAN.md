# Plan

Maintain one Kotlin/JVM compiler for Kotlin 2.5.0 in Blood. Phases 0 to 4
are complete. They fixed the Go compiler on real apps, translated it to
Blood and then replaced the translated library code. Their plans, reports
and evidence are in the [archived docs](https://github.com/smolcars/bloody-kotlin/tree/de06aa2/docs).

## Inputs

| Input | Pin |
| --- | --- |
| [JetBrains Kotlin](https://github.com/JetBrains/kotlin) | `v2.5.0`, commit `9e595e8c8769c928d75875e38cf9daa27f10105e` |
| Blood / test JDK | 0.0.25 / 21 |
| [App copies](apps.tsv) | Each row gives the name, GitHub repository, commit, Gradle root and variant |
| [kc](https://github.com/barteo/kotlin-compiler-go), the original compiler | `a7c399348f5bd04eb8757572908e6fdac9b75885` |
| [go2blood and runtime](https://github.com/smolcars/bloody-tsc), used for the translation | `c59089960f0240dcc98a32bc10d7ecee98e83ffc` |
| [Go](https://go.dev/), source of the adapted library code | 1.27.2 |

Keep pins stable within a phase. Review upstream changes separately. The
[patch list](https://github.com/smolcars/bloody-kotlin/tree/bfdb101/patches)
records the fixes to kc that are worth contributing upstream.

## Remaining work

Our fixes to the checker kept breaking other Kotlin code. Of 64 regressions
we counted, reviewers found 30 and CI none, because CI compiled no Kotlin.
The main cause is the design inherited from Go: the checker tries a type,
drops the errors and tries again, while other state stays changed, and each
kind of branch and number literal has rules of its own. The work now goes in
this order:

1. [x] **Safety net.** CI runs the checks, Kotlin conformance, the small
   programs, the native tests and 3,030 generated programs on every pull
   request. `tools/check.py` runs the whole check before a merge.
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
     The old rules stay for those that hold a generic call or a lambda.
   - [ ] Solve calls in the core as well: generic calls, overloads, lambdas
     and functional interfaces are done; the compiler doesn't use them yet.
     Then delete the old rules.
3. [x] **One parser.** `psi` and `lower` replaced the old parser in `syntax`,
   which couldn't parse some valid code and accepted some invalid code. The
   switch was approved on these conditions:
   - The valid code that only the new parser refuses compiles.
   - No class file changes, exit codes change only for code that kotlinc
     refuses, and every changed message agrees with kotlinc.
   - Modules of 31, 301 and 1,000 files don't take longer or clearly more
     memory.
   - All nine apps build with the same results.
   - Both reviewers approve it and all checks are green.

   The steps:
   - [x] The checker reads annotation arguments as expressions, not as tokens.
   - [x] Both parsers build those expressions directly, without the tokens.
   - [x] The tests make their trees with the new parser. Those about invalid
     code compare the errors users get, and say where kotlinc 2.5.0 reports
     others.
   - [x] Switch, and delete the old parser, the fallback to the new one and
     the setting that chose between them.
4. [ ] **Mechanical cleanup.** Remove trace calls, string tables, numbered
   callbacks and generated accessors, one kind per commit. The class files
   stay the same byte for byte. [What is left](#mechanical-leftovers) has an
   order of its own.
5. [ ] **Package-by-package rewrite**, from the leaves up.
6. [ ] **Go's runtime.** The garbage collector is gone: the server restarts
   instead. Channels, timers, stack frames, deferred calls and recovery are gone
   too, and each piece of work runs on a thread of its own. What is left of the heap becomes a small typed arena.

All of this is approved. Fixes for plugins and apps, the installer and a first
release wait until it is done.

### Until no Go is left

Go is gone when `rt/` holds nothing that imitates Go, no code uses `rt.Iface`,
and no record is read and written field by field at offsets (`rt.Field`).
Reads take the whole record now, `p.get().Name`, and only writes still go to an
offset. `rt.Map`, `rt.Slice`, `rt.Str`, `rt.Func`, `compiler/gen` and
`compiler/typeid` are gone.

The name `rt.Go` is gone too, but not what it stood for: nearly every function
still needs the shared memory of the arena, and says so with
`needs { arena.Memory }`. That ends only where code works on values instead of
places in memory. Several people work on it at the same time, so
each part has one owner:

| Part | Lines | Order |
| --- | ---: | --- |
| Runtime: `rt`, `parallel`, the server | 12,500 | Now. Its first step also removes 20,000 lines of bookkeeping from the other packages. |
| Library packages: the small ones, `classfile`, `classpath`, `javasrc`, `types`, `driver`, `cmd` | 53,000 | Now, from the leaves up |
| Test tools: `bench/inference`, `harness`, `classfile_test` | 5,000 | Done |
| Syntax tree: `syntax`, `psi`, `lower` | 28,000 | After the switch to one parser |
| Checks of declarations in `check` | 47,000 | After the open fixes |
| Inference and calls in `check` | most of the rest | After the switch of literals and branches |
| Code generation: `inline`, `codegen` | 55,000 | Now, in five parts. The [Kotlin metadata](../compiler/codegen/metadata.blood) of classes is done. |

Speed and memory have no limits per change until then, except that nothing may
get about twice as slow, run out of memory or get slow with the size of the
input. A speed pass comes at the end.

For the speed pass: `p.get().Name` is a single load, but where the field goes
straight into a function that isn't inlined, as in `f(p.get().Type)`, that
function gets its address, and the whole record is copied. The compiler has
about 5,000 such copies, which cost 3 to 5% of its CPU time. Read the field into
a variable first where it is hot, or inline the function.

CI runs on Linux only. The native code for files and processes needs one run on
macOS and one on Windows before the end.

At the end the test tools in `tools/` move from Python to Blood.

The code that `gen` and `typeid` held has these owners. A part is done
when its callers are written without the Go runtime:

| Part | Owner | State |
| --- | --- | --- |
| Tables, and the results of calls | Tables and type numbers | done |
| Constant values: [computed ones](../compiler/constants/value.blood), and [those of class files and symbols](../compiler/classfile/constant.blood), which become one enum with the Go-style heap gone | Code generation, Tables and type numbers | done |
| Keys of maps that can hold several types | Tables and type numbers | done |
| Walks over syntax trees by reflection, and what described each type for them | Tables and type numbers | done |
| Callbacks (`rt.Func`) of the checks, inference, `types`, `classpath`, `classfile`, `codegen`, `parallel`, threads and tests | Tables and type numbers | done |
| Callbacks in tests of the driver, which small programs replace | Driver | done |
| Streams and formatted text | Library packages | done |
| Files and errors | Library packages | open, only in the translated tests of `classpath` and `javasrc`, and in the file helpers of tests in `host` |
| [Variables of the process](../compiler/process/variables.blood) | Tables and type numbers | done |
| Type numbers | Tables and type numbers | done |

[`proof go-left`](../tools/proof/go_left.blood) counts the uses of the Go runtime in each
package. CI fails when a package gets more of them, unless others lose as many.

### Mechanical leftovers

1. [x] Name the `anon` structs after what they hold.
2. [x] Call the function directly where an interface table has one case or one
   caller. The few that are left are no clearer without the table.
3. [ ] Make the structs that hold callbacks enums, as
   [Place](../compiler/codegen/lvalue.blood) is.
   - [x] `Lvalue`
   - [x] `Operand`
   - [x] `ConcatItem`
   - [x] `Placement`
   - [x] `TryCtx`, with a named struct because it had one callback
   - [x] `ResumeCall` and `StateMachine`
   - [x] Callbacks that are only passed on. They are Blood closures now. A local
     function that called itself through a slot is a plain function that takes
     what it uses.
   - [x] The callbacks that a struct or a slot keeps, as [Fixup](../compiler/check/fixup.blood) of a constraint system,
     [Swap](../compiler/codegen/swap.blood) of an inlined copy and [Work](../compiler/parallel/work.blood) of a thread
4. [x] Native nodes: a tree holds `syntax.Node` values, not `rt.Iface` with a type number.
   - [x] `node(x).Type()`, `.Pos()` and `.set_Type(t)` match on the kind of node, in
     [expression.blood](../compiler/syntax/expression.blood). `m_Type`, `m_Pos` and `m_SetType` are gone.
   - [x] `syntax.Node`, a type for nodes, in the trees, the tables and all packages: the kind of the record and where it is, 8 bytes.
     Tables that also know symbols go by where the record or the symbol is.
   - [x] Copy and walk trees by the kind of node, without reflection. [parts.blood](../compiler/syntax/parts.blood) lists
     what each kind of record holds.
   - [x] The functions of `compiler/syntax`, in native Blood. The writes of single fields in
     [types.blood](../compiler/syntax/types.blood) follow package by package.
5. [x] Turn the package variables into Blood constants. That removes the
   startup data. The heap's layout depends on it.
   - [x] The name tables of the checker and the other packages
   - [x] Error values. Nothing compares errors any more: a [Failure](../compiler/failures/failure.blood) has a kind for what callers ask.
   - [x] Small objects and lists: annotation sites, number tables, system messages, the names a `@Suppress` may give
   - [x] The constants of `types.Type`, such as `types.IntType`
   - [x] The lists of types that can be compared and hashed
   - [x] Reflection over trees, and the type table
6. [ ] Remove the type numbers that then have no use. They are gone. What is left is `rt.Iface`, an error or none,
   in translated tests of `classpath` and `javasrc` and in the file helpers of tests in `host`. No code of the compiler uses it.

7. [x] Deferred calls, together with panics. A panic ends the process, or in
   code generation the compile, without running what was deferred. Nothing
   recovers from one.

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
  nothing but their bound gives. Known and left: a number literal passed to a
  builder beside a `Long`, as in `buildList { add(aLong); add(1) }`, is stored
  as an `Int`. One in a generic call in a branch, as in
  `f(if (c) id(1) else 2, x)`, can be an `Int` instead of a `Long`, or the
  reverse, when a generic `f` also takes it, when that branch is on the right
  of a `?:` that is itself a branch, or in a `listOf` beside a `Long`. One
  passed for a `T : Comparable<Long>` is a `Long` in a few calls that Kotlin
  refuses, as `f(least(1))` for an `f(Int)` and an `f(Long)`. Ours refuses
  `longs += id(1)` for a `MutableList<Long>`.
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

- The compiler has never run on Windows.
- Large modules take a lot of memory: DuckDuckGo's app module, 1,656 files,
  takes 9.3 GB.
- The code still uses the translated [memory model](RUNTIME.md), and the
  tests a few numbered callbacks. Blood 0.0.25 can't store a function
  that reads this heap: a stored `fn(...)` can't use `rt.Go` from around it
  or open `std.Unsafe` or `rt.C` itself, and a C export can't be one. An enum
  with a case for each callback can, as in
  [Reread](../compiler/check/compound_assignments.blood). It takes the same 8 bytes, and
  the checker knows what each case captured. It is aligned to 4 bytes though,
  not 8, so check the offsets when one replaces a callback inside a struct.
- Smaller limits are marked `shortcut:` in the source.

### The checks of declarations

`compiler/check` without its tests has 193,000 lines besides the warnings, which
are done. 47,000 of them check declarations. They are rewritten by hand in this
order, from the parts that only read to those that others build on. Rows 11 and
14 take several pull requests, the others one each. The output stays the same
first. Wrong positions and texts of a part follow in a small pull request.

The rules themselves go to [compiler/checks](../compiler/checks), which works on
plain values and can't reach the shared heap. `check` keeps a thin edge: it walks
the declarations, describes each one to the rules and reports what they return.

| Row | Files | Lines | Done |
| --- | --- | --- | --- |
| 1 | `exposed`, `explicitapi`, `exposeboxedsealed` | 1,105 | yes |
| 2 | `modifiers`, `javaredecl` | 788 | yes |
| 3 | `expectequals`, `expectignore`, `expectdefaults`, `expectannot` | 2,125 | yes |
| 4 | `jvmclash`, `jvmsig`, `versionoverload` | 2,008 | yes |
| 5 | `overloads` | 1,222 | yes |
| 6 | `classrules`, `operatorof`, `initorder`, `repeatable`, `annottarget`, `annotambig` | 1,479 | yes |
| 7 | `inherited`, `inheritedprop`, `strict_equals`, `delegationself`, `delegationgeneric` | 2,590 | yes |
| 8 | `inlinechecks`, `inlinevisible`, `inline` | 2,611 | yes |
| 9 | `variance`, `bounds`, `typeparams` | 1,615 | yes |
| 10 | `visibility`, which every part uses | 1,530 | yes |
| 11 | `annotation`, `annotations`, `annotresolve`, `annottypeargs`, `typeannot`, `jvmannot` and smaller ones | 5,721 | yes |
| 12 | `expect`, `expectmatch` | 2,308 | yes. `jsig` is gone: `javasignature` replaces it |
| 13 | `imports`, `starimports`, `platformclass` | 1,345 | yes |
| 14 | `ctor`, `defaults`, `assign`, `companion`, `backingfield`, `richerrors`, `optin`, `declare`, `members`, `class`, `delegation`, `tailrec`, `declinfer`, `value` | 19,438 | in part: `ctor`, overriding, `defaults`, `assign`, `class`, `declare`, `members`, `declinfer`, `companion`, `backingfield`, `richerrors`, `tailrec`, `optin`, `value`, `delegation` |

### The checks that follow control flow

Another 58,300 lines of `check` follow control flow, compute constants and handle
classes and names inside expressions. They are rewritten the same way, with one
or more pull requests for each row.

| Row | Files | Lines | Done |
| --- | --- | --- | --- |
| 1 | `constexpr` | 1,338 | yes |
| 2 | `contracts`, `contract_calls` | 2,376 | yes |
| 3 | `arrays`, `arrayfuns`, `arrayliteral`, `destructuring`, `returnvalue`, `const` | 1,754 | yes |
| 4 | `inner`, `alias` | 2,862 | yes |
| 5 | `object`, `anon` | 1,945 | yes |
| 6 | `companions`, `delegated`, `localfun`, `propfun`, `typeref`, `scope` | 3,092 | yes |
| 7 | `suppress`, `suppressible`, `inlinefun`, `suspend` | 4,048 | yes |
| 8 | `flow`, `narrowing`, `funcnarrow`, `always_jumps` | 4,959 | yes |
| 9 | `when`, `exceptions`, `equality` | 2,583 | yes |
| 10 | `stmt` | 4,007 | yes |
| 11 | `context`, `dsl`, `subtype` | 3,749 | yes |
| 12 | `receiver` | 2,796 | yes |
| 13 | `expr`, `memberexpr` | 3,288 | yes |
| 14 | `typecheck`: checks for a type, casts, smart casts | 1,585 | yes |
| 15 | `operator`, `binary`: operators, ranges, elvis, compound assignments | 2,945 | yes |
| 16 | In `lambda`: calls of function values, returns with a label | 1,082 | yes |
| 17 | In `lambda`: what the last statement gives | 996 | yes |
| 18 | In `lambda`: the lambda itself, its parameters, anonymous functions and references | 1,213 | yes |
| 19 | In `lambda`: the check of the inputs, the body and the result type | 785 | yes |
| 20 | In `lambda`: captures and function types | 252 | yes |
| 21 | In `call`: calls without type parameters | 1,042 | yes |
| 23 | In `lambda`: when the lambdas of a call are checked, with which types, and what their results say | 1,175 | yes |
| 24 | In `lambda`: the inference of builders from the bodies of their lambdas | 1,511 | yes |
| 22 | In `call`: the most specific candidate | 1,444 | yes |
| 23 | In `call`: written arguments, unresolved references and the functions of a name | 1,087 | yes |
| 24 | In `call`: arguments and receivers that don't fit, suspend conversions | 921 | yes |
| 25 | `layer`, `unitelvis` | 141 | yes |
| 26 | `branches`, `branchlambda` | 531 | yes |
| 27 | `collectionliteral`: collection literals | 2,047 | yes |
| 28 | `ela`: overloads by what lambdas return | 856 | yes |
| 29 | In `call`: captured and projected type arguments, the constraint of an argument | 644 | yes |
| 30 | In `call`: the choice of the function and the constraints of its arguments | 1,960 | yes, nothing is left in `call` and `lambda` |

The other 87,700 lines resolve calls, types and expressions or belong to
plugins. Calls and types are part of the new inference, step 2 above. The plugins
move into packages of their own.

### Names, references and the order of checking

These are beside the inference. Functions that only the old inference uses wait
for the new one, but for builder inference (`pcla`, `builder_systems`,
`builder_receivers`), which is native.

| Row | Files | Done |
| --- | --- | --- |
| 1 | `csr`, `refshape`, `refgiveway`, `plugin` | yes |
| 2 | `toplevel`, `typedqual`, with the rest of `imports` and `starimports` | yes |
| 3 | `warn_staticlhs`, `warn_lhsargs` | yes |
| 4 | `intersect` | yes, but for what the inference uses |
| 5 | `delegatewant`, `resolvemisc` | yes |
| 6 | `argmap`, `errorrecv`, `samecapt` | yes |
| 7 | `pipeline`, `bodies`, `api`; `readiness` goes with the old inference | yes |
| 8 | `branches` | yes, but for what the inference uses |
| 9 | the arguments and parameters in `call` | yes. The choice between overloads goes with the old inference |
| 10 | `actualalias`, `explicitctx`, `warn_inferredbounds`, `unsupported_feature`, `assignable`, `litarith`, `warn_emptyinter`, `invoketower` | yes, but for three functions on constraints, which the inference uses |
| 10 | `actualalias`, `explicitctx`, `warn_inferredbounds`, `unsupported_feature`, `assignable`, `litarith`, `warn_emptyinter`, `invoketower` | yes, but for `retypeArith` and `invokeTakes`, which the inference uses |
| 11 | `java`, which held the calls of constructors, the search for extensions and the choice between a constructor and a function | yes |
| 12 | `universe`, `renamed`, `duplicates`, `sincekotlinhidden`, `serializablelambda`, `dynamic`, `localfield`, `outerref`, `missingop`, `refhint`, `flexexact`, `starbounds`, `disjoint`, `atomics` | yes |
| 12 | the written type arguments and their bounds in `call` | yes |
| 13 | `postponed`: the order of lambdas, their expected function types and calls in branches | yes |
| 22 | `warn_paramname` | yes |
| 25 | in `call`: which candidates take the arguments, and the mismatches that all share | yes |
| 26 | in `lambda`: lambdas and function values for functional interfaces as parameters | yes |

## Known gaps

Found while fixing what the apps, ktfmt, KotlinPoet and ktlint showed, and
compared with JetBrains Kotlin 2.5.0 on small programs. `J.get()` is a generic
Java method, `<T> T get()`, and `J.nn()` one annotated to return no `null`
that returns one. None has a fix planned yet.

**Different results at run time**

- A lambda that reads a private property of the object expression it is in, when
  that object is in an inline function that is called with a lambda:
  `object { private val n = 2; fun go(): Int { val f = { n }; return f() + b() } }`
  for a `crossinline b: () -> Int`. The copy of the object has no accessor for
  `n`, so the call fails with a `NoSuchMethodError`.
- A library's inner class with a `vararg` of unsigned numbers in its constructor
  ends in a `ClassFormatError`.
- Two classes whose names differ only in case overwrite each other on a disk that
  ignores case, as on macOS.
- In the lambda of a builder such as `buildList`, the arguments of a call can't be
  tried on a function. A library's function can then be called in place of the
  program's of the same name, `with(make(null)) { }` or `with([1, 2]) { }`, if the
  program's only takes the argument once its type is inferred.
- A call with a lambda in it is no known argument when a function of the program is
  chosen before a library's of the same name: `with(Implicit { }) { }` calls the
  program's `with`, and is refused if that doesn't take an `Implicit`.
- In `fun read(t: A) = if (t is B) t.x else 0`, where `A` and `B` each have an `x`
  that can be read and only one has context parameters, JetBrains' reads that of the
  smart cast, also if `A` is one of the bounds of a type parameter. Ours refuses it as
  ambiguous.
- Whether `t.x` is ambiguous between a property with context parameters and one
  without isn't checked everywhere. `t.message` of a `T : Throwable` that also has a
  `context(_: String) val message` is accepted, and so is a plain `x` in an
  interface that inherits both. JetBrains' refuses both.
- `run { if (c) { s = null; error("") } }` ends the smart cast of `s`, though no way
  past it assigns `s`. So does `p?.let { if (c) return@let; s = null; return }`.
  kotlinc keeps it.
- After `later { s = "a" }`, whose lambda may run at any time, `if (s != null)` smart
  casts `s`. JetBrains' doesn't, though every value that `s` gets there is a `String`.
  Nor does it after `f(run { s = null; 1 }, s as String)`, where ours keeps the cast.
- The setter of a property of an object expression isn't searched for the variables
  that it assigns, so a loop around the object may keep their smart casts.
- kotlinc keeps the smart casts of `n` at a `break` that runs
  `finally { p?.x = run { n = other; 1 } }`, though `n` is another value then. Ours
  refuses to use them.
- `p.x` is refused as ambiguous where the class has a `private` or `protected val x`
  that the code can't see and a public `context(_: String) val x`. JetBrains' reads
  the public one.
- A delegated extension property isn't taken for the same property of a second
  interface if only the delegate's type argument makes the bounds of their type
  parameters equal: `class C(i: I<String>) : I<String> by i, J` for `<U : T> U.n` in
  `I<T>` and `<U : String> U.n` in `J`. JetBrains' compiles it.
- Of the properties `x` that a class inherits with different context parameters,
  `a.x` always means the first supertype's. It is refused if only another one's
  context argument is there.
- A public inline function that calls an inline member of its own object, which
  calls the function's lambda: from another package, the call of a library that
  ours compiled ends in an `IllegalAccessError`.
- An inline member of an inline function's object that is called on the object of
  another call, which takes an unchecked cast: `l[0].m(b)`. The function's lambda
  reads the variables of one of the two calls in both places. JetBrains' output
  crashes.
- An inline `suspend` member that keeps a crossinline `suspend` lambda in one of
  its own: `ClassFormatError`.
- JetBrains' compiler crashes when it copies a lambda of a public inline function
  that we compiled, if the lambda starts with a `try` whose first instruction reads
  the lambda's only captured variable: `{ try { s.trim() } catch (_: Exception) {
  T::class.simpleName } }`. We store the variable in a local before the `try`.
- It also crashes on a public inline function that we compiled, if a bound
  reference is the default value of a functional parameter and a caller omits it:
  `inline fun f(g: (Number) -> Number = Bo(1)::h)`.
- `run { if (b) return@run StringBuilder("a"); StringBuffer("b") }.toString()`:
  `VerifyError`, as the superclass of both isn't public.
- A lambda in a local function of an object that is itself in a local function of
  an object, and calls that function: `ClassFormatError`.
- `null as T` with a `Comparable` for a reified `T` says "non-null type
  java.lang.Comparable" where JetBrains' says "kotlin.Comparable".
- An object in an inline function keeps `T` in its generic superclass, `Base<T>`,
  where JetBrains' has the caller's type, if the function has no `reified` type
  parameter and the object takes a lambda of the call and has another class in its code,
  or takes only a lambda that is an omitted argument. So does a `reified` one that is passed on
  through three modules, and an object of a library's inline function that is called in
  another object or lambda of the inline function. In an inline function of a value
  class, the class's own `T` stays. Only reflection sees it.
- The other way around, it has the caller's type where JetBrains' keeps `T` if the
  inline function is one of a value class or an interface.
- Some class files for copied code differ from JetBrains' where only reflection
  and debuggers look. An omitted lambda argument of a library's inline function
  uses the library's class, where JetBrains' inlines it. `itemsIndexed` without a
  key makes four classes instead of three. The copy of `map`'s collector has a
  `Signature` on `emit`. A copy in a property's initializer is named
  `X$prop$$inlined$map$1` and not `X$special$$inlined$map$1`. Copies
  of suspend lambdas have no `v = 2` in `@DebugMetadata`. The class made of `Test { ... }`,
  for a `fun interface Test<T>`, has no generic signatures.
- The copy of an object also keeps `T` if it comes from an `inline` getter of a
  library's property, which is called and not copied.
- A branch whose value isn't used can miss a check. With `null` or a value of
  the wrong class, JetBrains' throws and ours goes on. It happens when the call
  ends an `if`, `when` or `try` inside another branch, when it is a generic
  Kotlin function, and beside a branch of a nullable type:
  `if (c) J.get() else null as String?`.
- `val x = if (c) J.get() else Unit` is `null` where JetBrains' gives `Unit`.
- A value that an unchecked cast made a `Nothing?` throws a
  `ClassCastException` in `x.toString()` and as the value of an `if` beside
  `null`, where JetBrains' accepts it.
- `J.same(7u) / 2u` and other arithmetic on an unsigned number that a generic
  Java method returns ends in a `VerifyError`.
- A private extension property of a superclass is chosen over a visible one, and
  can be used where JetBrains' refuses it. A subclass can't declare its own.
- `d(h.s)` in `if (h?.s is A?)` calls `d(Any?)`, not `d(A?)`.
- `print(try { mutableListOf("a") } catch ...)` beside a function of the program
  `<T : MutableList<Any>> print(x: T)` calls Kotlin's. The type of a `try` isn't
  inferred together with a type parameter's bound.
- A suspend `fun interface` made of a lambda, `F<V> { ... }`, returns a value
  class without its box.
- `J.nn()` isn't checked where a generic Kotlin function passes it on, as in
  `id(J.nn())`, `listOf(J.nn())[0]` or `J.nn().also { }`, nor where a lambda
  returns it, as in `withLock { J.nn() }` or `run { return@run J.nn() }`.
  Where it is an `Integer`, `J.nn() ?: 3`, `J.nn() == 1` and
  `J.nn().let { it }` throw instead. So does `m.getOrPut(k) { J.nn() }` if
  `m`'s type itself comes from a `J.nn()`.
- `f(if (c) J.get() else "s")` for an `f(String?)` passes the `null` on, where
  JetBrains' throws.
- `m.getOrDefault(k, if (c) id(0) else 1)` for a `MutableMap<String, Long>`, with
  a generic call in a branch, gives an `Int`. Adding `+ 1` to it is refused.
- The overloads of `@JvmOverloads` constructors of inner and enum classes lack
  the outer object, or the name and ordinal. They are for Java only.
- `var p = list.get(0); p = null; println(p)` for a
  `java.util.Collections.singletonList<Int>(5)` compiles and then throws a
  `NullPointerException`, where JetBrains' prints `null`. The variable is stored
  as an `int`. The [new inference](INFERENCE.md) keeps the type `Int!`, so this
  should go once calls and variables take their types from it.
- `"$t"` for a `t: T` with `T : Size`, a value class over a number, gives
  `Size(value=1.0)` with `-jvm-target 9` or newer, where JetBrains' gives `1.0`.
- `Any1<Size>().take(j.size())` for a Java method annotated to return no `null`
  that returns one, a value class `Size` over a number or `Any?` and a
  `class Any1<T> { fun take(value: T) }` passes the `null` on, where JetBrains'
  throws. So do a parameter of `T : Named?` and a list's `add`.

**Accepted, but refused by JetBrains'**

- `j.foo(p = 1)` for a Java method `foo(int p)` that overrides Kotlin functions whose
  parameter has other names. With `-Xexplicit-context-arguments`, also the name of a
  context parameter that the overridden functions don't agree on.
- A `when` on a value of a sealed type in the `else` branch of another `when` on
  the same value doesn't have to be exhaustive:
  `when (s) { A -> 1; else -> when (s) { A -> 2 } }`. A value that no branch takes
  throws a `NoWhenBranchMatchedException`. Enums and `if` are right.
- What a Java class or function gives for a type parameter that can be null, where no
  null fits: `fun <U> f(b: Box<U>): Any = b.get()` for a Java `class Box<T>`. The `U!`
  can be null for kotlinc, so it refuses this. For a `Box<String?>` ours does too.
- Metro: `@ContributesIntoSet` on a class that has no constructor to inject.
- Compose: a composable call inside `runCatching { }`.
- Compose: a `@Composable operator fun setValue`.
- The code of JetBrains' tests `javaEnumAdditionalCases`,
  `javaConstFieldFromKotlinTopLevel` and `javaClassWithEmptyAnnotationName` passes the
  checks and then stops with an error of another kind.
- `q += 1` in an object expression or a local class after `q = Q()` for a `var q: Q?`,
  which needs the smart cast of a variable that nested code changes. It runs correctly.
- `if (c) e++` after `if (e == E.X) return`, and then a `when (e)` without `E.X`. It can
  throw a `NoWhenBranchMatchedException`.
- `-language-version` only changes the rules for `return` in a function with an
  expression body. With 2.2, context parameters and `@all:` still compile.
- `@Suppress("INVISIBLE_REFERENCE")` or `@Suppress("INVISIBLE_MEMBER")` anywhere
  in a file hides every use of a private, internal or protected declaration in
  the whole file. With JetBrains', the first one hides only those inside what it
  annotates, and the second one none.
- `@Suppress` on a statement or an expression also hides what follows it on its
  last line: the second error in `@Suppress("DSL_SCOPE_VIOLATION") a(); a()`.
  Parameters and declarations without braces are the same. The syntax tree
  doesn't say where a node ends. `lower` knows it and could keep it there.
- An annotation class marked with the program's own `@Repeatable`, not
  Kotlin's, can be repeated. Reading the annotations then fails.
- A class whose private extension function matches a Java interface's method
  doesn't have to implement it. Calling it throws an `AbstractMethodError`.
- Two functions that `@JvmExposeBoxed` gives the same signature.
- `suspend fun listOf(vararg x: Int): List<Int>` of the program, called as
  `listOf(1)` outside a coroutine, is accepted as a call of Kotlin's.
- `class D : J() { override var e = "" }`, where the Java class J overrides both
  accessors of `open var e = ""`.
- Arithmetic of unsigned literals beside a signed one: `if (c) 1u + 2u else 1`. For K2
  `1u + 2u` is no `UInt` yet. Where a `ULong` is expected of it, JetBrains' compiles
  some programs that then throw a `ClassCastException`.
- An unsigned literal beside a signed one, as in `run { if (c) 1u else 300 }`, where the
  value of a lambda decides its type.
- `(if (d) { ... })` in parentheses at the end of a branch. JetBrains' wants an `else`.
- A lambda that returns a lambda, where only another type fits:
  `listOf(g({ 1L }) { }, g({ { 1 } }) { })` for a `<T> g(a: () -> T, b: (T) -> Unit)`.
- In a multiplatform module, an alias of an alias: `expect class Text` with
  `actual typealias Text = StringBuilder`. JetBrains' says "right-hand side of
  'actual' type alias must be a class, not another type alias".
- In a multiplatform module, other names for type parameters:
  `expect fun <T> over(a: T): T` with `actual fun <U> over(a: U): U`. JetBrains'
  says "the 'expect' and the 'actual' declarations are incompatible", because
  "the names of type parameters are different".
- `expect` declarations and their `actual` ones in the same module, with
  `-Xmulti-platform` but without `-Xfragments`. There, the names in the function
  types of `expect` declarations aren't checked either:
  ``expect fun h(k: (`n>`: Int) -> Unit)`` with
  `actual fun h(k: (Int) -> Unit) {}`.
- In Gradle builds, common code that uses something of the platform. The hook in
  `tools/apps/` doesn't pass the fragments of a multiplatform module on, so the
  common code isn't checked on its own. For the same reason, platform code may
  use annotations that only common code can, such as `@ThreadLocal`.
- `Inner` in a Java class that extends a Kotlin `KBase`, where the superclass of
  `KBase` is an alias of `Outer<String>`. Inside a class that extends
  `Outer<Integer>`, ours takes it as `Outer<Integer>.Inner`, so `val n: Int =
  read().get()` compiles and then throws a `ClassCastException`.
- `internal inline fun use(b: () -> String) = log(b())` for a `log` that a
  `private companion object : Logger()` inherits. A call from another file fails
  with a `NoSuchMethodError`.
- Two methods made by the compiler with the same signature, where JetBrains'
  reports a "platform declaration clash". The class then can't be loaded:
  `super<Aa>.n() + super<BB>.n()` in an `internal inline fun` (the names have the
  same hash), and `C(n, f())` in one, for a
  `class C(val n: Int = 0) { private constructor(a: Int, b: Int) : this(a + b) }`.

**Crashes on invalid code**

- A Java class that extends itself, as `class A extends A {}` or through other
  classes, makes the compiler run out of memory when Kotlin calls one of its
  methods. JetBrains' crashes as well, but only on the call: a type `A` or `A()`
  compiles.
- Two library classes that extend each other, `X<T> extends Y<T>` and `Y<T>
  extends X<T>`, and a Java class that extends one of them: the compiler never
  ends. JetBrains' compiles it. javac can't write such classes in one run. The
  same with a Java source `B` that extends a library's `C`, which extends `B`.
- `KG<Long>.KIn.Inner` in a Java source, for a Kotlin `inner class KIn :
  Outer<T>()` in `KG<T>`: ours doesn't find the type, so any use of it is
  accepted.
- `fun B.local() {}` in a function, called as `with("K") { local() }` without a `B`:
  "operand stack underflow" in code generation instead of an error at the call.

**Slow**

- 500 functions nested in each other take all memory.
- An annotation whose argument holds an object with a type that has such an annotation
  again, as in `val x: @A(object { val y: @A(...) Int }) Int`: the time grows
  exponentially, 11 s at 22 levels.
- Many wrong escapes in the arguments of annotations: the time grows with the square
  of their number.
- `if (c) a else b` takes twice as long with each level of type arguments, if
  the classes of `a` and `b` share two generic interfaces, as in
  `P<P<...>>` and `H<H<...>>` for `class P<E> : S<E>, C<E>` and
  `class H<E> : S<E>, C<E>`. At 18 levels it takes 3 seconds. JetBrains' does the
  same. The old checker and the new inference both work it out, so it ends for
  good when the old one no longer joins branches. The new one then has to
  remember which types it has compared, as it does for the types it has joined.
- A long `else if` chain of integer literals without an expected type, as in
  `val v = if (x == 0) 1 else if (x == 1) 2 ...`. Each branch adds a type variable that is
  compared with all others. 100 branches take 0.3 seconds and 200 take 4. JetBrains'
  needs 11 seconds for 100 and runs out of memory at 200. A `when` isn't affected.

**Different messages**

- `d.foo(y = 1)` where the class names the parameter `x` and one of its supertypes `y`:
  ours says that the name is ambiguous, and JetBrains' that there is no such parameter
  and that a value is missing. Of two overloads, JetBrains' says that none applies.
- Beside such errors ours also warns of the parameter names that supertypes don't agree
  on, and JetBrains' only prints the errors.
- `@N(x = 1, 2)` for a Java annotation `N`: ours says that named and positional
  arguments can't be mixed, and JetBrains' that Java annotations take only named
  ones. For `@N(value = "b", 1)`, ours says both.
- Two messages with the same text on one line are printed once, as for `"\q\q"`.
- Parcelize's own messages have other texts and positions.
- A lambda with the wrong number of parameters, for a `fun interface Shown {
  @Composable fun show(a: Pair<Int, Int>) }`: in ``Shown { (`a>`, b), c -> }``
  JetBrains' also refuses the name `a>`.
- After `f(x ?: null!!)`, with the elvis as an argument, JetBrains' still takes
  `x` for one that may be null. Ours warns of the safe call in `x?.length` there.
- A Java class in package `p` whose superclass `N` doesn't exist: ours can't
  access `p.N`, JetBrains' `N`.
- 25% of the errors (6,175 of 24,903) and 9% of the warnings (367 of 4,163)
  start at another place, nearly always in another column of the same line.
  Measured on December 27, 2026 on the tests with a single file of JetBrains'
  diagnostics suite. It doesn't count missing or extra messages, and pairs can be
  matched wrongly where a kind of message occurs twice on neighboring lines.
- `@A(Nope::name)` for a class `Nope` that doesn't exist: JetBrains' also says
  "annotation argument must be a compile-time constant".
- `take(given ?: { f(); Unit })` for a `fun take(f: (() -> Unit)?)`: ours warns
  that the `Unit` is unused.
- `add(a) { x = it; if (x != null) value = x!! }` for a `var x: A? = null`, where
  `value` is a Java setter and a second lambda uses `x` too: ours says that the
  `!!` is unnecessary.

**More classes than JetBrains'**

- A library's inline function whose lambda has a default value, as mockk's
  `mockk(block: T.() -> Unit = {})`: a call that leaves it out gets a copy of the
  lambda's class, where JetBrains' inlines the lambda. The tests of Nextcloud
  have 250 classes instead of 190. They behave the same.

**Refused, but valid**

- Compose: a `try` around an object whose initializer declares a local `val m by D()` with
  a composable `getValue` and never reads `m`.
- A contract's `callsInPlace(f, EXACTLY_ONCE)` with
  `import kotlin.contracts.InvocationKind.EXACTLY_ONCE` isn't noticed, so
  `val x: Int; once { x = 1 }; println(x)` is refused. With
  `InvocationKind.EXACTLY_ONCE` it works.
- A private function with the name of a class that it makes, inside another
  class: `class T { private fun Reader(s: String) = Reader(s.map { it - '0' }) }`
  for a `class Reader(n: List<Int>)`.
- `repeat(3) { }` beside `import m.Util.repeat` for an `object Util` with a
  `repeat(c: Char, n: Int)`: ours doesn't go on to Kotlin's.
- `import m.Obj.f` for an `object Obj` with a `f(p: Pair<Long, Any>)`, in a class
  with a `f(n: Int)` of its own: `f(1L to "x")` is refused. A variable as the
  argument and a function outside an object work.
- `a += 1` for a `var a: Collection<Int>` after `if (a is MutableList<Int>)`:
  "assignment operators ambiguity", where JetBrains' calls `plusAssign`.
- `run { q += 1 }` after `q = Q()` for a `var q: Q? = null` and a `Q` with a
  `plusAssign`.
- `while (p.n > 3) { p -= 2 }` after `p = P(5)` for a `var p: P? = null` whose
  `minus` returns a `P?`. JetBrains' keeps `p` as not `null`, and throws if it
  is one.
- `D().u(1u, 2u)` for a Kotlin class that overrides a Java method with a boxed
  value class as parameter, `u(kotlin.UInt a, kotlin.UInt b)`: "ambiguous call".
- `return` from a lambda through the `finally` of a value class's own
  `inline fun`, called from another module.
- `::late.isInitialized` in an `init` block, for a `private lateinit var late` in a
  `companion { }` block of the class, with `-Xcompanion-blocks`: the compiler ends
  with an internal error.
- Metro: a graph `G` in the default package beside a library's class `Impl`. Ours takes
  the generated `G.Impl` for it.
- A lambda that returns from its caller, passed to a library's value class whose
  `inline fun` calls it in a `try` with a `finally`.
- An inline member of a library's value class whose object or lambda uses the
  member's lambda, if ours compiled the library: JetBrains' can't inline it.
- In a library's `inline fun`, a `finally` block that passes its lambda on after
  other values, `h(1, block())` or `take(if (c) return 1 else v, block)`: a
  `return` in that lambda is refused.
- `inline fun two(crossinline b)` with an object that calls `b` in a lambda: an
  inline member that passes its own lambda on to `two`, `inline fun i(crossinline
  c) = two(c)`, and is called in the lambda of another call of `two`.
- `class C : A, B` with `interface B : A`, if `B` overrides `val x` with a body and
  also has a `context(s: String) val x`. `class C : B, A` compiles.
- Members that only differ in their context parameters or in the type arguments
  of their parameters, which some checks of inheritance compare by name or by
  erased type (row 14: one definition of "overrides"):
  - `context(xs: List<String>) fun f()` and one with `List<Int>` that an
    interface below adds. Only the second is found.
- With `-jvm-default=disable`, the body of an interface's property also counts for
  a library's interface that has nothing to do with it (row 14).
- `listOf(object : () -> String { ... }, { "b" })` where a `List<() -> String>`
  is expected.
- `import kotlin.arrayOf as a`, and the same for the other functions that make
  arrays.
- `if (c) requireNotNull(Box()) else ...` beside a function of the program
  `<T> requireNotNull(p: (T) -> Boolean)`: ours doesn't go on to Kotlin's.
- `u[Col<Long>()] = 0` where `Col<S>, S` and `Col<Id<S>>, S` both have a `set`:
  "ambiguous call". Tables of the Exposed library have such overloads.
- `type.kotlin` as an argument for a `KClass<T>`, where `type` is a
  `Class<out T>` or a `Class<in T>` and the called function has a `T : Any`.
- `with(o) { isDefault(c.value()) }` for an `o: Over<*>` whose interface
  `Over<T>` has a `fun C.value(): T` and a `fun isDefault(v: T)`.
- `for (c in codePoints())` in an extension of `String`. `s.codePoints()` works.
- `with(cached ?: mutableListOf("a")) { }` for a `cached: MutableList<String>?`
  beside a function of the program `with(x: MutableList<Any>, f: () -> Unit)`:
  ours doesn't go on to Kotlin's. The same holds for a `try`.
- `with("a".boxed) { }` for a `val <T> T.boxed: MutableList<T>` beside that
  function: ours doesn't infer `Any` for the property's type parameter.
- `f(if (c) 1 else 2)` for a `fun f(x: Comparable<Long>)`. A literal without the
  `if` is accepted.
- `J.get()!!` at the end of a branch whose value isn't used.
- `S().N<Byte>()` for an inner class `N<U>` of a Java class: ours drops the type
  argument, so `first()` is an `Any!` and not a `String!`.
- `Mark`, an inner class that a Java class inherits from a Kotlin `inner class
  KSC : KeyCursor()`: "cannot access class 'Mark'".
- A `String` from `Inner` in a Java source whose class extends `Outer<String>`,
  where the source names `Inner` in a static class: ours takes it as raw.
- A Java field of type `T.Inner` for a `T extends Outer<String>`: ours takes it
  as `T`.
- `run { if (c) J.get() else throw e }`, also with a generic Kotlin function.
- `run { try { when { c -> 1 } } finally { } }`, a `when` without an `else` at the end
  of a `try` whose value is one.
- `return` without a label in an inline function's lambda, inside an anonymous
  function.
- `import kotlin.Int.Companion`. Importing its members works.
- An extension of `Enum.Companion` called as `Enum.ext()`.
- `h.a` in the `else` branch of `when (h?.a) { is Int? -> 0; else -> h.a }`.
- `with(C()) { f() }` if C has `f` from an interface and a superclass has a
  private one.
- `class Both : A, B()`, where the interface A has `val foo: Int? get() = 1` and
  the class B has `fun getFoo(): Int?`, also in Java. JetBrains' gives `Both` a
  `getFoo` that calls A's; ours reports a clash.
- `class D : J(), I`, where the Java class J implements a Kotlin interface's `foo`
  with `getFoo()` and the Kotlin interface I has a `fun getFoo()` with a body.
- `listOf(g({ listOf(1L to 1) }) { }, g({ listOf(any) }) { })` for the `g` above
  and an `any: Any`.
- `a.toString()` and the other methods of `Any` on a Java class whose superclass
  doesn't exist.
- An error that a `@Suppress` in a string template hides, as in
  `"${@Suppress("DSL_SCOPE_VIOLATION") a()}"`.
- The file's `const val A`, used in a class whose superclass has a private `A`
  in a `companion { }` block: "cannot access 'A'".
- `@Suppress("CONDITION_TYPE_MISMATCH")` and
  `@Suppress("FIELD_INITIALIZER_TYPE_MISMATCH")` hide nothing. The code with a
  `String` as a condition, or as an `Int` field, would fail verification. With
  JetBrains', it throws a `ClassCastException`.
- `@A l@ val (a, b) = p` for an annotation that expressions can have. JetBrains'
  accepts it, but then nothing can use `a` and `b`.
- `if (value is String) value.length` in a class that inherits an open `value`
  from a friend module. `this.value` works.
- `if (x.items != null) for (i in x.items)` for a `var items: List<Int>?`. A loop
  reads its range once, so JetBrains' takes the smart cast.
- `for (s in names) r = s` after `r = ""` for a `var r: String?`: after the loop, `r`
  can be `null` for ours. A `while` loop works.
- `try { a += 1 } catch (e: Exception) { a.size }` after `a = listOf(1)` for a
  `var a: List<Int>?`, and `try { r++ } finally { r += 2 }` after `r = 1` for a
  `var r: Int?`.
- `x.n` after a loop that only changes `x` with `x += v`, if a lambda in it does `break`
  or `continue`.
- `x += run { x = null; 1 }` for a `var x: List<Int>?` that isn't null before.
- `x += 1L` in a loop, for a `var x: Any` that is known to be an Int.
- `while (x != E.X) { x++ }` and then a `when (x)` with only `E.X`.

**Different class files, seen by reflection or from Java**

- Compose: one group is missing around a composable called with `?.`, and one is too many
  around a `run` whose value is taken apart. `$stable` of a generic class with another
  class's type parameter is 8, not 0. They still run the same.
- With `-J-ea`, JetBrains' compiler stops at two kinds of libraries that ours made: with an
  anonymous object in the accessor of an `inline` property, and with a `catch` in some
  inline functions. Without assertions both compile and run.
- A `@JvmSerializableLambda` lambda in an inline function's object has a class of
  its own in each copy, if the function has `reified` type parameters. JetBrains'
  copies it only if the lambda uses one of them.
- In a function with context parameters, annotations on the receiver and the
  parameters are one parameter off for each context parameter. So is one written
  on a setter's own parameter, as `set(@P v)`. Value classes place these
  correctly. Annotations on a context parameter itself are lost everywhere.
- A `typealias` of `@Throws` does nothing on a function.
- An annotated `object {}` loses its annotations in a string template, and where
  a plugin copies the default value that it is in.
- With `-jvm-default=disable`, a property's annotations and `@Throws` aren't on
  its `DefaultImpls` methods.
- `@JvmOverloads` makes public overloads of a private or sealed class's
  constructor.
- A repeated annotation with Java's `@Retention(SOURCE)` is dropped.
- In a value class, private functions are public, some methods have no generic
  signature, and `@JvmOverloads` writes no overloads.
- The overloads of a protected `@JvmOverloads` function are public, and so is
  the setter of a protected extension property. Those of `@IntroducedAt` have
  no boxed form in a `@JvmExposeBoxed` function. In a class with that
  annotation, the boxed accessors of a `@PublishedApi internal` property lack
  the module in their names, and an internal extension property has none.

**Another column in a message**

- An argument whose name doesn't exist, is ambiguous or isn't allowed is reported at its
  value, where JetBrains' has the name.
- An annotation that doesn't exist is reported at its `@`, where JetBrains' has
  the start of its name.
- An unresolved name after `::` is reported at the `::`, where JetBrains' has the
  name.
- A missing argument of an annotation is reported at its `@`, or at the `(` of one in
  another annotation, where JetBrains' has the start of its name. An argument with a
  name that is wrong or used twice is reported at its value, where JetBrains' has the name.
- An unresolved label is reported at the `return` or `this` before it.
- An operator on an element whose type needs an opt-in, as in `a[0]++`, is
  reported at the `[`, where JetBrains' has the start of `a`.
- `@JvmRecord data class R(var y: Int)`: the error is at `y`, not at `var`.

**Missing warnings**

- A type that needs an opt-in isn't reported where it is an inferred type
  argument, as for `l.forEach { }` on a list of that type.

**Other order of messages**

- Ours prints all warnings before the errors, and the common sources first.
  JetBrains' sorts all messages by place, and the files by path. The cases with
  `OTHER ORDER` name the reason.

**Repeated warnings**

- In a loop over the program's own map class whose `entries` has a type that
  needs an opt-in, a call that returns the map is reported twice.
- `class D : New { constructor(x: Int) }`, where `New` needs an opt-in, is also
  reported at `constructor`, for the `super()` that isn't written.

**Different exception**

- A `null` from `J.get()` after `?:`, or used as a number, throws a
  `NullPointerException` with another message.
- The message of a failed cast to a type parameter, `x as T`, doesn't name the
  function or class that declares `T`.
- `!!` on a value that an unchecked cast made a `Nothing?` throws a
  `ClassCastException`, not a `KotlinNothingValueException`.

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
native tests, workspace check, lint, the build, the
eight Kotlin reports, the [small programs](../tests/cases) and the
[server checks](RUNTIME.md#server-checks). Then build the
[nine apps](APPS.md) and compare each test with the
[reference](BASELINES.md). Open the apps again if the change can affect
generated code.

## Resources and delivery

Use at most **two sub-agents** at once, including reviewers. Allow one heavy
build or suite at a time on the 24 GiB host. Use four Blood build workers.
Give editing agents separate worktrees on the external drive.

Work goes through small pull requests, merged with the full-send skill. A
change of behavior gets reviews by Opus and Gemini on high, for at most four
rounds. If CI proves that the output stays the same, one round by Gemini is
enough.

The [Linux workflow](../.github/workflows/ci.yml) runs the native tests, the
workspace check and the Python tests on every pull request and on `main`. It
also builds the compiler and compares all 19,348 of JetBrains' cases, the
small programs and the generated ones with their baselines. A changed row fails the check, better or worse. Changes to
documentation alone don't start it.

A run takes three and a half minutes (eleven runner minutes) when the binaries
are cached, so when neither the compiler nor its builder changed. A change to
the compiler adds an optimized build of about eight minutes, twelve in all
(26 runner minutes). Most of that is link-time optimization, which starts over
after any change. Release builds, server measurements and app tests stay
local.
