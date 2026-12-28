import os
from pathlib import Path
import shutil
import struct
import subprocess
import tempfile
import unittest
from unittest.mock import patch

from classfile import ClassFile, SourceMap, class_problems
from compare_programs import (ABOUT_OPTIONS, Checker, Compiled, Diagnostic, compare_errors, compare_function_keys, compare_output, compare_shapes,
                              entries, function_keys, marks)

JAVA = """class A {
    int loop(int n) {
        int sum = 0;
        for (int i = 0; i < n; i++) sum += i;
        return sum;
    }
    int pick(int n) {
        while (true) {
            switch (n) {
                case 1: n = 7; continue;
                case 2: n = 9; continue;
                case 900000: n = 1; continue;
                default: return n;
            }
        }
    }
    static native void outside();
}
"""
COMPOSE = {"androidx/compose/runtime/Composable.java": "package androidx.compose.runtime; public @interface Composable {}",
           "androidx/compose/runtime/internal/StabilityInferred.java": "package androidx.compose.runtime.internal; public @interface StabilityInferred { int parameters(); }",
           "androidx/compose/runtime/internal/FunctionKeyMeta.java":
               "package androidx.compose.runtime.internal; import java.lang.annotation.*; @Retention(RetentionPolicy.RUNTIME) public @interface FunctionKeyMeta { int key(); int startOffset(); int endOffset(); }",
           "b/B.java": "package b; public class B { public static int $stable = 0; }",
           "androidx/compose/runtime/Composer.java": "package androidx.compose.runtime; public interface Composer { void startRestartGroup(int key); }",
           "a/A.java": """package a;
import androidx.compose.runtime.*;
import androidx.compose.runtime.internal.*;
@StabilityInferred(parameters = 1) class A {
    static final int $stable = b.B.$stable | 8;
    static final int one = 1;
    @Composable @FunctionKeyMeta(key = 123456, startOffset = 7, endOffset = 9) void f(int... n) { composer.startRestartGroup(123456); }
    static Composer composer;
}
"""}
SMAP = """SMAP
A.kt
Kotlin
*S Kotlin
*F
+ 1 A.kt
A
+ 2 Standard.kt
kotlin/StandardKt__StandardKt
*L
1#1,20:1
70#2,2:21
80#2:23
*S KotlinDebug
*F
+ 1 A.kt
A
*L
5#1:21,2
30#1:23
*E
"""


class FakeRuntime:
    def __init__(self, code, text):
        self.answer, self.args = (code, text), None

    def compile_with_ours(self, args):
        self.args = args
        return self.answer


def attribute(number, content):
    return struct.pack(">HI", number, len(content)) + content


def class_with(code, *parts, name=b"A", above=b"", result=0, more=b""):
    """A class whose method f has this code, with the super class `above` if there is one, and with a field `result` that has the flags `result`. Each part is an attribute of the code by its name."""
    texts = [name, b"f", b"()V", b"Code", b"LineNumberTable", b"StackMapTable", b"SourceDebugExtension", b"result"]
    pool = b"".join(struct.pack(">BH", 1, len(t)) + t for t in texts) + struct.pack(">BH", 7, 1)
    if above:
        pool += struct.pack(">BH", 1, len(above)) + above + struct.pack(">BH", 7, len(texts) + 2)
    body = struct.pack(">HHI", 2, 1, len(code)) + code + struct.pack(">HH", 0, len(parts)) + b"".join(attribute(texts.index(n) + 1, c) for n, c in parts)
    method = struct.pack(">HHHH", 9, 2, 3, 1) + attribute(4, body)
    end = struct.pack(">H", 1) + attribute(7, more) if more else struct.pack(">H", 0)
    return b"\xca\xfe\xba\xbe\0\0\0\x34" + struct.pack(">H", len(texts) + (4 if above else 2)) + pool + struct.pack(">HHHHHHHHHH", 0x21, 9, len(texts) + 3 if above else 0, 0, 1, result, 8, 3, 0, 1) + method + end


