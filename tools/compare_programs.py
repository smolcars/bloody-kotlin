#!/usr/bin/env python3
"""Compile the programs in tests/fixtures/testdata with our compiler and see that it does what kotlinc does.

Each folder there has programs of one kind, and what kotlinc made of them (see gen_expected.sh):
  run           X.kt, or X/ with main.kt, prints X.out. If it runs without the standard library too, its name
                doesn't start with stdlib. The classes have to have line numbers, and no loop may start with
                values on the stack.
  errors        X.kt, or the module X/, has errors in the lines that end with `// ERROR text`, and in no others
  liberrors     the same for the module X/use, after X/lib and X/lib2. `// deps: names` leaves out the others
  lib           X/app prints X.out. Our compiler makes the library X/lib, and either of the two makes X/app
  klib          the other way round: kotlinc makes X/lib. It also makes X/use, which only sees our X/app
  javawarnings  X has `// WARNING NAME` where its Java classes, or those of the library, lead to a warning. They are
                given as sources and then compiled. tests/fixtures/checks/shadowed is one more of them
  javasrc       one program whose Java and Kotlin classes use each other prints javasrc.out
  plugins       the programs in PLUGIN_PROGRAMS need a compiler plugin and print X.out, or what they do when kotlinc
                compiles all of them. More sources of X may be in tests/fixtures/checks
  shapes        the class files of the programs in SHAPES have to be as kotlinc's in some ways. The differences that
                tests/fixtures/checks/shapes lists have to be there: `-` for what only kotlinc has, `+` for ours
A first line `// kotlinc: options` has options for the module, and `// friend` lets it see internal names.

The kind `lenient` compiles the files of errors and run once more, with other options than theirs. Most errors then follow
from another one, such as a missing class, and nothing says which are right, but the compiler may not break.
"""
import argparse
from collections import Counter
from collections.abc import Callable
from concurrent.futures import ThreadPoolExecutor
from dataclasses import dataclass
from functools import partial
from itertools import zip_longest
import os
from pathlib import Path
import re
import shutil
import tempfile
import traceback

from apps.artifacts import ROOT, verified_origin, workspace
from classfile import VARARGS, ClassFile, annotations, class_problems
from compare_cases import PLUGINS, CaseRuntime
from kotlin_tests import File, facade
import shapes

FIXTURES = ROOT / "tests/fixtures"
PROGRAMS, CHECKS = FIXTURES / "testdata", FIXTURES / "checks"
# Options that change which classes kotlinc writes, and not what they do. Ours has no such choice.
ONLY_JETBRAINS = ("-Xlambdas=class", "-Xsam-conversions=class")
# The warnings that the comments in javawarnings are complete for.
JAVA_WARNINGS = re.compile(r".*_BASED_ON_JAVA_ANNOTATIONS|UNNECESSARY_.*|WRONG_TYPE_FOR_JAVA_OVERRIDE|WHEN_SUBJECT_CAN_BE_NULL_IN_JAVA|"
                           r"REDUNDANT_ELSE_IN_WHEN|EXTENSION_SHADOWED_BY_MEMBER")
# What it says about options such as -XXLanguage, which some programs need.
ABOUT_OPTIONS = re.compile(r"^kc: warning: (ATTENTION!\n(.*\n)*?.*at your own risk!|.*)$", re.M)
# shortcut: in these programs a type of the missing JDK gets past the checker, and code generation refuses it. Let the checker
# report it when `-no-jdk` is used for more than tests.
LACK_TYPES = frozenset("""
    stdlibArrays stdlibBuilderInferenceObjectExpr stdlibBuilderResultLambda stdlibEnumEntriesPriority stdlibInnerClasses stdlibValueDelegation
    stdlibVarargRefNoExpected""".split())
# The folder and the options of each kind of lenient compile.
LENIENT = {"errors-library": ("errors",), "errors-no-jdk": ("errors", "-no-jdk"), "run-no-jdk": ("run", "-no-jdk"), "run-extra": ("run", "-Wextra")}
KINDS = ("run", "errors", "liberrors", "lib", "klib", "javawarnings", "javasrc", "plugins", "shapes", "lenient")
JAVAC, OURS, JETBRAINS = "javac", "ours", "jetbrains"


@dataclass(frozen=True)
class PluginProgram:
    """The modules of a program, each compiled against those before it, and the classes that run."""
    plugin: str
    modules: dict
    main: tuple
    options: tuple = ()
    # Whether its classes need the members that kotlinc's have.
    shapes: bool = False
    # Whether X.out has what it prints. Otherwise it has to print the same as when kotlinc compiles what ours does.
    recorded: bool = True
    # Classes that run too, and fail by themselves. Their output isn't recorded.
    checks: tuple = ()


