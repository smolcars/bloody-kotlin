import json
import os
import shutil
import subprocess
import sys
import tempfile
import time
import unittest
from pathlib import Path
from unittest.mock import patch

import compare_cases


class Cases(unittest.TestCase):
    def problems(self, text, outcomes, name="case"):
        with patch.object(compare_cases, "outcomes", return_value=outcomes):
            return compare_cases.check(name, text, Path("compiler"), False)

    def test_broken_library_is_no_expected_rejection(self):
        broken = [(("jetbrains",), False, "error")]
        self.assertEqual(len(self.problems("// REJECT: error\nfun main() {}\n", broken)), 1)
        self.assertEqual(len(self.problems("fun main() {}\n", broken)), 1)

    def test_rejection_needs_the_message(self):
        both = [((None, "jetbrains"), False, "a.kt:3:1: error: other words"), ((None, "ours"), False, "a.kt:3:7: bad: no x")]
        self.assertEqual(self.problems("// REJECT: no x\nfun main() {}\n", both), [])
        self.assertEqual(len(self.problems("// REJECT: no y\nfun main() {}\n", both)), 1)
        self.assertEqual(self.problems("// REJECT: no x\n// REJECT: bad\nfun main() {}\n", both), [])
        self.assertEqual(len(self.problems("// REJECT: no x\n// REJECT: no y\nfun main() {}\n", both)), 1)
        reasons = "// REJECT: no x\n// OTHER LINES: why\nfun main() {}\n"
        self.assertEqual(len(self.problems(reasons, both)), 1)
        for said, wrong in (("a.kt:4:1: bad: no x", 1), ("a.kt:3:1: bad: no x\na.kt:4:1: worse", 1), ("a.kt:2:1: warning: x\na.kt:3:1: no x", 0), ("a.kt:3:1: kc can't do no x", 1)):
            self.assertEqual(len(self.problems("// REJECT: no x\nfun main() {}\n", [both[0], ((None, "ours"), False, said)])), wrong)
        self.assertEqual(self.problems(reasons, [both[0], ((None, "ours"), False, "a.kt:4:1: no x")]), [])
        for compiled, said in ((True, "exit 0\n"), (False, "exception: a crash")):
            self.assertEqual(len(self.problems("// REJECT: no x\nfun main() {}\n", [((None, "jetbrains"), compiled, said)])), 1)

    def test_several_cases_in_a_file(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "a.kt"
            path.write_text("// PLUGIN: metro\nimport x\n// CASE: one two\n// REJECT: bad\nval a = b\n// CASE: three\nval c = 1\n")
            found = compare_cases.cases(path)
            self.assertEqual(found, {"a/one two": "// PLUGIN: metro\nimport x\n// REJECT: bad\nval a = b\n", "a/three": "// PLUGIN: metro\nimport x\nval c = 1\n"})
            self.assertEqual(compare_cases.read(found["a/one two"]), ({"PLUGIN": "metro", "REJECT": ["bad"]}, {}, {}, {"Main.kt": "import x\nval a = b\n"}))
            path.write_text("val a = 1\n")
            self.assertEqual(compare_cases.cases(path), {"a": "val a = 1\n"})
            path.write_text("// CASE: b\nval a = 1\n// CASE: c")
            self.assertEqual(list(compare_cases.cases(path)), ["a/b", "a/c"])
            path.write_text("// CASE: b\nval a = 1\n// CASE: b\n")
            with self.assertRaises(ValueError):
                compare_cases.cases(path)
        error = "/tmp/Main.kt:2:9: bad\n"
        for text, wrong in ((error, 0), ("/tmp/Main.kt:1:1: warning: unused\n" + error, 0), (error + error.replace("bad", "worse"), 1), (error + ":0:0: worse", 1)):
            self.assertEqual(len(self.problems(found["a/one two"], [((None, "ours"), False, text)], "a/one two")), wrong)

    def test_headers(self):
        for wrong in ("// OPTINOS: -x\n", "// REJECT: a\n// PRINTS: b\n", "// REJECT: a\n// ONLY OURS: b\n"):
            with self.assertRaises(ValueError):
                compare_cases.read(wrong)
            self.assertEqual(len(self.problems(wrong, [])), 1)
        self.assertEqual(compare_cases.read("// LIBRARY OPTIONS: -x\n// FILE: hidden/a.kt\na\n// FILE: lib/b.kt\nb\n// Note: c\n"),
                         ({"LIBRARY OPTIONS": "-x"}, {"hidden/a.kt": "a\n"}, {"lib/b.kt": "b\n// Note: c\n"}, {}))

    def test_only_ours_refuses_what_it_cannot_do(self):
        text = "// UNSUPPORTED: kc can't\nfun main() {}\n"
        for said, wrong in (("exception: a crash", 0), ("a.kt:1:1: error: bad", 1)):
            self.assertEqual(len(self.problems(text, [((None, "jetbrains"), False, said)])), wrong)
        for said, wrong in (("exit 0\nb\n", 0), ("exit 0\na\n", 1)):
            self.assertEqual(len(self.problems("// PRINTS: a\nfun main() {}\n", [((None, "jetbrains"), True, said)])), wrong)
        self.assertEqual(self.problems(text, [((None, "ours"), False, "kc can't do it")]), [])
        for refused, said in ((True, "kc can't do it"), (False, "no")):
            self.assertEqual(len(self.problems(text, [((None, "ours"), refused, said)])), 1)

    def test_messages_are_compared_by_place_and_text(self):
        case = "// MESSAGES: -Werror\nfun main() {}\n"
        jetbrains = ((None, "jetbrains"), False, "/a/src/Main.kt:1:5: warning: unused.\nfun f() = 1\n    ^\n"
                     "/a/src/Main.kt:2:1: error: bad.")
        same = ((None, "ours"), False, "/b/src/Main.kt:1:5: warning: unused\n/b/src/Main.kt:2:1: bad\n")
        self.assertEqual(self.problems(case, [jetbrains, same]), [])
        for other in ("", same[2].replace("1:5", "1:6"), same[2].replace("warning: ", ""), same[2] + "Main.kt:3:1: more"):
            self.assertEqual(len(self.problems(case, [jetbrains, (same[0], False, other)])), 1)
        self.assertEqual(len(self.problems(case, [jetbrains, (same[0], True, same[2])])), 1)
        silent = [((None, who), True, "") for who in ("jetbrains", "ours")]
        self.assertEqual(len(self.problems(case, silent)), 1)

    def test_names_and_places_are_compared(self):
        said = lambda who, text: ((None, who), False, text)
        theirs = said("jetbrains", "/tmp/a.kt:1:2: error: [BAD] no x.\n/tmp/a.kt:2:1: warning: [ODD] y.\n")
        case = "// NAMES:\n{}fun main() {{}}\n"
        same = "/tmp/a.kt:1:2: [BAD] other\n/tmp/a.kt:2:1: warning: [ODD] y\n"
        self.assertEqual(self.problems(case.format(""), [theirs, said("ours", same)]), [])
        for wrong in ("a.kt:1:2: [BAD] no x\n", "".join(reversed(same.splitlines(True))), same.replace("warning: ", ""), same.replace("1:2", "1:3"), same + "a.kt:1:2: [BAD] again\n"):
            self.assertEqual(len(self.problems(case.format(""), [theirs, said("ours", wrong)])), 1)
        in_other_order = case.format("// OTHER ORDER: why\n")
        self.assertEqual(self.problems(in_other_order, [theirs, said("ours", "".join(reversed(same.splitlines(True))))]), [])
        self.assertEqual(len(self.problems(in_other_order, [theirs, said("ours", same)])), 1)
        other = case.format("// ONLY OURS: a.kt:1:3: BAD\n// ONLY JETBRAINS: a.kt:1:2: BAD\n")
        self.assertEqual(self.problems(other, [theirs, said("ours", same.replace("1:2", "1:3"))]), [])
        self.assertEqual(len(self.problems(other, [theirs, said("ours", same)])), 1)
        silent = [((None, who), True, "") for who in ("jetbrains", "ours")]
        self.assertEqual(self.problems(case.format(""), silent), [])
        self.assertEqual(len(self.problems(case.format(""), [silent[0], said("ours", "")])), 1)
        gone = case.format("// ONLY JETBRAINS: a.kt:3:1: BAD\n")
        self.assertEqual(len(self.problems(gone, [theirs, said("ours", same)])), 1)

    def test_other_columns_are_an_exact_list(self):
        text = "// NAMES:\n%sfun main() {}\n"
        ours, theirs = "a.kt:2:1: error: [BAD] no\na.kt:3:1: error: [BAD] no", "a.kt:2:5: error: [BAD] no\na.kt:3:1: error: [BAD] no"
        def judged(headers, ours=ours):
            return self.problems(text % headers, [((None, "jetbrains"), False, theirs), ((None, "ours"), False, ours)])
        self.assertEqual(judged("// OTHER COLUMNS: a.kt:2:1\n"), [])
        for headers in ("", "// OTHER COLUMNS: a.kt:2:1 a.kt:3:1\n", "// OTHER COLUMNS: a.kt:2:2\n"):
            self.assertEqual(len(judged(headers)), 1)
        for other in (theirs, ours.replace("[BAD]", "[WORSE]", 1), ours.replace(":2:1", ":4:1"), ours.splitlines()[0]):
            self.assertEqual(len(judged("// OTHER COLUMNS: a.kt:2:1\n", other)), 1)
        with self.assertRaises(ValueError):
            compare_cases.read("// REJECT: a\n// OTHER COLUMNS: a.kt:2:1\n")
        with self.assertRaises(ValueError):
            compare_cases.read("// NAMES:\n// OTHER COLUMNS:\n")
        # The order of the messages in the same columns counts all the same.
        theirs += "\na.kt:4:1: error: [BAD] no"
        ours += "\na.kt:4:1: error: [BAD] no"
        self.assertEqual(judged("// OTHER COLUMNS: a.kt:2:1\n", ours), [])
        turned = "\n".join(reversed(ours.splitlines()))
        self.assertEqual(len(judged("// OTHER COLUMNS: a.kt:2:1\n", turned)), 1)
        self.assertEqual(judged("// OTHER COLUMNS: a.kt:2:1\n// OTHER ORDER: why\n", turned), [])

    def test_known_bug_must_still_be_there(self):
        case = "// KNOWN BUG: ours then jetbrains: VerifyError\n// FILE: lib/a.kt\nval a = 1\n// FILE: Main.kt\nfun main() {}\n"
        fine, broken = (True, "exit 0\n"), (True, "exit 1\nVerifyError")
        other, refused = (True, "exit 1\nNoSuchMethodError"), (False, "VerifyError")
        for ours, theirs, wrong in ((fine, broken, 0), (fine, fine, 1), (broken, broken, 1), (fine, other, 1), (fine, refused, 1)):
            found = [(("jetbrains", "jetbrains"), *fine), (("ours", "jetbrains"), *theirs), (("ours", "ours"), *ours)]
            self.assertEqual(len(self.problems(case, found)), wrong)
            self.assertEqual(len(self.problems(case.replace("ours then", "our"), found)), 1 + (ours == broken) + (theirs[1] != fine[1]))

    def test_known_wrong_classes_must_still_be_there(self):
        found = ["A.f()V has no line numbers", "A.g()V: line 9 isn't in the source map"]
        with tempfile.TemporaryDirectory() as tmp, patch.object(compare_cases, "_compile_module", return_value=(0, "")), \
                patch.object(compare_cases, "class_problems", return_value=found):
            (Path(tmp) / "A.class").touch()
            for known, code in (([], 1), (["f()V has no line"], 1), (["f()V has no line", "isn't in the source map"], 0), (["()V", "other"], 0)):
                known = dict.fromkeys(known, False)
                self.assertEqual(compare_cases.compile_module("ours", None, None, [], "", tmp, known=known)[0], code)
                self.assertEqual([part for part, seen in known.items() if not seen], ["other"] if "other" in known else [])
        self.assertEqual(len(self.problems("fun main() {}\n", [((), True, "No class of ours has it")])), 1)

    def test_module_of_java_alone_needs_no_kotlin_compiler(self):
        with tempfile.TemporaryDirectory() as tmp, patch.object(compare_cases, "run", return_value=(0, "")) as run:
            compare_cases.compile_module("ours", Path("kc"), None, [Path("A.java")], "", Path(tmp) / "out")
            self.assertEqual([call.args[0] for call in run.call_args_list], ["javac"])

    def test_cache_root_honors_disable_values_and_rejects_relative_paths(self):
        with tempfile.TemporaryDirectory() as tmp:
            work = Path(tmp) / "work"
            for disabled in ("off", "OFF", "0", "false", "False"):
                with patch.dict(
                    os.environ,
                    {"KC_KOTLINC_CACHE": disabled, "BLOODY_KOTLIN_WORK": str(work)},
                    clear=False,
                ):
                    self.assertIsNone(compare_cases._cache_root(True))
            with patch.dict(os.environ, {"KC_KOTLINC_CACHE": "relative/dir"}, clear=False):
                with self.assertRaises(ValueError):
                    compare_cases._cache_root(True)

    def test_cache_key_changes_with_sources_and_classpath(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            kotlin = root / "kotlin"
            (kotlin / "lib").mkdir(parents=True)
            (kotlin / "build.txt").write_text("2.5.0\n")
            (kotlin / "lib/kotlin-compiler.jar").write_bytes(b"compiler-jar")
            stdlib = kotlin / "lib/kotlin-stdlib.jar"
            stdlib.write_bytes(b"stdlib-jar")

            src_root = root / "src"
            src_root.mkdir()
            main_kt = src_root / "Main.kt"
            main_kt.write_text("fun main() = println(1)\n")

            lib_dir = root / "lib-out"
            lib_dir.mkdir()
            (lib_dir / "Lib.class").write_bytes(b"class-v1")
            cp = f"{stdlib}{os.pathsep}{lib_dir}"

            with patch.dict(os.environ, {"KOTLIN_HOME": str(kotlin), "KC_KOTLINC_CACHE": str(root / "cache")}):
                with patch.object(compare_cases.CaseRuntime, "_prepare_worker_classes", return_value=None):
                    with compare_cases.CaseRuntime(jobs=1, use_cache=True) as rt:
                        k1 = rt._cache_key(None, [main_kt], src_root, cp)
                        self.assertEqual(k1, rt._cache_key(None, [main_kt], src_root, cp))

                        main_kt.write_text("fun main() = println(2)\n")
                        k2 = rt._cache_key(None, [main_kt], src_root, cp)
                        self.assertNotEqual(k1, k2)

                        main_kt.write_text("fun main() = println(1)\n")
                        (lib_dir / "Lib.class").write_bytes(b"class-v2")
                        k3 = rt._cache_key(None, [main_kt], src_root, cp)
                        self.assertNotEqual(k1, k3)
                        self.assertNotEqual(k3, rt._cache_key(None, [main_kt], src_root, cp, extra=["-Werror"]))

    def test_cache_validates_entries_and_replaces_incomplete_ones(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            cache = root / "cache"
            with patch.dict(os.environ, {"KC_KOTLINC_CACHE": str(cache)}):
                with patch.object(compare_cases.CaseRuntime, "_prepare_worker_classes", return_value=None):
                    with compare_cases.CaseRuntime(jobs=1, use_cache=False) as rt:
                        self.assertIsNone(rt.cache_dir)
                    with compare_cases.CaseRuntime(jobs=1, use_cache=True) as rt:
                        # Incomplete code=0 entry missing out/ must be treated as a miss.
                        damaged = rt.cache_dir / "abc123"
                        damaged.mkdir(parents=True)
                        (damaged / "meta.json").write_text(json.dumps({"code": 0, "text": ""}))
                        self.assertIsNone(rt.cache_get("abc123", root / "miss"))

                        # Malformed JSON objects (list, null, invalid UTF-8) must be treated as misses.
                        for idx, payload in enumerate((b"[]", b"null", b"\xff\xfe")):
                            bad = rt.cache_dir / f"bad-{idx}"
                            bad.mkdir(parents=True)
                            (bad / "meta.json").write_bytes(payload)
                            self.assertIsNone(rt.cache_get(f"bad-{idx}", root / f"miss-{idx}"))

                        # Non-compilation exit codes must not be cached.
                        out = root / "out"
                        out.mkdir()
                        (out / "MainKt.class").write_bytes(b"\xca\xfe\xba\xbe")
                        rt.cache_put("bad-exit", out, 2, "internal error")
                        rt.cache_put("killed", out, -9, "")
                        self.assertIsNone(rt.cache_get("bad-exit", root / "r1"))
                        self.assertIsNone(rt.cache_get("killed", root / "r2"))

                        # Valid cache_put replaces the damaged entry and round-trips cleanly.
                        rt.cache_put("abc123", out, 0, "ok")
                        restored = root / "restored"
                        hit = rt.cache_get("abc123", restored)
                        self.assertEqual(hit, (0, "ok"))
                        self.assertEqual((restored / "MainKt.class").read_bytes(), b"\xca\xfe\xba\xbe")

    def test_worker_kotlin_infra_failure_falls_back_and_does_not_poison_cache(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            kotlin = root / "kotlin"
            (kotlin / "lib").mkdir(parents=True)
            (kotlin / "build.txt").write_text("2.5.0\n")
            (kotlin / "lib/kotlin-compiler.jar").write_bytes(b"jar")
            src = root / "src/Main.kt"
            src.parent.mkdir()
            src.write_text("fun main() {}\n")
            out = root / "out"

            with patch.dict(os.environ, {"KOTLIN_HOME": str(kotlin), "KC_KOTLINC_CACHE": str(root / "cache")}):
                with patch.object(compare_cases.CaseRuntime, "_prepare_worker_classes", return_value=None):
                    with compare_cases.CaseRuntime(jobs=1, use_cache=True) as rt:
                        class FakePool:
                            def call(self, *args, **kwargs):
                                out.mkdir(parents=True, exist_ok=True)
                                (out / "Partial.class").write_bytes(b"stale")
                                return None

                            def close(self):
                                pass

                        rt._compile_pool = FakePool()
                        with patch.object(compare_cases, "run", return_value=(2, "internal error")) as run_mock:
                            code, text = rt.compile_jetbrains(None, [src], src.parent, "", out)
                            self.assertEqual((code, text), (2, "internal error"))
                            run_mock.assert_called_once()
                        self.assertFalse(out.exists())
                        self.assertEqual(list(rt.cache_dir.iterdir()), [])

    def test_worker_infra_failure_and_javac_fallback_restore_clean_output(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            kotlin = root / "kotlin"
            (kotlin / "lib").mkdir(parents=True)
            (kotlin / "build.txt").write_text("2.5.0\n")
            (kotlin / "lib/kotlin-compiler.jar").write_bytes(b"jar")
            src_kt = root / "src/Main.kt"
            src_java = root / "src/Helper.java"
            src_kt.parent.mkdir()
            src_kt.write_text("fun main() {}\n")
            src_java.write_text("public class Helper {}\n")
            out = root / "out"

            with patch.dict(os.environ, {"KOTLIN_HOME": str(kotlin), "KC_KOTLINC_CACHE": str(root / "cache")}):
                with patch.object(compare_cases.CaseRuntime, "_prepare_worker_classes", return_value=None):
                    with compare_cases.CaseRuntime(jobs=1, use_cache=True) as rt:
                        class FakePool:
                            def call(self, kind, *args, **kwargs):
                                if kind == "K":
                                    out.mkdir(parents=True, exist_ok=True)
                                    (out / "MainKt.class").write_bytes(b"kotlin-ok")
                                    return 0, ""
                                # Simulate javac worker leaving partial output then crashing.
                                (out / "Partial.class").write_bytes(b"stale")
                                return None

                            def close(self):
                                pass

                        rt._compile_pool = FakePool()
                        seen_files = []

                        def fake_run(*args):
                            seen_files.extend(sorted(p.name for p in out.iterdir()))
                            return 2, "internal error"

                        with patch.object(compare_cases, "run", side_effect=fake_run):
                            code, text = rt.compile_jetbrains(None, [src_kt, src_java], src_kt.parent, "", out)
                            self.assertEqual((code, text), (2, "internal error"))
                        # Pre-javac Kotlin class was preserved while partial javac class was removed.
                        self.assertEqual(seen_files, ["MainKt.class"])
                        # Exit code 2 must not have been persisted to cache.
                        self.assertEqual(list(rt.cache_dir.iterdir()), [])

    def test_worker_pool_enforces_full_line_deadline_and_strict_base64(self):
        if os.name != "posix":
            self.skipTest("_WorkerPool is POSIX-only")
        slow = [sys.executable, "-u", "-c",
                "import sys, time; sys.stdin.readline(); sys.stdout.write('0\\t'); sys.stdout.flush(); time.sleep(0.5); sys.stdout.write('b2s=\\n'); sys.stdout.flush()"]
        pool = compare_cases._WorkerPool(slow, 1)
        try:
            self.assertIsNone(pool.call("R", "cp", "Main", timeout=0.15))
        finally:
            pool.close()

        # Timeout cleanup must return promptly even when a descendant inherits stdout.
        inherited = [sys.executable, "-u", "-c",
                     "import subprocess, sys, time; sys.stdin.readline(); "
                     "subprocess.Popen([sys.executable, '-c', 'import time; time.sleep(1.5)']); "
                     "time.sleep(1.5)"]
        pool = compare_cases._WorkerPool(inherited, 1)
        try:
            start = time.monotonic()
            self.assertIsNone(pool.call("R", "cp", "Main", timeout=0.15))
            self.assertLess(time.monotonic() - start, 0.8)
        finally:
            pool.close()

        unterminated = [sys.executable, "-u", "-c",
                        "import sys; sys.stdin.readline(); sys.stdout.write('0\\tb2s='); sys.stdout.flush(); sys.exit(2)"]
        pool = compare_cases._WorkerPool(unterminated, 1)
        try:
            self.assertIsNone(pool.call("R", "cp", "Main", timeout=5.0))
        finally:
            pool.close()

        bad_b64 = [sys.executable, "-u", "-c",
                   "import sys; sys.stdin.readline(); sys.stdout.write('0\\t!!!\\n'); sys.stdout.flush()"]
        pool = compare_cases._WorkerPool(bad_b64, 1)
        try:
            self.assertIsNone(pool.call("R", "cp", "Main", timeout=5.0))
        finally:
            pool.close()

    def test_non_posix_skips_worker_pools_and_keeps_cache_and_fallback(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            kotlin = root / "kotlin"
            (kotlin / "lib").mkdir(parents=True)
            (kotlin / "build.txt").write_text("2.5.0\n")
            compiler_jar = kotlin / "lib/kotlin-compiler.jar"
            compiler_jar.write_bytes(b"jar")
            src = root / "src/Main.kt"
            src.parent.mkdir()
            src.write_text("fun main() {}\n")
            out = root / "out"
            with patch.dict(os.environ, {"KOTLIN_HOME": str(kotlin), "KC_KOTLINC_CACHE": str(root / "cache")}):
                with patch.object(compare_cases, "Path", type(root)), patch.object(compare_cases.os, "name", "nt"):
                    with self.assertRaises(RuntimeError):
                        compare_cases._WorkerPool(["java"], 1)
                    self.assertEqual(
                        compare_cases._kotlinc_command(kotlin),
                        ["java", "-cp", compiler_jar, "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler"],
                    )
                    self.assertEqual(
                        compare_cases._kotlinc_command(root / "no-jar"),
                        [root / "no-jar/bin/kotlinc.bat"],
                    )
                    self.assertEqual(compare_cases._kotlinc_command(root / "no-jar", assertions=True)[1:], ["-J-ea"])

                    def fake_run(*args):
                        if "-d" in args:
                            dest = type(root)(args[args.index("-d") + 1])
                            dest.mkdir(parents=True, exist_ok=True)
                            (dest / "MainKt.class").write_bytes(b"ok")
                        return 0, "ok"

                    with patch.object(compare_cases.CaseRuntime, "_prepare_worker_classes") as prep, \
                            patch.object(compare_cases, "run", side_effect=fake_run) as run_mock:
                        with compare_cases.CaseRuntime(jobs=2, use_cache=True) as rt:
                            prep.assert_not_called()
                            self.assertIsNone(rt._worker_dir)
                            self.assertIsNone(rt._compile_pool)
                            self.assertIsNone(rt._run_pool)
                            self.assertEqual(rt.cache_dir, root / "cache/cases-v2")
                            run_mock.reset_mock()
                            code, text = rt.compile_jetbrains(None, [src], src.parent, "", out)
                            self.assertEqual((code, text), (0, "ok"))
                            run_mock.assert_called_once()
                            cmd = run_mock.call_args[0]
                            self.assertEqual(
                                cmd[:4],
                                ("java", "-cp", compiler_jar, "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler"),
                            )
                            self.assertNotIn(kotlin / "bin/kotlinc", cmd)
                            # Second compile is served from cases-v2 cache without invoking subprocess.
                            out2 = root / "out2"
                            self.assertEqual(rt.compile_jetbrains(None, [src], src.parent, "", out2), (0, "ok"))
                            self.assertEqual(run_mock.call_count, 1)
                            self.assertEqual((out2 / "MainKt.class").read_bytes(), b"ok")
                            run_mock.reset_mock()
                            self.assertEqual(rt.run_java("cp", "Main"), (0, "ok"))
                            run_mock.assert_called_once_with("java", "-Xverify:all", "-cp", "cp", "Main")

    def test_case_worker_enforces_main_contract_and_isolates_state(self):
        if os.name != "posix":
            self.skipTest("_WorkerPool is POSIX-only")
        if not shutil.which("javac") or not shutil.which("java"):
            self.skipTest("JDK tools unavailable")
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            classes = {
                "Good": 'public class Good { public static void main(String[] a) { System.out.println("ok"); } }',
                "PrivMain": 'public class PrivMain { private static void main(String[] a) { System.out.println("nope"); } }',
                "IntMain": 'public class IntMain { static { System.out.println("clinit"); } public static int main(String[] a) { System.out.println("nope"); return 0; } }',
                "ReadIn": 'public class ReadIn { public static void main(String[] a) throws Exception { System.out.println(System.in.read()); } }',
                "MutateState": 'public class MutateState { public static void main(String[] a) { System.out.println(System.getProperty("case.marker") + "|" + Thread.currentThread().getName()); System.setProperty("case.marker", "leaked"); Thread.currentThread().setName("renamed"); } }',
                "SpawnDaemon": 'public class SpawnDaemon { public static void main(String[] a) { Thread t = new Thread(() -> { try { Thread.sleep(60000); } catch (InterruptedException ignored) {} }); t.setDaemon(true); t.start(); System.out.println("daemon-ok"); } }',
                "NonDaemon": 'public class NonDaemon { public static void main(String[] a) { new Thread(() -> { try { Thread.sleep(50); } catch (InterruptedException ignored) {} System.out.println("async-ok"); }).start(); System.out.println("main-ok"); } }',
            }
            for name, src in classes.items():
                d = root / name
                d.mkdir()
                f = d / f"{name}.java"
                f.write_text(src + "\n")
                subprocess.run(["javac", "-d", str(d), str(f)], check=True)

            with patch.dict(os.environ, {"KC_KOTLINC_CACHE": "off"}, clear=False):
                with compare_cases.CaseRuntime(jobs=1, use_cache=False) as rt:
                    self.assertIsNotNone(rt._run_pool)
                    # Entry-point checks match java launcher without triggering <clinit> on invalid main.
                    self.assertEqual(rt.run_java(str(root / "Good"), "Good"), (0, "ok\n"))
                    code, _ = rt.run_java(str(root / "PrivMain"), "PrivMain")
                    self.assertEqual(code, 1)
                    code, out_int = rt.run_java(str(root / "IntMain"), "IntMain")
                    self.assertEqual(code, 1)
                    self.assertNotIn("clinit", out_int)
                    # Reading stdin returns EOF (-1) instead of deadlocking protocol.
                    self.assertEqual(rt.run_java(str(root / "ReadIn"), "ReadIn"), (0, "-1\n"))
                    # System properties and thread name do not leak across executions in the same worker.
                    first = rt.run_java(str(root / "MutateState"), "MutateState")
                    second = rt.run_java(str(root / "MutateState"), "MutateState")
                    self.assertEqual(first, second)
                    self.assertTrue(first[1].startswith("null|"))
                    # A case leaving a live daemon thread recycles the worker cleanly.
                    before_daemon_pid = rt._run_pool._procs[0].pid
                    self.assertEqual(rt.run_java(str(root / "SpawnDaemon"), "SpawnDaemon"), (0, "daemon-ok\n"))
                    self.assertEqual(rt.run_java(str(root / "Good"), "Good"), (0, "ok\n"))
                    self.assertNotEqual(rt._run_pool._procs[0].pid, before_daemon_pid)
                    # A case leaving a live non-daemon thread reruns via standalone java and captures its output.
                    before_pid = rt._run_pool._procs[0].pid
                    code, out_async = rt.run_java(str(root / "NonDaemon"), "NonDaemon")
                    self.assertEqual(code, 0)
                    self.assertEqual(out_async.splitlines(), ["main-ok", "async-ok"])
                    # Next run uses a freshly spawned worker.
                    self.assertEqual(rt.run_java(str(root / "Good"), "Good"), (0, "ok\n"))
                    self.assertNotEqual(rt._run_pool._procs[0].pid, before_pid)

    def test_kc_pool_reuses_server_recycles_on_exit_and_fails_loudly_on_crash(self):
        if os.name != "posix":
            self.skipTest("_KcPool is POSIX-only")
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            fake_kc = root / "fake-kc"
            fake_kc.write_text(
                f"#!{sys.executable}\n"
                "import json, os, sys, time\n"
                "assert sys.argv[1:] == ['-serve'], sys.argv\n"
                "for line in sys.stdin:\n"
                "    args = json.loads(line)\n"
                "    if 'CRASH' in args:\n"
                "        sys.stderr.write('panic: boom\\n')\n"
                "        sys.stderr.flush()\n"
                "        sys.exit(2)\n"
                "    if 'MALFORMED' in args:\n"
                "        sys.stdout.write('not-json\\n')\n"
                "        sys.stdout.flush()\n"
                "        continue\n"
                "    if 'SLOW' in args:\n"
                "        time.sleep(0.5)\n"
                "        sys.stdout.write(json.dumps({'code': 0, 'out': ''}) + '\\n')\n"
                "        sys.stdout.flush()\n"
                "        continue\n"
                "    if 'EXIT_AFTER' in args:\n"
                "        sys.stdout.write(json.dumps({'code': 1, 'out': f'pid={os.getpid()}', 'exit': True}) + '\\n')\n"
                "        sys.stdout.flush()\n"
                "        sys.exit(0)\n"
                "    out = f'pid={os.getpid()}|args={json.dumps(args)}\\nPicked up JAVA_TOOL_OPTIONS: -Xmx1g'\n"
                "    sys.stdout.write(json.dumps({'code': 0, 'out': out}) + '\\n')\n"
                "    sys.stdout.flush()\n"
            )
            fake_kc.chmod(0o755)

            pool = compare_cases._KcPool(fake_kc, 1)
            try:
                c1, out1 = pool.compile(["-serialization", "Main.kt"])
                c2, out2 = pool.compile(["-friend-paths", "lib", "Main.kt"])
                self.assertEqual((c1, c2), (0, 0))
                self.assertNotIn("JAVA_TOOL_OPTIONS", out1)
                pid1 = out1.split("|", 1)[0]
                pid2 = out2.split("|", 1)[0]
                self.assertEqual(pid1, pid2)
                self.assertIn('["-serialization", "Main.kt"]', out1)
                self.assertIn('["-friend-paths", "lib", "Main.kt"]', out2)

                # exit=True returns the compiler reply and recycles the worker for the next call.
                c3, out3 = pool.compile(["EXIT_AFTER"])
                self.assertEqual((c3, out3), (1, pid1))
                c4, out4 = pool.compile(["Main.kt"])
                self.assertEqual(c4, 0)
                self.assertNotEqual(out4.split("|", 1)[0], pid1)

                # Crash, malformed JSON, and timeout must raise RuntimeError (never hide a -serve bug).
                with self.assertRaisesRegex(RuntimeError, "panic: boom"):
                    pool.compile(["CRASH"])
                with self.assertRaisesRegex(RuntimeError, "kc -serve:"):
                    pool.compile(["MALFORMED"])
                with self.assertRaisesRegex(RuntimeError, "exited unexpectedly or timed out"):
                    pool.compile(["SLOW"], timeout=0.1)

                # Pool recovers cleanly after discarding broken workers.
                c5, _ = pool.compile(["Main.kt"])
                self.assertEqual(c5, 0)
            finally:
                pool.close()

    def test_kc_pool_rejects_between_request_crash_bad_retire_and_shutdown_failure(self):
        if os.name != "posix":
            self.skipTest("_KcPool is POSIX-only")
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            fake_kc = root / "fake-kc-bad"
            fake_kc.write_text(
                f"#!{sys.executable}\n"
                "import json, sys, time\n"
                "for line in sys.stdin:\n"
                "    args = json.loads(line)\n"
                "    if 'DIE_AFTER_OK' in args:\n"
                "        sys.stdout.write(json.dumps({'code': 0, 'out': ''}) + '\\n')\n"
                "        sys.stdout.flush()\n"
                "        sys.stderr.write('post-reply crash\\n')\n"
                "        sys.stderr.flush()\n"
                "        sys.exit(2)\n"
                "    if 'BAD_EXIT_TRUE' in args:\n"
                "        sys.stdout.write(json.dumps({'code': 1, 'out': 'err', 'exit': True}) + '\\n')\n"
                "        sys.stdout.flush()\n"
                "        sys.stderr.write('retire panic\\n')\n"
                "        sys.stderr.flush()\n"
                "        sys.exit(2)\n"
                "    if 'BAD_SHUTDOWN' in args:\n"
                "        sys.stdout.write(json.dumps({'code': 0, 'out': ''}) + '\\n')\n"
                "        sys.stdout.flush()\n"
                "        for _ in sys.stdin:\n"
                "            pass\n"
                "        sys.stderr.write('shutdown panic\\n')\n"
                "        sys.stderr.flush()\n"
                "        sys.exit(2)\n"
                "    if 'HANG_SHUTDOWN' in args:\n"
                "        sys.stdout.write(json.dumps({'code': 0, 'out': ''}) + '\\n')\n"
                "        sys.stdout.flush()\n"
                "        time.sleep(5)\n"
                "        sys.exit(0)\n"
            )
            fake_kc.chmod(0o755)

            # 1. Worker dying between requests must fail loudly on the next compile().
            pool = compare_cases._KcPool(fake_kc, 1)
            try:
                self.assertEqual(pool.compile(["DIE_AFTER_OK"]), (0, ""))
                # Wait briefly for child to exit before next request.
                pool._procs[0][0].wait(timeout=5)
                with self.assertRaisesRegex(RuntimeError, r"(?s)worker exited unexpectedly \(code 2\).*post-reply crash"):
                    pool.compile(["NEXT"])
            finally:
                pool.close()

            # 2. Worker returning exit:true then exiting nonzero must fail loudly.
            pool = compare_cases._KcPool(fake_kc, 1)
            try:
                with self.assertRaisesRegex(RuntimeError, r"(?s)worker exited with code 2.*retire panic"):
                    pool.compile(["BAD_EXIT_TRUE"])
            finally:
                pool.close()

            # 3. Worker exiting nonzero during close() must raise with captured stderr.
            pool = compare_cases._KcPool(fake_kc, 1)
            self.assertEqual(pool.compile(["BAD_SHUTDOWN"]), (0, ""))
            with self.assertRaisesRegex(RuntimeError, r"(?s)worker exited with code 2.*shutdown panic"):
                pool.close()

            # 4. Worker hanging past shutdown timeout must raise.
            pool = compare_cases._KcPool(fake_kc, 1)
            self.assertEqual(pool.compile(["HANG_SHUTDOWN"]), (0, ""))
            with self.assertRaisesRegex(RuntimeError, "timed out on shutdown"):
                pool.close(timeout=0.15)

    def test_compile_module_routes_ours_to_kc_pool_only_when_configured(self):
        if os.name != "posix":
            self.skipTest("_KcPool is POSIX-only")
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            kotlin = root / "kotlin"
            (kotlin / "lib").mkdir(parents=True)
            src_kt = root / "Main.kt"
            src_java = root / "Helper.java"
            src_kt.write_text("fun main() {}\n")
            src_java.write_text("public class Helper {}\n")
            out = root / "out"
            out.mkdir()
            seen = []

            class FakeKcPool:
                def compile(self, args, timeout=120.0):
                    seen.append(args)
                    return 0, "kc-ok"

                def close(self):
                    pass

            with patch.dict(os.environ, {"KOTLIN_HOME": str(kotlin), "KC_KOTLINC_CACHE": "off"}, clear=False):
                with patch.object(compare_cases.CaseRuntime, "_prepare_worker_classes", return_value=None):
                    # Without compiler=, CaseRuntime leaves _kc_pool unset (used by compare_generated.py).
                    with compare_cases.CaseRuntime(jobs=1, use_cache=False) as rt_plain:
                        self.assertIsNone(rt_plain._kc_pool)
                    # With compiler=, compile_module sends ours through _kc_pool and runs compile_java.
                    with compare_cases.CaseRuntime(jobs=1, use_cache=False, compiler=root / "kc") as rt:
                        rt._kc_pool = FakeKcPool()
                        with patch.object(rt, "compile_java", return_value=(0, "\njavac-ok")) as jc, \
                                patch.object(compare_cases, "run") as run_mock:
                            code, text = compare_cases.compile_module(
                                compare_cases.OURS, root / "kc", "compose", [src_kt, src_java],
                                "cp.jar", out, runtime=rt, friend=root / "lib", extra=["-Werror"],
                            )
                            self.assertEqual((code, text), (0, "kc-ok\njavac-ok"))
                            run_mock.assert_not_called()
                            jc.assert_called_once_with([src_java], "cp.jar", out)
                            self.assertEqual(
                                seen,
                                [["-compose", "-friend-paths", str(root / "lib"), "-Werror",
                                  "-jvm-target", "17", "-cp", "cp.jar", "-d", str(out),
                                  str(src_kt), str(src_java)]],
                            )


if __name__ == "__main__":
    unittest.main()