def frames(count, content):
    return b"StackMapTable", struct.pack(">H", count) + content


def lines(*pairs):
    return b"LineNumberTable", struct.pack(">H", len(pairs)) + b"".join(struct.pack(">HH", *pair) for pair in pairs)


class Classes(unittest.TestCase):
    @unittest.skipUnless(shutil.which("javac"), "javac isn't there")
    def test_what_javac_writes(self):
        with tempfile.TemporaryDirectory() as tmp:
            (Path(tmp) / "A.java").write_text(JAVA)
            subprocess.run(["javac", "-g", "A.java"], cwd=tmp, check=True)
            data = (Path(tmp) / "A.class").read_bytes()
        found = ClassFile(data)
        self.assertEqual((found.name, found.super, [m.name for m in found.methods]), ("A", "java/lang/Object", ["<init>", "loop", "pick", "outside"]))
        loop, pick = (method.code for method in found.methods[1:3])
        self.assertEqual([line for _, line in loop.lines()], [3, 4, 5])
        back = [(offset, target) for offset, _, targets in loop.instructions() for target in targets if target <= offset]
        self.assertEqual(len(back), 1)
        self.assertEqual(loop.stacks()[back[0][1]], 0)
        # The switch has three cases and its default, and each case a jump back.
        self.assertEqual(sorted(len(targets) for _, _, targets in pick.instructions() if targets), [1, 1, 1, 4])
        self.assertEqual([at.value for at in pick.decoded() if at.value is not None], [[1, 2, 900000], 7, 9, 1])
        self.assertEqual((sorted(loop.local_names), found.major >= 52), (["i", "n", "sum", "this"], True))
        call = next(at for at in found.methods[0].code.decoded() if at.name)
        self.assertEqual((call.owner, call.name, call.descriptor), ("java/lang/Object", "<init>", "()V"))
        self.assertEqual(class_problems(data), [])

    def test_loops_with_values_on_the_stack(self):
        # iconst_0, iconst_1, ifeq to 1, return. The frame at 1 has an int on the stack.
        code = b"\x03\x04\x99\xff\xff\xb1"
        frame = b"StackMapTable", b"\0\1" + bytes([64 + 1, 1])
        self.assertEqual(class_problems(class_with(code, lines((0, 1)), frame)), ["A.f()V: the loop at 1 starts with 1 values on the stack"])
        full = b"StackMapTable", b"\0\1\xff\0\1\0\1\7\0\10\0\2\1\1"
        self.assertEqual(class_problems(class_with(code, lines((0, 1)), full)), ["A.f()V: the loop at 1 starts with 2 values on the stack"])
        empty = b"StackMapTable", b"\0\1\1"
        self.assertEqual(class_problems(class_with(code, lines((0, 1)), empty)), [])
        # A jump forward may have some.
        forward = b"\x03\x04\x99\0\3\xb1"
        self.assertEqual(class_problems(class_with(forward, lines((0, 1)), (b"StackMapTable", b"\0\1" + bytes([64 + 5, 1])))), [])

    def test_line_numbers(self):
        self.assertEqual(class_problems(class_with(b"\xb1")), ["A.f()V has no line numbers"])
        self.assertEqual(class_problems(class_with(b"\xb1", name=b"A$$inlined$sort$1")), [])
        self.assertEqual(class_problems(class_with(b"\xb1", name=b"ComposableSingletons$AKt")), ["ComposableSingletons$AKt.f()V has no line numbers"])
        above = b"kotlin/coroutines/jvm/internal/ContinuationImpl"
        self.assertEqual(class_problems(class_with(b"\xb1", above=above, result=0x1000)), [])
        self.assertEqual(class_problems(class_with(b"\xb1", lines((0, 1)), above=above, result=0x1000)), ["A.f()V has line numbers, but is a continuation's"])
        # One that the source has
        self.assertEqual(class_problems(class_with(b"\xb1", above=above)), ["A.f()V has no line numbers"])
        self.assertEqual(class_problems(class_with(b"\xb1", lines((0, 1)), above=above)), [])
        self.assertEqual(class_problems(class_with(b"\xb1", lines((1, 5)))), ["A.f()V: line 5 starts at 1, and the code has 1 bytes"])
        self.assertEqual(class_problems(class_with(b"\xb1", lines((0, 0)))), ["A.f()V: line 0 starts at 0, and the code has 1 bytes"])
        smap = SMAP.encode()
        self.assertEqual(class_problems(class_with(b"\xb1", lines((0, 20)), more=smap)), [])
        self.assertEqual(class_problems(class_with(b"\xb1", lines((0, 22)), more=smap)), [])
        self.assertEqual(class_problems(class_with(b"\xb1", lines((0, 24)), more=smap)), ["A.f()V: line 24 isn't in the source map"])

    def test_source_maps(self):
        smap = SourceMap(SMAP)
        self.assertEqual(smap.ranges, [(1, 20, 0), (21, 2, 5), (23, 1, 30)])
        # The call for line 23 is in no line of the file.
        self.assertEqual([smap.covers(line) for line in (21, 22, 23, 24)], [True, True, False, False])
        for broken in ("", "SMAP\nA.kt\nKotlin\n*E\n", SMAP.replace("70#2", "x")):
            with self.assertRaises(ValueError):
                SourceMap(broken)

    def test_damaged_classes(self):
        data = class_with(b"\xb1", lines((0, 1)))
        for broken in (b"\0" + data[1:], data + b"\0", data[:-20]):
            with self.assertRaises((ValueError, struct.error)):
                class_problems(broken)

    def test_damaged_code(self):
        one = lines((0, 1))
        same = b"\0"
        for what, *parts in (("Unknown instruction 202", b"\xca\xb1", one),
                             ("can't be wide", b"\xc4\x60\0\0\xb1", one),
                             ("goes from 3 to 1", b"\x03\xaa\0\0" + struct.pack(">iii", 3, 3, 1) + b"\xb1", one),
                             ("names the constant 99", b"\x12\x63\xb1", one),
                             ("names the constant 99", b"\xbb\0\x63\xb1", one),
                             ("line numbers have another length", b"\xb1", ("LineNumberTable".encode(), one[1] + b"\0")),
                             ("two attributes StackMapTable", b"\xb1", one, frames(1, same), frames(1, same)),
                             ("Unknown type 9", b"\0\xb1", one, frames(1, b"\x41\x09")),
                             ("more locals than there are", b"\0\xb1", one, frames(1, b"\xfa\0\1")),
                             ("more locals than there are", b"\0\0\xb1", one, frames(2, b"\xfc\0\1\1\xf9\0\0")),
                             ("stack map has more", b"\0\xb1", one, frames(1, b"\1\0"))):
            with self.subTest(what), self.assertRaisesRegex(ValueError, what):
                class_problems(class_with(*parts))
        self.assertEqual(class_problems(class_with(b"\0\0\xb1", one, frames(2, b"\xfc\0\1\1\xfa\0\0"))), [])


