import json
import os
import shutil
import subprocess
import unittest.mock
import unittest
from tempfile import TemporaryDirectory
from pathlib import Path

from results import compare, inspect
from run import audit, build, clean_outputs, git, isolate, record_reference, verify_classes


class WorkspaceTest(unittest.TestCase):
    def test_held_out_apps(self):
        for app in ("ha", "streetcomplete"):
            for compiler, flag in (("go", True), ("go", False), ("blood", False)):
                with self.assertRaisesRegex(ValueError, "Held-out"):
                    build(None, app, compiler, flag)

    def test_only_supported_compilers(self):
        with self.assertRaisesRegex(ValueError, "JetBrains reference or Blood"):
            build(None, "mihon", "go")

    def test_host_settings_do_not_leak_into_builds(self):
        with unittest.mock.patch.dict(os.environ, JAVA_OPTS="unexpected", ANDROID_PREFS_ROOT="shared",
                                      KC_IGNORE_ARGS="all", GRADLE_OPTS="unexpected"):
            work = Path("scratch")
            isolate(work)
            for key in ("JAVA_OPTS", "ANDROID_PREFS_ROOT", "KC_IGNORE_ARGS", "GRADLE_OPTS"):
                self.assertNotIn(key, os.environ)
            self.assertEqual(os.environ["HOME"], str(work / "home"))
            for name in ("TMP", "TEMP", "TMPDIR"):
                self.assertEqual(os.environ[name], str(work / "tmp"))

    def test_only_ignored_gradle_outputs_are_disposable(self):
        with TemporaryDirectory() as temp:
            root = Path(temp).resolve()
            git(root, "init", "-q")
            (root / ".gitignore").write_text("build/\n")
            for module in ("lib", "tracked", "src"):
                folder = root / module / "build"
                folder.mkdir(parents=True)
                (folder / "old").touch()
            for module in ("lib", "tracked"):
                (root / module / "build.gradle.kts").touch()
            git(root, "add", "lib/build.gradle.kts", "tracked/build.gradle.kts")
            git(root, "add", "-f", "tracked/build/old")
            clean_outputs(root)
            self.assertFalse((root / "lib/build").exists())
            self.assertTrue((root / "src/build/old").exists())
            self.assertTrue((root / "tracked/build/old").exists())

    def test_linked_android_outputs(self):
        with TemporaryDirectory() as temp:
            checkout = Path(temp).resolve()
            git(checkout, "init", "-q")
            root = checkout / "android"
            root.mkdir()
            (checkout / ".gitignore").write_text("node_modules/\n")

            def library(name):
                module = checkout / "node_modules" / name / "android"
                output = module / "build"
                output.mkdir(parents=True)
                (module / "build.gradle").touch()
                (output / "old").touch()
                return output

            plain, scoped = library("plain"), library("@scope/pkg")
            other = plain.parent.parent / "build"
            other.mkdir()
            (other / "keep").touch()
            clean_outputs(root, linked=True)
            self.assertFalse(plain.exists())
            self.assertFalse(scoped.exists())
            self.assertTrue((other / "keep").exists())
            self.assertTrue((plain.parent / "build.gradle").exists())

            plain.symlink_to(other, target_is_directory=True)
            with self.assertRaisesRegex(ValueError, "disposable"):
                clean_outputs(root, linked=True)
            self.assertTrue((other / "keep").exists())
            plain.unlink()
            tracked = library("tracked")
            git(checkout, "add", "-f", "node_modules/tracked/android/build/old")
            with self.assertRaisesRegex(ValueError, "disposable"):
                clean_outputs(root, linked=True)
            self.assertTrue((tracked / "old").exists())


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

    def test_environment_change(self):
        original = dict(self.report(), environment={"jdk": "21.0.11", "zone": "America/New_York"})
        for key, value in (("zone", "UTC"), ("jdk", "25")):
            changed = dict(original, environment={**original["environment"], key: value})
            with self.assertRaisesRegex(ValueError, "environment"):
                compare(original, changed)

    def test_same_app_variant_and_splits(self):
        original = dict(self.report(), revision="rev", variant="debug", apks={"a": "1", "b": "2"})
        compare(original, dict(original, apks={"a": "3", "b": "4"}))
        for change in (dict(apks={"a": "3"}), dict(revision="changed"), dict(variant="otherDebug")):
            with self.assertRaises(ValueError):
                compare(original, dict(original, **change))

    def test_gradle_action_after_candidate(self):
        self.events.append(dict(kind="fallback", task="compile"))
        with self.assertRaisesRegex(ValueError, "fallback"):
            self.report()

    def test_unaccounted_test_target_or_build(self):
        script = unittest.mock.Mock()
        script.parent.glob.return_value = []
        self.events[4]["task"] = self.events[5]["task"] = self.events[6]["task"] = ":app:testGenericDebugUnitTest"
        env = dict(kind="environment", available=[self.events[4]["task"], ":app:testGoogleplayDebugUnitTest"],
                   includes=[], jdk="21.0.11", zone="America/New_York")
        def check(**changes):
            rows = self.events + [dict(env, **changes)]
            script.read_text.return_value = "\n".join(json.dumps(e) for e in rows)
            return audit(script, self.root, "tasks", "kc", False, 0)
        check()
        for target in (":composeApp:testFdroidDebugUnitTest", ":lib:testGoogleplayDebugUnitTest", ":app:otherTest"):
            with self.assertRaisesRegex(ValueError, "unaccounted"):
                check(available=env["available"] + [target])
        with self.assertRaisesRegex(ValueError, "included"):
            check(includes=["extra"])

    def test_blixt_linked_module_and_flavors(self):
        script = unittest.mock.Mock()
        script.parent.glob.return_value = []
        unit = ":app:testChainregtestNormalDebugUnitTest"
        self.events[4]["task"] = self.events[5]["task"] = self.events[6]["task"] = unit
        self.files[:] = ["app/android/app/src/Main.kt", "app/node_modules/library/android/src/Link.kt"]
        env = dict(kind="environment", available=[unit, ":app:testChainsignetNormalDebugUnitTest"],
                   includes=["gradle-plugin"], jdk="21.0.11", zone="America/New_York")

        def run():
            script.read_text.return_value = "\n".join(json.dumps(e) for e in [*self.events, env])
            return audit(script, self.root / "android", "blixt", "kc", False, 0)

        env["available"].extend([":app:testChainmainnetFakelndReleaseUnitTest",
                                 ":app:testChainregtestNormalDebugOptimizedUnitTest"])
        self.assertIn("node_modules/library/android/src/Link.kt", run()["modules"]["compile"])
        env["available"].append(":library:testReleaseUnitTest")
        with self.assertRaisesRegex(ValueError, "unaccounted"):
            run()
        env["available"].pop()
        env["available"].append(":library:testDebugUnitTest")
        with self.assertRaisesRegex(ValueError, "unaccounted"):
            run()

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
        self.events.insert(0, dict(kind="environment", available=["test", test_task], includes=["build-logic"],
                                   jdk="25.0.5.1", zone="America/New_York"))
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

    @unittest.skipUnless(shutil.which("javac"), "JDK tools unavailable")
    def test_every_class_is_verified(self):
        with TemporaryDirectory() as temp:
            run = Path(temp)
            out, library = run / "out", run / "library"
            library.mkdir()
            (run / "App.java").write_text("class Base {} class App extends Base { int one() { int x = 1; return x; } }")
            subprocess.run(["javac", "-d", out, run / "App.java"], check=True)
            (out / "Base.class").rename(library / "Base.class")
            (run / "compiled-1.json").write_text(json.dumps(dict(output=str(out), classpath=str(run / "none"))))

            def check(project):
                (run / "events.jsonl").write_text("\n".join(json.dumps(e) for e in (
                    dict(kind="sources", task=":app:compileKotlin", output=str(out)),
                    dict(kind="classpath", project=project, files=[str(library)]))))
                verify_classes(run, "app")
                return (run / "classes.log").read_text()

            java = str(Path(shutil.which("java")).resolve().parents[1])
            with unittest.mock.patch.dict(os.environ, JAVA25_HOME=java):
                self.assertTrue(check(":app").endswith("1 classes verified, 0 of them refused\n"))
                with self.assertRaisesRegex(ValueError, "refuses"):
                    check(":other")
                known = unittest.mock.patch.dict("run.UNVERIFIED", app={"App: java.lang.NoClassDefFoundError: Base"})
                with known:
                    check(":other")
                    with unittest.mock.patch("run.subprocess.run"), self.assertRaisesRegex(ValueError, "refuses"):
                        check(":other")
                # Store null where the JVM expects a number: iconst_1, istore_1 becomes aconst_null, istore_1.
                app = out / "App.class"
                self.assertEqual(app.read_bytes().count(b"\x04\x3c"), 1)
                app.write_bytes(app.read_bytes().replace(b"\x04\x3c", b"\x01\x3c"))
                with known, self.assertRaisesRegex(ValueError, "refuses"):
                    check(":app")
                self.assertIn("App: java.lang.VerifyError", (run / "classes.log").read_text())


if __name__ == "__main__":
    unittest.main()
