import json
import os
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch
import zipfile

import kotlin_suites
from kotlin_suites import JavacFailed, Suite, minimal_module, string, write_minimal_library, write_reports
from kotlin_tests import Mark, Test, facade, with_calls_of_members, without_markup

FEATURES = {"UnnamedLocalVariables": True, "NestedTypeAliases": True, "ContractSyntaxV2": False, "MultiPlatformProjects": False, "RichErrors": False,
            "ExplicitContextArguments": False, "ContextSensitiveResolutionUsingExpectedType": False}
SEVERITY = {"UNRESOLVED_REFERENCE": "error", "TYPE_MISMATCH": "error", "UNUSED_VARIABLE": "warning", "DEPRECATION": "warning"}

# Stands in for the compiler. It says what the source asks for, and leaves after each answer, as one does whose memory is large.
COMPILER = r'''
import json, os, subprocess, sys
stay, end = False, 0
for line in sys.stdin:
    args = json.loads(line)
    with open(os.environ["SEEN"], "a") as seen:
        seen.write(json.dumps([os.getpid(), args]) + "\n")
    said, code = "", 0
    for file in args:
        if file.endswith(".kt"):
            for n, text in enumerate(open(file), 1):
                if "// say " in text:
                    kind, name, message = text.split("// say ")[1].strip().split(" ", 2)
                    said += f"{file}\t{n}:1\t{kind}\t{name.strip('-')}\t\t{message}\n"
                    code = code or int(kind == "error")
                if "// print " in text:
                    said, code = said + text.split("// print ")[1], 1
                if "// die" in text:
                    sys.exit("out of memory")
                if "// sleep" in text:
                    # The child keeps the output open when its parent is gone.
                    subprocess.run(["sleep", "60"])
                if "// code " in text:
                    code = int(text.split("// code ")[1])
                stay, end = stay or "// stay" in text, end or 3 * ("// end badly" in text)
    print(json.dumps(dict(code=code, out=said, exit=not stay)), flush=True)
    if not stay:
        break
sys.exit(end)
'''


def read(source, path="tests/a.kt", root="diagnostics/", crashes=False):
    return Test(root, path, source, FEATURES, crashes)


class Reading(unittest.TestCase):
    def test_files_and_modules(self):
        test = read("// WITH_STDLIB\n// MODULE: lib\n// FILE: c.kt\nclass A\n// FILE: B.java\nclass B {}\n// MODULE: app(lib)(friend)(common)\n// JVM_TARGET: 11\nval x = 1\n")
        lib, main = test.modules
        self.assertEqual([(f.name, f.text) for f in lib.files], [("c.kt", "class A\n"), ("B.java", "class B {}\n")])
        # A file without a name in a module gets the module's.
        self.assertEqual([(f.name, f.text) for f in main.files], [("module_app_a.kt", "// JVM_TARGET: 11\nval x = 1\n")])
        self.assertEqual((main.deps, main.friends, main.refines), (["lib"], ["friend"], ["common"]))
        self.assertTrue(test.has("WITH_STDLIB"))
        self.assertEqual([test.of_module(m, "JVM_TARGET") for m in test.modules], ["", "11"])

    def test_code_before_the_first_file_belongs_to_it(self):
        test = read("// RUN_PIPELINE_TILL: CODEGEN\nimport java.util.*;\n// FILE: A.java\nclass A {}\n// FILE: b.kt\nval b = 1")
        self.assertEqual([(f.name, f.text) for f in test.files],
                         [("A.java", "// RUN_PIPELINE_TILL: CODEGEN\nimport java.util.*;\n\nclass A {}\n"), ("b.kt", "val b = 1")])
        self.assertEqual([f.name for f in read("// only a comment\n\n// FILE: b.kt\nval b = 1").files], ["b.kt"])

    def test_common_directives_and_those_of_a_module(self):
        test = read("// JVM_DEFAULT_MODE: no-compatibility\n// LANGUAGE: +RichErrors\n// MODULE: lib\n// JVM_DEFAULT_MODE: disable\n// LANGUAGE: -RichErrors\n"
                    "// FILE: 1.kt\nval a = 1\n// MODULE: main(lib)\n// FILE: 2.kt\nval b = 1")
        self.assertEqual([test.of_module(m, "JVM_DEFAULT_MODE") for m in test.modules], ["disable", "no-compatibility"])
        self.assertEqual([test.language_flags(m) for m in test.modules], [[], ["-XXLanguage:+RichErrors"]])

    def test_fragments(self):
        test = read("// MODULE: common\n// FILE: c.kt\nval c = 1\n// MODULE: middle()()(common)\n// MODULE: jvm()()(middle)\n// FILE: j.kt\nval j = 1")
        self.assertEqual([m.name for m in test.fragments(test.modules[2])], ["jvm", "middle", "common"])
        self.assertEqual(test.refined(), {"common", "middle"})

    def test_marks(self):
        source, marks = without_markup('val a = <!TYPE_MISMATCH("a!>(", 1), UNUSED_VARIABLE{PSI}, X{METADATA}!>f(<!UNRESOLVED_REFERENCE!>g<!>)<!>\n<!lower!> <!A!>b\nc<!>', "a.kt")
        self.assertEqual(source, "val a = f(g)\n<!lower!> b\nc")
        self.assertEqual(marks, [Mark("a.kt", 1, "TYPE_MISMATCH", "f(g)"), Mark("a.kt", 1, "UNUSED_VARIABLE", "f(g)"),
                                 Mark("a.kt", 1, "UNRESOLVED_REFERENCE", "g"), Mark("a.kt", 2, "A", "b\nc")])

    def test_calls_of_members(self):
        self.assertEqual(with_calls_of_members("x<!UNSAFE_CALL!>.<!>hashCode()\nx.toString()"),
                         "x<!UNSAFE_CALL!>.<!>kcNonNull_hashCode()\nx.toString()\nprivate fun Any.kcNonNull_hashCode(): Int = hashCode()\n")
        self.assertEqual(with_calls_of_members("x::<!UNSAFE_CALLABLE_REFERENCE!>toString<!>"),
                         "x::<!UNSAFE_CALLABLE_REFERENCE!>kcNonNull_toString<!>\nprivate fun Any.kcNonNull_toString(): String = toString()\n")

    def test_facade(self):
        for source, name, want in (("package a.b\nfun box() = 1", "x-y.kt", "a.b.X_yKt"), ("fun box() = 1", "1.kt", "_1Kt"),
                                   ('@file:JvmName("Main")\nfun box() = 1', "a.kt", "Main")):
            self.assertEqual(facade(read(f"// FILE: {name}\n{source}").files[0]), want)


