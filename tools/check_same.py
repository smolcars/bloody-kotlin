"""Checks that a program gives the same class files however it is compiled: with one worker or many, alone or in a
server that has compiled other programs before, into an empty folder or one that has files.
"""
import argparse
from collections import Counter
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile

from apps.artifacts import COMPILER, verified_origin, workspace
from check_server import Server

# An inline function whose object the files that call it copy, and its own file writes.
OBJECTS = {
    "Lib.kt": """package repro

interface Task { fun run(): Int }

inline fun task(crossinline block: () -> Int): Task = object : Task {
    override fun run(): Int = block()
}
""",
    **{f"Use{n}.kt": f"package repro\n\nfun use{n}(x: Int): Int {{\n    val a = x + 1\n    val t = task {{ a * 2 }}\n    return t.run()\n}}\n" for n in range(64)},
}
# The same for suspend lambdas: one in a copied object, and one that needs the type argument.
LAMBDAS = {
    "Lib.kt": """package repro

fun interface Sink<in T> { suspend fun emit(v: T) }
interface Src<out T> { suspend fun collect(s: Sink<T>) }
suspend fun hop() {}

inline fun <T> unsafe(crossinline b: suspend Sink<T>.() -> Unit): Src<T> = object : Src<T> {
    override suspend fun collect(s: Sink<T>) { s.b() }
}

inline fun <T, R> Src<T>.trans(crossinline t: suspend Sink<R>.(T) -> Unit): Src<R> = unsafe { collect { v -> hop(); t(v) } }

inline fun <reified T> isA(): suspend (Any) -> Boolean = { it is T }
""",
    **{f"Use{n}.kt": f"""package repro

class C{n}
fun use{n}(s: Src<Any>): Src<String> = s.trans {{ emit("$it-{n}") }}
fun is{n}(): suspend (Any) -> Boolean = isA<C{n}>()
""" for n in range(32)},
}
# What reads the library's metadata and copies its functions.
LIBRARY = {f"file{n}.kt": f"""fun use{n}(): Int {{
    val xs = java.util.ArrayList<Int>()
    xs.add({n})
    var sum = 0
    for (x in xs) {{ sum += x }}
    println(listOf("a"))
    val m = HashMap<String, Int>()
    m.put("k", sum)
    if ("a".isNotEmpty() && "b".isNotBlank()) sum += "%d".format(1).length
    return maxOf(sum, xs.size) + Pair(1, 2).first + m.size + Regex("a").pattern.length
}}
""" for n in range(16)}

# Files checked in parallel that ask about the same markers: of a DSL, of an API that needs an opt-in, and of a receiver's scope.
MARKERS = {
    "Markers.kt": """package repro

@DslMarker
annotation class Scoped

@RequiresOptIn
annotation class Risky

@Risky fun risky() = 1
@Scoped class Outer { fun a() = 1 }
@Scoped class Inner { fun b() = 2 }
fun outer(f: Outer.() -> Unit) {}
fun inner(f: Inner.() -> Unit) {}
""" + "".join(f"\n@DslMarker\n@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)\nannotation class M{n}\n" for n in range(8)),
    **{f"Use{n}.kt": f"""package repro

class C{n} {{
{"".join(f"    @M{m} val p{m} = 1{chr(10)}    @M{m} fun f{m}() {{}}{chr(10)}" for m in range(8))}}}

@OptIn(Risky::class) fun allowed{n}() = risky()
@OptIn() fun empty{n}() {{}}
""" for n in range(32)},
}
# The same with errors, which are all of the output then.
MISUSED = {"Markers.kt": MARKERS["Markers.kt"],
           **{f"Use{n}.kt": f"package repro\n\nfun use{n}() {{\n    risky()\n    outer {{ inner {{ a() }} }}\n}}\n" for n in range(32)}}