@unittest.skipUnless(shutil.which("javac"), "javac isn't there")
class ComposeClasses(unittest.TestCase):
    def compiled(self, old="", new=""):
        """The classes of COMPOSE after a change to A."""
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        root = Path(tmp.name)
        for name, text in COMPOSE.items():
            (root / name).parent.mkdir(parents=True, exist_ok=True)
            (root / name).write_text(text.replace(old, new) if name == "a/A.java" else text)
        subprocess.run(["javac", *COMPOSE], cwd=root, check=True)
        return root

    def test_shapes(self):
        reference = self.compiled()
        self.assertEqual(ClassFile((reference / "a/A.class").read_bytes()).value("$stable"), [(178, "b/B", "$stable"), b"\x10\x08", b"\x80"])
        self.assertEqual(compare_shapes(self.compiled(), reference), [])
        for old, new, got, want in (("| 8", "| 4", "$stable = ", "$stable = "), ("b.B.$stable | 8", "8", "$stable = ", "$stable = "), ("parameters = 1", "parameters = 2", "stability", "stability"),
                                    ("@Composable ", "", "f ([I)V Visible internal/FunctionKeyMeta varargs", "f ([I)V Visible internal/FunctionKeyMeta Invisible Composable varargs"),
                                    ("int... n", "int[] n", "f ([I)V Visible internal/FunctionKeyMeta Invisible Composable", "f ([I)V Visible internal/FunctionKeyMeta Invisible Composable varargs")):
            with self.subTest(new):
                problem, = compare_shapes(self.compiled(old, new), reference)
                self.assertIn(got, problem.partition(" instead of ")[0])
                self.assertIn(want, problem.partition(" instead of ")[2])
        (reference / "a/A.class").rename(reference / "a/C.class")
        self.assertEqual(compare_shapes(self.compiled(), reference), ["a/C.class is missing"])

    def test_function_keys(self):
        want = function_keys(self.compiled())
        self.assertEqual(want, {("a/A.f", 7, 9, 1): 1})
        self.assertEqual(compare_function_keys(want, want, []), [])
        for got, wrong in (({}, 1), ({("a/A.f", 7, 8, 1): 1}, 2), ({("a/A.f", 7, 9, 1): 2}, 1), ({("a/A.f", 7, 9, 0): 1}, 1), ({("a/A.f", 7, 9, 2): 1}, 0)):
            self.assertEqual(len(compare_function_keys(got, want, [])), wrong)
        with self.assertRaises(ValueError):
            function_keys(self.compiled("Group(123456)", "Group(123457)"))
        # Two units of UTF-16 are before the lambda.
        for start, end, name, wrong in ((2, 5, "a/A.g$lambda$0", 0), (1, 4, "a/A.g$lambda$0", 1), (2, 5, "a/A.g", 1)):
            self.assertEqual(len(compare_function_keys({**want, (name, start, end, 0): 1}, want, ["\U0001f600{ }"])), wrong)


