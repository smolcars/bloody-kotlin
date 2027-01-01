# Maintaining the compiler in Blood

Start with the [build instructions](../README.md#build-the-compiler).
The only compiler sources are [compiler](../compiler) and [rt](../rt).
The [translator and patches](https://github.com/smolcars/bloody-kotlin/tree/bfdb101)
that made the first version are only in the history.

## Where to edit

| Area | Source |
| --- | --- |
| Command line and compile requests | [cmd/kc](../compiler/cmd/kc), [options](../compiler/options) and [driver](../compiler/driver) |
| Syntax, types, checking and lowering | [syntax](../compiler/syntax), [types](../compiler/types), [check](../compiler/check) and [lower](../compiler/lower) |
| Rules about declarations and constants | [checks](../compiler/checks) has the rules that don't need the shared heap. [check](../compiler/check) describes the program to them and reports what they find. |
| Classes of libraries and Java | [library](../compiler/library) has the rules for reading them, without the shared heap: what a class of Java or of a library declares, which of it Kotlin sees, and what the annotations about null say. The files `java*.blood` and `kotlin*.blood` in check make the symbols, `classtable`, `packageclass` and `functionclass` find the class of a name, and `inline_functions` reads the bodies to copy. |
| Type inference | [infer](../compiler/infer) replaces the inference in check step by step. Literals, branches and calls of one generic function use it. See its [design](INFERENCE.md). |
| Compiler plugins | [plugins](../compiler/plugins) has a package for each plugin: Parcelize, Compose, serialization and Metro. A package gets plain descriptions of the program. Parcelize and Metro return Kotlin code and errors. Metro plans a graph from facts alone: it lists those that it misses, and starts again when it has them. Compose returns what to do and a list of steps, which codegen turns into instructions, and serialization does both. Files with the plugins' names in check and codegen describe the program and use the result. |
| JVM output | [codegen](../compiler/codegen), [classfile](../compiler/classfile) and [inline](../compiler/inline), which copies inline function bodies into their callers |
| Libraries on the class path | [classpath](../compiler/classpath) indexes JARs and the JDK. [jvm](../compiler/jvm) reads and writes class files as values, and [classfile](../compiler/classfile) keeps what is read or written during a compile in the memory of the arena. [metadata](../compiler/metadata) reads and writes Kotlin metadata. [javasrc](../compiler/javasrc) reads Java source files. |
| Language settings | [langfeat](../compiler/langfeat) lists language features and their versions. [mavenver](../compiler/mavenver) orders Maven versions. |
| Syntax trees with all tokens | [psi](../compiler/psi) keeps a file as kotlinc's parser sees it. lower makes the tree for check from it. |
| Numeric literals and diagnostics | [numeric](../compiler/numeric) spells floats as Java and kotlinc's plugins do and reads Java's hexadecimal ones. The rest is in std. |
| Quotes in messages | [display](../compiler/display) puts text in quotes and knows which characters a message can show. |
| Value-class method names | [types](../compiler/types/mangled.blood) hashes the signature and encodes five bytes of the hash. |
| Unicode and text I/O | [text](../compiler/text) changes and trims texts. [Unicode](../compiler/text/unicode) answers like `java.lang.Character` of Java 21, which kotlinc asks, and knows the letters of its lexer, which has Unicode 12.1. [`proof unicode-tables`](../tools/proof/unicode_tables.blood) makes the tables from Unicode's data. [Byte operations](../rt/arena/text.blood) work on texts in the arena. |
| Input | [UTF-8](../rt/utf8.blood) is read from borrowed bytes. |
| Errors | A [Failure](../compiler/failures/failure.blood) has a text, and a kind for what callers ask. |
| Files | [disk](../compiler/disk) reads, writes and lists files, and works on paths. It gives an error with the operation, the path and the reason. It also reads environment variables. |
| Time | The [clock](../rt/time.blood), `monotonic`, counts the nanoseconds that have passed. |
| Shared state | [Locks and atomic cells](../rt/shared) refer to state in the heap. [Worker groups and caches](../compiler/parallel) coordinate publication and reuse. |
| Paths | [paths](../rt/paths) joins, shortens and splits them as each system writes them. |
| Classpath archives | [archive](../compiler/archive) reads JARs and the compressed resources of JDK images. The JARs of the tests come from a [small writer](../compiler/archive/writer_tests.blood). |
| Server protocol | [protocol](../compiler/protocol) reads and writes JSON lines. |
| Memory and host operations | [rt](../rt) implements handles, threads, and the texts, tables and rows of the arena. |
| Tests | Native tests live in `*_tests.blood` beside the code. [Programs](../tests/cases) are judged by JetBrains' compiler. [kotlin_suites](../tools/proof/kotlin_suites.blood) runs Kotlin's own test data, which [kotlin_cases](../tools/proof/kotlin_cases.blood) reads. |

`proof build`, one of the [tools in Blood](#tools-in-blood), keeps Blood's
database in the work folder, so the next build of the same checkout
only makes what changed (`--clean` starts from scratch). It fails if a source changes meanwhile.
Source paths, file contents, Blood version, build script, entry point, Gradle hook and
executable are covered by the build records in `bin` under the work folder.
The checks reject a stale executable. Rebuild it after a compiler edit.

An internal compiler error names the file that the compiler worked on. With
`KC_PANIC` set, one in the code generator also lists the functions it happened
in. Their names come from the executable's symbols, so the build keeps those. To
find code without callers, run `blood show --callers`. The
[runtime notes](RUNTIME.md) explain the memory model. The app checks use a new
compiler process for each compile; conformance checks use `-serve`. Test the
long-running server separately with the [server checks](RUNTIME.md#server-checks).

For a new Kotlin bug, reduce it to a small program and add it to
[tests/cases](../tests/cases) before the fix. `proof compare-cases NAME`
compiles it with JetBrains 2.5.0 and with ours and compares what both
programs print. A case can hold several files, a library, a compiler plugin
or code that both must reject or print the same warnings for. A file can also
hold several small cases, as for the errors of a plugin. The
[runner](../tools/proof/compare_cases.blood) describes the format. A library is built and used with every mix of the two
compilers. For behavior of the command itself, add a failing check to
[check_options.blood](../tools/proof/check_options.blood) or, for files,
[check_files.blood](../tools/proof/check_files.blood). Run it again after the fix.

## Verification

Use the [pinned versions](PLAN.md#inputs) and a case-sensitive work
filesystem. Set `JAVA_HOME` to a JDK 21 with sources and `KOTLIN_HOME` to
the [Kotlin 2.5.0 distribution](BASELINES.md). Put both `bin` directories
on `PATH`. Keep a private home, temporary files, JVM and tool caches in
`BLOODY_KOTLIN_WORK`. Use an existing, absolute, canonical directory
other than the filesystem root. Set `BLOOD_CACHE_DIR` there too, because Blood keeps
each checkout's build cache in the user cache folder by default. Keep the
temporary path short, because Blood creates a socket there and Linux limits
its length. Kotlin fixture classes with names differing only in
case must remain distinct.

`vars=$(proof fetch-inputs --sources) && eval "$vars"` downloads all of that
except the JDK to `inputs` in the work folder, checks each file against its
[pinned hash](../tools/inputs.tsv) and sets `KOTLIN_HOME`, `KOTLIN_SOURCE`
and the variables below. Then put `$KOTLIN_HOME/bin` first on `PATH`. A
second run takes a second.

The comparisons with kotlinc need these class paths for programs that use a
plugin. Paths in each list use the host path separator.

| Variable | JARs |
| --- | --- |
| `KC_SERIALIZATION_CP` | kotlinx.serialization core and JSON for JVM 1.9.0 |
| `KC_COMPOSE_CP` | The classes JARs from runtime-android and runtime-annotation-android 1.9.2, collection-jvm 1.5.0 and kotlinx-coroutines-core-jvm 1.8.1 |
| `KC_METRO_CP` and `KC_METRO_PLUGIN` | Metro runtime-jvm and compiler 1.6.0 respectively |
| `KC_METRO_INTEROP_CP` | javax.inject 1, jakarta.inject-api 2.0.1, Dagger 2.57 and Metro 1.6.0 interop-javax, interop-jakarta and interop-dagger |
| `KC_ANVIL_JAR` | Anvil annotations 2.5.1 |

Before a merge, run everything with one command:

```sh
proof check
```

It needs only Blood, a built [`proof`](#tools-in-blood), a JDK 21 and `BLOODY_KOTLIN_WORK`. It fetches the
inputs, builds the compiler, runs the checks below one at
a time and keeps their output in `results`. It builds no apps unless asked, and a pull
request doesn't need them. `--apps=all` adds the nine [pinned apps](APPS.md) for the
[final app sweep](PLAN.md#final-app-sweep), and `--apps=noah,tasks` only those, for example
to reproduce a bug. They have to be set up with their reference reports first. A single check runs from the repository root like this, with the
variables above set:

```sh
blood test --skip-tag optimized
blood test --release --tag optimized
blood check
(cd tools/proof && blood check && blood test && blood build -o "$BLOODY_KOTLIN_WORK/bin/proof")
export PATH="$BLOODY_KOTLIN_WORK/bin:$PATH"
proof check-sources
proof build
proof compare-cases
proof compare-programs
proof compare-generated
proof compare-broken
proof compare-kotlin "${KOTLIN_SOURCE:?}"
proof check-files
proof check-options
proof check-same
proof check-gradle
proof check-repeats
```

### Compiler regression gate

Require `compiler-regression-gate` from GitHub Actions on `main` in the
repository rules, with up-to-date branches and no bypass actors. The
[workflow](../.github/workflows/ci.yml) supplies the result. GitHub enforces
it only while that rule is active. Review changes to the workflow, proof
tools, test cases and expectations as carefully as compiler changes.

For a ready pull request, `tested` verifies both parents of the test merge
and classifies its complete diff against the first parent. Documentation
alone needs no compiler. A pull request into `proof/...` runs `check` and
gets the full run when the bundle targets `main`. Only PRs into `main`
report the required name. After retargeting, reopen the PR or push to run
the checks against the new base. Mark drafts ready to start the checks.

For code going to `main`, the gate requires `check`, `build`, all five
`programs` jobs and `record`. Missing results, failed or
skipped jobs and incomplete records block the change. CI runs the checks
above except `proof check-gradle`. A frozen report that improves still needs
an update. So does one with a row that changes in one of the
[two cases that don't block](../AGENTS.md#prove-it). Inspect each changed row
with Kotlin before updating anything.

The differential run compares each input with Kotlin 2.5.0 and a build of
the first parent. A new difference or a different wrong result fails even
if the total improves. Fixes and unchanged differences pass. Replay the
[saved interactions](../tests/generated/Regressions.kt) from the candidate
checkout with an absolute path to the older binary.

```sh
proof compare-generated --replay --base "$BASE"
```

Keep the original expression. Add a separate `// CASE: run NAME` or
`// CASE: reject NAME` with `fun main()`. The prefix before the first case
is shared. Each program compiles alone. Kotlin must give the declared
outcome. A missing build or refusal without a source diagnostic fails
the replay. A crash or compiler timeout fails unless it occurs on the old
build alone and the candidate agrees with Kotlin. A program that hangs
at run time still fails the replay. The comparison checks
acceptance and JVM output. Use
`proof compare-cases` for diagnostic names and locations.
`proof lost-programs` checks for removed cases, including replays.

### Program and class reports

The programs run in the five jobs `programs (…)`, which get ready while the job `build` makes the compiler. Two of them
share `tests/cases` with `--part 1/2` and `--part 2/2`. A new suite goes into the one that takes the least time.

CI also answers whether a change alters the output. These jobs record
the exit code, messages and class files of about 24,000 compiles in the
program suites. They give each compile to the compiler of the commit of main that the pull
request is merged into as well, and the job `record` compares the two. Both get the same files: a program with a
library that ours compiled gets the library of the pull request's compiler from both, and the library's own compile shows
what changed in it. If both compilers are built from the same files, CI doesn't record or compare main's. The summary of `record` says `identical` or lists what differs, and
the artifact `output-differences` has the messages and disassembled classes in
full. A difference doesn't fail the check, because some changes are meant to
make one. The same works for any two commits that are on GitHub:

```sh
gh workflow run outputs.yml -f old=main -f new=BRANCH
```

The report comes from `proof compare-records OLD NEW`, one of the [tools in Blood](#tools-in-blood).
A record is kept for 14 days under the name of the compiler's sources, so that
workflow builds and runs a commit only once.

What JetBrains' compiler made for the programs is kept too, by the content of all that it read. A pull request starts
with what main has and compiles only what is new. When it's merged, main takes that over from
the run that tested the same files, so the next pull request doesn't compile it again.

[proof compare-programs](../tools/proof/compare_programs.blood) compiles the programs in
[testdata](../tests/fixtures/testdata), of which kotlinc made the outputs once:
those that print something, those with errors, libraries that either compiler
made for a program of the other, and warnings about Java's annotations. Others
use the plugins, and for Compose the members of our classes have to be those
of kotlinc's. Name a
kind or the start of a program's name to run only those, as in
`proof compare-programs klib errors/smart`.

[compare_generated](../tools/proof/compare_generated.blood) writes 3,000 random
statements from a fixed seed, about number literals, branches, overloads and
lambdas, and 400 trees of branches alone. It also nests thirty kinds of call
22 deep to find calls that take exponential time. Both compilers must accept the same statements and the
programs must print the same. The [known differences](../tests/generated/known.tsv)
are bugs to fix. When a change fixes some, run it with `--update-known` and
check that no new ones came in. Before a change to the checker is merged,
search further than CI does, against a build from before the change. This
takes about seven minutes:

```sh
proof compare-generated --seed 2 --count 20000 --trees 4000 --base OLD_COMPILER
```

It also writes bodies of `buildList` whose branches take elements out, with an earlier bound of
the element or none, and with the value of the branches used or dropped. It compares whether they
compile, the type that the element gets, and what they print. About a fourth of them is wrong still
(#675), so they only run against an older build. CI takes the one of `main` and fails if a builder
that was right is wrong, if one is wrong in another way than before, or if one that was refused by
mistake compiles to something wrong. Fixes don't make up for that. To do the same for a change to the
inference, and with other builders than CI has:

```sh
proof compare-generated --count 0 --trees 0 --builders 400 --base OLD_COMPILER
proof compare-generated --count 0 --trees 0 --builders 1000 --seed 2 --base OLD_COMPILER
```

To run single ones again, give their names as the report has them:
`proof compare-generated --base OLD_COMPILER 'builder: if (b) { removeAt(0) } else { 1 }'`.
Reduce a builder that got worse to a case in `tests/cases` with its fix. For another form of
builder, add a line to the `BUILDER_` tables in [generated](../tools/proof/generated.blood).

The same run in CI has calls of a name that two or three functions have: members, extensions, function
values, functions around the call and sometimes one of the library. They differ in the types and the
order of their parameters and in the default values. The arguments may leave, throw, assign or tell more of a variable, as
`intN ?: return "none"` does, and a lambda may come after the parentheses. Each function prints which one it
is and what it got. So this finds a call of the wrong function, and what a function that didn't fit left
behind for the next one. Kotlin refuses about a third of the calls, so invalid ones that compile show
too. For a change to calls, take other seeds as well, and run one of the report again by its name:

```sh
proof compare-generated --count 0 --trees 0 --calls 400 --base OLD_COMPILER
proof compare-generated --count 0 --trees 0 --calls 2000 --seed 2 --base OLD_COMPILER
proof compare-generated --base OLD_COMPILER 'call: class M { fun go(x: String) = "member" }; fun M.go(x: Int) = "extension"; ; return M().go(intN ?: return "none")'
```

It also has type tests with `is`, `!is` and `when` of values that may be null. Most programs run once with a null and
once with a value, or with an object of another class. A few have a value both times. The null comes from Java or an unchecked cast, so the type of the
value often says that there is none. Then `x is String?` is false in Kotlin, and an exhaustive `when` throws. Others have a nullable or
platform type, for which the same test is true. The value may be in a variable, a parameter, a lambda, a property or a type
parameter, and the test may be for a reified `T`. Kotlin refuses about a fifth, such as a `when` that isn't exhaustive or a test for an
erased type. For a change to type tests or to the null checks before them:

```sh
proof compare-generated --count 0 --trees 0 --nulls 400 --base OLD_COMPILER
proof compare-generated --count 0 --trees 0 --nulls 2000 --seed 2 --base OLD_COMPILER
proof compare-generated --base OLD_COMPILER 'val l = listOf<Any?>(if (yes) null else "s") as List<String>; p(l[0] is String?)'
```

For another list, place, test or class add a line to the `NULL_` tables or to `tested_types` in [generated](../tools/proof/generated.blood).
That gives other programs for the same seed. No list has them, but the native test names six, for each kind of bug and for the controls.
Replace one that is gone with another of its kind. Print only what the test decides, and don't give
the value to a function of the prelude that could check it.

And it checks a value, assigns the variable that it came from on some of the ways that follow, and then uses the value. The assignment is in
a branch, a loop, a `finally` block that a jump may run, a lambda, or on a way that ends in `error("")` or `return`. A check
may come again after it. The value is a variable, or a property of an object that a variable holds. In some programs another variable
holds the object, or only another one is assigned, so the smart cast has to stay. Each program runs eight times, for each way and with
values that the check doesn't hold for. It prints which `got` was called. So a smart cast that is lost calls another one or
is refused, and one that is kept too long calls another one, throws, or compiles where Kotlin refuses it. Kotlin refuses about a sixth. Some smart casts that Kotlin keeps are lost still
(#634, #644). For a change to smart casts:

```sh
proof compare-generated --count 0 --trees 0 --casts 400 --base OLD_COMPILER
proof compare-generated --count 0 --trees 0 --casts 2000 --seed 2 --base OLD_COMPILER
proof compare-generated --base OLD_COMPILER 'cast: val first: String? = if (d) "a" else null; val other: String? = if (yes) "b" else null; var s = first; if (s == null) return "none"; run { if (c) { s = other; error("") } }; return got(s)'
```

For another way to the use, add a line to `CAST_FLOWS`, and for another holder one to `CAST_SUBJECTS`. The native test names programs of
seed 1 that found real bugs, and controls. Replace one that is gone with another of its kind.

And it reads a name that two to four properties have, where the getter of at least one is hidden with `DeprecationLevel.HIDDEN`. Kotlin's read then means the
next one that isn't. A reference such as `R::b` still means the hidden one, and a few programs read through one. The properties are members of a class, its superclass or its interface, extensions of those at top level, in the class around the read, its
companion object or another receiver, and properties at top level or in the class around the read. The read has a receiver with a name, as `r.b` or `this@outer.b`, or none, as in
`with(r) { b }`, a function of the class or an extension. Each getter says which one it is and what its receiver was, and `log` prints the type of the read.
So a read of the wrong one shows, and so does one that compiles where Kotlin finds none. Kotlin refuses about three in ten. For a change to the lookup of properties:

```sh
proof compare-generated --count 0 --trees 0 --reads 400 --base OLD_COMPILER
proof compare-generated --count 0 --trees 0 --reads 2000 --seed 2 --base OLD_COMPILER
proof compare-generated --base OLD_COMPILER 'read: open class P#; class R# : P#() { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val b# get() = "member" }; val P#.b# get() = "extension"; class C# { fun read(r: R#, n: R#?, x: P#) = with(r) { b# } }'
```

The declarations are at top level, so each name ends in a `#`, for which the program has its number. For another place of a property add a line to
`READ_PLACES`, and for another read one to `READS`. The native test names programs of seed 1 for the bugs that #718 and #723 fixed, and controls.
Replace one that is gone with another of its kind. No program assigns a property or calls its value.

CI also samples 400 of 640 calls of `remove` below abstract Kotlin collections. Each program calls it on a fresh collection twice,
first with an element it holds and then with one it lacks, null or a value of another type. The override prints its argument and either
keeps the elements or removes one. The caller prints the result and the backing list. Before #709 a call through
`MutableCollection<UInt>` skipped the override and removed an element that a direct call kept. Before #702 a missing bridge
could throw `AbstractMethodError`. Kotlin 2.5.0 must run both calls to completion for the comparison to count.
Some calls with null still skip an override or throw (#631). A change to what either call prints in such a program still shows up.

```sh
proof compare-generated --count 0 --trees 0 --removes 400 --base OLD_COMPILER
proof compare-generated --count 0 --trees 0 --removes 640 --seed 2 --base OLD_COMPILER
proof compare-generated --base OLD_COMPILER 'remove: UInt collection keep pair interface' 'remove: UInt collection keep pair direct'
```

Give a single name from the report to replay just that input. It names the element type, hierarchy, override, initial list and call.
[`removals`](../tools/proof/generated.blood) lists the choices. The native test keeps examples of both bugs and their controls in seed 1.

And it writes lambdas that return by label, combining paired-type forms with randomly nested lambdas. The returns carry values,
generic calls, `if`, `when`, `try`, `?:`, builders and calls that pass lambdas, beside a last expression of another type, past
an inline lambda to an outer label, as an argument, or as an operand such as `run { ... } in 0..2`, with valid and invalid pairs
of types including nulls and numbers. Each program prints the inferred return type alongside its runtime values, just as the builders
do, so a wrong inferred type shows as well as a wrong acceptance or refusal. Kotlin accepts about half of them. #740 made
four invalid nested returns compile that Kotlin and the version before it refuse, which no generated program showed then.
For a change to labeled returns:

```sh
proof compare-generated --count 0 --trees 0 --returns 400 --base OLD_COMPILER
proof compare-generated --count 0 --trees 0 --returns 1200 --seed 2 --base OLD_COMPILER
proof compare-generated --base OLD_COMPILER 'return: make { if (b) return@make Cell(s); Cell<Int>(i) }'
```

For another form or operand, add a line to `RET_FORMS` or `RET_OPERANDS` in [generated](../tools/proof/generated.blood).
The native test keeps two programs of seed 2 that #740 accepted wrongly, and checks that seed 1 has each kind of return. Replace one that is
gone with another of its kind.

And it writes overloaded calls with lambda arguments. Every seed begins with a short fixed list of deciding programs — one per
overload-preference rule (generics, extension receivers, defaults, varargs, function types against Kotlin and Java interfaces,
related interfaces, `suspend`, specificity, return-type resolution, scopes, members against extensions, inherited overloads, and
`@LowPriorityInOverloadResolution`) — followed by random programs across top-level, member, extension, local, inner/outer,
constructor, `operator fun invoke`, and library calls (`flatMap`, `sumOf`, `maxOf`, `map`, `Comparator.comparing`, `thenBy`,
`CompletableFuture`, `Thread`, `submit`). Each candidate prints which one ran alongside the inferred result type, so a silent
wrong choice shows. Kotlin accepts about half and refuses about a seventh as ambiguous:

```sh
proof compare-generated --count 0 --trees 0 --overloads 400 --base OLD_COMPILER
proof compare-generated --count 0 --trees 0 --overloads 1000 --seed 2 --base OLD_COMPILER
proof compare-generated --base OLD_COMPILER 'overload: listOf(1, 2).sumOf { it }'
```

Add shapes to `OV_SHAPES` (`arity` is `0`–`2` lambda parameters or `3` for a receiver, `kind` is `"fn"`, `"susp"`, `"null"`, `"any"`, or `""` for interfaces, and `ret` is the fixed return type when `ty` has no `~`), library templates to `OV_LIBS`, or deciding programs to `OV_FIXED` in [generated](../tools/proof/generated.blood). The native test checks the fixed examples and coverage of each kind.

[compare_broken](../tools/proof/compare_broken.blood) shows whether errors get
lost, which valid programs can't. It takes the valid programs of `tests/cases` about
lambdas, calls, overloads, branches and smart casts and breaks each in one place,
chosen by a fixed seed: a type that can be null, another type, a member that
isn't there, a second value for a `val`, another literal. Both compilers must
find as many errors in each line. If both accept a broken program, a JVM verifies
every class of it, and it must print the same. The summary
counts first the programs that only JetBrains' compiler refuses, as ours then accepts unsafe
code. The [known differences](../tests/generated/broken.tsv) are recorded
as those of `compare-generated` are. For a change to the checker, name the
cases it's about and break them in more places:

```sh
proof compare-broken lambda --each 20 --base OLD_COMPILER
```

Run `blood lint` separately and inspect all warnings. `blood test -k TEXT` runs
the native tests whose names contain a text. They read files of the repository,
so run them from its root. A missing dependency fails them.
The [frozen results](../tests/baseline) hold all eight Kotlin reports. A pull
request that removes a program names it in `tests/baseline/removed.tsv`. See the [expected skips and known
differences](BASELINES.md#compiler-tests) and the [app instructions](APPS.md)
for the fallback, generator and Android tests.

To compare two builds on your own machine, record what each writes for all test
programs and compare the records. The report has every class, message or exit
code that differs. `--modules FOLDER` records the modules that a run of the
apps left there instead. JetBrains' suites need `KOTLIN_SOURCE`.

```sh
results=${BLOODY_KOTLIN_WORK:?}/results
"$BLOODY_KOTLIN_WORK/bin/proof" record-outputs "$results/new" --compiler NEW_COMPILER --base OLD_COMPILER --base-record "$results/old" --any-result
"$BLOODY_KOTLIN_WORK/bin/proof" compare-records "$results/old" "$results/new"
```

## Tools in Blood

The tools that check the compiler are one Blood program,
[tools/proof](../tools/proof). It's a package of its own, outside the
workspace, so a changed tool doesn't rebuild the compiler or end up in its CLI.
Build it and list its tools with

```sh
(cd tools/proof && blood build -o "${BLOODY_KOTLIN_WORK:?}/bin/proof")
"$BLOODY_KOTLIN_WORK/bin/proof"
```

CI tests and builds it once for each version of its sources, with the action
[tools](../.github/actions/tools/action.yml), which puts `proof` on the path.
The tools check the repository that the current folder is in.

- Each tool is a file and namespace of its own with `pub fn main_(args: Vec<str>) -> u8`
  and a line in [main.blood](../tools/proof/main.blood). It reads its arguments with `cli.parse`.
- Its tests are in a file `..._tests.blood` beside it. What several tools need goes into a
  namespace beside them, as [lines](../tools/proof/lines.blood) and [differences](../tools/proof/differences.blood).
- A check of class files reads them with [classfile](../tools/proof/classfile.blood) and
  [classcode](../tools/proof/classcode.blood). [class_problems](../tools/proof/class_problems.blood) finds what is wrong
  in any class, and [shapes](../tools/proof/shapes.blood) describes what two compilers should do alike.
  `proof describe-classes FILES` prints both.
- It uses `std` where it can. Another of Blood's packages has to be downloaded for each build, so add one
  only for something that is worth it.
