"""Check that the classes of a program are always the same.

Files are generated at the same time, so it compiles programs many times. Classes of libraries are loaded when something asks for them,
so it also compiles one where only the code generator does, alone and with another file that loads the class before.
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import hashlib
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile

from apps.artifacts import COMPILER, verified_origin, workspace

COUNT = 40
CLASSES = {"class": "class C%N(val n: Int)", "value class": "@JvmInline value class C%N(val n: Int)"}
OBJECT = "object : R { override fun go() = %s }"
HEAD = """package l
interface R { fun go(): Int }
suspend fun pause() = 1
inline fun made(crossinline b: suspend () -> Int): suspend () -> Int = { b() }
"""
# Inline members with an object, whose class both files write: the member's file its own, the other one the copy of the call.
MEMBERS = {
    "function": (["inline fun f(crossinline b: () -> Int): R = " + OBJECT % "n + b()"], "f { 1 }.go()"),
    "suspend function": (["suspend inline fun f(crossinline b: () -> Int): R = " + OBJECT % "n + b()"], "f { 1 }.go()"),
    "reified getter": (["inline val <reified T> T.f: R get() = " + OBJECT % "n + T::class.java.name.length"], '"".f.go()'),
    "default value alone": (["inline fun <reified T> f(t: T, r: R = " + OBJECT % "T::class.java.name.length" + "): R = r"], 'f("").go()'),
    "default value": (["inline fun <reified T> f(t: T, r: R = " + OBJECT % "T::class.java.name.length" + "): R = " + OBJECT % "r.go() + 1"], 'f("").go()'),
    "default value with a local function": (["inline fun <reified T> f(t: T, r: R = run {\n        @Suppress(\"NOT_YET_SUPPORTED_IN_INLINE\")\n        fun mk(): R = " + OBJECT % "n + T::class.java.name.length"
                                            + "\n        mk()\n    }): R = r"], 'f("").go()'),
    # With many, as only one leaves too little time for another file to come in between.
    "private default values": (["private inline fun <reified T> p(t: T, " + ", ".join(f"r{i}: R = " + OBJECT % f"T::class.java.name.length + {i}" for i in range(12)) + "): R = " + OBJECT % "r0.go() + r11.go()",
                               "internal inline fun <reified T> f(t: T) = p(t)"], 'f("").go()'),
    "local function": (["inline fun <reified T> f(t: T): R = object : R {\n        val k = 1\n        override fun go(): Int {\n            fun h() = k + n + T::class.java.name.length\n"
                        "            return object : R { override fun go() = h() }.go()\n        }\n    }"], 'f("").go()'),
    "lambda passed on": (["suspend inline fun f(): suspend () -> Int = made { pause() + n }"], "f()"),
}

# The class of `c`, KClass, is one that only the class file of the annotation names.
ANNOTATION = """package p;
@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME) public @interface Marked { Class<?> c() default String.class; }
"""
CREATES = "fun main() = println(p.Marked().hashCode())\n"
NAMES = "fun other(c: kotlin.reflect.KClass<*>) = c\n"


def program(head, members, call):
    """The two files of a program: classes with the members, and functions that call each a few times."""
    classes = "".join(head.replace("%N", str(i)) + " {\n" + "".join(f"    {member}\n" for member in members) + "}\n" for i in range(COUNT))
    kind = "suspend " if members[0].startswith("suspend") else ""
    calls = "".join(f"{kind}fun use{i}() {{ with(C{i}({i})) {{ println({call}); println({call}); println({call}) }} }}\n" for i in range(COUNT))
    return HEAD + classes, "package o\nimport l.*\n" + calls


def compile_once(name, compiler, library, sources, out, runs=None):
    """The hashes of the files that a compile writes, after `java` ran the class `runs`, if given."""
    done = subprocess.run([compiler, "-cp", library, "-d", str(out), *sources], capture_output=True, text=True, timeout=120)
    if done.returncode: sys.exit(f"{name} did not compile:\n{done.stderr[:2000]}")
    if runs:
        done = subprocess.run(["java", "-cp", os.pathsep.join([str(out), library]), runs], capture_output=True, text=True, timeout=120)
        if done.returncode: sys.exit(f"{name} fails:\n{done.stderr[:2000]}")
    written = {str(file.relative_to(out)): hashlib.sha256(file.read_bytes()).digest() for file in out.rglob("*") if file.is_file()}
    shutil.rmtree(out)
    return written


def varying(results):
    """The files that not all of the compiles wrote with the same content."""
    return sorted(name for name in set().union(*results) if any(result.get(name) != results[0].get(name) for result in results))


def check_loading(compiler, library, folder):
    """Whether the class of a new annotation is the same where nothing has loaded KClass before the code generator."""
    java, creates, names = folder / "Marked.java", folder / "Main.kt", folder / "Names.kt"
    for path, text in ((java, ANNOTATION), (creates, CREATES), (names, NAMES)): path.write_text(text)
    subprocess.run(["javac", "-d", str(folder / "lib"), str(java)], check=True, timeout=120)
    path = os.pathsep.join([library, str(folder / "lib")])
    name = "a new annotation of a library"
    alone, loaded = (compile_once(name, compiler, path, map(str, sources), folder / "out", "MainKt") for sources in ([creates], [creates, names]))
    different = [file for file in alone if file.startswith("MainKt") and alone[file] != loaded.get(file)]
    if different: print(f"{name}: another file changes {different[0]}")
    return not different


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--compiler", type=Path, help="check this one instead of the one that was built")
    parser.add_argument("--runs", type=int, default=10)
    args = parser.parse_args()
    work = workspace()
    if not args.compiler: verified_origin(work)
    compiler = str((args.compiler or work / "bin" / COMPILER).resolve())
    library = str(Path(os.environ["KOTLIN_HOME"]) / "lib/kotlin-stdlib.jar")
    wrong = 0
    (work / "tmp").mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(dir=work / "tmp") as tmp, ThreadPoolExecutor(3) as pool:
        for head in CLASSES:
            for member, (members, call) in MEMBERS.items():
                name = f"{member} of a {head}"
                folder = Path(tmp) / name.replace(" ", "-")
                folder.mkdir()
                sources = [folder / "Lib.kt", folder / "Use.kt"]
                for path, text in zip(sources, program(CLASSES[head], members, call)): path.write_text(text)
                results = list(pool.map(lambda i: compile_once(name, compiler, library, map(str, sources), folder / str(i)), range(args.runs)))
                different = varying(results)
                if different: print(f"{name}: {len(different)} files vary, as {different[0]}")
                wrong += bool(different)
        folder = Path(tmp) / "loading"
        folder.mkdir()
        wrong += not check_loading(compiler, library, folder)
    if wrong: sys.exit(f"{wrong} programs do not always give the same classes")
    print(f"{len(CLASSES) * len(MEMBERS)} programs give the same classes in {args.runs} compiles, and one with and without another file")


if __name__ == "__main__":
    main()