class Skipping(unittest.TestCase):
    def check(self, want, directives, **how):
        self.assertEqual(read("".join(f"// {d}\n" for d in directives.split("; ")) + "fun f() {}\n", **how).skipped_by_diagnostics(), want, directives)

    def test_directives(self):
        for want, directives in (("", "LANGUAGE: +UnnamedLocalVariables"), ("LANGUAGE", "LANGUAGE: -UnnamedLocalVariables"), ("", "LANGUAGE: +RichErrors, -ContractSyntaxV2"),
                                 ("LANGUAGE", "LANGUAGE: +RichErrors +ContractSyntaxV2"), ("LANGUAGE", "LANGUAGE: RichErrors"), ("LANGUAGE", "LANGUAGE: +NoSuchFeature"),
                                 ("API_VERSION", "API_VERSION: 2.1"), ("", "API_VERSION: 2.2"), ("", "API_VERSION: LATEST"), ("TARGET_BACKEND: WASM, JS_IR", "TARGET_BACKEND: WASM, JS_IR"),
                                 ("", "TARGET_BACKEND: JVM_IR"), ("", "JDK_KIND: FULL_JDK_17"), ("JDK_KIND", "JDK_KIND: FULL_JDK_25"), ("JDK_KIND", "JDK_KIND: FULL_JDK_11; JDK_RELEASE: 17"),
                                 ("LAMBDAS: CLASS", "LAMBDAS: CLASS"), ("IGNORE_FIR_DIAGNOSTICS", "IGNORE_FIR_DIAGNOSTICS")):
            self.check(want, directives)
        self.check("other sources (.xml)", "FILE: a.xml")
        self.check("kotlinc crashes", "WITH_STDLIB", crashes=True)

    def test_toggled_features(self):
        """The file runs whose features have the state that they have without a flag, or both if we have the flag."""
        on, off, ours = (f"LANGUAGE_FEATURE_TOGGLED: {name}" for name in ("UnnamedLocalVariables", "ContractSyntaxV2", "RichErrors"))
        skip, same = "LANGUAGE_FEATURE_TOGGLED", "; LANGUAGE_FEATURE_TOGGLED_IDENTICAL"
        for directives, main, variant in ((on, "", None), (off, skip, ""), (off + same, "", ""), (ours, "", ""), (f"{on}; {off}", skip, None), (f"{on}; {off}{same}", "", None)):
            self.check(main, directives)
            test = read("".join(f"// {d}\n" for d in directives.split("; ")) + "fun f() {}", "tests/a.disabled.kt")
            self.assertEqual(test.skipped_by_diagnostics() if test.read_by_diagnostics else None, variant, directives)
        self.assertEqual(test.language_flags(test.modules[0]), [])
        test = read(f"// {ours}\nfun f() {{}}", "tests/a.disabled.kt")
        self.assertEqual(test.language_flags(test.modules[0]), [])
        test = read(f"// {ours}\nfun f() {{}}")
        self.assertEqual(test.language_flags(test.modules[0]), ["-XXLanguage:+RichErrors"])

    def test_box(self):
        self.assertEqual(read("fun f() {}", "a.kt", "codegen/box/").skipped_by_box(), "no box()")
        self.assertEqual(read("// IGNORE_BACKEND: JVM_IR\nfun box() = 1", "a.kt", "codegen/box/").skipped_by_box(), "IGNORE_BACKEND: JVM_IR")

    def test_early_ends(self):
        for want, directives in ((True, "RUN_PIPELINE_TILL: FRONTEND"), (False, "RUN_PIPELINE_TILL: CODEGEN"), (False, "RUN_PIPELINE_TILL: FRONTEND; CHECK_TYPE"),
                                 (False, "RUN_PIPELINE_TILL: FRONTEND; LANGUAGE_FEATURE_TOGGLED: X"),
                                 (True, "RUN_PIPELINE_TILL: FRONTEND; LANGUAGE_FEATURE_TOGGLED: X; DIAGNOSTICS: -TYPE_MISMATCH"),
                                 (False, "RUN_PIPELINE_TILL: FRONTEND; LANGUAGE_FEATURE_TOGGLED: X; DIAGNOSTICS: -DEPRECATION")):
            self.assertEqual(read("".join(f"// {d}\n" for d in directives.split("; "))).stops_early(SEVERITY), want, directives)

    def test_switched_off(self):
        self.assertIn("UNUSED_VARIABLE", read("").switched_off([]))
        self.assertNotIn("UNUSED_VARIABLE", read("").switched_off([Mark("a.kt", 1, "UNUSED_VARIABLE")]))
        self.assertEqual(read("// DIAGNOSTICS: +unused -DEPRECATION").switched_off([]), {"DEPRECATION"})


