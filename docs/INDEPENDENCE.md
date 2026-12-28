# Maintaining the compiler in Blood

Start with the [build instructions](../README.md#build-the-compiler).
The only compiler sources are [compiler](../compiler) and [rt](../rt).
There is no regeneration step. The old [translator and patches](https://github.com/smolcars/bloody-kotlin/tree/bfdb101)
remain in history.

## Where to edit

| Area | Source |
| --- | --- |
| Command line and compile requests | [cmd/kc](../compiler/cmd/kc), [options](../compiler/options) and [driver](../compiler/driver) |
| Syntax, types, checking and lowering | [syntax](../compiler/syntax), [types](../compiler/types), [check](../compiler/check) and [lower](../compiler/lower) |
| Rules about declarations and constants | [checks](../compiler/checks) has the rules that don't need the shared heap. [check](../compiler/check) describes the program to them and reports what they find. |
| Classes of libraries and Java | [library](../compiler/library) has the rules for reading them, without the shared heap: what a class of Java or of a library declares, which of it Kotlin sees, and what the annotations about null say. The files `java*.blood` and `kotlin*.blood` in check make the symbols, `classtable`, `packageclass` and `functionclass` find the class of a name, and `inline_functions` reads the bodies to copy. |
| Type inference | [infer](../compiler/infer) replaces the inference in check step by step. Literals and branches use it. See its [design](INFERENCE.md). |
| Compiler plugins | [plugins](../compiler/plugins) has a package for each plugin: Parcelize, Compose, serialization and Metro. A package gets plain descriptions of the program. Parcelize and Metro return Kotlin code and errors. Metro plans a graph from facts alone: it lists those that it misses, and starts again when it has them. Compose returns what to do and a list of steps, which codegen turns into instructions, and serialization does both. Files with the plugins' names in check and codegen describe the program and use the result. |
| JVM output | [codegen](../compiler/codegen), [classfile](../compiler/classfile) and [inline](../compiler/inline), which copies inline function bodies into their callers |
| Libraries on the class path | [classpath](../compiler/classpath) indexes JARs and the JDK. [jvm](../compiler/jvm) reads the declarations of class files, and [classfile](../compiler/classfile) hands them to the packages that still use the shared heap. [metadata](../compiler/metadata) reads and writes Kotlin metadata. [javasrc](../compiler/javasrc) reads Java source files. |
| Language settings | [langfeat](../compiler/langfeat) lists language features and their versions. [mavenver](../compiler/mavenver) orders Maven versions. |
| Syntax trees with all tokens | [psi](../compiler/psi) keeps a file as kotlinc's parser sees it. lower makes the tree for check from it. |
| Numeric literals and diagnostics | [numeric](../compiler/numeric) spells floats as Java and kotlinc's plugins do and reads Java's hexadecimal ones. The rest is in std. [numbers](../rt/numbers) has the JVM's NaN and remainder. |
| Quotes in messages | [display](../compiler/display) puts text in quotes and knows which characters are printable. |
| Value-class method names | [types](../compiler/types/mangled.blood) hashes the signature and encodes five bytes of the hash. |
| Unicode and text I/O | [text](../compiler/text) owns writers. [Unicode](../compiler/text/unicode) defines identifier categories, whitespace, case mapping and simple folding. [Byte operations](../rt/arena/text.blood) work on texts in the arena. |
| Test selection | The [runner](../compiler/harness/runner.blood) checks literal name filters separately. |
| Input | [Scanning](../rt/arena/scan.blood) and [UTF-8](../rt/utf8.blood) operate on borrowed bytes. |
| Errors | [failures](../compiler/failures) owns messages, joined errors and typed lookup. |
| Files | [disk](../compiler/disk) reads, writes and lists files, and works on paths. It gives an error with the operation, the path and the reason. The translated tests reach it through [files](../compiler/files). |
| Time | [Clock values](../rt/clock) keep calendar and elapsed time separate. [Durations](../rt/duration) read and print intervals. |
| Shared state | [Locks and atomic cells](../rt/shared) refer to state in the heap. [Worker groups and caches](../compiler/parallel) coordinate publication and reuse. |
| Host integration | [Paths](../rt/paths) and [environment snapshots](../compiler/host/environment.blood). The compiler never starts a program. The tests do, with a [small helper](../compiler/host/programs_test_.blood). |
| Classpath archives | [archive](../compiler/archive) reads JARs and the compressed resources of JDK images. The JARs of the tests come from a [small writer](../compiler/harness/jar.blood). |
| Server protocol | [protocol](../compiler/protocol) reads and writes JSON lines. |
| Profiles | [profile](../compiler/profile) writes CPU and memory profiles. |
| Leftovers of the translation | [typeid](../compiler/typeid) numbers the kinds of errors. |
| Memory and host operations | [rt](../rt) implements handles, threads, strings, maps and slices. |
| Package tests and Kotlin harness | Tests live beside the package they exercise. [cmd/unittest](../compiler/cmd/unittest) selects a package. The [runner](../compiler/harness) executes it. [kotlin_suites.py](../tools/kotlin_suites.py) runs Kotlin's own test data, which [kotlin_tests.py](../tools/kotlin_tests.py) reads. |

The [builder](../tools/build_blood.py) syncs the workspace into a locked
per-target stage under the work folder so incremental builds reuse Blood's
cache (`--clean` rebuilds from a fresh stage). Only [the entry point](../compiler/entry.blood) changes for the
[verification target](../tools/verification/entry.blood). The CLI initializes
production packages. The test executable can also initialize test code.
Source paths, file contents, Blood version, build script, entry point, Gradle hook and
executable are covered by the build records in `bin` under the work folder.
The checks reject a stale executable. Rebuild both after a compiler edit.

An internal compiler error names the file that the compiler worked on. With
`KC_PANIC` set, one in the code generator also lists the functions it happened
in. Their names come from the executable's symbols, so the build keeps those. Callback
numbers restart for each signature, so the same number means different functions
in different dispatchers. Removing one leaves a gap. To find code without callers, run
`blood show --callers` and start from both entry points. A function
used only by the tests looks unused from the CLI.
A function can allocate or call other code while holding references, so
preserve its stack roots and deferred cleanup. The [runtime notes](RUNTIME.md)
explain the memory model. The app checks use a new compiler process for
each compile; conformance checks use `-serve`. Test the long-running server
separately with the [server checks](RUNTIME.md#server-checks).

For a new Kotlin bug, reduce it to a small program and add it to
[tests/cases](../tests/cases) before the fix. `python3 tools/compare_cases.py NAME`
compiles it with JetBrains 2.5.0 and with ours and compares what both
programs print. A case can hold several files, a library, a compiler plugin
or code that both must reject or print the same warnings for. A file can also
hold several small cases, as for the errors of a plugin. The
[runner](../tools/compare_cases.py) describes the format. A library is built and used with every mix of the two
compilers. For behavior of the command itself, write a failing test in
`tools/test_*.py` that runs the built executable in a temporary directory.
Run it again after the fix. Keep new cases outside `tests/fixtures`. The
driver discovers those files automatically and the comparison requires
the exact frozen inventory. Adding a package function alone would also
leave it out of the [named case registry](../compiler/harness/cases.blood).
The registry selects entries for a package and maps each case to a direct
call. The verifier owns the root report and shard counter. Child reports
share the session, keep their own cleanup stacks and run on workers.
Nested cases, work on other threads and cleanups are values of enums. Only the driver's tests still use
the shared dispatch tables.

## Verification

Use the [pinned versions](PLAN.md#inputs) and a case-sensitive work
filesystem. Set `JAVA_HOME` to a JDK 21 with sources and `KOTLIN_HOME` to
the [Kotlin 2.5.0 distribution](BASELINES.md). Put both `bin` directories
on `PATH`. Keep a private home, temporary files, JVM and tool caches on
the external volume. Set `BLOOD_CACHE_DIR` there too, because Blood keeps
each checkout's build cache in the user cache folder by default. Keep the
temporary path short, because Blood creates a socket there and Linux limits
its length. Kotlin fixture classes with names differing only in
case must remain distinct. The test runner sets the kotlinc fixture cache
beside the temporary directory. It uses the work folder's `home` for tests.

`vars=$(python3 tools/fetch_inputs.py --sources) && eval "$vars"` downloads all of that
except the JDK to `inputs` in the work folder, checks each file against its
[pinned hash](../tools/inputs.tsv) and sets `KOTLIN_HOME`, `KOTLIN_SOURCE`
and the variables below. Then put `$KOTLIN_HOME/bin` first on `PATH`. A
second run takes a second.

The driver tests need these classpaths. Paths in each list use the host
path separator. The tests also look in the private home's Gradle cache.

| Variable | JARs |
| --- | --- |
| `KC_SERIALIZATION_CP` | kotlinx.serialization core and JSON for JVM 1.9.0 |
| `KC_COMPOSE_CP` | The classes JARs from runtime-android and runtime-annotation-android 1.9.2, collection-jvm 1.5.0 and kotlinx-coroutines-core-jvm 1.8.1 |
| `KC_METRO_CP` and `KC_METRO_PLUGIN` | Metro runtime-jvm and compiler 1.6.0 respectively |
| `KC_METRO_INTEROP_CP` | javax.inject 1, jakarta.inject-api 2.0.1, Dagger 2.57 and Metro 1.6.0 interop-javax, interop-jakarta and interop-dagger |
| `KC_ANVIL_JAR` | Anvil annotations 2.5.1 |

Before a merge, run everything with one command:

```sh
python3 tools/check.py
```

It needs only Blood, a JDK 21 and `BLOODY_KOTLIN_WORK`. It fetches the
inputs, builds the compiler and its test runner, runs the checks below one at
a time and keeps their output in `results`. `--apps` also builds the nine
[pinned apps](APPS.md), or those named after it, which have to be set up
with their reference reports first. A single check runs from the repository root like this, with the
variables above set:

```sh
blood test
blood check
python3 -m unittest discover -s tools
python3 -m unittest discover -s tools/apps
(cd tools/proof && blood check && blood test && blood build -o "$BLOODY_KOTLIN_WORK/bin/proof")
export PATH="$BLOODY_KOTLIN_WORK/bin:$PATH"
python3 tools/build_blood.py
python3 tools/build_blood.py --tests
python3 tools/compare_cases.py
python3 tools/compare_programs.py
python3 tools/compare_generated.py
python3 tools/compare_kotlin.py "${KOTLIN_SOURCE:?}"
python3 tools/check_files.py
python3 tools/check_options.py
proof check-same
proof check-repeats
python3 tools/compare_packages.py
```

[CI](../.github/workflows/ci.yml) runs these for every pull request and fails on any difference from the
baseline. A change that makes a report better also has to update the report.
A pull request into a branch `proof/...` gets the jobs `check` and `packages`, but not the long one, `programs`.
Such a branch collects several pull requests, and the one that tests it against `main` runs everything.
A draft runs nothing until it's marked as ready, and marking a pull request as a draft stops its run.
Skipped checks aren't passed ones: a push seconds before the mark can leave the newest commit without a run.
Then mark it as a draft and as ready again.

CI also answers whether a change alters the output. The job `programs` records
the exit code, messages and class files of about 24,000 compiles in the
program suites and compares them with those of the commit of main that the pull
request is merged into. Its summary says `identical` or lists what differs, and
the artifact `output-differences` has the messages and disassembled classes in
full. A difference doesn't fail the check, because some changes are meant to
make one. The same works for any two commits that are on GitHub:

```sh
gh workflow run outputs.yml -f old=main -f new=BRANCH
```

The report comes from `proof compare-records OLD NEW`, one of the [tools in Blood](#tools-in-blood).
A record is kept for 14 days under the name of the compiler's sources, so a
commit is only built and run once.

[compare_programs.py](../tools/compare_programs.py) compiles the programs in
[testdata](../tests/fixtures/testdata), of which kotlinc made the outputs once:
those that print something, those with errors, libraries that either compiler
made for a program of the other, and warnings about Java's annotations. Others
use the plugins, and for Compose the members of our classes have to be those
of kotlinc's. Name a
kind or the start of a program's name to run only those, as in
`python3 tools/compare_programs.py klib errors/smart`.

[compare_generated.py](../tools/compare_generated.py) writes 3,000 random
statements from a fixed seed, about number literals, branches, overloads and
lambdas, and 400 trees of branches alone. It also nests thirty kinds of call
22 deep to find calls that take exponential time. Both compilers must accept the same statements and the
programs must print the same. The [known differences](../tests/generated/known.tsv)
are bugs to fix. When a change fixes some, run it with `--update-known` and
check that no new ones came in. Before a change to the checker is merged,
search further than CI does, against a build from before the change. This
takes about seven minutes:

```sh
python3 tools/compare_generated.py --seed 2 --count 20000 --trees 4000 --base OLD_COMPILER
```

Run `blood lint` separately and inspect all warnings. To focus on a
package, use a command such as `python3 tools/compare_packages.py internal/inline`.
Run `python3 tools/compare_packages.py filetree` to check environment
snapshots, JVM child processes, ZIP and zlib streams.
The full run includes these tests in addition to the 23 original packages.
It also tests interop and sharding. A missing dependency that causes another skip fails the
comparison. The [frozen results](../tests/baseline) hold each package
outcome and all eight Kotlin reports. A pull request that removes a test, or
makes it a skipped one, names it in `tests/baseline/removed.tsv`. See the [expected skips and known
differences](BASELINES.md#compiler-tests) and the [app instructions](APPS.md)
for the fallback, generator and Android tests.

To compare two builds on your own machine, keep the older executable and pass
both to [compare_outputs.py](../tools/compare_outputs.py). It runs the Kotlin
suites and `tests/cases` with a compiler that stands in for the two builds
and reports every class, message or exit code that differs. It can compile
the modules that a run of the apps recorded, too.

```sh
python3 tools/compare_outputs.py OLD NEW --kotlin "${KOTLIN_SOURCE:?}"
```

## Tools in Blood

The tools that check the compiler move from Python to one Blood program,
[tools/proof](../tools/proof). It's a package of its own, outside the
workspace, so a changed tool doesn't rebuild the compiler or end up in its CLI.
Build it and list its tools with

```sh
(cd tools/proof && blood build -o "${BLOODY_KOTLIN_WORK:?}/bin/proof")
"$BLOODY_KOTLIN_WORK/bin/proof"
```

CI tests and builds it once for each version of its sources, with the action
[tools](../.github/actions/tools/action.yml), which puts `proof` on the path.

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
- It replaces a tool in Python only when both gave the same results for the same real inputs, also
  for those that have to fail. The pull request that adds it removes the Python file and its tests.
