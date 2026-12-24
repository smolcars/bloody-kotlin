import json
import unittest.mock
import unittest
from tempfile import TemporaryDirectory
from pathlib import Path

from results import compare, inspect
from run import audit, record_reference


class AuditTest(unittest.TestCase):
    def setUp(self):
        self.root = Path("app")
        self.files = ["app/build/generated/Dao.kt", "app/src/Main.kt"]
        self.events = [
            dict(kind="compile", task="compile"),
            dict(kind="sources", task="compile", output="classes", files=self.files),
            dict(kind="compiled", output="classes", files=self.files, sha256="kc", fresh=True),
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

    def test_candidate_must_attest_to_fresh_output(self):
        del self.events[2]["fresh"]
        with self.assertRaisesRegex(ValueError, "fresh"):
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
            self.events[5]["assertion"] = "same" if change == "FAILURE" else None
            changed = self.report()
            with self.assertRaisesRegex(ValueError, "new failing or skipped"):
                compare(passing, changed)
            compare(changed, changed)
            compare(changed, passing)

    def test_only_confirmed_assertions_can_explain_a_failed_build(self):
        self.events[5].update(status="FAILURE", assertion="first")
        self.events[6]["failed"] = True
        self.events.append(dict(kind="verification", tasks=["test"]))
        failed = inspect(self.events, self.root, "kc", False, exit_code=1)
        compare(failed, failed)
        self.events[5]["assertion"] = "different"
        with self.assertRaisesRegex(ValueError, "assertion changed"):
            compare(failed, inspect(self.events, self.root, "kc", False, exit_code=1))
        for event in [dict(kind="verification", tasks=["compile"]),
                      dict(kind="runnerFailure", task="test")]:
            with self.assertRaises(ValueError):
                inspect(self.events[:-1] + [event], self.root, "kc", False, exit_code=1)
        self.events[5]["assertion"] = None
        with self.assertRaisesRegex(ValueError, "assertion"):
            inspect(self.events, self.root, "kc", False, exit_code=1)

    def test_failed_gradle_without_matching_assertions(self):
        with self.assertRaisesRegex(ValueError, "Gradle failed"):
            inspect(self.events, self.root, "kc", False, exit_code=1)

    def test_needs_two_matching_reference_failures(self):
        self.events[2].update(version="2.5.0", task="compile")
        self.events[5].update(status="FAILURE", assertion="first")
        self.events[6]["failed"] = True
        self.events.append(dict(kind="verification", tasks=["test"]))
        with TemporaryDirectory() as directory:
            baseline = Path(directory) / "reference.json"
            first = inspect(self.events, self.root, "kc", True, exit_code=1)
            with self.assertRaisesRegex(ValueError, "Repeat the reference"):
                record_reference(baseline, first)
            self.events[5]["assertion"] = "second"
            with self.assertRaisesRegex(ValueError, "assertion changed"):
                record_reference(baseline, inspect(self.events, self.root, "kc", True, exit_code=1))
            self.assertFalse(baseline.exists())
            record_reference(baseline, first)
            self.assertTrue(baseline.exists())

    def test_screenshot_only_task_must_still_execute(self):
        self.events.extend([dict(kind="suite", task="screenshots"),
                            dict(kind="end", task="screenshots", skipped=None, failed=False)])
        with self.assertRaisesRegex(ValueError, "missing test results"):
            self.report()
        report = inspect(self.events, self.root, "kc", False, empty_suites={"screenshots"})
        self.assertEqual(report["suites"], ["screenshots", "test"])
        for field, value in (("failed", True), ("skipped", "NO-SOURCE"), ("skipped", "SKIPPED")):
            end = dict(self.events[-1], **{field: value})
            with self.assertRaises(ValueError):
                inspect(self.events[:-1] + [end], self.root, "kc", False, empty_suites={"screenshots"})
        with self.assertRaises(ValueError):
            inspect(self.events[:-2], self.root, "kc", False, empty_suites={"screenshots"})

    def test_wake_word_empty_task_requires_no_unit_test_sources(self):
        compile_task = ":microwakeword:compileDebugUnitTestKotlin"
        test_task = ":microwakeword:testDebugUnitTest"
        self.events.extend([dict(kind="suite", task=test_task),
                            dict(kind="end", task=test_task, skipped=None, failed=False)])
        self.events[2].update(version="2.5.0", task="compile")
        script = unittest.mock.Mock()
        def check():
            script.read_text.return_value = "\n".join(json.dumps(e) for e in self.events)
            return audit(script, self.root, "ha", "kc", True, 0)
        with self.assertRaises(ValueError):
            check()
        self.events.extend([dict(kind="compile", task=compile_task),
                            dict(kind="end", task=compile_task, skipped="NO-SOURCE", failed=False)])
        self.assertIn(test_task, check()["suites"])
        self.events[-1]["skipped"] = "SKIPPED"
        with self.assertRaises(ValueError):
            check()

    def test_known_empty_suite(self):
        self.events.pop(5)
        self.events[-1]["skipped"] = "NO-SOURCE"
        with self.assertRaisesRegex(ValueError, "no test results"):
            self.report()
        result = inspect(self.events, self.root, "kc", False, allow_empty=True)
        self.assertEqual(result["tests"], [])


if __name__ == "__main__":
    unittest.main()
