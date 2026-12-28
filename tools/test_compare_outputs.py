import contextlib
import json
from pathlib import Path
import shlex
import subprocess
import sys
import tempfile
import unittest
from unittest import mock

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
            return subprocess.run([*command, "-serve"], input=json.dumps(args) + "\n", capture_output=True, text=True, errors="replace")
        return subprocess.run([*command, *args], capture_output=True, text=True, errors="replace")

    def rows(self):
        return [json.loads(line) for f in self.results.glob("*.jsonl") for line in f.read_text().splitlines()]

    def test_same_build(self):
        for serve in (False, True):
            done = self.compile(self.compiler("new"), "byte", serve)
            self.assertEqual(done.returncode, 0, done.stderr)
            self.assertIn("warning: m", done.stdout if serve else done.stderr)
        self.assertEqual((self.root / "out/p/Main.class").read_text(), "a")
        self.assertEqual([row["files"] for row in self.rows()], [1, 1])
        self.assertFalse(summary(self.results))

    def test_one_byte(self):
        for serve in (False, True):
            self.compile(self.compiler("new", byte="b"), "byte", serve)
        for row in self.rows():
            self.assertEqual((row["different"], row["answers"]), (["p/Main.class"], False))
            kept = self.results / row["kept"]
            self.assertEqual([(kept / side / "p/Main.class").read_text() for side in ("old", "new")], ["a", "b"])
        self.assertTrue(summary(self.results))

    def test_message(self):
        for serve in (False, True):
            self.compile(self.compiler("new", message="other"), "", serve)
        self.assertEqual([(row.get("different"), row["answers"]) for row in self.rows()], [([], True)] * 2)

    def test_crash(self):
        for serve in (False, True):
            done = self.compile(self.compiler("new", byte="b"), "crash", serve)
            self.assertEqual((done.returncode, done.stderr), (1, "panic: b\n"))
        self.assertEqual([row["answers"] for row in self.rows()], [True] * 2)

    def test_killed(self):
        with self.assertRaisesRegex(ValueError, "killed"):
            compare(["old", "new"], lambda _: dict(code=-9), ["-d", str(self.root / "out")], self.results)

    def test_a_server_that_ends(self):
        """Its answer is like that of one that goes on, and the next request starts another."""
        ending = self.compiler("new")
        ending.write_text(ending.read_text().replace("print(json.dumps(compile(json.loads(line))), flush=True)", "sys.exit(print('{\"code\":0,\"exit\":true}'))"))
        line = json.dumps(["-d", str(self.root / "out")]).encode()
        compiler = Compiler(ending)
        self.assertEqual([compiler.request(line) for _ in range(2)], [dict(answer='{"code":0}\n', err="")] * 2)

    def test_crash_at_the_end(self):
        proxy = self.root / "proxy"
        for end in ("", "sys.exit(2)\n", "print('late', file=sys.stderr)\n"):
            new = self.compiler("new")
            new.write_text(new.read_text() + end)
            command = [sys.executable, compare_outputs.__file__, "--stand-in", self.compiler("old"), new, self.results]
            proxy.write_text(f'#!/bin/sh\nexec {shlex.join(map(str, command))} "$@" 2>/dev/null\n')
            proxy.chmod(0o700)
            with self.assertRaises(subprocess.CalledProcessError) if end else contextlib.nullcontext():
                compare_outputs.servers_end(proxy, self.root, self.root)
        with self.assertRaisesRegex(ValueError, "servers ended"):
            summary(self.results)

    def test_many_differences(self):
        with mock.patch.object(compare_outputs, "KEPT", 1):
            for _ in range(3):
                compare(["old", "new"], lambda name: dict(out=name), ["-d", str(self.root / "out")], self.results)
        self.assertEqual([row["kept"] == "not kept" for row in self.rows()], [False, True, True])
        self.assertEqual(len(list(self.results.glob("difference-*"))), 1)

    def test_other_bytes_on_stderr(self):
        noisy = self.root / "noisy"
        for serve in (False, True):
            noisy.write_text(self.compiler("new").read_text().replace(
                "def compile(args):\n", "def compile(args):\n    sys.stderr.buffer.write(b'\\xff')\n    sys.stderr.flush()\n"))
            noisy.chmod(0o700)
            self.compile(noisy, "", serve)
        self.assertEqual([row["answers"] for row in self.rows()], [True] * 2)

    def test_modules(self):
        source, folder = self.root / "A.kt", self.root / "records"
        source.write_text("byte")
        folder.mkdir()
        elsewhere = self.root / "elsewhere"
        elsewhere.mkdir()
        record = dict(cwd=str(self.root), args=["-d", str(elsewhere), "A.kt"])
        (folder / "failed-1.json").write_text(json.dumps(record))
        pair = [Compiler(self.compiler("old")), Compiler(self.compiler("new", byte="b"))]
        compare_outputs.modules([folder], pair, self.results, self.root, 1)
        self.assertEqual([row["different"] for row in self.rows()], [["p/A.class"]])
        self.assertEqual(list(elsewhere.iterdir()), [])
        with self.assertRaisesRegex(ValueError, "No recorded modules"):
            compare_outputs.modules([folder, elsewhere], pair, self.results, self.root, 1)
        record["args"] += ["-cp", str(source) + ":" + str(self.root / "gone.jar")]
        (elsewhere / "failed-2.json").write_text(json.dumps(record))
        with self.assertRaisesRegex(ValueError, "needs .*gone.jar"):
            compare_outputs.modules([elsewhere], pair, self.results, self.root, 1)
        source.unlink()
        source.mkdir()  # The compiler would look for sources in it.
        with self.assertRaisesRegex(ValueError, "needs A.kt"):
            compare_outputs.modules([folder], pair, self.results, self.root, 1)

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
            return {}

        compare(["old", "new"], compile_one, ["-d", str(out), "A.kt"], self.results)
        self.assertEqual(self.rows()[0]["different"], ["new", "old"])
        self.assertEqual([p.name for p in self.root.iterdir() if "before" in p.name], [])

    def test_nothing_compiled(self):
        with self.assertRaisesRegex(ValueError, "Nothing"):
            summary(self.results)
        for args in (["A.kt"], ["-d", "a", "-d", "b"], ["-d", "a", "-d=b"], ["-d", "a", "@more"],
                     ["-d", "a", "-cpuprofile", "b"]):
            with self.assertRaisesRegex(ValueError, "Expected one -d"):
                compare([Compiler("old")], None, args, self.results)


if __name__ == "__main__":
    unittest.main()