# How a module is compiled that may not need the library that the app uses.
AGAINST_APP = "jetbrains against the app"
ANDROID = {"java": JAVAC, "lib": JETBRAINS, "app": OURS, "use": JETBRAINS}
PLUGIN_PROGRAMS = {
    "parcelize": PluginProgram("parcelize", {**ANDROID, "use": AGAINST_APP}, ("MainKt", "UseKt")),
    "compose": PluginProgram("compose", ANDROID, ("UseKt",), shapes=True, checks=("verify.CacheUseKt",)),
    "compose/nodefault": PluginProgram("compose", {"../java": JAVAC, "../lib": JETBRAINS, "lib": JETBRAINS, "app": OURS}, ("NodefaultKt",),
                                       ("-jvm-default=disable",), True, False),
    "serialization": PluginProgram("serialization", {"lib": JETBRAINS, "app": OURS, "use": JETBRAINS}, ("app.MainKt", "UseKt")),
    "metro": PluginProgram("metro", {"lib": JETBRAINS, "mid": OURS, "app": OURS}, ("app.MainKt",), ("-jvm-target", "17")),
    "metro-interop": PluginProgram("metro", {"lib": JETBRAINS, "app": OURS}, ("iapp.MainKt",),
                                   ("-jvm-target", "17", "-P", "plugin:dev.zacsweers.metro.compiler:interop-include-dagger-annotations=true")),
}


@dataclass(frozen=True)
class Diagnostic:
    file: str
    line: int
    column: int
    severity: str
    name: str
    text: str


@dataclass
class Compiled:
    ok: bool
    text: str
    found: list
    # What the compiler printed apart from errors and warnings in a file.
    other: list


def first_line(file, mark):
    """The words after `// mark` in the first line of a file, or None."""
    line = file.read_text().partition("\n")[0]
    return line.removeprefix(mark).split() if line.startswith(mark) else None


def options(file):
    return first_line(file, "// kotlinc: ") or []


def sources(folder, end=".kt"):
    return sorted(folder.rglob(f"*{end}"))


def marks(files, pattern):
    """What the comments say that match a pattern, by file and line."""
    return {(str(file), number): match[1] for file in files for number, line in enumerate(file.read_text().split("\n"), 1)
            if (match := re.search(pattern, line))}


@dataclass(frozen=True)
class Shape:
    """Programs in tests/fixtures that are compiled one by one, or a folder's together, and what is compared of their classes."""
    programs: str
    facts: Callable
    options: tuple = ()
    # Only the classes with such a name.
    only: str = ""
    # Whether what only one of the compilers writes doesn't matter.
    common: bool = False
    # The least number of facts, to notice when nothing is compared.
    least: int = 1
    # The name of the list of differences.
    known: str = ""
    # A folder with a library, which kotlinc compiles, or each compiler for itself.
    library: str = ""
    library_options: tuple = ()
    own_library: bool = False
    # The name and text of another source.
    more: tuple = ()