class Libraries(unittest.TestCase):
    def test_minimal_library(self):
        with tempfile.TemporaryDirectory() as tmp:
            full, small = Path(tmp, "full.jar"), Path(tmp, "small.jar")
            names = {"kotlin/Unit": 1, "kotlin/Pair": 0, "kotlin/UInt": 0, "kotlin/StandardKt": 1, "kotlin/StandardKt__StandardKt": 1, "kotlin/StandardKt__SynchronizedKt": 0,
                     "kotlin/collections/CollectionsKt": 0, "kotlin/collections/ArrayDeque": 1, "kotlin/math/Constants": 0, "kotlin/reflect/KClass": 0,
                     "kotlin/coroutines/jvm/internal/Boxing": 1, "kotlin/ranges/UIntRange": 0, "kotlin/ranges/IntRange": 1}
            package = string(1, b"kotlin") + string(2, b"StandardKt__StandardKt") + string(2, b"StandardKt__SynchronizedKt") + string(2, b"TypeAliasesKt") + string(3, b"\1\1") + string(4, b"StandardKt")
            start, other = b"\0\0\0\1\0\0\0\2\0\0\0\0", string(4, b"kept")
            module = start + string(1, package) + string(1, string(1, b"kotlin.math") + string(2, b"MathKt")) + other
            with zipfile.ZipFile(full, "w") as jar:
                for name in names:
                    jar.writestr(name + ".class", name)
                for name in ("kotlin/reflect/reflect.kotlin_builtins", "META-INF/MANIFEST.MF"):
                    jar.writestr(name, "")
                jar.writestr("META-INF/kotlin-stdlib.kotlin_module", module)
            write_minimal_library(full, small)
            with zipfile.ZipFile(small) as jar:
                self.assertEqual({n for n in jar.namelist() if n.endswith(".class")}, {f"{n}.class" for n, kept in names.items() if kept})
                self.assertIn("kotlin/reflect/reflect.kotlin_builtins", jar.namelist())
                self.assertEqual(jar.read("META-INF/kotlin-stdlib.kotlin_module"), start + string(1, string(1, b"kotlin") + string(2, b"StandardKt__StandardKt")
                                 + string(2, b"TypeAliasesKt") + string(3, b"\1\0") + string(4, b"StandardKt")) + other)
            self.assertEqual(minimal_module(start), start)