# Programs for one server, with a part of the message of those that have a mistake.
PROGRAMS = (
    ("class A { fun f() = 1 }\nval x: Int = A().f()\nval l = listOf(1).map { it + 1 }\n", ""),
    ("class A { fun f() = \"s\" }\nval x: String = A().f()\nval l = listOf(\"a\").map { it.length }\n", ""),
    ("class A { fun f() = \"s\" }\nval x: Int = A().f()\n", "type mismatch"),
    ("open class A\nclass B : A()\nval a: A = B()\nval m = mapOf(1 to B())\n", ""),
    # A class with the name of one on the class path takes its place in the signatures there, but not for the next program.
    ("package java.util.function\ninterface Supplier<T> { fun extra(): Int }\n"
     "fun f(o: java.util.Optional<String>, s: Supplier<String>) = o.orElseGet(s)\n", ""),
    ("val s = java.util.function.Supplier { \"a\" }\nval x: String = s.get()\nfun f(o: java.util.Optional<String>) = o.orElseGet(s)\n", ""),
    # `lazy` returns a `Lazy<out T>` whether or not its class has been read.
    ("class A(c: Boolean) { val d: Any by lazy { (if (c) 0 else null) ?: 5L } }\n", ""),
)
# A module and one that uses it, which find other declarations in its place each time. None: as when compiled alone.
MODULES = (
    ("package a\nclass A { fun f() = 1 }\nfun top() = \"x\"\ntypealias T = Int\n",
     "package b\nimport a.*\nval x: Int = A().f()\nval y: String = top()\nval z: T = 3\nval l = listOf(A()).map { it.f() }\n", ""),
    ("package a\nclass A { fun f() = \"s\" }\nfun top() = 1\ntypealias T = String\n", "package b\nimport a.*\nval x: Int = A().f()\n", "type mismatch"),
    ("package a\nclass A { fun f() = \"s\" }\nfun top() = 1\ntypealias T = String\n",
     "package b\nimport a.*\nval x: String = A().f()\nval y: Int = top()\nval z: T = \"t\"\n", ""),
    # In a package of the library, and in place of one of its classes if it comes first.
    ("package kotlin.sequences\nclass Extra { fun f() = 2 }\n", "package b\nval x: Int = kotlin.sequences.Extra().f() + sequenceOf(1).first()\n", ""),
    ("package kotlin.text\nclass Regex(val s: String) { fun g() = 5 }\n", "package b\nval x: Int = kotlin.text.Regex(\"x\").g()\n", None),
)
# Programs that a build compiles into one folder that it empties each time. The server creates the files of the last one ahead.
EMPTIED = (
    ("package p\nclass A { class N\n companion object { fun g() = 1 } }\nobject O\nfun f() = A.g()\n", ""),
    ("package p\nclass A\nfun f() = 2\n", ""),
    ("package q\nclass B { fun h(): Int = 1 }\n", ""),
    ("package q\nclass B { fun h(): Int = \"s\" }\nclass C\n", "type mismatch"),
    ("package p\nclass A { class N }\nfun f() = 3\n", ""),
    # A name that only differs in case, which is another file or not.
    ("package p\nclass Name\n", ""),
    ("package p\nclass name\n", ""),
)
# Without the JDK there is no CharSequence, which the checker doesn't notice. Such a file fails while it holds the lock for inline functions.
FAILS = 'println(names.joinToString("/"))'


def content(folder):
    """The files with their content, and the folders."""
    return {path.relative_to(folder).as_posix(): None if path.is_dir() else path.read_bytes() for path in folder.rglob("*")}


class Same:
    def __init__(self, compiler, root, library):
        self.compiler, self.root, self.library, self.count, self.wrong = compiler, root, library, 0, []
        # A file system that ignores case keeps the name that a file had first.
        (root / "case").touch()
        self.ignores_case = (root / "CASE").exists()
        self.many = str(max(8, os.cpu_count() or 1))

    def folder(self):
        self.count += 1
        folder = self.root / str(self.count)
        folder.mkdir()
        return folder

    def write(self, files):
        folder = self.folder()
        for name, text in files.items():
            (folder / name).write_text(text)
        return [str(folder / name) for name in files]

    def alone(self, arguments, out, limit=120):
        done = subprocess.run([self.compiler, "-d", str(out), *arguments], cwd=self.root, capture_output=True, text=True, timeout=limit)
        return done.returncode, done.stdout + done.stderr, content(out)

    def served(self, server, arguments, out):
        reply, _ = server.exchange(["-d", str(out), *arguments])
        return reply["code"], reply["out"], content(out)

    def check(self, name, right):
        if not right:
            self.wrong.append(name)

    def same(self, name, got, want):
        if self.ignores_case:
            got, want = ((*result[:2], {name.casefold(): data for name, data in result[2].items()}) for result in (got, want))
        for index, what in ((0, "code"), (1, "output")):
            self.check(f"{name}: the {what} is {got[index]!r}, not {want[index]!r}", got[index] == want[index])
        self.check(f"{name}: other files: {sorted(got[2].keys() ^ want[2].keys())}", got[2].keys() == want[2].keys())
        for file in got[2].keys() & want[2].keys():
            self.check(f"{name}: {file} is different", got[2][file] == want[2][file])

    def answer(self, name, result, mistake):
        self.check(f"{name}: exit {result[0]}, {result[1]!r} doesn't have {mistake!r}",
                   mistake is None or result[0] == bool(mistake) and mistake in result[1] and bool(mistake) == bool(result[1]))