class Programs(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)

    def file(self, name, text=""):
        path = self.root / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text)
        return path

    def test_every_file_belongs_to_a_program(self):
        for name in ("a.kt", "a.out", "b/main.kt", "b.out", "b.jvm17.out"):
            self.file(f"run/{name}")
        run = self.root / "run"
        self.assertEqual([path.name for path in entries(run, ".kt", ".out")], ["a.kt", "b"])
        for name in ("c.kt", "c.out", "notes.txt", "b.kt"):
            extra = self.file(f"run/{name}")
            with self.assertRaises(ValueError):
                entries(run, ".kt", ".out")
            extra.unlink()
        with self.assertRaises(ValueError):
            entries(run)
        (self.root / "empty").mkdir()
        with self.assertRaises(ValueError):
            entries(self.root / "empty")

    def test_errors_are_in_the_marked_lines_and_nowhere_else(self):
        file = self.file("a.kt", "val a = b // ERROR unresolved reference\nval c = 1\nval d = e // ERROR unresolved reference: e\n")
        self.assertEqual(marks([file], r"// ERROR (.+)$"), {(str(file), 1): "unresolved reference", (str(file), 3): "unresolved reference: e"})
        first, third = (Diagnostic(str(file), line, 1, "error", "", f"unresolved reference: {name}") for line, name in ((1, "b"), (3, "e")))
        problems = lambda *found, ok=False, other=(): compare_errors([file], Compiled(ok, "", list(found), list(other)))
        self.assertEqual(problems(first, third), [])
        self.assertEqual(len(problems(first)), 1)
        self.assertEqual(len(problems(first, first)), 1)
        self.assertEqual(len(problems(first, third, Diagnostic(str(file), 2, 1, "error", "", "unresolved reference"))), 1)
        self.assertEqual(len(problems(first, third, Diagnostic(str(self.root / "b.kt"), 1, 1, "error", "", "unresolved reference"))), 1)
        self.assertEqual(problems(first, third, Diagnostic(str(file), 2, 1, "warning", "", "unused")), [])
        self.assertEqual(problems(first, third, other=["panic"]), ["The compiler broke: panic"])
        self.assertEqual(problems(first, third, ok=True), ["It accepts invalid code"])

    def test_output(self):
        self.assertEqual(compare_output("one\ntwo\n", "one\ntwo\n"), [])
        self.assertEqual(compare_output("one\n", "one\ntwo\n"), ["line 2 is '' instead of 'two'", "line 3 is None instead of ''"])
        self.assertEqual(compare_output("one\ntwo", "one\ntwo\n"), ["line 3 is None instead of ''"])

    def checker(self, code, text):
        with patch.dict(os.environ, KOTLIN_HOME="/kotlin"):
            return Checker(FakeRuntime(code, text))

    def test_each_warning_comes_once(self):
        file = self.file("x/a.kt", "val a = b // WARNING UNNECESSARY_SAFE_CALL\n")
        row = f"{file}\t1:{{}}\twarning\t{{}}\t\tthe text\n"
        right = row.format(3, "UNNECESSARY_SAFE_CALL")

        def problems(text):
            return self.checker(0, text).java_warnings(self.root / "x", [], False, self.root / "work")

        self.assertEqual(problems(right + row.format(9, "UNNECESSARY_SAFE_CALL") + row.format(1, "UNUSED")), [])
        self.assertEqual(problems(right * 2), ["a.kt:1:3 has UNNECESSARY_SAFE_CALL 2 times"])
        self.assertEqual(problems(""), ["a.kt:1 lacks UNNECESSARY_SAFE_CALL"])

    def test_lenient_kinds_are_looked_at_when_all_their_programs_ran(self):
        checker = self.checker(0, "")
        extra = "lenient/run-extra: no program has unreachable code"
        self.assertEqual(len(checker.lenient_problems([])), 9)
        self.assertEqual(checker.lenient_problems(["lenient"]), checker.lenient_problems([]))
        self.assertEqual(checker.lenient_problems(["run", "lenient/run-extra/arrays"]), [])
        checker.seen["run-extra"].update({"compiled": 1, "refused": 1})
        self.assertEqual(checker.lenient_problems(["lenient/run-extra/"]), [extra])

    def test_what_our_compiler_says(self):
        options = "kc: warning: ATTENTION!\nThis build\n\n-XXLanguage:+A\nUse it at your own risk!\nkc: warning: features: A\n"
        row = "a.kt\t3:5\t{}\tNAME\t\tthe text\n"
        self.assertEqual(ABOUT_OPTIONS.sub("", options).strip(), "")

        def compiled(code, text):
            checker = self.checker(code, text)
            return checker.compile(["a.kt"], "out", ["a.jar", "b.jar"], ["-Xdebug", "-Xlambdas=class"]), checker.runtime.args

        made, args = compiled(1, options + row.format("error") + "a.kt\t1:1-2:1\tdropped\n")
        self.assertEqual((made.ok, made.found, made.other), (False, [Diagnostic("a.kt", 3, 5, "error", "NAME", "the text")], []))
        self.assertEqual(args, ["-features", "-Xdebug", "-cp", f"a.jar{os.pathsep}b.jar", "-d", "out", "a.kt"])
        self.assertEqual(compiled(1, "code generation failed")[0].other, ["code generation failed"])
        self.assertTrue(compiled(0, row.format("warning"))[0].ok)
        # An exit code has to go with what the compiler says.
        for code, text in ((0, row.format("error")), (1, row.format("warning")), (1, ""), (2, "panic"), (0, "panic")):
            with self.assertRaises(ValueError):
                compiled(code, text)


if __name__ == "__main__":
    unittest.main()
