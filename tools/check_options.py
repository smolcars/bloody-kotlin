"""Check what the compiler's options do: messages, exit codes, warnings, profiles and paths."""
import argparse
import gzip
import json
import os
from pathlib import Path
import platform
import re
import shutil
import subprocess
import sys
import tempfile
import threading
import zipfile

from apps.artifacts import COMPILER, ROOT, verified_origin, workspace

# Options, the exit code and a part of the output. Without one there is no output.
OPTIONS = ROOT / "tests/options.tsv"

LOST = "fun h(s: String) {\n    s?.length\n}\n"
# Programs with mistakes in their syntax. The parser goes on behind these, and the checks see what it could keep.
# The name, the sources, more options, and the diagnostics besides those of the syntax as kotlinc reports them.
RECOVERED = [
    ("type parameter list without '>'", ["open class R<'T1> {\n    open fun f(p0: Int): T1 =\n        R<T1>().f(1)\n}\n"],
     ["2 UNRESOLVED_REFERENCE", "3 UNRESOLVED_REFERENCE", "3 UNRESOLVED_REFERENCE"]),
    ("error after what is left out", ["class B() {\n    private inner class C: super.@Q() {\n    }\n}\n"],
     ["2 FUNCTION_DECLARATION_WITH_NO_NAME", "2 UNRESOLVED_REFERENCE"]),
    ("selector missing after names", ["enum class E { A }\nfun g(s: String) {\n    val e = E.\n    val k = kotlin.collections.\n    val u = Unknown.\n    val l = s.\n}\n"],
     ["3 NO_COMPANION_OBJECT", "4 EXPRESSION_EXPECTED_PACKAGE_FOUND", "5 UNRESOLVED_REFERENCE"]),
    ("accessor expected", ["interface I { fun foo() }\nval o = data object : I {\n    override fun foo() {}\n}\n"], ["2 UNRESOLVED_REFERENCE"]),
    ("type after an argument", ["fun h(x: Int) = x\nval t = h(c: Int)\n"], ["2 UNRESOLVED_REFERENCE"]),
    ("type arguments at the end of the file", ["class W<V\n{\n    val n = N()\n    class N : W<"], ["4 FINAL_SUPERTYPE", "4 SUPERTYPE_NOT_INITIALIZED"]),
]
# The same with the place and only the warnings.
WARNINGS = [
    ("lost statement", ["fun g(x: Any, s: String) {\n    s?.length\n    x is Any\n    1 is Int\n    val y = if\n}\nfun h(x: Any, s: String) {\n    s?.length\n    x is Any\n}\n"],
     ["a.kt:4:5 USELESS_IS_CHECK", "a.kt:8:8 RETURN_VALUE_NOT_USED", "a.kt:8:8 UNNECESSARY_SAFE_CALL", "a.kt:9:5 USELESS_IS_CHECK"]),
    ("lost declaration", ["fun g(s: String) {\n    s?.length\n    1 is Int\n}\nval = 1\n"], ["a.kt:3:5 USELESS_IS_CHECK"]),
    ("lost statement in another file", ["fun g() {\n    val y = 1 +\n}\n", LOST], ["b.kt:2:8 RETURN_VALUE_NOT_USED", "b.kt:2:8 UNNECESSARY_SAFE_CALL"]),
    ("lost declaration in another file", ["val = 1\n", LOST], []),
]
PREFIXES = '''annotation class A(val s: String)

@A($"x")
class C {
    open fun f() {}
}
fun g(x: Int) {
    $"$${}"
    $"kept"
    $$$"$${}"
    $$$"kept"
    val unused = 1
    @Suppress("REDUNDANT_INTERPOLATION_PREFIX") $"s"
    val y = x!!
}
@Suppress("warnings")
fun h() { $"$${}" }
fun <T : Int> k() { println($"a" + ) }
'''
# Kotlin 2.6 makes these type arguments errors.
TYPE_ARGUMENTS = '''package p.q

annotation class Anno
enum class E { X }
typealias ET = E
typealias UnitT = Unit
object O
typealias OT<T> = O
typealias G<K> = Array<K>
class K<TP> {
    fun interface I {
        fun foo()
    }
}

@p<Int>.q.Anno
fun annotated() {}

inline fun <reified R> literals() = listOf(R<Any>::class, G<Int, Int>::class)

fun statics() = listOf(
    E<Int>.X,
    ET<Int>.entries,
    E<Int>.values(),
    K<Int>.I { },
)

fun objects() = listOf(
    Unit<Any>,
    UnitT<Any>,
    OT<Int>,
    O<Int>,
)
'''
# What the raw tree keeps: a declaration in a destructuring, empty parentheses, a label without a name, `+=` without a value.
KEPT = '''data class P(val age: Int)
fun f(p: P) {
    var (var age) = p
}
fun g() {
    private static final Comparator<B> c = bar();
}
fun h(): () -> String = return@ { "x" }
fun k() {
    res +=
}
'''
COPIES = '''package fields
data class Local internal constructor(val x: Int)
data class Hidden private constructor(val x: String)
@ExposedCopyVisibility data class Exposed private constructor(val x: Int)
@ConsistentCopyVisibility data class Named internal constructor(val x: Int)
data class Public(val x: Int)
'''


