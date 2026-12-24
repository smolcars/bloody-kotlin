import unittest
from pathlib import Path

from results import compare, inspect


class AuditTest(unittest.TestCase):
    def setUp(self):
        self.root = Path("app")
        self.files = ["app/build/generated/Dao.kt", "app/src/Main.kt"]
        self.events = [
            dict(kind="compile", task="compile"),
            dict(kind="sources", task="compile", output="classes", files=self.files),
            dict(kind="compiled", output="classes", files=self.files, sha256="kc"),
            dict(kind="end", task="compile", failed=False, skipped=None),
            dict(kind="suite", task="test"),
            dict(kind="test", task="test", className="DaoTest", name="load", status="SUCCESS"),
            dict(kind="end", task="test", failed=False, skipped=None),
        ]

    def report(self):
        return inspect(self.events, self.root, "kc", False)

    def test_fallback_after_failure(self):
        self.events.pop(2)
        with self.assertRaisesRegex(ValueError, "missing compiler"):
            self.report()

    def test_wrong_executable(self):
        self.events[2]["sha256"] = "kotlinc"
        with self.assertRaisesRegex(ValueError, "wrong or missing compiler"):
            self.report()

    def test_missing_generated_source(self):
        self.events[2]["files"] = ["app/src/Main.kt"]
        with self.assertRaisesRegex(ValueError, "expected Kotlin sources"):
            self.report()

    def test_fragment_metadata_does_not_supply_a_positional_source(self):
        args = ["-Xfragment-sources=main:app/src/Main.kt", *self.files]
        self.events[2]["files"] = args
        self.assertEqual(self.report()["modules"]["compile"], ["build/generated/Dao.kt", "src/Main.kt"])
        args.pop()
        with self.assertRaisesRegex(ValueError, "expected Kotlin sources"):
            self.report()

    def test_missing_module(self):
        baseline = self.report()
        baseline["modules"]["compileLibrary"] = ["Library.kt"]
        with self.assertRaisesRegex(ValueError, "modules or sources"):
            compare(baseline, self.report())

    def test_cached_task(self):
        self.events[3]["skipped"] = "FROM-CACHE"
        with self.assertRaisesRegex(ValueError, "did not run"):
            self.report()

    def test_duplicate_test_names_still_count(self):
        self.events.insert(5, self.events[5].copy())
        baseline = self.report()
        self.events.pop(5)
        with self.assertRaisesRegex(ValueError, "inventory"):
            compare(baseline, self.report())

    def test_changed_verdicts(self):
        passing = self.report()
        for change in ("FAILURE", "SKIPPED"):
            self.events[5]["status"] = change
            changed = self.report()
            with self.assertRaisesRegex(ValueError, "new failing or skipped"):
                compare(passing, changed)
            compare(changed, changed)
            compare(changed, passing)

    def test_known_empty_suite(self):
        self.events.pop(5)
        self.events[-1]["skipped"] = "NO-SOURCE"
        with self.assertRaisesRegex(ValueError, "no test results"):
            self.report()
        result = inspect(self.events, self.root, "kc", False, allow_empty=True)
        self.assertEqual(result["tests"], [])


if __name__ == "__main__":
    unittest.main()
