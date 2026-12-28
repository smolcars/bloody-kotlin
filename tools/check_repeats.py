"""Compile a program many times and check that the classes are always the same: files are generated at the same time."""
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
# Inline members with an object, whose class both files write: the member's file its own, the other one the copy of the call.
MEMBERS = {
    "function": (["inline fun f(crossinline b: () -> Int): R = " + OBJECT % "n + b()"], "f { 1 }"),
    "suspend function": (["suspend inline fun f(crossinline b: () -> Int): R = " + OBJECT % "n + b()"], "f { 1 }"),
    "getter": (["inline val f: R get() = " + OBJECT % "n"], "f"),
    "reified getter": (["inline val <reified T> T.f: R get() = " + OBJECT % "n + T::class.java.name.length"], '"".f'),
    "default value alone": (["inline fun <reified T> f(t: T, r: R = " + OBJECT % "T::class.java.name.length" + "): R = r"], 'f("")'),
    "default value": (["inline fun <reified T> f(t: T, r: R = " + OBJECT % "T::class.java.name.length" + "): R = " + OBJECT % "r.go() + 1"], 'f("")'),
    "private default value": (["private inline fun <reified T> p(t: T, r: R = " + OBJECT % "T::class.java.name.length" + "): R = " + OBJECT % "r.go() + 1",
                               "internal inline fun <reified T> f(t: T) = p(t)"], 'f("")'),
}


def program(head, members, call):
    """The two files of a program: classes with the members, and a function that calls each a few times."""
    classes = "".join(head.replace("%N", str(i)) + " {\n" + "".join(f"    {member}\n" for member in members) + "}\n" for i in range(COUNT))
    calls = "".join(f"    with(C{i}({i})) {{ println({call}.go() + {call}.go() + {call}.go()) }}\n" for i in range(COUNT))
    kind = "suspend " if members[0].startswith("suspend") else ""
    return "package l\ninterface R { fun go(): Int }\n" + classes, f"package o\nimport l.*\n{kind}fun use() {{\n{calls}}}\n"


def compile_once(compiler, library, sources, out):
    done = subprocess.run([compiler, "-cp", library, "-d", str(out), *sources], capture_output=True, text=True, timeout=120)
    if done.returncode: sys.exit(f"the program did not compile:\n{done.stderr[:2000]}")
    written = {str(file.relative_to(out)): hashlib.sha256(file.read_bytes()).digest() for file in out.rglob("*") if file.is_file()}
    shutil.rmtree(out)
    return written


def varying(results):
    """The files that not all of the compiles wrote with the same content."""
    return sorted(name for name in set().union(*results) if any(result.get(name) != results[0].get(name) for result in results))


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
    with tempfile.TemporaryDirectory(dir=work / "tmp") as tmp, ThreadPoolExecutor(3) as pool:
        for head in CLASSES:
            for member, (members, call) in MEMBERS.items():
                name = f"{member} of a {head}"
                folder = Path(tmp) / name.replace(" ", "-")
                folder.mkdir()
                sources = [folder / "Lib.kt", folder / "Use.kt"]
                for path, text in zip(sources, program(CLASSES[head], members, call)): path.write_text(text)
                results = list(pool.map(lambda i: compile_once(compiler, library, map(str, sources), folder / str(i)), range(args.runs)))
                different = varying(results)
                if different: print(f"{name}: {len(different)} files vary, as {different[0]}")
                wrong += bool(different)
    if wrong: sys.exit(f"{wrong} programs do not always give the same classes")
    print(f"{len(CLASSES) * len(MEMBERS)} programs give the same classes in {args.runs} compiles")


if __name__ == "__main__":
    main()
