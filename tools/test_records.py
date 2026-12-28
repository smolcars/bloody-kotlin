import hashlib
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from unittest import mock

import ci_store
import record_outputs

# Copies each source to a class, as the compiler or its server. It names the sources, as messages do.
FAKE = """#!{python}
import json, sys
from pathlib import Path
def compile(args):
    out = Path(args[args.index("-d") + 1])
    for source in (Path(a) for a in args if a.endswith(".kt")):
        text = source.read_text().replace("byte", {byte!r})
        if "crash" in text:
            sys.exit("panic: {byte}")
        if "refuse" in text:
            return dict(code=1, out=f"{{source}}:1:1: {message}")
        out.mkdir(parents=True, exist_ok=True)
        (out / (source.stem + ".class")).write_text(text)
    return dict(code=0, out="")
if sys.argv[1:] == ["-serve"]:
    for line in sys.stdin:
        answer = compile(json.loads(line))
        leave = "leave" in line
        print(json.dumps(dict(answer, exit=True) if leave else answer), flush=True)
        if leave:
            break
else:
    answer = compile(sys.argv[1:])
    print(answer["out"], file=sys.stderr)
    sys.exit(answer["code"])
"""


class Records(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.root = Path(folder.name)
        self.tmp = self.root / "tmp"
        self.tmp.mkdir()

    def record(self, name, programs, serve=True, byte="a", message="m"):
        """Compile the programs with a fake compiler and return their record."""
        compiler = self.root / f"{name}-compiler"
        compiler.write_text(FAKE.format(python=sys.executable, byte=byte, message=message))
        compiler.chmod(0o700)
        folder = self.root / name
        folder.mkdir()
        self.answers = []
        with tempfile.TemporaryDirectory(dir=self.tmp) as scratch:
            lines = []
            for i, text in enumerate(programs):
                source = Path(scratch) / str(i) / "Main.kt"
                source.parent.mkdir()
                source.write_text(text)
                lines.append(["-d", str(source.parent / "out"), str(source)])
            command = [sys.executable, record_outputs.__file__, "--stand-in", compiler, folder, "box", self.tmp]
            runs = [(["-serve"], "".join(json.dumps(line) + "\n" for line in lines))] if serve else [(line, None) for line in lines]
            for args, given in runs:
                self.answers.append(subprocess.run([*command, *args], input=given, capture_output=True, text=True))
        return folder

    def results(self, folder):
        """What the compiles gave, with the content of their files and without what they cost."""
        found = []
        for file in folder.glob("*.jsonl"):
            data = file.with_suffix(".bin").read_text()
            for row in map(json.loads, file.read_text().splitlines()):
                if "code" in row:
                    files = {name: data[start:start + size] for name, (_, start, size) in row["files"].items()}
                    # Only these decide whether two files are the same.
                    self.assertEqual({name: sha for name, (sha, *_) in row["files"].items()},
                                     {name: hashlib.sha256(text.encode()).hexdigest() for name, text in files.items()})
                    found.append((str(row["code"]), row["out"], row["err"], files, row["id"]))
        return sorted(found, key=str)

    def test_equal_builds_give_the_same_in_other_folders(self):
        for serve in (True, False):
            with self.subTest(serve=serve):
                programs = ["byte", "refuse", "byte"]
                old, new = (self.results(self.record(f"{name}{serve}", programs, serve)) for name in ("old", "new"))
                self.assertEqual(len(old), 3)
                self.assertEqual(old, new)

    def test_records_each_kind_of_result(self):
        # A server ends at the crash, so compile each on its own.
        accepted, refused, crashed = self.results(self.record("each", ["byte", "refuse", "crash"], False, byte="b", message="n"))
        self.assertEqual(accepted[:4], ("0", "", "\n", {"Main.class": "b"}))
        self.assertRegex(refused[2], r"^\$TMP/\S+/Main\.kt:1:1: n\n$")
        self.assertEqual(crashed[:4], ("1", "", "panic: b\n", {}))

    def test_passes_on_what_the_compiler_answers(self):
        self.record("one", ["refuse"], serve=False)
        self.assertEqual(self.answers[0].returncode, 1)
        self.assertIn("Main.kt:1:1: m", self.answers[0].stderr)
        self.record("two", ["byte", "crash", "byte"])
        self.assertEqual(self.answers[0].returncode, 1)
        self.assertEqual(self.answers[0].stdout, '{"code": 0, "out": ""}\n')
        self.assertEqual(self.answers[0].stderr, "panic: a\n")

    def test_a_server_that_leaves_answers_first(self):
        folder = self.root / "leave"
        with mock.patch.object(self, "tmp", folder):
            folder.mkdir()
            record = self.record("left", ["byte", "byte"])
        self.assertEqual(self.answers[0].returncode, 0)
        self.assertEqual(json.loads(self.answers[0].stdout), dict(code=0, out="", exit=True))
        self.assertEqual(len(next(record.glob("*.jsonl")).read_text().splitlines()), 2)

    def test_an_invalid_answer_is_recorded(self):
        record = self.record("old", ["byte"], byte="b")
        broken = self.root / "broken-compiler"
        broken.write_text("#!/bin/sh\nread -r line; echo nonsense\n")
        broken.chmod(0o700)
        args = json.dumps(["-d", str(self.root / "out"), str(self.root / "A.kt")]) + "\n"
        done = subprocess.run([sys.executable, record_outputs.__file__, "--stand-in", broken, record, "box", self.tmp, "-serve"],
                              input=args, capture_output=True, text=True)
        self.assertEqual(done.stdout, "nonsense\n")
        self.assertEqual([code for code, *_ in self.results(record)], ["0", "no valid answer"])

    def test_leaves_out_only_the_random_part_of_a_name(self):
        clean = lambda text: record_outputs.without_temporary_names(text, "/w/tmp")
        self.assertEqual(clean("/w/tmp/case-anObject-ab_12xyz/src/Main.kt:1"), "$TMP/case-anObject-/src/Main.kt:1")
        self.assertEqual(clean("a:/w/tmp/tmpab_12xyz/box/12/m0"), "a:$TMP/tmp/box/12/m0")
        self.assertEqual(clean("a:/w/tmp/.cases.blood-tmp-1x9-a/0123456789abcdef/src"), "a:$TMP/cases/0123456789abcdef/src")

    def test_only_this_repository_and_this_run_are_trusted(self):
        def artifact(created, head=1, run=5, expired=False):
            return dict(created_at=created, expired=expired, workflow_run=dict(id=run, repository_id=1, head_repository_id=head))
        mine, fork, old = artifact("2"), artifact("3", head=2), artifact("4", expired=True)
        self.assertEqual(ci_store.usable([artifact("1"), mine, fork, old], 7), [mine, artifact("1")])
        self.assertEqual(ci_store.usable([mine, fork], 5), [fork, mine])
        self.assertEqual(ci_store.usable([fork], 7), [])

    def test_only_a_run_of_ci_that_passed_counts(self):
        runs = {1: ("success", "ci.yml"), 2: ("failure", "ci.yml"), 3: (None, "ci.yml"), 4: ("success", "outputs.yml")}
        with mock.patch.object(ci_store, "api", lambda path: dict(zip(("id", "conclusion", "path"), (int(path[5:]), runs[int(path[5:])][0], ".github/workflows/" + runs[int(path[5:])][1])))):
            for ids, expected in (([4, 3, 2, 1], 1), ([4, 3, 2], "")):
                with mock.patch.object(ci_store, "find", return_value=[dict(workflow_run=dict(id=i)) for i in ids]):
                    self.assertEqual(ci_store.passed("tree"), expected)


if __name__ == "__main__":
    unittest.main()