# A constant that is longer than a constant pool allows.
LONG_TEXT = 'package cc\n\nfun big(a: Int) = "' + "abcdefgh" * 9000 + "${a}" + "é" * 100 + '${a}"\n'
MODES = {mode: (f"-jvm-default={mode}",) for mode in ("disable", "enable", "no-compatibility")}
NUMBERS = ("-Xuse-inline-scopes-numbers",)
SUSPENDING = ("Suspend", "Sequences", "Coroutines")
SHAPES = {
    **{f"members/{mode}": Shape("testdata/members", shapes.members, options, least=2000) for mode, options in MODES.items()},
    "members/boxed": Shape("testdata/exposeboxedflag", shapes.members, ("-Xjvm-expose-boxed",), least=150),
    "members/module": Shape("checks/classes/module.kt", shapes.members, ("-module-name", "1é my-lib.b+ä$y_1"), least=6),
    "members/constants": Shape("testdata/constintrinsic", shapes.members, least=150),
    "members/lambdas": Shape("testdata/signatures/locals.kt", shapes.members, only=r"l/.*\$dflt.*\$1", least=50),
    **{f"signatures/{mode}": Shape("testdata/signatures", shapes.signatures, options, common=True, least=1000) for mode, options in MODES.items()},
    **{f"permitted/{target}": Shape("testdata/permitted", shapes.permitted, ("-jvm-target", target), least=40) for target in ("1.8", "11", "17", "28")},
    "inner_classes": Shape("testdata/innerclasses", shapes.inner_classes, common=True, least=60),
    "annotations/constants": Shape("testdata/constintrinsic", shapes.annotated, least=40),
    "annotations/local_classes": Shape("testdata/run/stdlibLocalClassAnnotations.kt", shapes.annotated, least=25),
    "annotations/java": Shape("testdata/run/stdlibJavaMetaAnnotations.kt", shapes.annotated, least=25),
    **{f"coroutines/{name}": Shape(f"testdata/run/stdlib{name}*.kt", shapes.coroutines, known="coroutines", least=0) for name in SUSPENDING},
    **{f"tails/{name}": Shape(f"testdata/run/stdlib{name}*.kt", shapes.tails, known="tails", least=0) for name in SUSPENDING},
    "tails/WrapContinuation": Shape("testdata/run/stdlibWrapContinuation.kt", shapes.tails, known="tails", least=25),
    "bridges/of_sources": Shape("testdata/bridgethrows", shapes.bridges, only="[^/]*", least=20),
    **{f"bridges/{name}": Shape("testdata/bridgethrows/app", shapes.bridges, only="[^/]*", least=20, library="testdata/bridgethrows/lib", own_library=own)
       for name, own in (("of_a_library", False), ("of_an_own_library", True))},
    "inlined": Shape("testdata/smap/*", shapes.inlined, least=35),
    "inlined/library": Shape("../cases/inline_functions_of_the_library.kt", shapes.inlined_functions, least=500),
    "inlined/numbered": Shape("checks/classes/scopes.kt", shapes.local_names, NUMBERS),
    **{f"inlined/numbered_{name}": Shape("checks/classes/numbered/app", shapes.local_names, NUMBERS, library="checks/classes/numbered/lib", library_options=options)
       for name, options in (("from_numbered", NUMBERS), ("from_others", ()))},
    **{f"switches/{target}": Shape("testdata/switch", shapes.switches, ("-jvm-target", target), common=True, least=150) for target in ("1.8", "17")},
    "switches/run": Shape("testdata/run/stdlibWhenSwitches.kt", shapes.switches, common=True, least=80),
    **{f"concatenation/{target}": Shape("testdata/concat", shapes.instructions(shapes.concatenation), ("-jvm-target", target), common=True, least=110,
                                        more=("big.kt", LONG_TEXT)) for target in ("1.8", "11", "17")},
    "comparisons": Shape("testdata/valueeq", shapes.instructions(shapes.comparison), common=True, least=120),
    **{f"loops/{name}": Shape(f"testdata/run/stdlib{name}Loops.kt", shapes.instructions(shapes.iteration), common=True, least=25, known="loops")
       for name in ("Indices", "Reversed", "Progression")},
    "casts": Shape("checks/classes/casts.kt", shapes.instructions(shapes.cast), least=4),
    "casts/of_supertypes": Shape("checks/classes/supertypes/app", shapes.instructions(shapes.cast), least=4, library="checks/classes/supertypes/lib"),
    "metadata": Shape("testdata/metadata", shapes.metadata, known="metadata", least=140),
    "metadata/suspend": Shape("testdata/run/stdlibSuspend.kt", shapes.metadata, only="StdlibSuspendKt", least=20),
    "metadata/common": Shape("testdata/metadata-common", shapes.metadata, ("-Xmulti-platform", "-Xcommon-sources=common.kt"), known="metadata", least=40),
    "companion": Shape("checks/classes/companion.kt", shapes.instructions(shapes.own_use), least=15),
}