# Variables changed after a lambda that captured them has escaped.
CAPTURES = """import java.util.concurrent.Executor

fun use(a: Any?) {}
fun loops(e: Executor, n: Int) {
    var i = 0
    while (i < n) {
        e.execute { use(i) }
        i++
    }
    var j = 0
    for (k in 0..n) {
        j = k; e.execute { use(j) }
    }
}

class Runner { fun run(f: () -> Unit) = f() }
fun custom(r: Runner) {
    var x = 0
    r.run { use(x) }
    x = 1
}
"""


class Options:
    """Compiles in a folder of its own for each check, and collects what is different."""

    def __init__(self, compiler, root):
        self.compiler, self.root, self.checks, self.wrong = compiler, root, 0, []

    def folder(self, *sources):
        self.checks += 1
        self.dir = self.root / str(self.checks)
        self.dir.mkdir()
        names = [f"{chr(ord('a') + i)}.kt" for i in range(len(sources))]
        for name, source in zip(names, sources): (self.dir / name).write_text(source)
        return names

    def run(self, *arguments, stdin=None):
        done = subprocess.run([self.compiler, *arguments], cwd=self.dir, input=stdin, capture_output=True, timeout=60)
        return done.returncode, (done.stdout + done.stderr).decode("utf-8", "backslashreplace")

    def same(self, name, got, want):
        if got != want: self.wrong.append(f"{name}\n  got  {got}\n  want {want}")

    def says(self, name, result, code, *parts):
        """Whether the output has the parts in this order. Without any there has to be no output."""
        at = 0
        for part in parts:
            at = result[1].find(part, at)
            if at < 0: break
            at += len(part)
        if result[0] != code or at < 0 or (not parts and result[1]):
            self.wrong.append(f"{name}: exit {result[0]}, output {result[1]!r}\n  want {code}, {parts}")

    def diagnostics(self, sources, show, *arguments):
        """What -features prints of a program with mistakes."""
        code, output = self.run("-features", *arguments, "-d", "out", *self.folder(*sources))
        fields = [line.split("\t") for line in output.splitlines()]
        return code, [show(f) for f in fields if len(f) > 3 and f[3] != "SYNTAX"]


def options(o):
    for line in OPTIONS.read_text().splitlines():
        arguments, code, part = line.split("\t")
        names = o.folder("fun f() = 1\n")
        result = o.run("-no-jdk", "-d", "out", *arguments.split(), *names)
        o.says(arguments, result, int(code), *[part.replace("\\n", "\n")] if part else [])
    names = o.folder("fun f() = 1\n")
    o.says("profiles", o.run("-no-jdk", "-d", "out", "-cpuprofile", "cpu", "-memprofile", "memory", *names), 0)
    for name in ("cpu", "memory"):
        o.same(f"{name} profile", gzip.decompress((o.dir / name).read_bytes())[:6].hex(), "0a0408011002")
    code, output = o.run("-version")
    processor = {"x86_64": "amd64", "AMD64": "amd64", "aarch64": "arm64"}.get(platform.machine(), platform.machine())
    system = {"win32": "windows"}.get(sys.platform, sys.platform)
    o.same("version", (code, re.sub(r"[\d.]+", "N", output, count=1)), (0, f"kc dev Blood N {system}/{processor}\n"))


