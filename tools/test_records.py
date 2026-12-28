import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from unittest import mock

import ci_store
import compare_records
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

    def record(self, name, programs, serve=True, byte="a", message="m", done=True):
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
        if done:
            (folder / "box.done").touch()
        return folder

    def compare(self, old, new):
        return compare_records.compare(compare_records.Record(old), compare_records.Record(new), ("main", "this"), self.root / "details")

    def test_equal_builds_are_identical_in_other_folders(self):
        for serve in (True, False):
            with self.subTest(serve=serve):
                programs = ["byte", "refuse", "byte"]
                line, _ = self.compare(self.record(f"old{serve}", programs, serve), self.record(f"new{serve}", programs, serve))
                self.assertIn("identical: 3 compiles", line)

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

    def test_shows_each_kind_of_difference(self):
        programs = ["byte", "refuse", "crash byte", "same"]
        # A server ends at the crash, so compile each on its own.
        line, report = self.compare(self.record("old", programs, False), self.record("new", programs, False, byte="refuse", message="n"))
        self.assertIn("3 of 4 compiles differ", line)
        for text in ("refused now | 1", "other messages | 2", "+$TMP/", ":1:1: n", "+panic: refuse"):
            self.assertIn(text, report)
        line, report = self.compare(self.root / "old", self.record("newer", programs, False, byte="b"))
        self.assertIn("other class files | 1", report)
        kept = [p for p in (self.root / "details").rglob("Main.class") if p.read_text() == "b"]
        self.assertEqual(len(kept), 1)

    def test_a_changed_program_is_no_difference_but_named(self):
        line, report = self.compare(self.record("old", ["one", "two"]), self.record("new", ["one", "three", "four"]))
        self.assertIn("identical: 1 compiles", line)
        self.assertIn("1 only in main, 2 only in this", line)
        self.assertIn("Compiled only with main, because the program is new or changed: 1", report)
        self.assertIn("Compiled only with this, because the program is new or changed: 2", report)

    def test_an_unfinished_suite_is_never_identical(self):
        line, _ = self.compare(self.record("old", ["one"]), self.record("new", ["one"], done=False))
        self.assertTrue(line.startswith("nothing was compared. NOT COMPARED"))

    def test_names_programs_that_are_known_to_vary(self):
        old, new = self.record("old", ["byte", "refuse"]), self.record("new", ["byte", "refuse"], byte="b")
        name = [row[0]["name"] for row in compare_records.Record(new).programs.values() if row[0]["files"]]
        with mock.patch.object(compare_records, "VARYING", {name[0]: "Main.class"}):
            line, report = self.compare(old, new)
            self.assertIn("identical: 1 compiles", line)
            self.assertIn("1 more differ, which is known", line)
            self.assertIn(f"- `{name[0]}`: other class files (known to vary", report)
            # Only other class files are known. Another message is a real difference.
            line, _ = self.compare(old, self.record("message", ["byte", "refuse"], byte="b", message="n"))
            self.assertIn("1 of 2 compiles differ. 1 more differ", line)
            # So are a class that is missing and one more that differs.
            rows = next(new.glob("*.jsonl"))
            written = [json.loads(row) for row in rows.read_text().splitlines()]
            for change in (lambda files: {}, lambda files: {**files, "Other.class": files["Main.class"]}):
                rows.write_text("".join(json.dumps(dict(row, files=change(row["files"])) if row.get("files") else row) + "\n" for row in written))
                line, _ = self.compare(old, new)
                self.assertIn("1 of 2 compiles differ", line)
                self.assertNotIn("known", line)

    def test_a_killed_compile_is_a_difference(self):
        old, new = self.record("old", ["one", "two"]), self.record("new", ["one", "two"])
        rows = next(new.glob("*.jsonl"))
        rows.write_text("".join(rows.read_text().splitlines(keepends=True)[:3]))
        line, report = self.compare(old, new)
        self.assertIn("1 of 2 compiles differ", line)
        self.assertIn("exit code 0 -> didn't finish", report)
        line, _ = self.compare(new, new)
        self.assertIn("identical: 1 compiles", line)
        self.assertIn("1 took too long on both sides", line)

    def test_an_invalid_answer_is_recorded(self):
        record = self.record("old", ["byte"], byte="b")
        broken = self.root / "broken-compiler"
        broken.write_text("#!/bin/sh\nread -r line; echo nonsense\n")
        broken.chmod(0o700)
        args = json.dumps(["-d", str(self.root / "out"), str(self.root / "A.kt")]) + "\n"
        done = subprocess.run([sys.executable, record_outputs.__file__, "--stand-in", broken, record, "box", self.tmp, "-serve"],
                              input=args, capture_output=True, text=True)
        self.assertEqual(done.stdout, "nonsense\n")
        codes = [row[0]["code"] for row in compare_records.Record(record).programs.values()]
        self.assertEqual(codes, [0, "no valid answer"])

    def test_warns_when_a_suite_gets_twice_as_slow_or_big(self):
        folders = [self.record(name, ["one"]) for name in ("old", "new", "alike")]
        for folder, cpu, peak in zip(folders, (10, 21, 14), (300, 700, 400)):
            file = next(folder.glob("*.jsonl"))
            file.write_text(json.dumps(dict(json.loads(file.read_text().splitlines()[1]), cpu=cpu, peak=peak)) + "\n")
        report = self.compare(folders[0], folders[1])[1]
        self.assertIn("box took 21 s of processor time instead of 10 s", report)
        self.assertIn("box took up to 700 MB of memory instead of 300 MB", report)
        self.assertNotIn("Warning", self.compare(folders[0], folders[2])[1])

    def test_leaves_out_only_the_random_part_of_a_name(self):
        clean = lambda text: record_outputs.without_temporary_names(text, "/w/tmp")
        self.assertEqual(clean("/w/tmp/case-anObject-ab_12xyz/src/Main.kt:1"), "$TMP/case-anObject-/src/Main.kt:1")
        self.assertEqual(clean("a:/w/tmp/tmpab_12xyz/box/12/m0"), "a:$TMP/tmp/box/12/m0")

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