class Checker:
    """Each method for a kind yields the names of its tests with what runs them in an empty folder and returns the problems."""

    def __init__(self, runtime):
        self.runtime = runtime
        # What came out of each lenient compile, by its kind.
        self.seen = {kind: Counter() for kind in LENIENT}
        # The differences found between classes, by the name of their list.
        self.differences = {}
        lib = Path(os.environ["KOTLIN_HOME"]) / "lib"
        self.stdlib, self.reflect, self.coroutines = (lib / name for name in
                                                      ("kotlin-stdlib.jar", "kotlin-reflect.jar", "kotlinx-coroutines-core-jvm.jar"))

    def compile(self, files, out, classpath, flags=()):
        flags = [flag for flag in flags if flag not in ONLY_JETBRAINS]
        code, text = self.runtime.compile_with_ours(["-features", *flags, *(["-cp", joined(classpath)] if classpath else []), "-d", out, *files])
        found, other = [], []
        for line in filter(None, ABOUT_OPTIONS.sub("", text).split("\n")):
            parts = line.split("\t", 5)
            if len(parts) == 6 and parts[2] in ("error", "warning"):
                found.append(Diagnostic(parts[0], *map(int, parts[1].split(":")), parts[2], parts[3], parts[5]))
            elif parts[-1] != "dropped":
                other.append(line)
        if code not in (0, 1) or (code == 0) != (not other and all(d.severity == "warning" for d in found)):
            raise ValueError(f"Our compiler ended with {code} after\n{text}")
        return Compiled(code == 0, text, found, other)

    def build(self, files, out, classpath, flags=()):
        """Compile a module that has no errors."""
        made = self.compile(files, out, classpath, flags)
        if not made.ok:
            raise ValueError(f"Our compiler refused {files[0]}\n{made.text}")

    def build_with_jetbrains(self, files, out, classpath, flags=(), plugin=None):
        # Its default, where the cases have Java 17.
        target = [] if "-jvm-target" in flags else ["-jvm-target", "1.8"]
        code, text = self.runtime.compile_jetbrains(plugin, files, ROOT if files[0].is_relative_to(ROOT) else files[0].parent, joined(classpath), out, extra=["-nowarn", *target, *flags])
        if code:
            raise ValueError(f"kotlinc or javac refused {files[0]}\n{text}")

    def javac(self, files, out, classpath):
        out.mkdir(exist_ok=True)
        code, text = self.runtime.compile_java(files, joined(classpath), out)
        if code:
            raise ValueError(f"javac refused {files[0]}\n{text}")

    def printed(self, main, classpath):
        code, text = self.runtime.run_java(joined(classpath), main)
        if code:
            raise ValueError(f"{main} ended with {code}\n{text}")
        return text

    def run_tests(self, root):
        for path in entries(root, ".kt", ".out"):
            out = path.with_name(path.stem + ".out")
            yield path.stem + "/stdlib", partial(self.run, path, out, True, [])
            if not path.name.startswith("stdlib"):
                yield path.stem, partial(self.run, path, out, False, [])
            newer = path.with_name(path.stem + ".jvm17.out")
            if newer.exists():
                yield path.stem + "/jvm17", partial(self.run, path, newer, True, ["-jvm-target", "17"])

    def run(self, path, out, with_library, more, work):
        files, main = ([path], path) if path.suffix else (sources(path), path / "main.kt")
        classpath = [self.stdlib] if with_library else []
        for start, jar in (("stdlibReflect", self.reflect), ("stdlibCoroutines", self.coroutines)):
            if path.name.startswith(start):
                classpath.append(jar)
        self.build(files, work / "classes", classpath, [*located(options(main), path.parent), *more])
        problems = [p for file in sources(work, ".class") for p in class_problems(file.read_bytes())]
        return problems + compare_output(self.printed(facade(File(main.name, main.read_text())), [work / "classes", *classpath]), out.read_text())

    def errors_tests(self, root):
        for path in entries(root, ".kt"):
            yield path.stem, partial(self.errors, path)

    def errors(self, path, work):
        files = [path] if path.suffix else [*sorted(path.glob("*.kt")), *sorted(path.glob("*.java"))]
        return compare_errors(files, self.compile(files, work, [self.stdlib] if path.name.startswith("stdlib") else [], options(files[0])))

    def liberrors_tests(self, root):
        for path in entries(root):
            yield path.name, partial(self.library_errors, path)

    def library_errors(self, path, work):
        libraries = [name for name in ("lib", "lib2") if name == "lib" or (path / name).exists()]
        for name in (*libraries, "use"):
            files, java = sorted((path / name).glob("*.kt")), sorted((path / name).glob("*.java"))
            needs = first_line(files[0], "// deps: ")
            if needs is None:
                needs = libraries if name == "use" else []
            classpath, flags = [self.stdlib, *(work / other for other in needs)], options(files[0])
            if name == "use":
                return compare_errors(files, self.compile(files, work / name, classpath, flags))
            self.build([*files, *java], work / name, classpath, ["-module-name", name, *flags])
            if java:
                self.javac(java, work / name, classpath)

    def lib_tests(self, root):
        for path in entries(root, ".out"):
            yield path.name + "/ours", partial(self.library, path, self.build)
            yield path.name + "/jetbrains", partial(self.library, path, self.build_with_jetbrains)
        yield "without_a_supertype", self.library_without_a_supertype

    def library_without_a_supertype(self, work):
        """The program runs with another version of the library, in which some classes don't have the supertype that it knows."""
        base, folder = [self.stdlib], CHECKS / "classes/supertypes"
        for name in ("lib", "other"):
            self.build_with_jetbrains(sources(folder / name), work / name, base, ["-module-name", "lib"])
        self.build(sources(folder / "app"), work / "app", [*base, work / "lib"])
        return compare_output("".join(self.printed("AppKt", [work / "app", work / name, *base]) for name in ("lib", "other")), "false\ntrue\n")

    def library(self, path, build, work):
        files, base = sources(path / "lib"), [self.stdlib, *([self.coroutines] if path.name == "coroutines" else [])]
        self.build(files, work / "lib", base, ["-module-name", "lib", *options(files[0])])
        build(sources(path / "app"), work / "app", [*base, work / "lib"], options(path / "app/main.kt"))
        return compare_output(self.printed("MainKt", [work / "app", work / "lib", *base]), path.with_name(path.name + ".out").read_text())

    def klib_tests(self, root):
        for path in entries(root, ".out"):
            yield path.name, partial(self.jetbrains_library, path)

    def jetbrains_library(self, path, work):
        files, app = sources(path / "lib"), sources(path / "app")
        flags = options(files[0])
        base = [self.stdlib, work / "lib"]
        self.build_with_jetbrains([*files, *sources(path / "lib", ".java")], work / "lib", [self.stdlib], ["-module-name", "lib", *flags])
        friend = ["-friend-paths", work / "lib"] if app[0].read_text().startswith("// friend\n") else []
        self.build(app, work / "app", base, [*flags, *friend])
        got = self.printed("MainKt", [work / "app", *base])
        if (path / "use").exists():
            self.build_with_jetbrains(sources(path / "use"), work / "use", [self.stdlib, work / "app"])
            got += self.printed("UseKt", [work / "use", work / "app", *base])
        return compare_output(got, path.with_name(path.name + ".out").read_text())

    def javawarnings_tests(self, root):
        for path in [*entries(root), CHECKS / "shadowed"]:
            if path.name != "jsr305":
                java = [*sources(path, ".java"), *sources(root / "jsr305", ".java")]
                yield path.name + "/sources", partial(self.java_warnings, path, java, False)
                yield path.name + "/classes", partial(self.java_warnings, path, java, True)

    def java_warnings(self, path, java, compiled, work):
        files, classpath = sources(path), [self.stdlib]
        if compiled:
            self.javac(java, work / "java", [])
            classpath.append(work / "java")
        made = self.compile(files if compiled else [*files, *java], work / "classes", classpath, options(files[0]))
        want = {(*at, name) for at, name in marks(files, r"// WARNING ([A-Z_]+)$").items()}
        found = Counter((d.file, d.line, d.column, d.name) for d in made.found if d.severity == "warning" and JAVA_WARNINGS.fullmatch(d.name))
        got = {(file, line, name) for file, line, _, name in found}
        problems = [f"{Path(file).name}:{line} {'lacks' if (file, line, name) in want else 'has'} {name}" for file, line, name in sorted(want ^ got)]
        problems += [f"{Path(file).name}:{line}:{column} has {name} {count} times" for (file, line, column, name), count in found.items() if count > 1]
        if marks(files, r"// ERROR (.+)$"):
            return problems + compare_errors(files, made)
        return problems + ([] if made.ok else [f"It has errors\n{made.text}"])

    def javasrc_tests(self, root):
        yield "sources", partial(self.java_sources, root)

    def java_sources(self, root, work):
        java = sources(root, ".java")
        self.build([*sources(root), *java], work / "classes", [self.stdlib])
        self.javac(java, work / "classes", [self.stdlib])
        return compare_output(self.printed("MainKt", [work / "classes", self.stdlib]), root.with_name("javasrc.out").read_text())

    def plugins_tests(self, root):
        for name, program in PLUGIN_PROGRAMS.items():
            yield name, partial(self.plugin_program, name, program)
        yield "parcelize/compose", self.parcelize_beside_compose
        yield "compose/keys", self.compose_keys

    def plugin_program(self, name, program, work):
        libraries = PLUGINS[program.plugin][0]
        jars = os.environ[libraries].split(os.pathsep) if libraries else [self.stdlib.parent / "parcelize-runtime.jar"]
        jars += os.environ["KC_METRO_INTEROP_CP"].split(os.pathsep) if name == "metro-interop" else []
        base, problems, expected = [self.stdlib, *jars], [], (PROGRAMS / name).with_name(Path(name).name + ".out")
        # For those that our compiler makes, what kotlinc makes, if something is compared with that.
        ours, reference = [], []
        for module, who in program.modules.items():
            folder = PROGRAMS / name / module
            files, java = ([file for root in (folder, CHECKS / name / module) for file in sources(root, end)] for end in (".kt", ".java"))
            out = work / f"{folder.resolve().parent.name}-{folder.name}"
            if who == JAVAC:
                self.javac(java, out, base)
                # Before the jars: a server reads those without the folders after them, as jars don't need a project's classes.
                base.insert(0, out)
                continue
            if who != OURS:
                self.build_with_jetbrains([*files, *java], out, [*base, *(ours[:1] if who == AGAINST_APP else ours)], ["-module-name", module.strip("./"), *program.options], program.plugin)
            else:
                flags = ["-module-name", f"{program.plugin}-{module}", *program.options]
                self.build([*files, *java], out, [*base, *ours], [f"-{program.plugin}", *flags])
                if java:
                    self.javac(java, out, [*base, *ours])
                if program.shapes or not program.recorded:
                    self.build_with_jetbrains([*files, *java], work / "reference", [*base, *ours], flags, program.plugin)
                    reference = [work / "reference", *ours]
                if program.shapes:
                    problems += compare_shapes(out, work / "reference")
            ours.insert(0, out)
        for main in program.checks:
            self.printed(main, [*ours, *base])
        got = "".join(self.printed(main, [*ours, *base]) for main in program.main)
        if program.recorded:
            return problems + compare_output(got, expected.read_text())
        return problems + compare_output(got, "".join(self.printed(main, [*reference, *base]) for main in program.main))

    def parcelize_beside_compose(self, work):
        """Parcelize's plugin runs after Compose's, so a CREATOR has no $stable field."""
        lib, file = self.stdlib.parent, CHECKS / "parcelize_beside_compose.kt"
        self.javac(sources(PROGRAMS / "parcelize/java", ".java"), work / "java", [])
        classpath = [self.stdlib, lib / "parcelize-runtime.jar", work / "java", *os.environ["KC_COMPOSE_CP"].split(os.pathsep)]
        self.build_with_jetbrains([file], work / "reference", classpath, [f"-Xplugin={lib / 'parcelize-compiler.jar'}"], "compose")
        self.build([file], work / "ours", classpath, ["-compose", "-parcelize"])
        return compare_shapes(work / "ours", work / "reference")

    def compose_keys(self, work):
        """With an option, Compose's plugin says where each composable function is and which key its group has."""
        files, classpath = sources(CHECKS / "compose_keys"), [self.stdlib, *os.environ["KC_COMPOSE_CP"].split(os.pathsep)]
        flags = ["-P", "plugin:androidx.compose.compiler.plugins.kotlin:generateFunctionKeyMetaAnnotations=true"]
        self.build_with_jetbrains(files, work / "reference", classpath, flags, "compose")
        self.build(files, work / "ours", classpath, ["-compose", *flags])
        return compare_function_keys(function_keys(work / "ours"), function_keys(work / "reference"), [file.read_text() for file in files])

    def lenient_tests(self, root):
        for kind, (folder, *flags) in LENIENT.items():
            for file in sorted((root.parent / folder).glob("*.kt")):
                yield f"{kind}/{file.stem}", partial(self.lenient, kind, file, flags)

    def lenient(self, kind, file, flags, work):
        made = self.compile([file], work, [self.stdlib], flags)
        self.seen[kind].update({"compiled": made.ok, "refused": not made.ok, "has unreachable code": any((d.severity, d.name) == ("warning", "UNREACHABLE_CODE") for d in made.found)})
        return [f"The compiler broke: {line}" for line in made.other
                if not ("-no-jdk" in flags and file.stem in LACK_TYPES and "code generation failed: no descriptor for type <error>" in line)]

    def shapes_tests(self, root):
        for name, shape in SHAPES.items():
            files, several = sorted(FIXTURES.glob(shape.programs)), "*" in shape.programs
            if not files or not several and len(files) > 1:
                # So it is when an older compiler is recorded with the programs of its time.
                yield name, lambda work, shape=shape: [f"{shape.programs} names no program"]
                continue
            for path in files:
                yield f"{name}/{path.stem}" if several else name, partial(self.shape, shape, path, shape.known or name)

    def shape(self, shape, path, known, work):
        files = [path] if path.suffix else [file for end in (".kt", ".java") for file in sources(path, end)]
        flags, base, compilers = located([*options(files[0]), *shape.options], path), [self.stdlib, self.coroutines], {OURS: self.build, JETBRAINS: self.build_with_jetbrains}
        if shape.more:
            (work / "sources").mkdir()
            files = [Path(shutil.copy(file, work / "sources")) for file in files] + [work / "sources" / shape.more[0]]
            files[-1].write_text(shape.more[1])
        for who, build in compilers.items():
            classpath = base
            if shape.library:
                other = compilers[who if shape.own_library else JETBRAINS]
                other(sources(FIXTURES / shape.library), work / f"library-{who}", base, ["-module-name", "library", *shape.library_options])
                classpath = [work / f"library-{who}", *base]
            build(files, work / who, classpath, flags)
        ours, reference = ([fact for file in sources(work / who, ".class") for of in [ClassFile(file.read_bytes())] if re.fullmatch(shape.only or ".*", of.name)
                            for fact in shape.facts(of)] for who in (OURS, JETBRAINS))
        if shape.common:
            both = {key for key, _ in ours} & {key for key, _ in reference}
            ours, reference = ([fact for fact in facts if fact[0] in both] for facts in (ours, reference))
        differences = {*(f"+ {key} {value}" for key, value in ours if (key, value) not in reference),
                       *(f"- {key} {value}" for key, value in reference if (key, value) not in ours)}
        self.differences.setdefault(known, set()).update(differences)
        return [*sorted(differences - known_differences(known)), *([f"only {len(reference)} facts"] if len(reference) < shape.least else [])]

    def shape_problems(self, names):
        """Differences that are gone, and lists that nothing uses. Only looks at the lists of which all programs ran."""
        lists = [] if names else [path.relative_to(CHECKS / "shapes").as_posix().removesuffix(".txt") for path in sources(CHECKS / "shapes", ".txt")]
        return [*(f"No shape uses the list shapes/{name}.txt" for name in lists if name not in self.differences), *(f"shapes/{known} doesn't have the known difference {line}" for known, found in self.differences.items()
                if not names or any(f"shapes/{known}/".startswith(name) for name in names)
                for line in sorted(known_differences(known) - found))]

    def lenient_problems(self, names):
        """The options have to make a difference, or these compiles are no test. Only looks at those of which all ran."""
        return [f"lenient/{kind}: no program {what}" for kind, seen in self.seen.items()
                if not names or any(f"lenient/{kind}/".startswith(name) for name in names)
                for what in ("compiled", "refused", *(["has unreachable code"] if "-Wextra" in LENIENT[kind] else [])) if not seen[what]]