def workers(s):
    for name, files, options, rounds in (("objects", OBJECTS, ("-no-jdk",), 10), ("lambdas", LAMBDAS, ("-cp", s.library), 5),
                                         ("library", LIBRARY, ("-cp", s.library), 2)):
        paths = s.write(files)
        want = s.alone(["-j", "1", *options, *paths], s.folder())
        s.answer(name, want, "")
        for _ in range(rounds):
            s.same(f"{name} with {s.many} workers", s.alone(["-j", s.many, *options, *paths], s.folder()), want)
        if files is LAMBDAS:
            for of in ("trans", "isA"):
                data = want[2].get(f"repro/LibKt${of}$1.class") or b""
                s.check(f"lambdas: {of}'s class isn't that of the function's file", b"Lib.kt" in data and b"Use" not in data)
            for n in range(32):
                s.check(f"lambdas: no class checks for C{n}", b"repro/C%d" % n in (want[2].get(f"repro/Use{n}Kt$is{n}$$inlined$isA$1.class") or b""))


def markers(s):
    """Every file is told the same about markers that the workers read at the same time."""
    for name, files, code, wanted in (("markers", MARKERS, 0, {"DSL_MARKER_APPLIED_TO_WRONG_TARGET": 32 * 16, "OPT_IN_WITHOUT_ARGUMENTS": 32}),
                                      ("misused markers", MISUSED, 1, {"OPT_IN_USAGE_ERROR": 32, "DSL_SCOPE_VIOLATION": 32})):
        paths = s.write(files)
        options = ("-Xrender-internal-diagnostic-names", "-cp", s.library, *paths)
        want = s.alone(["-j", "1", *options], s.folder())
        found = Counter(re.findall(r"\[([A-Z_]+)\]", want[1]))
        s.check(f"{name}: exit {want[0]} with {dict(found)}", want[0] == code and found == wanted)
        for _ in range(5):
            s.same(f"{name} with {s.many} workers", s.alone(["-j", s.many, *options], s.folder()), want)


def failures(s):
    """Files that the code generator fails on are all reported, in the order of the sources, and the others are written."""
    texts = [f"inline fun broken(names: Array<String>, then: () -> Unit) {{\n    {FAILS}\n    then()\n}}\n" if n == 0 else
             "inline fun fine(crossinline x: () -> Int): Int {\n    val f = { x() }\n    return f()\n}\n" if n == 3 else
             f"fun f(a: Int) = p3.fine {{ a + {n} }}\n" if n % 3 == 0 else
             f"fun f(names: Array<String>) = p0.broken(names) {{ println({n}) }}\n" if n % 3 == 1 else
             f"fun f(names: Array<String>) = p3.fine {{\n    {FAILS}\n    {n}\n}}\n" for n in range(12)]
    paths = s.write({f"p{n}.kt": f"package p{n}\n\n{text}" for n, text in enumerate(texts)})
    sound = [n > 0 and n % 3 == 0 for n in range(12)]
    options = ("-no-jdk", "-cp", s.library)
    want = s.alone([*options, "-j", "1", *(path for path, right in zip(paths, sound) if right)], s.folder())
    s.answer("the sound files", want, "")
    errors = [f"{path}: code generation failed: no descriptor for type <error>" for path, right in zip(paths, sound) if not right]
    for jobs in range(1, 9):
        code, output, written = s.alone([*options, "-j", str(jobs), *paths], s.folder(), limit=20)
        s.check(f"with {jobs} workers the errors are {output!r}", code == 1 and output.splitlines() == errors)
        for file, data in want[2].items():
            s.check(f"with {jobs} workers {file} is different", not file.endswith(".class") or written.get(file) == data)
    # A method that is too large, of an inline function: its file fails with the lock, too, and the others don't wait for it.
    calls = "".join(f'    println(f(x) + "{n}abc" + x + {n + 70_000})\n' for n in range(4500))
    large, *small = s.write({
        "Large.kt": f'inline fun large(x: Int, f: (Int) -> String) {{\n    println(object {{ override fun toString() = "o" }})\n{calls}}}\n',
        **{f"Small{n}.kt": f'inline fun small{n}(crossinline f: () -> Int) = object {{ override fun toString() = "s" + f() }}\n'
                           f"fun use{n}() {{ println(small{n} {{ {n} }}) }}\n" for n in range(12)}})
    code, output, _ = s.alone(["-cp", s.library, "-j", "4", large, *small], s.folder(), limit=20)
    s.check(f"a method that is too large gives {output[:200]!r}", code == 1 and output.count("\n") == 1 and "LargeKt.large: method too large" in output)


