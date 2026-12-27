import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

import compare_outputs
from compare_outputs import Compiler, compare, summary

# Compiles by copying each source to a class, as the compiler or its server.
FAKE = """#!{python}
import json, os, sys
from pathlib import Path
def compile(args):
    out = Path(args[args.index("-d") + 1])
    for source in (Path(a) for a in args if a.endswith(".kt")):
        text = source.read_text().replace("byte", {byte!r})
        if "crash" in text:
            sys.exit("panic: {byte}")
        (out / "p").mkdir(parents=True, exist_ok=True)
        (out / "p" / (source.stem + ".class")).write_text(text)
    return dict(code=0, out="warning: {message}")
if sys.argv[1:] == ["-serve"]:
    for line in sys.stdin:
        if line.strip():
            print(json.dumps(compile(json.loads(line))), flush=True)
else:
    print(compile(sys.argv[1:])["out"], file=sys.stderr)
"""


class Outputs(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.root = Path(folder.name)
        self.results = self.root / "results"
        self.results.mkdir()

    def compiler(self, name, byte="a", message="m"):
        path = self.root / name
        path.write_text(FAKE.format(python=sys.executable, byte=byte, message=message))
        path.chmod(0o700)
        return path

    def compile(self, new, text, serve):
        source, out = self.root / "Main.kt", self.root / "out"
        source.write_text(text)
        args = ["-d", str(out), str(source)]
        command = [sys.executable, compare_outputs.__file__, "--stand-in", self.compiler("old"), new, self.results]
        if serve:
            return subprocess.run([*command, "-serve"], input=json.dumps(args) + "\n", capture_output=True, text=True)
        return subprocess.run([*command, *args], capture_output=True, text=True)

    def rows(self):
        return [json.loads(line) for f in self.results.glob("*.jsonl") for line in f.read_text().splitlines()]

    def test_same_build(self):
        for serve in (False, True):
            done = self.compile(self.compiler("new"), "byte", serve)
            self.assertEqual(done.returncode, 0, done.stderr)
            self.assertIn("warning: m", done.stdout if serve else done.stderr)
        self.assertEqual((self.root / "out/p/Main.class").read_text(), "a")
        self.assertEqual([row["classes"] for row in self.rows()], [2, 2])
        self.assertFalse(summary(self.results))

    def test_one_byte(self):
        for serve in (False, True):
            self.compile(self.compiler("new", byte="b"), "byte", serve)
        for row in self.rows():
            self.assertEqual((row["files"], row["answers"]), (["p/Main.class"], False))
            kept = self.results / row["kept"]
            self.assertEqual([(kept / side / "p/Main.class").read_text() for side in ("old", "new")], ["a", "b"])
        self.assertTrue(summary(self.results))

    def test_message(self):
        for serve in (False, True):
            self.compile(self.compiler("new", message="other"), "", serve)
        self.assertEqual([(row["files"], row["answers"]) for row in self.rows()], [([], True)] * 2)

    def test_crash(self):
        for serve in (False, True):
            done = self.compile(self.compiler("new", byte="b"), "crash", serve)
            self.assertEqual((done.returncode, done.stderr), (1, "panic: b\n"))
        self.assertEqual([row["answers"] for row in self.rows()], [True] * 2)

    def test_broken_comparison(self):
        self.compile(self.root / "missing", "", True)
        with self.assertRaisesRegex(ValueError, "FileNotFoundError"):
            summary(self.results)

    def test_leftover_and_missing_files(self):
        out = self.root / "out"
        out.mkdir()
        (out / "kept").write_text("k")

        def compile_one(name):
            self.assertEqual([p.name for p in out.iterdir()], ["kept"])
            (out / name).write_text(name)

        compare(["old", "new"], compile_one, ["-d", str(out), "A.kt"], self.results)
        self.assertEqual(self.rows()[0]["files"], ["new", "old"])
        self.assertEqual([p.name for p in self.root.iterdir() if "before" in p.name], [])

    def test_nothing_compiled(self):
        with self.assertRaisesRegex(ValueError, "Nothing"):
            summary(self.results)
        with self.assertRaisesRegex(SystemExit, "Expected -d"):
            compare([Compiler("old")], None, ["A.kt"], self.results)


if __name__ == "__main__":
    unittest.main()
