import compare_packages
import json
import os
from pathlib import Path
import tempfile
from unittest.mock import patch
import unittest

from compare_packages import MODULE, blood_results, compare, go_results


class Outcomes(unittest.TestCase):
    def setUp(self):
        events = [("start", ""), ("run", "TestA"), ("run", "TestA/sub"),
                  ("skip", "TestA/sub"), ("pass", "TestA"), ("pass", "")]
        self.go = [json.dumps(dict(Package=MODULE + "pkg", Action=a, Test=t)) for a, t in events]
        self.blood = ["=== RUN   TestA", "=== RUN   TestA/sub", "--- SKIP: TestA/sub",
                      "--- PASS: TestA", "PASS"]

    def test_package_inputs(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            binary = root / "main"
            src = root / "app/gen/test.blood"
            src.parent.mkdir(parents=True)
            reference = root / "go.jsonl"
            inputs = (src, root / "stays.txt", reference, binary)
            for i, path in enumerate(inputs):
                path.write_text(str(i))
            saved = compare_packages.identity(binary, reference)
            for i, path in enumerate(inputs):
                path.write_text("changed")
                self.assertNotEqual(saved, compare_packages.identity(binary, reference))
                path.write_text(str(i))
            self.assertEqual(saved, compare_packages.identity(binary, reference))

    def test_temporary_storage(self):
        with tempfile.TemporaryDirectory() as tmp:
            work = Path(tmp).resolve()
            (work / "tmp").mkdir()
            with patch.dict(os.environ, {}, clear=True):
                env = compare_packages.test_environment(work)
                for key in ("TMP", "TEMP", "TMPDIR"):
                    self.assertEqual(env[key], str(work / "tmp"))
                (work / "link").symlink_to(work.parent)
                for forbidden in (work.parent, work / "link"):
                    os.environ["TMPDIR"] = str(forbidden)
                    with self.assertRaises(ValueError):
                        compare_packages.test_environment(work)

    def test_shards(self):
        first = {"TestA": "pass", "TestA/x": "skip"}
        second = {"TestA": "pass", "TestA/y": "pass"}
        merged = compare_packages.merge_shards("TestA", [first, second])
        self.assertEqual(merged, first | second)
        for bad in [first, {"TestA": "skip"}, {"TestA/y": "pass"},
                    {"TestA": "pass", "TestAnother": "pass"}]:
            with self.assertRaises(ValueError):
                compare_packages.merge_shards("TestA", [first, bad])
        with self.assertRaises(ValueError):
            compare("pkg", first | second, compare_packages.merge_shards("TestA", [first]))

    def test_inventory(self):
        for inventory in [["TestB"], ["TestA", "TestA"], [], ["TestA", "TestB"]]:
            with self.assertRaises(ValueError):
                compare_packages.plan_tests({"TestA": "pass"}, inventory)
        cases = {"TestA": "pass"} | {f"TestA/{i}": "pass" for i in range(80)}
        self.assertEqual(compare_packages.plan_tests(cases, ["TestA"]), [("TestA", 2)])

    def test_match(self):
        self.assertEqual(go_results(self.go)["pkg"], blood_results(self.blood))

    def test_different(self):
        expected = go_results(self.go)["pkg"]
        for lines in (self.blood[:1] + self.blood[3:],
                      [line.replace("SKIP", "PASS") for line in self.blood]):
            with self.assertRaises(ValueError):
                compare("pkg", expected, blood_results(lines))

    def test_incomplete_or_duplicate(self):
        for results, lines in ((go_results, self.go), (blood_results, self.blood)):
            for bad in ([], lines[:-1], lines[:2] + lines[1:], lines[:-2] + lines[-1:]):
                with self.assertRaises(ValueError):
                    results(bad)


if __name__ == "__main__":
    unittest.main()