class Running(unittest.TestCase):
    """The whole way with a stand-in for the compiler."""

    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.root = Path(folder.name)
        compiler = self.root / "stand-in"
        compiler.write_text(f"#!{sys.executable}\n{COMPILER}")
        compiler.chmod(0o700)
        self.seen = self.root / "seen"
        self.suite = Suite("diagnostics", str(compiler), self.root, Path("/lib"), self.root / "work", dict(os.environ, SEEN=str(self.seen)), self.root)
        self.suite.severity = SEVERITY
        self.suite.work.mkdir()

    def run_all(self, *sources):
        self.suite.tests = [read(source, f"tests/{i}.kt") for i, source in enumerate(sources)]
        self.pids = []
        with patch.object(kotlin_suites, "work", (self.suite, kotlin_suites.multiprocessing.Value("q", 0)), create=True):
            results = kotlin_suites.run_tests(0)
        self.assertEqual(os.listdir(self.suite.work), [])
        return results

    def args(self):
        return [json.loads(line) for line in self.seen.read_text().splitlines()]

    def test_verdicts(self):
        bad, good = "val a = <!TYPE_MISMATCH!>1<!>", "val a = 1"
        results = self.run_all(f"{bad} // say error TYPE_MISMATCH m\n", f"{good} // say error TYPE_MISMATCH m\n", good, bad, f"{bad}\n// say error X m\n",
                               "val a = 1 // print kc: internal compiler error: index\n", "val a = 1 // print a.kt: code generation failed: there is no element 3 of 3\n", "val a = 1 // die\n", f"{bad} // say error - x is not supported\n", "val a = 1 // print no space left\n", "// IGNORE_FIR_DIAGNOSTICS\n")
        self.assertEqual([(r.category, r.key) for r in results],
                         [("rejects invalid", "on an expected line"), ("rejects valid", "TYPE_MISMATCH"), ("accepts valid", ""), ("accepts invalid", "TYPE_MISMATCH"),
                          ("rejects invalid", "elsewhere"), ("crash", "kc: internal compiler error: index"), ("crash", "a.kt: code generation failed: there is no element 3 of 3"), ("crash", "out of memory\n"), ("parse/unsupported", "checker"),
                          ("accepts valid", ""), ("skip", "IGNORE_FIR_DIAGNOSTICS")])
        # Each server left after its answer.
        pids = [pid for pid, _ in self.args()]
        self.assertEqual(len(set(pids)), len(pids))
        self.assertEqual(results[9].detail, "no space left")

    def test_time_limit(self):
        with patch.object(kotlin_suites, "COMPILE_SECONDS", 0.5):
            self.assertEqual([(r.category, r.key) for r in self.run_all("val a = 1 // sleep\n", "val a = 1")], [("crash", "timed out"), ("accepts valid", "")])

    def test_answers_that_do_not_fit(self):
        results = self.run_all("val a = <!TYPE_MISMATCH!>1<!> // say error TYPE_MISMATCH m\n// code 0\n", "val a = 1 // end badly\n", "val a = 1 // code 1\n")
        self.assertEqual([(r.category, r.detail or r.key) for r in results],
                         [("crash", "an error, but no exit code"), ("crash", "the server ended with 3: "), ("accepts valid", "exit code 1 without a message")])
        with self.assertRaises(ValueError):
            self.run_all("val a = 1 // stay\nval b = 1 // end badly\n")

    def test_reserved_names(self):
        """The helpers may have names of underscores, and with CHECK_TYPE the test may use them."""
        helper = self.suite.data / "diagnostics/helpers/types/checkType.kt"
        helper.parent.mkdir(parents=True)
        helper.write_text("fun _() {} // say error - names _, __, ___\n")
        text = "names _, __, ___, ..., can be"
        source = "// CHECK_TYPE\nval a = 1 // say error UNDERSCORE_%s_RESERVED " + text + " %s\n"
        results = self.run_all(source % ("USAGE", "used only in back-ticks"), source % ("IS", "reserved in Kotlin"))
        self.assertEqual([r.category for r in results], ["accepts valid", "rejects valid"])

    def test_details(self):
        source = ("val a = <!TYPE_MISMATCH!>1<!>\nval b = <!UNRESOLVED_REFERENCE!>c<!> // say error TYPE_MISMATCH m\nval d = 1 // say error X y\n"
                  "val <!UNUSED_VARIABLE!>e<!> = 1 // say warning UNUSED_VARIABLE v\nval f = 1 // say warning DEPRECATION v\nval <!DEPRECATION!>g<!> = 1\n")
        result, = self.run_all(source)
        self.assertEqual(result.rows, {
            "marks": [("tests/0.kt", "rejects invalid", "0.kt:1", "TYPE_MISMATCH", "error", "miss", "missing-check"), ("tests/0.kt", "rejects invalid", "0.kt:2", "UNRESOLVED_REFERENCE", "error", "hit"),
                      ("tests/0.kt", "rejects invalid", "0.kt:4", "UNUSED_VARIABLE", "warning", "hit"), ("tests/0.kt", "rejects invalid", "0.kt:6", "DEPRECATION", "warning", "miss", "missing-check")],
            "missed": [("tests/0.kt", "0.kt:1", "TYPE_MISMATCH", "missing-check")], "missed-warnings": [("tests/0.kt", "0.kt:6", "DEPRECATION", "missing-check")],
            "misnamed": [("tests/0.kt", "0.kt:1", "TYPE_MISMATCH", "missed"), ("tests/0.kt", "0.kt:2", "UNRESOLVED_REFERENCE", "TYPE_MISMATCH")],
            "errors": [("tests/0.kt", "rejects invalid", "0.kt:3", "X", "y")], "warnings": [("tests/0.kt", "rejects invalid", "0.kt:5", "DEPRECATION", "v")]})
        out = self.root / "out"
        out.mkdir()
        write_reports([result], "diagnostics", out, {"missed": "missed", "errors": "stray", "warnings": "warnings"})
        self.assertEqual((out / "diagnostics.tsv").read_text(), "path\tcategory\tkey\tdetail\ntests/0.kt\trejects invalid\ton an expected line\t\n")
        self.assertEqual((out / "diagnostics-missed.tsv").read_text(), "path\tfile:line\tname\tcause\ntests/0.kt\t0.kt:1\tTYPE_MISMATCH\tmissing-check\n")
        self.assertEqual((out / "diagnostics-stray.tsv").read_text(), "tests/0.kt\trejects invalid\t0.kt:3\tX\ty\n")

    def test_a_switched_off_backend_error(self):
        source = "// DIAGNOSTICS: -CONFLICTING_JVM_DECLARATIONS\n{}fun f() {{}} // say error CONFLICTING_JVM_DECLARATIONS platform declaration clash: f\n"
        results = self.run_all(source.format(""), source.format("// RUN_PIPELINE_TILL: FRONTEND\n"))
        self.assertEqual([r.category for r in results], ["accepts valid", "rejects invalid"])

    def test_arguments_of_modules(self):
        result, = self.run_all("// WITH_STDLIB\n// MODULE: a\n// FILE: a.kt\nval a = 1\n// MODULE: b(a)\n// FILE: b.kt\nval b = 1\n// MODULE: c(b)(a)\n// FILE: d/c.kt\nval c = 1\n")
        self.assertEqual(result.category, "accepts valid")
        folder = f"{self.suite.work}/0"
        path = [self.suite.mock_jdk, "/lib/annotations-13.0.jar", "/lib/kotlin-stdlib.jar", "/lib/kotlin-test.jar"]
        (_, a), (_, b), (_, c) = self.args()
        self.assertEqual([args[args.index("-cp") + 1].split(os.pathsep) for args in (a, b, c)], [path, path + [f"{folder}/m0/out"], path + [f"{folder}/m1/out", f"{folder}/m0/out"]])
        self.assertIn(f"-friend-paths={folder}/m0/out", c)
        self.assertFalse(any(arg.startswith("-friend-paths") for arg in a + b))
        self.assertEqual(c[:4] + c[-1:], ["-d", f"{folder}/m2/out", "-module-name", "c", f"{folder}/m2/src/d/c.kt"])

    def test_arguments_of_fragments(self):
        self.run_all("// MODULE: common\n// FILE: c.kt\nval c = 1\n// MODULE: jvm()()(common)\n// FILE: j.kt\nval j = 1\n")
        (_, args), = self.args()
        source = f"{self.suite.work}/0/m1/src"
        for arg in ("-Xmulti-platform", "-Xfragments=jvm,common", "-Xfragment-refines=jvm:common", f"-Xfragment-sources=jvm:{source}/j.kt,common:{source}/_common/c.kt"):
            self.assertIn(arg, args)

    def test_java_of_a_library_that_does_not_compile(self):
        def refuse(*_):
            raise JavacFailed("A.java:1: error")

        with patch.object(self.suite, "javac", refuse):
            results = self.run_all("// MODULE: a\n// FILE: A.java\nclass A {}\n// MODULE: b(a)\n// FILE: b.kt\nval b = 1")
        self.assertEqual([(r.category, r.key, r.detail) for r in results], [("codegen error", "harness error", "A.java:1: error")])


if __name__ == "__main__":
    unittest.main()
