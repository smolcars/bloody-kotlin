import os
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

    def test_cache_round_trip_and_no_cache_disable(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            cache = root / "cache"
            with patch.dict(os.environ, {"KC_KOTLINC_CACHE": str(cache)}):
                with patch.object(compare_cases.CaseRuntime, "_prepare_worker_classes", return_value=None):
                    with compare_cases.CaseRuntime(jobs=1, use_cache=False) as rt:
                        self.assertIsNone(rt.cache_dir)
                    with compare_cases.CaseRuntime(jobs=1, use_cache=True) as rt:
                        out = root / "out"
                        out.mkdir()
                        (out / "MainKt.class").write_bytes(b"\xca\xfe\xba\xbe")
                        rt.cache_put("abc123", out, 0, "ok")

                        restored = root / "restored"
                        hit = rt.cache_get("abc123", restored)
                        self.assertEqual(hit, (0, "ok"))
                        self.assertEqual((restored / "MainKt.class").read_bytes(), b"\xca\xfe\xba\xbe")


if __name__ == "__main__":
    unittest.main()