def located(flags, folder):
    """The options, in which the paths of common sources start at a folder."""
    return ["-Xcommon-sources=" + ",".join(str(folder / name) for name in flag.partition("=")[2].split(",")) if flag.startswith("-Xcommon-sources=") else flag
            for flag in flags]


def known_differences(name):
    path = CHECKS / f"shapes/{name}.txt"
    return {line for line in path.read_text().split("\n") if line and not line.startswith("#")} if path.exists() else set()


def joined(classpath):
    return os.pathsep.join(map(str, classpath))


def compose_shape(data):
    """The members of a class as Compose's plugin leaves them, sorted, and what it says about its stability."""
    of, shape = ClassFile(data), []
    # The keys in the names of these lambdas are ours to choose.
    singletons = of.name.partition("/ComposableSingletons$")[1]
    for member in (*of.fields, *of.methods):
        # Our compiler inlines $values of an enum.
        if "$lambda$" in member.name or member.name in ("<clinit>", "$values"):
            continue
        name = re.sub(r"ambda\$-?\d+(\$\d+)?", "ambda$K", member.name) if singletons else member.name
        shape.append(" ".join([name, member.descriptor, *(f"{kind} {mark}" for kind in ("Visible", "Invisible") for mark in ("Composable", "internal/FunctionKeyMeta")
                                                          for name, _ in annotations(member.attributes, member.pool, (kind,)) if name == f"Landroidx/compose/runtime/{mark};"),
                               *(["varargs"] if member in of.methods and member.access & VARARGS else []), *([str(member.signature)] if singletons else [])]))
    stable = dict(of.annotations).get("Landroidx/compose/runtime/internal/StabilityInferred;")
    return sorted([*shape, f"stability {stable}", f"$stable = {of.value('$stable')}"])