def releases(o):
    source = "fun f(c: java.util.SequencedCollection<Int>) = c.size\nfun g(l: java.util.ArrayList<Int>) = l.removeIf { it > 0 }\n"
    unknown = "unresolved or unsupported type: java.util.SequencedCollection"
    for arguments, code, *parts in (([], 0), (["-Xjdk-release=21"], 0), (["-Xjdk-release=17"], 1, "a.kt:1:10: " + unknown),
                                    (["-Xjdk-release=1.8", "-jvm-target", "1.8"], 1, unknown),
                                    (["-Xjdk-release=28"], 1, "'-Xjdk-release=28' option is not supported by used JDK: ")):
        o.says(f"release {arguments}", o.run(*arguments, "-d", "out", *o.folder(source)), code, *parts)
    jdk = str(Path(shutil.which("java")).resolve().parents[1])
    code, output = o.run("-jdk-home", jdk, "-Xjdk-release=28", "-d", "out", *o.folder(source))
    o.same("the JDK in the message", output.partition("used JDK: ")[2].strip(), jdk)
    o.says("class files of 17", o.run("-Xjdk-release=17", "-d", "out", *o.folder("fun f() = 1\n")), 0)
    o.same("version of the class files", int.from_bytes((o.dir / "out/AKt.class").read_bytes()[6:8], "big"), 61)


def warnings(o):
    text = "a.kt:1:21: warning: unnecessary non-null assertion"
    failed = "kc: warnings found and -Werror specified"
    for arguments, code, *parts in (([], 0, text), (["-Werror"], 1, text, failed), (["-nowarn"], 0), (["-nowarn", "-Werror"], 0),
                                    (["-Xrender-internal-diagnostic-names"], 0, "a.kt:1:21: warning: [UNNECESSARY_NOT_NULL_ASSERTION] unnecessary non-null assertion"),
                                    (["-features"], 0, "a.kt\t1:21\twarning\tUNNECESSARY_NOT_NULL_ASSERTION\t\tunnecessary")):
        o.says(f"warnings {arguments}", o.run("-no-jdk", "-d", "out", *arguments, *o.folder("fun f(s: String) = s!!.length\n")), code, *parts)
    # kotlinc finds unreachable code only with its extra checks.
    text = "a.kt:3:5: warning: unreachable code"
    for arguments, code, *parts in ((["-Werror"], 0), (["-Wextra"], 0, text), (["-Wextra", "-Werror"], 1, text)):
        o.says(f"extra {arguments}", o.run("-no-jdk", "-d", "out", *arguments, *o.folder("fun f(): Int {\n    return 1\n    println()\n}\n")), code, *parts)


def captures(o, library):
    """The language feature is only for tests in kotlinc, which refuses it here. JetBrains' diagnostics suite has what it finds."""
    feature, functions = "-XXLanguage:+ReportEscapingCapturedVariable", "-Xescaping-functions=-java.util.concurrent.Executor.execute,+Runner.run"
    for arguments, want in ((["-Wextra", feature], ["7", "12"]), (["-Wextra"], []), ([feature], []), (["-Wextra", feature, functions], ["19"])):
        code, got = o.diagnostics([CAPTURES], lambda f: f[3] == "ESCAPING_CAPTURED_VARIABLE" and f[1].split(":")[0], "-cp", library, *arguments)
        o.same(f"captures {arguments}", (code, list(filter(None, got))), (0, want))


