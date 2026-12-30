# Plan

Maintain one Kotlin/JVM compiler for Kotlin 2.5.0 in Blood. Phases 0 to 4
are complete. They fixed the Go compiler on real apps, translated it to
Blood and then replaced the translated library code. Their plans, reports
and evidence are in the [archived docs](https://github.com/smolcars/bloody-kotlin/tree/de06aa2/docs).

## Inputs

| Input | Pin |
| --- | --- |
| [JetBrains Kotlin](https://github.com/JetBrains/kotlin) | `v2.5.0`, commit `9e595e8c8769c928d75875e38cf9daa27f10105e` |
| Blood / test JDK | 0.0.27 / 21 |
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

1. [x] **Safety net.** CI runs the checks, Kotlin conformance, the small
   programs, the native tests and 3,030 generated programs on every pull
   request. `proof check` runs the whole check before a merge.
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
     generic function, with [some exceptions](INFERENCE.md#boundary-with-the-old-checker).
     The core can also do overloads, lambdas and functional interfaces, which
     the compiler doesn't use yet. Then delete the old rules.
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

Found while fixing what the apps, ktfmt, KotlinPoet and ktlint showed, and
compared with JetBrains Kotlin 2.5.0 on small programs. `J.get()` is a generic
Java method, `<T> T get()`, and `J.nn()` one annotated to return no `null`
that returns one. None has a fix planned yet.

**Different results at run time**

- `println(f())` for a `suspend inline fun f(): String` that ends in `caught { while (true) { … } }`, where `caught` has a
  contract and catches the lambda's exception: ours throws a `ClassCastException` and JetBrains' prints `kotlin.Unit`.
  Both throw if the code needs a `String`. See the `shortcut` in `compiler/codegen/function_copies.blood`.
- A star import's function with the name and parameters of a built-in one or of
  a built-in class's constructor is called: kotlinc calls its own `List(2) { it }`,
  `Char(65)`, `Throwable("t")` and `Any()`.
- For a value class `Name(val s: String)`, `"${name as Any?}"` is the text of `s` with
  JetBrains' for a JVM target of 9 or later, even if `Name` has a `toString`, and ours
  calls `toString`, as both do for 1.8.
- `private val x = 1` or `val x = 1` beside a `const val x = 2` or a `@JvmField val x = 2` in the companion
  object, both of one type, gives a class with two such fields, which can't be loaded. So does a property
  named like a field that the compiler adds: `this$0` in an inner class, `$$delegate_0` beside a delegation
  or `$$delegatedProperties` beside a delegated property. JetBrains' renames one of them.
- `if (this is C) object { fun z() = f() }.z()`, where the class has a private `f()` and `C` another
  one, calls the private one, also in a local class and as `this@S.f()`. JetBrains' keeps the smart cast
  in the object.
- `interface R : JG<Int?> { fun p(x: Int) = "R" }` for a Java `interface JG<T> { default String p(T x) … }`: `p` is
  another function for ours, and with JetBrains' it overrides Java's, so `p(null)` there fails.
- `if (this is Collection<*>) size` in a class with a `private val size` of the same type reads the private
  one, and JetBrains' that of the collection. `s.size` is right.
- `s.g(1)` for an `s: Any` that is cast to `S` and to `J`, where `S` has a `private val g: (Int) -> String` and
  `J` a `val g: (Any) -> String`, calls the one of `J`, and JetBrains' the one of `S`. An `s: S` or a `T : S` that is
  a `J` is right.
- `s.f()` for an `s: S` that is a `J`, where both have an `f` with a function in it, and the one of `S` is private,
  calls the one of `J` in these cases, and JetBrains' that of `S`: the type of one is written with a typealias, comes from
  a library or from another property. Both have a class with one `invoke`, such as `Inv` and a `Sub : Inv`. `s` is also a
  `K` whose `f` has a wider type. Or `s` is cast outside of the `s.run { f("") }` that calls it, and the `f` of `J` takes
  a `CharSequence`. If `S<T>` has the `f: (T) -> String` and the one of `J` takes an `Int`, ours calls the one of `S`
  for a `C : S<Int>(), J`, and JetBrains' that of `J`.
- The same with other receivers: for a `T : J, T : S`, ours always calls the one of `J`, and JetBrains' that of `S` if
  the types differ. For `if (this is J) f(1)`, where the types differ only in a parameter's name, `*` and `Any?`, a projection
  or `Int?` and `Int`, ours calls the one of `S`, and JetBrains' that of `J`. A `Function1<Int, String>` is an
  `(Int) -> String` for JetBrains', which ours doesn't know here, nor the type of `{ x: Int -> { y: Int -> "S" } }`.
- `class U : ArrayList<UInt>()`, and the same for another collection over a value class, fails with
  a `VerifyError` when it's used.
- After `val name = J.get<Name>()`, a null `name.s` is null, where JetBrains' throws a
  `NullPointerException`.
- A Java null for a type argument `Unit` turns into `Unit` in `j.list()[0]` for a
  `List<T> list()`, in the `x` of `J.F<Unit> { x -> println(x) }`, and in
  `val u: Unit = j.get()`. JetBrains' keeps it. `println(j.get())` is right.
- `{ q: Any -> q is E && x == q }(b)`, a lambda called at once with a `b` of an enum `E`, asks
  the `equals` of `x`, where JetBrains' compares by identity.
- A loop that assigns `var u = a`, with `a` smart cast to an enum `E`, ends the smart cast of `u`,
  also if it assigns an `E`: `f(u)` can call another `f` then, and `u.only()` is refused.
- After `val b = a`, `var u = b` is an `E` for ours, and an `Any?` with a smart cast for
  JetBrains'. In a loop that assigns `u`, and after `run { u = E.B }`, `f(u)` can call another
  `f`, and `u = null` is refused.
- A friend module's call of an `internal inline` function that returns a lambda of a
  `private inline` one: `private inline fun f(n: Int): () -> Int = { n + 1 }` and
  `internal inline fun g(n: Int) = f(n)`. Ours uses the library's class for the lambda,
  which only its package sees, so `g(1)` ends in an `IllegalAccessError`. A `suspend` lambda does too.
- A public inline function's object with a private property that holds another
  object, and a lambda that reads it and is called in place: `object { private val
  o = object {}; fun f() = { "$o${b()}" }() }` for a `crossinline b`. If we compiled
  the library, a caller that JetBrains' compiled ends in a `NoSuchMethodError`.
- `f()` in an inner class calls the outer class's `f` where JetBrains' calls an
  extension property `f` of a receiver, or a property that is smart cast to a
  function type from another: `if (f is Function0<*>) f()` for an `Any`. The same goes for a property `f` of the
  class of type `V?` with a `V?.invoke()`, for one whose `invoke` has type
  parameters and for a function type with context parameters.
- `f()` in an inner class `N` of an inner class `M` invokes a property of `M` with a
  top-level `invoke` where JetBrains' calls the function `f` of the class around `M`.
- An anonymous function with another result type than the expected one compiles if a
  variable or property `k` is called, as `k(fun(i: Int): String = "")` for a
  `((Int) -> Int) -> Int`, and ends in a `VerifyError`.
- A copied object of a library that JetBrains' compiled, whose private function or
  setter writes a field and is inlined there: `VerifyError`. An example is `object {
  private fun s(v: Int) { q = v }; var q = 1; override fun toString(): String { s(8);
  return "$q${b()}" } }` for a `crossinline b`.
- Two classes whose names differ only in case overwrite each other on a disk that
  ignores case, as on macOS.
- A public `suspend inline` function whose own lambda calls its `crossinline` one, passed
  on by another inline function of a library: `suspend inline fun f(crossinline a: suspend
  () -> Int): Any? { val g: suspend () -> Any? = { "g${a()}" }; return g() }` and `suspend
  inline fun h(crossinline a: suspend () -> Int) = f(a)`. If we compiled that library, a
  caller of `h` that JetBrains' compiled ends in a `VerifyError`.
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
- An assignment in a lambda that runs in place and gives an `if`, `when`, `?:` or `try` its
  value isn't always seen by kotlinc: it keeps the smart cast of `s` after
  `if (s == null) return else run { s = null; 1 }`, `noInt() ?: run { s = null; 1 }` and
  `try { run { s = null; 1 } } finally { }`, and that of `n.next` after `run { n = other }`
  in a loop. Ours refuses to use them, as `s` can be null then. The same goes for a `when (e)`
  without `E.X` after `if (e == E.X) return`, and in the second branch of
  `when (s !is A) { run { s = f(); c } -> 1; true -> when (s) { is B -> 2; is C -> 3 }; else -> 4 }`.
- After `f(run { e = E.Y; 1 }, 2)`, `e` is another name of `E.Y` for kotlinc, so a `when (e)`
  needs no `E.X`. Ours asks for it. After `v = b; run { v = b }`, `v` has the type of the
  parameter `b` for kotlinc, and its declared one for ours.
- `s?.equals(if (c) { s = "a"; "b" } else "d") == true` says for kotlinc that `s` isn't
  null, and `val ok = (if (c) { n = other; true } else b) && n.next != null` that
  `n.next` isn't where `ok` is true. Ours refuses both.
- `fun g(x: Int = run { s = "a"; 2 }) { if (s != null) s.length }`, a local function whose
  default value assigns `var s = first`, is refused. So is
  `class C { constructor() { s = "a" }; fun g() { if (s != null) s.length }; constructor(x: Int) }`,
  whose constructors are checked together after `g`. JetBrains' accepts both.
- After `val w = s; later { s = "a" }`, where `later` may run its lambda at any time, a
  check of `w` tells kotlinc that `s` isn't null, and so does `ok` after
  `val ok = s != null; later { s = "a" }`. Ours refuses `s.length` then. It also refuses it
  after `try { s!! } finally { later { s = "a" } }`, and in
  `for (i in 1..2) later { if (s != null) { later { s = "a" }; s.length } }`.
- In `object { init { val o = object { init { if (s != null) s.length } } } }`, kotlinc lets
  code after the outer object assign `s`. Ours refuses that.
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
- `java.lang.Throwable("x")` is Kotlin's `Throwable` for ours, also in the metadata of a
  library's `val x = java.lang.Throwable("x")`.
- JetBrains' library has a `suspend inline fun f(): V = g() ?: h()`, with `V` a value class
  over a reference type and `g` a `suspend` function that returns a `V?`: the call of `f`
  ends in a `ClassCastException`.
- `null as T` for a type parameter: the message says `T`, and JetBrains' `T of <root>.MainKt.f`.
- `super.f()` where `f` is an inline member: code generation fails.
- A public inline function that calls an `internal` inline member: kotlinc refuses it.
- `@Suppress("NOT_YET_SUPPORTED_LOCAL_INLINE_FUNCTION")` has an effect only on the
  local function itself and on those in it, not on a function or file around it.
- An object in a member of a value class: `enclosingMethod` of its class throws an
  `InternalError`, as it names the member without `-impl`.
- The same goes for an object or a class in a local function of a lambda that is
  copied into an object: it names a method of the class around the lambda.
- Objects in default values and `this(...)` have no enclosing constructor or
  function in reflection, and one in a companion's initializer has the companion
  as its enclosing class where JetBrains' has the class around it.
- JetBrains' compiler crashes when it copies a lambda of a public inline function
  that we compiled, if the lambda starts with a `try` whose first instruction reads
  the lambda's only captured variable: `{ try { s.trim() } catch (_: Exception) {
  T::class.simpleName } }`. We store the variable in a local before the `try`.
- It also crashes on a public inline function that we compiled, if a bound
  reference is the default value of a functional parameter and a caller omits it:
  `inline fun f(g: (Number) -> Number = Bo(1)::h)`.
- `run { if (b) return@run StringBuilder("a"); StringBuffer("b") }.toString()`:
  `VerifyError`, as the superclass of both isn't public.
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
- A private extension property of a superclass is chosen over a visible one, and
  can be used where JetBrains' refuses it. A subclass can't declare its own.
- `d(h.s)` in `if (h?.s is A?)` calls `d(Any?)`, not `d(A?)`.
- `print(try { mutableListOf("a") } catch ...)` beside a function of the program
  `<T : MutableList<Any>> print(x: T)` calls Kotlin's. The type of a `try` isn't
  inferred together with a type parameter's bound.
- `J.nn()` isn't checked where a generic Kotlin function passes it on, as in
  `id(J.nn())`, `listOf(J.nn())[0]` or `J.nn().also { }`, nor where a lambda
  returns it, as in `withLock { J.nn() }` or `run { return@run J.nn() }`.
  Where it is an `Integer`, `J.nn() ?: 3`, `J.nn() == 1` and
  `J.nn().let { it }` throw instead. So does `m.getOrPut(k) { J.nn() }` if
  `m`'s type itself comes from a `J.nn()`.
- After `var p: T = t` and `p = J.id(J.id(t))` for a Java `<T> T id(T t)`, a null `p` is returned as an
  `Any` by JetBrains', also as `try { p } finally { }`, `run { p }`, `p.let { it }`, `J.id(p)`, or a
  `var q = p`. Ours returns `p` itself, and throws for the others.
- `stream()` and `spliterator()` of Kotlin's collections aren't checked for null, nor is `J.S::toString`.
  `toString()` that a Java interface declares again is, where JetBrains' passes the null on.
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
- `x.bar("")` in a class that inherits `fun bar(s: String?): CharSequence` from Kotlin and
  `Named bar(@NotNull String s)` from an unrelated Java interface takes the first, a
  `CharSequence`. JetBrains' takes the second, so an overload for a `Named` can be called.
- `Any1<Size>().take(j.size())` for a Java method annotated to return no `null`
  that returns one, a value class `Size` over a number or `Any?` and a
  `class Any1<T> { fun take(value: T) }` passes the `null` on, where JetBrains'
  throws. So do a parameter of `T : Named?` and a list's `add`.
- `println(b.fold { it?.length })` for a Java `<R> R fold(Function<T, R> f)`: JetBrains'
  chooses `println(Int)` and throws for null, ours prints `null`.
- A parameter `x` of the type `Nothing`, which only an unchecked cast or reflection can give a
  value. Where a suspend or private function or a suspend lambda reads it, as in `h(x)` for a
  `fun h(x: Any?)`, ours throws a `KotlinNothingValueException`, and JetBrains' uses the value.
  In other functions and lambdas JetBrains' refuses a `null` with a `NullPointerException`, also
  if nothing reads `x`, and ours doesn't then. A lambda given another object throws a
  `ClassCastException` with JetBrains' and runs with ours if nothing reads `x`.
- `list.forEach(g)` for a `g` whose class is both an `(Int) -> Unit` and a `Consumer<Int>` calls its
  `accept`, and JetBrains' its `invoke`.
- `list.removeFirst()` and `removeLast()` on a `MutableList` call the standard library's functions.
  With Java 21 or later JetBrains' calls the list's own, which a class can override, and throws a
  `NullPointerException` for a null that Java put into a `MutableList<String>`. See the `shortcut` in
  `compiler/check/member_calls.blood`.

**Accepted, but refused by JetBrains'**

- With a contract that says `here` calls its lambda in place: `try { here { while (true) { } } } finally { }`
  as the last statement of a function with a result, and `fun(): String { here { while (true) { } } }`.
- `copyOf(listOf(1))` with `import java.util.List.*` and `import java.util.Set.*`, which is
  ambiguous, as are the static methods that two star imports of other Java classes give.
- `K.valueOf(K::class.java, "A")` for a Java enum `K`.
- A `String?` that goes through two calls of Java, `J.id(J.id(s))` for a `<T> T id(T t)`, if an
  overloaded function, a `<T : Any> f(x: T)` or a `listOf<String>(...)` takes the result, or a
  branch for a `val x: Any`. So does `val x: String = J.id(J.first(l))` for a `List<String?>`,
  `J.id(J.sup { s })` and `J.map(J.id(s)) { it }`.
- `p = J.id(J.id(n))` for a `var p: T` and an `n: T?`.
- `val x: Any = J.id(t)` for a `t: T`, and `return p` as an `Any` after `var p: T = t` and `p = J.id(t).also { }`,
  `J.last(*array)`, `J.Box.of(t).get()`, `J.sup { return@sup t }`, or a `val q = J.id(t)`. See the `shortcut` at
  `gives_param`.
- Reading an imported static field `n` of a Java class that needs an opt-in. `n = 1` and
  `J.n` are reported.
- `"s" in listOf("s" as java.lang.String)`, and `indexOf` of the same.
- `c.q(null)` for a Java class `C extends J implements K` that doesn't declare `q`, where
  `J` has a `void q(String x)` and Kotlin's `K` a `fun q(x: String)`.
- The same for a Java class whose superclass and interface, both Java's, annotate the
  parameter differently, and for one that overrides such a method.
- `abstract override fun foo(name: String?)` in a class that inherits a `foo(@NotNull String)`
  from Kotlin's class, `foo(@Nullable String)` from Java's interface and
  `foo(name: String)` from a Kotlin one: NOTHING_TO_OVERRIDE.
- `interface Both : Own, MutableList<String>`, where `Own` has an `operator fun iterator(): ListIterator<String>`:
  RETURN_TYPE_MISMATCH_ON_INHERITANCE.
- `x.a().size` for an `x` of a class that inherits `String[] a()` from Java and `fun a(): Array<out String?>?`
  from a Kotlin interface.
- `C()::two` for a class `C : K(), J<String>`, where Kotlin's `K` and Java's `J<X>` both override
  `Object two(Map<String, ? extends T> a, T b)` of a Java `interface A<T>`: ambiguous.
- `class R : K(), J<Int>`, where `K` implements `ClosedRange<Int>` and Java's
  `J<T> extends ClosedRange<T>` declares `boolean contains(T value)`. JetBrains' says that `R`
  doesn't implement it.
- `J.same(t).length` for a `t: T` with `T : CharSequence?` and a Java
  `static <T> T same(T t)`, where the bound is an interface. With `T : String?` ours
  refuses it, too.
- `c::isOpen.get()` for a Java method `isOpen()`, whose property has no reference in Kotlin.
- `s.v(1)` where `S` has a private `v` of a class with an `invoke(Int)` and `J` a `val v: (Int) -> String`, for an
  `s: S?` that is a `J`, an `s: Any` that is cast to both, and a `T : S, T : J`. For JetBrains' it's ambiguous.
- `x[0]` as a `String` for an `x: Collection<String>` after `if (x is List<*>)`. Ours takes the
  arguments from `x`, as for `is List`, where JetBrains' has a `List<*> & Collection<String>`
  and reads an `Any?`. A cast of `x` to a `List<String>` is redundant to ours.
- `j.foo(p = 1)` for a Java method `foo(int p)` that overrides Kotlin functions whose
  parameter has other names. With `-Xexplicit-context-arguments`, also the name of a
  context parameter that the overridden functions don't agree on.
- After `if (s is A) return`, a `when` on `s` without `is A` if a condition with `&&` or
  `||`, a `try`, or a single branch of another `when`, has checked `s` for a second class in
  between. JetBrains' forgets there that `s` isn't an A. So it does with a Boolean `b` after
  `if (b == true) return` and `if (c && (b == false || d)) f()`, or a `try` or a loop that
  compares `b` again. It runs correctly. So does a `when (o.e)` without `E.X` after
  `var o = p`, `if (o.e == E.X) return` and `if (c) { o = q; if (o.e == E.X) return }`:
  JetBrains' knows the first `o.e` as `p.e`, and needs the branch.
- What a Java class or function gives for a type parameter that can be null, where no
  null fits: `fun <U> f(b: Box<U>): Any = b.get()` for a Java `class Box<T>`. The `U!`
  can be null for kotlinc, so it refuses this. For a `Box<String?>` ours does too.
- `override fun annotationType()` in a class that extends `Annotation`. Kotlin's has no
  such member, but ours takes Java's interface for it and even asks for the method.
- `@A(a("x"))` with `import kotlin.arrayOf as a`.
- `class K : Exception(), J` for a Java `interface J { Throwable getCause(); }`. Kotlin's
  `Throwable` has only the property `cause`, so kotlinc misses the method.
- Metro: `@ContributesIntoSet` on a class that has no constructor to inject.
- Compose: a composable call inside `runCatching { }`.
- Compose: a `@Composable operator fun setValue`.
- The code of JetBrains' tests `javaEnumAdditionalCases`,
  `javaConstFieldFromKotlinTopLevel` and `javaClassWithEmptyAnnotationName` passes the
  checks and then stops with an error of another kind.
- `q += 1` in an object expression or a local class after `q = Q()` for a `var q: Q?`,
  which needs the smart cast of a variable that nested code changes. It runs correctly.
- `-language-version` only changes the rules for `return` in a function with an
  expression body. With 2.2, context parameters and `@all:` still compile.
- Internal members of a library's classes stay refused in code with
  `@Suppress("INVISIBLE_REFERENCE")`. JetBrains' compiler lets it use them.
- In code with `@Suppress("INVISIBLE_REFERENCE")` a visible function comes before one
  that only the annotation shows, but not everywhere. A private member still wins over
  an extension, and a private function of another file over a library's. A hidden
  `String?.f()` is called for a nullable receiver where `String.f()` is visible, which
  JetBrains' compiler refuses as an unsafe call.
- A private annotation class nested in a class of the program can be used as an
  annotation outside it. One at the top level can't be used in other files.
- A literal that rules out a generic function isn't seen when functions are compared.
  `"".z(1, 'c')` for a `fun <T : Comparable<T>> String.z(a: T, b: T)` and a
  `fun String.z(a: Any, b: Any)` is refused. JetBrains' compiler calls the second one.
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
- `internal inline fun use(b: () -> String) = log(b())` for a `log` that a
  `private companion object : Logger()` inherits. A call from another file fails
  with a `NoSuchMethodError`.
- Two methods made by the compiler with the same signature, where JetBrains'
  reports a "platform declaration clash". The class then can't be loaded:
  `super<Aa>.n() + super<BB>.n()` in an `internal inline fun` (the names have the
  same hash), and `C(n, f())` in one, for a
  `class C(val n: Int = 0) { private constructor(a: Int, b: Int) : this(a + b) }`.
- `interface I : Base<List<String>> { fun p(x: List<Int>) = "I" }` for an `interface Base<T> { fun p(x: T) = "B" }`,
  and the same with `Base<String?>` and `fun p(x: String)`: JetBrains' reports a "platform declaration clash", as both
  need an `access$p$jd`. Ours calls the `p` of `I` for both. For `interface I : Base<Number> { fun Number.p() = "I" }`
  and a `class C : S(), I`, with an `open class S : Base<Number>`, ours stops with an internal error that has no place.
- `@JvmInline value class W(val i: Int) : Base<V>` for an `interface Base<T> { fun p(x: T): Any = "B" }` and a value
  class `V`: JetBrains' gives it a static `p-Wv3fJ18(int, String)`, ours a `p-impl(int, Object)`. JetBrains' code that
  calls `W(1).p(V(""))` of a library that ours compiled fails with a `NoSuchMethodError`.
- With `-jvm-default=disable`, `abstract class C : S(), J` for an `open class S : Base<V>` that inherits a `val x: Any`
  with a body, and an `interface J : Base<V> { override val x: String }`: refused, as the types don't match.
- `with(c) { 1.p.length }` for a `class C : W, N` with `interface N : W` that overrides `val Int.p: Any` as a `String`: the
  first interface's property counts, so that `length` is unresolved. For functions the more specific one
  does, unless its type is inferred: `override fun k(x: Int) = "n"` for an `Any`.
- Errors of calls of a member with a bounded type parameter have other names than JetBrains': `"".held` for a
  `val <U : Int> U.held` says CANNOT_INFER_PARAMETER_TYPE, not UNRESOLVED_REFERENCE_WRONG_RECEIVER, and
  `d.list(listOf(""))` for a `fun <U : List<Int>> list(x: U)` lacks the ARGUMENT_TYPE_MISMATCH at its argument.
- An `internal abstract override val a` for a protected `a` that overrides a public one says CANNOT_WEAKEN_ACCESS_PRIVILEGE
  beside CANNOT_CHANGE_ACCESS_PRIVILEGE. JetBrains' compares it with the nearest one only, as ours does for extensions.
- `super<S>.mk()` for an `open class S : J` that JetBrains' compiled, with `interface Base<T> { fun mk(): T? = null }`
  and `interface J : Base<V>` for a value class `V`: it calls the bridge `mk()` of `S` and not its `mk-…()`, and so
  the override again, without an end. A class that ours compiled has no `mk-…()`, so that JetBrains' code for that call
  fails with a `NoSuchMethodError`.
- With `-jvm-default=disable`, `super<S>.two(1, 2)` in a `class C : S(), JJ` calls the `two` of `JJ` for an
  `open class S : J<Int>` that JetBrains' compiled, where `JJ : J<Int>` overrides a `<U : T> two(x: U, y: T)`.
- `class C : S<Number>(), K<Number>` for an `open class S<T> : Base<T>` and an
  `interface K<U> : Base<U> { fun p(x: Number) = "K" }`: `C` has to override `p`, says JetBrains'.
- With `interface M : MutableMap<Int, String> { override fun remove(key: Int): String? = null }` and a class
  `C(m: MutableMap<Int, String>) : M, MutableMap<Int, String> by m` whose `remove` calls `super<M>.remove(key)`,
  `(c as MutableMap<Int, String>).remove(1)` fails with a `NoSuchMethodError`.
- "Type parameter cannot have any other bounds if it's bounded by another type parameter" is reported at the name before
  the bound (`U: Comparable<U>`), and by JetBrains' at the bound.
- `abstract class C : J, K` with Java's `List<String> m()` that overrides Kotlin's
  `fun m(): MutableList<String?>`, and a `fun m(): MutableList<String>` of `K`:
  RETURN_TYPE_MISMATCH_ON_INHERITANCE. The same for `class C(x: J) : J by x, K`.
- `val y = run { if (x is A?) x else return x }; return y` for an `x: T` in a function that returns a
  `T`, and `val y = x ?: if (x is A?) x else return x`: `y` is an `A? & T?` or a `T?` for JetBrains', as
  the other branch gives no value. It is sound, and refused without the `run` and the `?:`.
- `a.f(null)` for a Java source's `f(Gone g)` and `f(String s)`, where the class `Gone` isn't there: ours calls
  the second, and for JetBrains' the call is ambiguous.

**Crashes on invalid code**

- A Java class that extends itself, as `class A extends A {}` or through other
  classes, makes the compiler run out of memory when Kotlin calls one of its
  methods. JetBrains' crashes as well, but only on the call: a type `A` or `A()`
  compiles.
- Two library classes that extend each other, `X<T> extends Y<T>` and `Y<T>
  extends X<T>`, and a Java class that extends one of them: the compiler never
  ends. JetBrains' compiles it. javac can't write such classes in one run. The
  same with a Java source `B` that extends a library's `C`, which extends `B`.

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
- `@JvmStatic override fun toString()` in the companion of a data class: ours says ACCIDENTAL_OVERRIDE,
  and JetBrains' CONFLICTING_JVM_DECLARATIONS, also at the class.
- `@JvmStatic val size` in the companion of a subclass of `ArrayList`, and `@JvmStatic fun getLength()` in
  that of a value class with `CharSequence by x`: ours only says that the class has the method twice.
- Two messages with the same text on one line are printed once, as for `"\q\q"`.
- Parcelize's own messages have other texts and positions.
- For `class A : Unit()` ours says SUPERTYPE_NOT_A_CLASS_OR_INTERFACE, and
  JetBrains' SINGLETON_IN_SUPERTYPE and UNRESOLVED_REFERENCE.
- A value class that overrides a `val a: Unit`, itself or with `by i`, compiles,
  where JetBrains' says ACCIDENTAL_OVERRIDE.
- A lambda with the wrong number of parameters, for a `fun interface Shown {
  @Composable fun show(a: Pair<Int, Int>) }`: in ``Shown { (`a>`, b), c -> }``
  JetBrains' also refuses the name `a>`.
- After `f(x ?: null!!)`, with the elvis as an argument, JetBrains' still takes
  `x` for one that may be null. Ours warns of the safe call in `x?.length` there.
- A Java class in package `p` whose superclass `N` doesn't exist: ours can't
  access `p.N`, JetBrains' `N`.
- 3% of the errors (720 of 23,972) and 0.5% of the warnings (14 of 3,047) start at
  another place, nearly always in another column of the same line. Measured without a
  JDK on December 28, 2026 on the tests with a single file of JetBrains' diagnostics
  suite. It doesn't count missing or extra messages, and pairs can be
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

- `f(J.sup { s })` and `f(J.map(s) { it })` for a `f(x: String)` and a `s: String?`, with Java's
  `<T> T sup(Supplier<T> f)` and `<T, R> R map(T t, Function<? super T, ? extends R> f)`.
- `p = swapped.a(); return p` as an `Any`, for a `var p: T?` and a `Swapped<T, T & Any>`, where
  `Swapped<X, Y>` is a Java class that extends one with a `Y a()`. A platform type of a
  `T & Any` is one of `T` to ours.
- `when (x) { in 1..3 -> 5; else -> 7 }` for an `x: Any?`.
- `count = 4` with an import of `J.count`, a static field of a Java class `J` that isn't
  imported itself: `J` is unresolved.
- `::f` with an import of `J.f`, a static method, and
  `val c: (Int) -> Any = java.util.List<Int>::of`.
- `import kotlin.String as KS`.
- `!r.let { R(2) }` with a class `R` that has its own `operator fun not()`: the lambda is
  expected to give a `Boolean`.
- `l += run { 1 }` for a `val l: MutableList<Any>`: "ambiguous".
- `Unit(2)` for an `operator fun Unit.invoke(i: Int)` beside a `fun Unit(s: String)`,
  and `E("z")` for an enum class `E` whose companion has an `operator fun invoke(s: String)`.
- `listOf({ s() }, b, "a"::ext)` as a `List<() -> Any?>`, where `s` returns nothing, `b` is a `() -> String` and
  `ext` returns a `String`: the lambda has to return a `String` too. It works without the `b` or the reference.
- `x.length` for a `var x: String?` after `if (x == null) return` and
  `val n = m ?: run { x = f(); 1 }`, or an `if` or a `when` whose branch ends with such a
  lambda. JetBrains' overlooks the assignment, so this throws if `f()` returns `null`. It is
  sound if the lambda checks `x` again. The same goes for a `when (e)` after `if (e == E.X) return`.
- `o.x.length` after `if (o.x == null) return` and `run { o = next() }`, or an object whose
  initializers assign `o`. JetBrains' overlooks that too, but only for properties of a variable.
- `x` as an `A` after `try { if (x !is A) return } finally { if (c) { x = f(); if (x !is A) return } }`:
  what the `try` found out ends with an assignment in the `finally` block, even if that checks `x` again.
- `y.v.q()` after `if (y?.v !is Q?) return` and `if (y?.v != null)`, or after `val n = y?.v` and
  `if (n !is Q) return`: ours keeps what it knows of `y?.v` only if that says that it isn't null.
  JetBrains' also reads `y?.v` as a `Q?` then, but not as an argument, an operand of `?:` or `!!`,
  or the value of an `if`, a `when` or a `try`.
- `x()` and `x.p()` after `if (x !is P) return` and `if (x is Function0<*>)`: the check for a
  function type ends the smart cast to the interface, and the other way round.
- `y.p()` after `val b = x is P; val y = x; x = f()` and `if (b)`. `b` still says that `y` is a P.
- `x.q()` for an `x: Q?` that is known to be `null` after `if (x is P)`, which never runs.
- `x?.p()` for an `x: Any?` after `if (x != null) return` and `if (x is P?)` or `x as P?`: a check
  that comes after it is known that `x` is `null` adds no members to it. Nor has `y` those of the
  smart casts of `x` after a `val y = x` there.
- `h?.any` has no smart cast: `if (h?.any !is E) return null; return h?.any` for an
  `Any?` in an `H?` is refused. With an enum `E`, `x == h?.any` after it asks the
  `equals` of `x`, where JetBrains' compares by identity.
- `Liar() == this` for a class `Liar` in an extension of `Any?` after `this is E`, an
  enum: "operator '==' cannot be applied to Liar and E".
- A function that is close to the JVM's limit of 64 KB: 500 times `x += a.map { it + 1 }.size`.
  Each takes 136 bytes with ours and 120 with JetBrains', since the copy of an inline
  function casts most objects that it loads.
- `x` as an `A` after `try { if (x !is A) return } finally { if (c) { x = f(); if (x !is A) return } }`:
  what the `try` found out ends with an assignment in the `finally` block, even if that checks `x` again.
- `if (x is U?) { val y = x; return y }` for an `x: T` in a function that returns a `T`, with a reified
  `U : Any`: an intersection can't say yet that its null is that of the `T` and not of the `U`.
  Nor is `x` a `U?` after `x == null || x is U`.
- `if (x == null) { val z = x; return z }` for an `x: T` in a function that returns a `T`, and
  `listOf(x)` for a `List<T>` there: "Nothing? but T was expected". `return x` works.
- `when (s) { null, is A -> when (s) { null -> 1; is A -> 2 }; else -> 3 }` for a sealed type.
- `x.names[0]` as a `String?` for Java's `List<String> getNames()` that overrides Kotlin's
  `val names: List<String?>`: a `String!` to ours. A method takes it from Kotlin's.
- `class R : LinkedHashMap<String, String>(), MutableMap<String, String?>`: `values` and `entries` have a
  `String!` for JetBrains', and a `String?` for ours.
- `override fun a(): Array<String?>` over Java's `String[] a()` that overrides Kotlin's `fun a(): Array<String?>`.
- `x.q()` for `interface C : Q2, P2` with empty `Q2 : Q` and `P2 : P`, where `P` declares
  `fun q(n: Int = 2): Any` and `Q` a `fun q(n: Int): String`. With `C : Q, P` it works.
- `x.g.length` for an `x: Both`, where `interface Both extends J, K` is Java's, `J` has a
  `String getG()` and Kotlin's `K` a `val g: String?`. JetBrains' takes the getter of `J`,
  a `String!`, ours the property.
- A Java class `D extends K` with a `@Nullable String f()`, where Kotlin's `K` implements a
  Java interface with a `@NotNull String f()`: `D().f()` is a `String!` to JetBrains', and
  a `String?` to ours, as if `K` weren't between them.
- `s.length` for `var s: String? = first` after the statement
  `s != null || (if (c) { s = "a"; true } else { s = "b"; true })`. In a condition it works.
- `s.length` after `c || (try { s = "a"; b } catch (e: Exception) { return })`, if `s` had a
  smart cast before.
- `when (s) { is B -> 1; is C -> 2 }` for a sealed type of the objects A, B and C where
  `c && (if (b) { s = B; true } else { s = B; true })` is true.
- `val l: MutableList<java.lang.Object> = mutableListOf("a" as java.lang.Object)`, and a call of
  a `fun <T> MutableList<T>.f()` on such a list: "MutableList<Any> but MutableList<Object> was expected".
- `java.lang.Throwable::getMessage` and `java.lang.Throwable("x").getMessage()`. For ours both
  names stand for Kotlin's `Throwable`. `(e as java.lang.Throwable).getMessage()` works.
- `override fun getMessage(): Int` for a Kotlin interface, in an exception below a Java class
  whose `getMessage()` is final. Ours takes the two for one method.
- `in 1..3` in a `when` if a generic `contains` of the program takes the subject.
- `::f` where the class has a property `f` and the class around it a function `f`.
- `run(::f)` with a member `f` of the class around it, as `T.run` is chosen.
- Compose: a `try` around an object whose initializer declares a local `val m by D()` with
  a composable `getValue` and never reads `m`.
- A contract's `callsInPlace(f, EXACTLY_ONCE)` with
  `import kotlin.contracts.InvocationKind.EXACTLY_ONCE` isn't noticed, so
  `val x: Int; once { x = 1 }; println(x)` is refused. With
  `InvocationKind.EXACTLY_ONCE` it works.
- `a += 1` for a `var a: Collection<Int>` after `if (a is MutableList<Int>)`:
  "assignment operators ambiguity", where JetBrains' calls `plusAssign`.
- `run { q += 1 }` after `q = Q()` for a `var q: Q? = null` and a `Q` with a
  `plusAssign`.
- `while (p.n > 3) { p -= 2 }` after `p = P(5)` for a `var p: P? = null` whose
  `minus` returns a `P?`. JetBrains' keeps `p` as not `null`, and throws if it
  is one.
- `D().u(1u, 2u)` for a Kotlin class that overrides a Java method with a boxed
  value class as parameter, `u(kotlin.UInt a, kotlin.UInt b)`: "ambiguous call".
- `::late.isInitialized` in an `init` block, for a `private lateinit var late` in a
  `companion { }` block of the class, with `-Xcompanion-blocks`: the compiler ends
  with an internal error.
- Metro: a graph `G` in the default package beside a library's class `Impl`. Ours takes
  the generated `G.Impl` for it.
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
  erased type (they need one definition of "overrides"):
  - `context(xs: List<String>) fun f()` and one with `List<Int>` that an
    interface below adds. Only the second is found.
- With `-jvm-default=disable`, the body of an interface's property also counts for
  a library's interface that has nothing to do with it, for want of the same definition.
- `listOf(object : () -> String { ... }, { "b" })` where a `List<() -> String>`
  is expected.
- `if (c) requireNotNull(Box()) else ...` beside a function of the program
  `<T> requireNotNull(p: (T) -> Boolean)`: ours doesn't go on to Kotlin's.
- `u[Col<Long>()] = 0` where `Col<S>, S` and `Col<Id<S>>, S` both have a `set`:
  "ambiguous call". Tables of the Exposed library have such overloads.
- `buildList { this += J.same(4u) }` for a Java `static <T> T same(T t)`: "ambiguous call".
- `with(cached ?: mutableListOf("a")) { }` for a `cached: MutableList<String>?`
  beside a function of the program `with(x: MutableList<Any>, f: () -> Unit)`:
  ours doesn't go on to Kotlin's. The same holds for a `try`.
- `val c: Class<String?> = String::class.java`: ours doesn't use the expected type to
  infer the type parameter of an extension property such as `java`.
- `b.change { "" }` for a `Box<in String>` and a `change(f: UnaryOperator<T>)`: the
  captured type that the lambda returns has no lower bound in ours.
- `three(v.shower, v.list, v.values)`, where several arguments of one value have
  exactly the captured type of its star, and `maps(v.map)` with two of them.
- `with("a".boxed) { }` for a `val <T> T.boxed: MutableList<T>` beside that
  function: ours doesn't infer `Any` for the property's type parameter.
- `f(if (c) 1 else 2)` for a `fun f(x: Comparable<Long>)`. A literal without the
  `if` is accepted.
- `J.get()!!` at the end of a branch whose value isn't used.
- `run { if (c) J.get() else throw e }`, also with a generic Kotlin function.
- `run { try { when { c -> 1 } } finally { } }`, a `when` without an `else` at the end
  of a `try` whose value is one.
- `return` without a label in an inline function's lambda, inside an anonymous
  function.
- `s.g(1)` for an `s: Q` that is a `Z`, where `Q` has a `fun g(x: Int)` beside a `private val g: (String) -> String`
  and `Z` a `val g: (String) -> String`. JetBrains' calls the function.
- `if (this is J) k(1)` in a class with a `private val k: (Int) -> String`, where `J` has a `val k: (String) -> String`.
  `this.k(1)` works.
- `s.k(::two)` and `s.k(fun(): Int { return 3 })` for a private `k` of `S`, where `s` is a `J` with a `k` that doesn't take them.
- `h.a` in the `else` branch of `when (h?.a) { is Int? -> 0; else -> h.a }`.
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
- `reg(::zero)` in a class with a `reg(f: (String, String) -> String)`, where only a top-level or extension
  function `reg` takes a `() -> String`: the class's `reg` is called, and `zero` doesn't fit it.
- `text(::name)` for a `text(f: () -> String)` in a class with a `val name = 1`, where a property `name` of
  the file or of a class around is a `String`. The nearer property hides it. A function `name` is found.
- `forEach("a")` in a subclass of `ArrayList<Int>` or `HashMap`, for a `forEach(s: String)` of the file, of a class
  around or of the companion object, or for a property `val forEach: (String) -> Unit`: the call is taken for the
  standard library's `this.forEach`, which doesn't fit.
- `map.forEach(if (c) ::f else ::g)` and `map.forEach(object : BiConsumer<String, Int> { … })` in the lambda
  of a builder such as `buildList`, for an `f` and a `g` with a key and a value. See the `shortcut` in
  `compiler/check/member_calls.blood`.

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

- Type arguments of an outer class, as in `Outer<Int>.Nested`: ours reports them at the
  start of the type, and JetBrains' at the later name or at the `<`.
- A parameter `(x: String, y)` of a lambda that is taken apart: ours is at the `(`, and
  JetBrains' at `x`.
- The argument `*b` for a parameter that isn't `vararg`: ours is at the `*`, and
  JetBrains' at `b`.
- Many others that are rare. The cases with `OTHER COLUMNS` name them.

**Missing warnings**

- `super` in a class that extends `java.lang.Object`, as a use of a class that Kotlin's `Any` stands for.
- The unused value of `i.compareTo(null)` for a Java source's class that declares or inherits a `compareTo(Gone)`, where
  the class `Gone` isn't there. The error about that class is given.
- A type that needs an opt-in isn't reported where it is an inferred type
  argument, as for `l.forEach { }` on a list of that type.
- A redundant `else` after `K.Companion ->` for a `K.Companion`. After the name of a typealias of
  an object ours reports one, and JetBrains' doesn't.
- An own extension with the name and parameters of a Java member of a collection, such as
  `fun MutableList<Int>.stream()`: JetBrains' warns that the member shadows it.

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
workspace check and the tests of the tools on every pull request and on `main`. It
also builds the compiler and compares all 19,348 of JetBrains' cases, the
small programs and the generated ones with their baselines. A changed row fails the check, better or worse. Changes to
documentation alone don't start it.

A run takes three and a half minutes (eleven runner minutes) when the binaries
are cached, so when neither the compiler nor its builder changed. A change to
the compiler adds an optimized build of about eight minutes, twelve in all
(26 runner minutes). Most of that is link-time optimization, which starts over
after any change. Release builds, server measurements and app tests stay
local.