def served(s):
    """Programs that use the same names for other things, one after another in one server."""
    with Server(s.compiler, s.root) as server:
        for round in range(2):
            for n, (text, mistake) in enumerate(PROGRAMS):
                paths, name = s.write({"a.kt": text}), f"program {n}, round {round}"
                got = s.served(server, ["-cp", s.library, *paths], s.folder())
                s.answer(name, got, mistake)
                s.same(name, got, s.alone(["-cp", s.library, *paths], s.folder()))


def modules(s):
    """A build writes each module to the same place, a folder after the library or a jar before it."""
    for kind in ("folder", "jar"):
        module = s.folder()
        jar = module.with_suffix(".jar")
        with Server(s.compiler, s.root) as server:
            for round in range(2):
                for n, (text, user, mistake) in enumerate(MODULES):
                    name = f"module {n} in a {kind}, round {round}"
                    shutil.rmtree(module)
                    s.answer(name, s.alone(["-Xallow-kotlin-package", "-module-name", "a", "-cp", s.library, *s.write({"a.kt": text})], module), "")
                    classpath = ["-cp", os.pathsep.join((s.library, str(module)))]
                    if kind == "jar":
                        with zipfile.ZipFile(jar, "w") as packed:
                            for file, data in content(module).items():
                                if data is not None:
                                    packed.writestr(file, data)
                        classpath = ["-build-cp", str(jar), "-cp", os.pathsep.join((str(jar), s.library))]
                    arguments = ["-j", "2", "-module-name", "b", *classpath, *s.write({"b.kt": user})]
                    got = s.served(server, arguments, s.folder())
                    s.answer(name, got, mistake)
                    s.same(name, got, s.alone(arguments, s.folder()))


def emptied(s):
    with Server(s.compiler, s.root) as server:
        build = s.folder() / "build"
        for n, (text, mistake) in enumerate(EMPTIED):
            shutil.rmtree(build, ignore_errors=True)
            arguments, name = ["-no-jdk", "-j", "2", *s.write({"a.kt": text})], f"program {n} in an emptied folder"
            got = s.served(server, arguments, build / "classes")
            s.answer(name, got, mistake)
            s.same(name, got, s.alone(arguments, s.folder() / "classes"))
            s.check(f"{name}: the folder is {'there' if mistake else 'missing'}", build.exists() != bool(mistake))


def kept(s):
    """What was in the folder stays, even an empty file with the name that the last program's class had."""
    with Server(s.compiler, s.root) as server:
        out = s.folder()
        s.answer("first program", s.served(server, ["-no-jdk", *s.write({"a.kt": "package p\nclass A\nclass Old\n"})], out), "")
        for name, data in (("Old.class", b""), ("notes.txt", b"kept")):
            (out / "p" / name).write_bytes(data)
        (out / "p/A.class").unlink()
        got = s.served(server, ["-no-jdk", *s.write({"a.kt": "package p\nclass A\n"})], out)
        s.answer("second program", got, "")
        s.check(f"files that were there: {got[2]}", (got[2].get("p/Old.class"), got[2].get("p/notes.txt")) == (b"", b"kept") and got[2].get("p/A.class"))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--compiler", type=Path, help="check this one instead of the one that was built")
    args = parser.parse_args()
    work = workspace()
    if not args.compiler:
        verified_origin(work)
    library = str(Path(os.environ["KOTLIN_HOME"]) / "lib/kotlin-stdlib.jar")
    with tempfile.TemporaryDirectory(dir=work / "tmp") as tmp:
        s = Same(str((args.compiler or work / "bin" / COMPILER).resolve()), Path(tmp).resolve(), library)
        for check in (workers, markers, failures, served, modules, emptied, kept):
            check(s)
    for difference in s.wrong[:50]:
        print(difference[:2000])
    if s.wrong:
        sys.exit(f"{len(s.wrong)} checks failed")
    print("Every program gave the same class files")


if __name__ == "__main__":
    main()