def recovered(o, library):
    line = lambda f: f"{f[1].split(':')[0]} {f[3]}"
    place = lambda f: f"{f[1]} {f[3]}"
    for name, sources, want in RECOVERED:
        code, got = o.diagnostics(sources, lambda f: f[2] == "error" and line(f), "-cp", library)
        o.same(name, (code, sorted(filter(None, got))), (1, want))
    for name, sources, want in WARNINGS:
        code, got = o.diagnostics(sources, lambda f: f[2] == "warning" and f"{f[0]}:{place(f)}")
        o.same(name, (code, list(filter(None, got))), (1, want))
    code, got = o.diagnostics([PREFIXES], lambda f: f[2] == "warning" and place(f), "-Wextra", "-Xuse-fir-experimental-checkers")
    o.same("prefixes", (code, list(filter(None, got))), (1, [
        "3:4 REDUNDANT_INTERPOLATION_PREFIX", "5:5 NON_FINAL_MEMBER_IN_FINAL_CLASS", "8:5 REDUNDANT_INTERPOLATION_PREFIX", "9:5 REDUNDANT_INTERPOLATION_PREFIX",
        "11:5 REDUNDANT_INTERPOLATION_PREFIX", "18:10 FINAL_UPPER_BOUND", "18:29 REDUNDANT_INTERPOLATION_PREFIX"]))
    o.same("type arguments", o.diagnostics([TYPE_ARGUMENTS], place, "-cp", library), (1, [
        "16:3 TYPE_ARGUMENTS_NOT_ALLOWED_WARNING", "19:45 TYPE_ARGUMENTS_NOT_ALLOWED_WARNING", "19:60 WRONG_NUMBER_OF_TYPE_ARGUMENTS_IN_GET_CLASS_WARNING",
        *[f"{at} TYPE_ARGUMENTS_NOT_ALLOWED_WARNING" for at in ("22:6", "23:7", "24:6", "25:6")],
        *[f"{at} EXPLICIT_TYPE_ARGUMENTS_IN_PROPERTY_ACCESS_WARNING" for at in ("29:9", "30:10", "31:7")], "32:6 EXPLICIT_TYPE_ARGUMENTS_IN_PROPERTY_ACCESS"]))
    code, got = o.diagnostics([KEPT], line)
    o.same("kept", (code, sorted(got)), (1, sorted([
        "3 VARIABLE_WITH_NO_TYPE_NO_INITIALIZER", "6 UNRESOLVED_REFERENCE", "6 UNRESOLVED_REFERENCE", "8 REDUNDANT_RETURN", "10 UNRESOLVED_REFERENCE"])))


def copies(o, library):
    """-Xconsistent-data-class-copy-visibility, whose names, flags and errors are those of kotlinc."""
    option = "-Xconsistent-data-class-copy-visibility"
    names = o.folder(COPIES)
    code, output = o.run(option, "-module-name", "catalog", "-cp", library, "-d", "out", *names)
    o.same("copies", (code, "ConsistentCopyVisibility" in output, "redundant" in output, "is exposed" in output), (0, True, True, False))
    out = o.dir / "out"
    methods = {}
    for name in ("Local", "Hidden", "Exposed", "Named", "Public"):
        shown = subprocess.run(["javap", "-p", "-cp", out, f"fields.{name}"], capture_output=True, text=True, check=True).stdout
        methods[name] = [(line.split()[0], line.split("(")[0].split()[-1]) for line in shown.splitlines() if " copy" in line and "$default" not in line]
    o.same("copy methods", methods, {"Local": [("public", "copy$catalog")], "Hidden": [("private", "copy")], "Exposed": [("public", "copy")],
                                     "Named": [("public", "copy$catalog")], "Public": [("public", "copy")]})
    path = f"{library}{os.pathsep}{out}"
    o.says("copies in another module", o.run(option, "-cp", path, "-d", "out", *o.folder("import fields.*\nfun use(a: Exposed, b: Public) = a.copy(x = b.copy().x)\n")), 0,
           "exposes the non-public primary constructor")
    for name in ("Local", "Hidden"):
        result = o.run(option, "-cp", path, "-d", "out", *o.folder(f"import fields.*\nfun use(x: {name}) = x.copy()\n"))
        o.same(f"copy of {name}", (result[0], "copy" in result[1], "access" in result[1]), (1, True, True))