def compare_shapes(ours, reference):
    """Compare all top-level classes and the DefaultImpls and CREATORs in them. We may have a ComposableSingletons class only if kotlinc has it."""
    names = [{str(file.relative_to(root)) for file in sources(root, ".class")} for root in (ours, reference)]
    singletons = {name for name in names[0] if "ComposableSingletons$" in name}
    problems = [f"kotlinc has no {name}" for name in sorted(singletons - names[1])]
    for name in sorted(names[1]):
        if ("$" in re.sub(r"\$(Creator|DefaultImpls)\b", "", name) and "ComposableSingletons$" not in name) or "$$inlined$" in name:
            continue
        if name not in names[0]:
            problems.append(f"{name} is missing")
            continue
        got, want = (compose_shape((root / name).read_bytes()) for root in (ours, reference))
        if got != want:
            problems.append(f"{name} has {sorted(set(got) - set(want))} instead of {sorted(set(want) - set(got))}")
    return problems


def function_keys(root):
    """How many methods with a FunctionKeyMeta have a name, a place in the source and the number of groups to restart. Their key is that of these groups."""
    found = Counter()
    for of in (ClassFile(file.read_bytes()) for file in sources(root, ".class")):
        for method in of.methods:
            for kind, meta in annotations(method.attributes, method.pool, ("Visible",)):
                if kind != "Landroidx/compose/runtime/internal/FunctionKeyMeta;":
                    continue
                name = f"{of.name}.{method.name}"
                if meta.keys() != {"key", "startOffset", "endOffset"} or meta["key"] == (bytes(4),):
                    raise ValueError(f"{name} has {meta}")
                # The instruction before each invokeinterface of it is an ldc or ldc_w of the key.
                groups, before = 0, None
                for at, op, _ in method.code.instructions() if method.code else ():
                    constant = method.code.constant(at, op)
                    if op == 185 and method.pool[method.pool[method.pool[constant][1]][0]] == "startRestartGroup":
                        groups += 1
                        if before != meta["key"]:
                            raise ValueError(f"{name} has another key than its group")
                    before = method.pool[constant] if op in (18, 19) else None
                # The key itself is in the name of some lambdas.
                found[(re.sub(r"(_get_)?lambda_+[0-9]+_?", "lambda", name),
                       *(int.from_bytes(meta[end][0], "big") for end in ("startOffset", "endOffset")), groups)] += 1
    return found


