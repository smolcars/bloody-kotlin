import compare_packages
import os
from pathlib import Path
import tempfile
from unittest.mock import patch
import unittest

from compare_packages import blood_results, compare, package_results


class Outcomes(unittest.TestCase):
    def setUp(self):
        self.reference = ["pkg\tpass\tTestA", "pkg\tskip\tTestA/sub"]
        self.blood = ["=== RUN   TestA", "=== RUN   TestA/sub", "--- SKIP: TestA/sub",
                      "--- PASS: TestA", "PASS"]

    def test_migration_inventory(self):
        def read(name):
            return package_results((compare_packages.BASELINE / name).read_text().splitlines())

        packages = read("packages.tsv")
        self.assertEqual(len(packages), 23)
        self.assertEqual(sum(map(len, packages.values())), 6219)
        self.assertEqual(sum(status == "skip" for tests in packages.values()
                             for status in tests.values()), 489)
        interop = read("interop.tsv")
        self.assertEqual(list(interop), ["interop"])
        self.assertEqual(len(interop["interop"]), 22)

    def test_package_inputs(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            packages, interop = root / "packages.tsv", root / "interop.tsv"
            for path in (packages, interop):
                path.write_text("original")
            with patch.object(compare_packages, "BASELINE", root), patch.object(
                    compare_packages, "verified_origin", return_value={"binary": "before"}) as origin:
                saved = compare_packages.identity(root)
                for path in (packages, interop):
                    path.write_text("different")
                    self.assertNotEqual(saved, compare_packages.identity(root))
                    path.write_text("original")
                origin.return_value = {"binary": "after"}
                self.assertNotEqual(saved, compare_packages.identity(root))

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
        self.assertEqual(package_results(self.reference)["pkg"], blood_results(self.blood))

    def test_different(self):
        expected = package_results(self.reference)["pkg"]
        for lines in (self.blood[:1] + self.blood[3:],
                      [line.replace("SKIP", "PASS") for line in self.blood]):
            with self.assertRaises(ValueError):
                compare("pkg", expected, blood_results(lines))

    def test_incomplete_or_duplicate(self):
        for bad in ([], self.reference * 2, ["pkg\tfail\tfoo"], ["../pkg\tpass\tfoo"], ["pkg"]):
            with self.assertRaises(ValueError):
                package_results(bad)
        lines = self.blood
        for bad in ([], lines[:-1], lines[:2] + lines[1:], lines[:-2] + lines[-1:]):
            with self.assertRaises(ValueError):
                blood_results(bad)

    def test_parallel_run_packages_preserves_order_and_failures(self):
        expected = {
            "pkg_a": {"TestA": "pass", "TestA/1": "pass"},
            "pkg_b": {"TestB": "pass"},
        }
        interop = {"TestShardNames": "pass", "TestShardNames/a": "pass", "TestShardNames/b": "pass"}
        printed = []

        def fake_shard(binary, directory, env, name, shard):
            pkg = env["TEST_PACKAGE"]
            if name == "list":
                if pkg == "interop":
                    return ["TestShardNames"]
                return ["TestA"] if pkg == "pkg_a" else ["TestB"]
            if pkg == "interop":
                if shard == "0/2":
                    return ["=== RUN   TestShardNames", "=== RUN   TestShardNames/a",
                            "--- PASS: TestShardNames/a", "--- PASS: TestShardNames", "PASS"]
                if shard == "1/2":
                    return ["=== RUN   TestShardNames", "=== RUN   TestShardNames/b",
                            "--- PASS: TestShardNames/b", "--- PASS: TestShardNames", "PASS"]
                return ["=== RUN   TestShardNames", "=== RUN   TestShardNames/a",
                        "--- PASS: TestShardNames/a", "=== RUN   TestShardNames/b",
                        "--- PASS: TestShardNames/b", "--- PASS: TestShardNames", "PASS"]
            if pkg == "pkg_a":
                return ["=== RUN   TestA", "=== RUN   TestA/1", "--- PASS: TestA/1",
                        "--- PASS: TestA", "PASS"]
            return ["=== RUN   TestB", "--- PASS: TestB", "PASS"]

        class FakeCompleted:
            returncode = 1
            stderr = "rt: collection across an unrooted caller"
            stdout = ""

        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            with patch.object(compare_packages, "_run_shard", side_effect=fake_shard), patch.object(
                    compare_packages.subprocess, "run", return_value=FakeCompleted()), patch.object(
                    compare_packages, "compare", side_effect=lambda p, e, a: printed.append((p, e == a))):
                compare_packages.run_packages(
                    Path("verify"), root, {}, ["interop", "pkg_a", "pkg_b"], expected, interop, jobs=3
                )
        self.assertEqual(printed, [("sharded", True), ("interop", True), ("pkg_a", True), ("pkg_b", True)])


if __name__ == "__main__":
    unittest.main()