def without_libraries(o):
    """What the compiler has of its own, which a library takes the place of."""
    o.says("constructors without a superclass or JDK", o.run("-no-jdk", "-d", "out", *o.folder(
        "class A {\n    constructor(x: Int)\n    constructor() : super()\n    constructor(s: String) : this(1)\n}\n")), 0)
    # A lambda is a method of the class around it. Only the interfaces of functions are written, if no library has them.
    lambdas = str(ROOT / "tests/fixtures/testdata/run/lambdas.kt")
    interfaces = [f"kc/jvm/functions/Function{count}.class" for count in range(4)]
    for path, more in (([], interfaces), (["-cp", str(Path(os.environ["KOTLIN_HOME"]) / "lib/kotlin-stdlib.jar")], [])):
        o.folder()
        o.says(f"lambdas {path[:1]}", o.run("-nowarn", *path, "-d", "out", lambdas), 0)
        found = sorted(file.relative_to(o.dir / "out").as_posix() for file in (o.dir / "out").rglob("*.class"))
        o.same(f"classes of lambdas {path[:1]}", found, sorted(["Button.class", "Counter.class", "Holder.class", "LambdasKt.class", *more]))
    # As kotlinc, `require` and `TODO` are the library's if it has the file Standard.kt, even without Preconditions.kt.
    names = o.folder("package kotlin\n\npublic fun <R> runIt(block: () -> R): R = block()\n")
    (o.dir / names[0]).rename(o.dir / "Standard.kt")
    library = o.dir / "library"
    o.says("a small library", o.run("-Xallow-kotlin-package", "-module-name", "lib", "-d", str(library), "Standard.kt"), 0)
    source = "fun f(x: Int): Int {\n    require(x > 0)\n    return check(x)\n}\nfun g(): Int = TODO()\n"
    for path, lines in (([], ["3:12", "3:18"]), (["-cp", str(library)], ["2:5", "3:12"])):
        code, output = o.run(*path, "-d", "out", *o.folder(source))
        o.same(f"assertions {path[:1]}", (code, re.findall(r"^a\.kt:(\d+:\d+): ", output, re.M), "unresolved" in output), (1, lines, bool(path)))


REFLECTION = """import kotlin.reflect.*
fun <R> Any.call(vararg args: Any?): R = TODO()
fun foo(action: (Int) -> Unit) {}
class C(val p: Int) { fun m() {} }
val q = 1
fun t1() { ::foo.call<Unit>(1) }
fun t2() = ::foo.name
fun t3(k: KClass<*>) = k.simpleName
fun t4() = C::p.get(C(1))
fun t5() = ::q.get()
fun t6(x: Any) = x::class
fun t7(k: KCallable<Int>) = k.call<Int>()
fun t8(k: KProperty1<C, Int>) = k.getter
fun t9(t: KType) = t.arguments
fun t10() = C::m.parameters
fun t11(v: KVariance) = v == KVariance.IN
fun t12(f: KFunction<Int>) = f.isSuspend
fun t13() { ::foo.call(1) }
"""


def parts_of_a_library(o, library):
    """A library without the classes of kotlin.reflect, whose types have the members that kotlinc has built in, and what is read only once."""
    small = o.root / "without_reflection.jar"
    with zipfile.ZipFile(library) as whole, zipfile.ZipFile(small, "w") as rest:
        for entry in whole.infolist():
            if not re.fullmatch(r"kotlin/reflect/[^/]*\.class", entry.filename): rest.writestr(entry, whole.read(entry))
    o.same("a library without reflection", o.diagnostics([REFLECTION], lambda f: f"{f[1].split(':')[0]} {f[3]}", "-cp", str(small)),
           (1, ["13 UNRESOLVED_REFERENCE", "15 UNRESOLVED_REFERENCE", "17 UNRESOLVED_REFERENCE", "18 CANNOT_INFER_PARAMETER_TYPE"]))
    names = o.folder(*(f"fun f{i}(s: String) = s.let {{ it.length }}\n" for i in range(16)))
    o.says("an inline function that all files call", o.run("-time", "-j", "8", "-cp", library, "-d", "out", *names), 0, "(1 bodies of inline functions read")


def modules(o, library):
    """Two libraries with the same module name, as Gradle names modules after their folders, have one file each with the same path."""
    libraries = []
    for package, word in (("a", "hello"), ("b", "world")):
        names = o.folder(f'package {package}\n\nfun {word}() = "{word}"\n')
        # Both have this one, which is one function to call and not two.
        (o.dir / "same.kt").write_text("package l\n\nfun same() = 1\n")
        o.says(f"library {package}", o.run("-module-name", "common", "-cp", library, "-d", "out", *names, "same.kt"), 0)
        libraries.append(str(o.dir / "out"))
    path = os.pathsep.join((library, *libraries))
    names = o.folder('import a.hello\nimport b.world\n\nfun main() {\n    println(hello() + " " + world() + l.same())\n}\n')
    o.says("program", o.run("-cp", path, "-d", "out", *names), 0)
    done = subprocess.run(["java", "-cp", os.pathsep.join(("out", path)), "AKt"], cwd=o.dir, capture_output=True, text=True, timeout=60)
    o.same("what the program prints", (done.returncode, done.stdout), (0, "hello world1\n"))


