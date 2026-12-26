import json
import os
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import compare_cases


class Cases(unittest.TestCase):
    def problems(self, text, outcomes):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "case.kt"
            path.write_text(text)
            with patch.object(compare_cases, "outcomes", return_value=outcomes):
                return compare_cases.check(path, Path("compiler"), False)

    def test_broken_library_is_no_expected_rejection(self):
        broken = [(("jetbrains",), False, "error")]
        self.assertEqual(len(self.problems("// REJECT: error\nfun main() {}\n", broken)), 1)
        self.assertEqual(len(self.problems("fun main() {}\n", broken)), 1)

    def test_rejection_needs_the_message(self):
        both = [((None, "jetbrains"), False, "other words"), ((None, "ours"), False, "bad: no x")]
        self.assertEqual(self.problems("// REJECT: no x\nfun main() {}\n", both), [])
        self.assertEqual(len(self.problems("// REJECT: no y\nfun main() {}\n", both)), 1)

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

    def test_worker_infra_failure_falls_back_and_does_not_poison_cache(self):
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
                                return None

                            def close(self):
                                pass

                        rt._compile_pool = FakePool()
                        with patch.object(compare_cases, "run", return_value=(2, "internal error")) as run_mock:
                            code, text = rt.compile_jetbrains(None, [src], src.parent, "", out)
                            self.assertEqual((code, text), (2, "internal error"))
                            run_mock.assert_called_once()
                        # Exit code 2 must not have been persisted to cache.
                        self.assertEqual(list(rt.cache_dir.iterdir()), [])

    def test_case_worker_enforces_main_contract_and_isolates_state(self):
        if not shutil.which("javac") or not shutil.which("java"):
            self.skipTest("JDK tools unavailable")
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            classes = {
                "Good": 'public class Good { public static void main(String[] a) { System.out.println("ok"); } }',
                "PrivMain": 'public class PrivMain { private static void main(String[] a) { System.out.println("nope"); } }',
                "IntMain": 'public class IntMain { public static int main(String[] a) { System.out.println("nope"); return 0; } }',
                "ReadIn": 'public class ReadIn { public static void main(String[] a) throws Exception { System.out.println(System.in.read()); } }',
                "MutateProp": 'public class MutateProp { public static void main(String[] a) { System.out.println(System.getProperty("case.marker")); System.setProperty("case.marker", "leaked"); } }',
                "SpawnThread": 'public class SpawnThread { public static void main(String[] a) { Thread t = new Thread(() -> { try { Thread.sleep(60000); } catch (InterruptedException ignored) {} }); t.setDaemon(true); t.start(); System.out.println("spawned"); } }',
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
                    # Entry-point checks match java launcher
                    self.assertEqual(rt.run_java(str(root / "Good"), "Good"), (0, "ok"))
                    code, _ = rt.run_java(str(root / "PrivMain"), "PrivMain")
                    self.assertEqual(code, 1)
                    code, _ = rt.run_java(str(root / "IntMain"), "IntMain")
                    self.assertEqual(code, 1)
                    # Reading stdin returns EOF (-1) instead of deadlocking protocol
                    self.assertEqual(rt.run_java(str(root / "ReadIn"), "ReadIn"), (0, "-1"))
                    # System properties do not leak across executions in the same worker
                    self.assertEqual(rt.run_java(str(root / "MutateProp"), "MutateProp"), (0, "null"))
                    self.assertEqual(rt.run_java(str(root / "MutateProp"), "MutateProp"), (0, "null"))
                    # A case leaving a live background thread recycles the worker cleanly
                    before_pid = rt._run_pool._procs[0].pid
                    self.assertEqual(rt.run_java(str(root / "SpawnThread"), "SpawnThread"), (0, "spawned"))
                    self.assertEqual(rt.run_java(str(root / "Good"), "Good"), (0, "ok"))
                    self.assertNotEqual(rt._run_pool._procs[0].pid, before_pid)


if __name__ == "__main__":
    unittest.main()