def compare_function_keys(ours, reference, texts):
    """Ours may start more groups to restart, as in an object of an inline function, but not fewer."""
    places = lambda keys: {key[:3]: [(many, groups) for (*place, groups), many in keys.items() if tuple(place) == key[:3]] for key in keys}
    ours, reference = places(ours), places(reference)
    problems = [f"{place} has {ours.get(place)} methods and groups instead of {want}" for place, want in reference.items()
                if place not in ours or any(a[0] != b[0] or a[1] < b[1] for a, b in zip_longest(ours[place], want, fillvalue=(0, 0)))]
    # We have more of them, for lambdas in code that kotlinc copies without. Offsets are in units of UTF-16.
    empty = "{ }".encode("utf-16-le")
    lambdas = {(i // 2, i // 2 + 3) for text in texts for data in [text.encode("utf-16-le")] for i in range(0, len(data), 2) if data.startswith(empty, i)}
    return problems + [f"{place} isn't the place of a lambda" for place in ours if place not in reference and not ("$lambda$" in place[0] and place[1:] in lambdas)]


def compare_output(got, want):
    if got == want:
        return []
    lines = [(i, w, g) for i, (w, g) in enumerate(zip_longest(want.split("\n"), got.split("\n")), 1) if w != g]
    return [f"line {i} is {g!r} instead of {w!r}" for i, w, g in lines[:5]]


def compare_errors(files, made):
    want = marks(files, r"// ERROR (.+)$")
    errors = [d for d in made.found if d.severity == "error"]
    problems = [f"The compiler broke: {line}" for line in made.other]
    if made.ok:
        problems.append("It accepts invalid code")
    for (file, line), text in want.items():
        here = [d.text for d in errors if (d.file, d.line) == (file, line)]
        if not any(text in message for message in here):
            problems.append(f"{Path(file).name}:{line} should have the error {text!r} and has {here}")
    return problems + [f"{Path(d.file).name}:{d.line} has the error {d.text!r}" for d in errors if (d.file, d.line) not in want]


def entries(root, *files):
    """The programs in a folder: its folders and, if named, its .kt files. Nothing else may be there but the outputs, if named."""
    found = []
    for path in sorted(root.iterdir()):
        if path.is_dir() or path.suffix == ".kt" and ".kt" in files:
            found.append(path)
        elif path.suffix not in files:
            raise ValueError(f"No test uses {path}")
    outputs = {path.name.removesuffix(".jvm17.out").removesuffix(".out") for path in root.glob("*.out")}
    names = {path.stem for path in found}
    if not found or len(names) != len(found) or ".out" in files and outputs != names:
        raise ValueError(f"The programs in {root} need names and outputs of their own")
    return found


def attempt(test, work):
    work.mkdir(parents=True)
    try:
        return test(work)
    except ValueError as error:
        return [str(error)]
    except Exception:
        return [traceback.format_exc()]
    finally:
        shutil.rmtree(work)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("names", nargs="*", help="Only the tests whose names start so, as run/strings or klib")
    parser.add_argument("--compiler", type=Path, help="Another build of our compiler")
    parser.add_argument("--no-cache", action="store_true", help="Run kotlinc again without reading or writing its cache")
    parser.add_argument("-j", "--jobs", type=int, default=4, help="How many run at a time (default: 4)")
    args = parser.parse_args()
    if args.jobs < 1:
        parser.error("--jobs must be at least 1")
    binary = args.compiler
    if binary is None:
        binary = workspace() / "bin/bloody-kotlin"
        verified_origin(workspace())
    with CaseRuntime(args.jobs, not args.no_cache, binary, assertions=True) as runtime, tempfile.TemporaryDirectory(dir=os.environ["TMPDIR"]) as scratch:
        checker = Checker(runtime)
        tests = {f"{kind}/{name}": test for kind in KINDS for name, test in getattr(checker, f"{kind}_tests")(PROGRAMS / kind)
                 if not args.names or f"{kind}/{name}".startswith(tuple(args.names))}
        if not tests:
            parser.error("No test has such a name")
        wrong, right = [], Counter()
        with ThreadPoolExecutor(args.jobs) as pool:
            for name, problems in zip(tests, pool.map(attempt, tests.values(), (Path(scratch) / name.replace("/", ".") for name in tests))):
                if problems:
                    wrong.append(name)
                    print(f"FAIL {name}", *(p[:1500] for p in problems[:10]), sep="\n  ", flush=True)
                else:
                    right[name.partition("/")[0]] += 1
        problems = checker.lenient_problems(args.names) + checker.shape_problems(args.names)
        wrong += problems
        print(*problems, sep="\n", end="\n" if problems else "")
    print(", ".join(f"{count} of {kind}" for kind, count in right.items()))
    print(f"{len(tests) - len(set(wrong) & set(tests))} of {len(tests)} programs are right")
    raise SystemExit(bool(wrong))


if __name__ == "__main__":
    main()