def outside(o, library):
    """Names in backticks or in a class file that would put a class outside the output folder."""
    def stray(name, out):
        """Such a class is in this folder, or in the one of all checks if its name goes up far enough."""
        found = [path for path in (*o.dir.rglob("*.class"), *o.root.rglob("*evil*.class")) if o.dir / out not in path.parents]
        o.same(f"files outside the folder: {name}", [str(path) for path in found], [])
    for source in ("class `x/../../../evil` {}", "class A { class `/../../../evil` }", "object `x/../../../evil`", "interface `x/../../../evil`",
                   "fun f() { class `x/../../../evil` }", 'enum class E { `x/../../../evil` { override fun toString() = "" } }',
                   "val x = object { fun `a/../../../../evil`() = { 1 } }", "class `..`", "class `.`", "class `/A`", "class `a//A`", "class `A/`", "class `a/../A`", "class `a\\b`", *(f'@file:JvmName("{name}")\nfun f() {{}}' for name in ("..", "/A", "a//A", "A/", "a/../A")),
                   '@file:JvmName("a\\\\b")\n@file:JvmMultifileClass\nfun f() {}'):
        # Without the library the compiler doesn't check @JvmName. Then the class writer refuses it.
        for path in ([], ["-cp", library]):
            names = o.folder(source + "\n")
            o.same(f"exit code for {source!r} {path[:1]}", o.run(*path, "-d", "a/b/out", *names)[0], 1)
            stray(source, "a/b/out")
        # A server creates the files of the classes that it expects before it has checked them.
        request = json.dumps(["-d", "a/b/out", *o.folder(source + "\n")]) + "\n"
        answers = [json.loads(line)["code"] for line in o.run("-serve", stdin=2 * request.encode())[1].splitlines()]
        # It ends after a class that it can't write.
        o.same(f"server's codes for {source!r}", set(answers), {1})
        stray(source, "a/b/out")
    # A class copied from an inline function has the function's name in its own.
    name = b"xQQQQQQQQQQQQQevilinl"
    names = o.folder(f'package lib\n\n@JvmName("{name.decode()}")\ninline fun <reified T> make(): Any = object {{ override fun toString() = T::class.java.name }}\n')
    o.says("library", o.run("-module-name", "lib", "-cp", library, "-d", "out", *names), 0)
    file = o.dir / "out/lib/AKt.class"
    data = file.read_bytes()
    o.same("name in the library", name in data, True)
    file.write_bytes(data.replace(name, b"x/../../../../evilinl"))
    path = os.pathsep.join((str(o.dir / "out"), library))
    o.says("inline function with a bad name", o.run("-cp", path, "-d", "x/y/out", *o.folder("fun main() { println(lib.make<String>()) }\n")), 1, "isn't a valid JVM method name")
    stray("the inline function's", "x/y/out")


def order(o):
    """Errors are in the order of the absolute paths, compared as UTF-16, also if some paths are relative and the shell came through a link."""
    names = ["a.kt", "b.kt", "xZ.kt", "\U0001f600.kt", "\uff21.kt"] if sys.platform == "win32" else ["a.kt", "b.kt", "x\\a.kt", "xZ.kt", "\U0001f600.kt", "\uff21.kt"]
    o.folder()
    for name in names: (o.dir / name).write_text('private val wrong: Int = "s"\n')
    link = o.dir / "1/2/3/4/5/6/7/8/9/link"
    link.parent.mkdir(parents=True)
    link.symlink_to(o.root)
    given = [os.path.relpath(o.dir / name, o.root) if at % 2 else str(o.dir / name) for at, name in enumerate(names)]
    done = subprocess.run([o.compiler, "-no-jdk", "-d", str(o.dir / "out"), *given[::-1]], cwd=o.root, env={**os.environ, "PWD": str(link)}, capture_output=True, timeout=60)
    text = (done.stdout + done.stderr).decode()
    places = [text.find(f"{name}:1:") for name in names]
    o.same(f"order of the errors in {text}", (done.returncode, min(places) >= 0, places, text.count(".kt:1:")), (1, True, sorted(places), len(names)))


def files(o):
    o.folder()
    (o.dir / "a b.kt").write_text("fun main() {}\n")
    (o.dir / "arguments").write_text('-no-jdk\n-d "the out"\n"a b.kt"\n')
    o.says("arguments in a file", o.run("@arguments"), 0)
    o.same("class of a name with a space", (o.dir / "the out/A_bKt.class").is_file(), True)
    if sys.platform == "linux":
        # A name can have bytes that are not text.
        o.folder("class A\n", "val a = A()\n")
        folder, odd = os.fsencode(o.dir), b"\xff\xfe out"
        o.says("odd output folder", o.run("-no-jdk", "-d", odd, "a.kt"), 0)
        o.same("class in it", os.path.isfile(os.path.join(folder, odd, b"A.class")), True)
        for path in (["-cp", odd], ["--classpath", odd], [b"-cp=" + odd]):
            o.says(f"odd class path {path}", o.run("-no-jdk", *path, "-d", "out", "b.kt"), 0)


def server(o):
    """The answer to a mistake in the options, and the last one after a failure that isn't one of the program."""
    o.folder("fun f(): Int = 1\n", "val x: Int = \"s\"\n")
    (o.dir / "file").write_text("")
    start = ["-no-jdk", "-features", "-d"]
    requests = [[*start, "out", "a.kt"], [*start, "out", "a.kt"], [*start, "out", "b.kt"], ["-bogus"], [*start, "file/out", "a.kt"], [*start, "out", "a.kt"]]
    code, output = o.run("-serve", "-libraries", "0", stdin="".join(json.dumps(r) + "\n" for r in requests).encode())
    answers = [json.loads(line) for line in output.splitlines()]
    o.same("codes of the answers", (code, [(a["code"], a.get("exit", False)) for a in answers]), (0, [(0, False), (0, False), (1, False), (2, False), (1, True)]))
    for answer, part in zip(answers, ("", "", "b.kt\t1:12\terror\tINITIALIZER_TYPE_MISMATCH\t\ttype mismatch", "flag provided but not defined: -bogus", "not a directory")):
        o.same(f"answer with {part!r}", part in answer["out"] and bool(part) == bool(answer["out"]), True)
    o.same("class file after the failure", (o.dir / "out/AKt.class").is_file(), True)
    # A client waits for each answer before it writes the next request.
    with subprocess.Popen([o.compiler, "-serve"], cwd=o.dir, stdin=subprocess.PIPE, stdout=subprocess.PIPE) as serve:
        stop = threading.Timer(60, serve.kill)
        stop.start()
        for request in (b'["-bogus"]\n', b'["-module-name", null, "-bogus"]\n', b"null\n"):
            serve.stdin.write(request)
            serve.stdin.flush()
            o.same(f"answer to {request}", json.loads(serve.stdout.readline() or "{}").get("code"), 2)
        serve.stdin.close()
        o.same("end of the server", serve.wait(), 0)
        stop.cancel()
    o.says("server with other arguments", o.run("-serve", "a.kt"), 2, "usage: kc -serve [-libraries N]")
    o.says("server with an unknown option", o.run("-serve", "-x"), 2, "flag provided but not defined: -x\nUsage of kc -serve:\n")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--compiler", type=Path, help="check this one instead of the one that was built")
    args = parser.parse_args()
    work = workspace()
    if not args.compiler: verified_origin(work)
    library = str(Path(os.environ["KOTLIN_HOME"]) / "lib/kotlin-stdlib.jar")
    with tempfile.TemporaryDirectory(dir=work / "tmp") as tmp:
        o = Options(str((args.compiler or work / "bin" / COMPILER).resolve()), Path(tmp).resolve())
        options(o); releases(o); warnings(o); captures(o, library); recovered(o, library); copies(o, library); without_libraries(o); parts_of_a_library(o, library); modules(o, library); outside(o, library); order(o); files(o); server(o)
    for difference in o.wrong: print(difference)
    if o.wrong: sys.exit(f"{len(o.wrong)} checks of options failed")
    print(f"{o.checks} compiles did what their options say")


if __name__ == "__main__":
    main()
