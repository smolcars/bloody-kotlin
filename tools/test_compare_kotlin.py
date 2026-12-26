from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

import compare_kotlin

from apps.artifacts import COMPILER, VERIFIER, digest
from compare_kotlin import REPORTS, compare_reports, inventory


class Conformance(unittest.TestCase):
    def test_compare_both_verified_executables(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "bin").mkdir()
            for name in (COMPILER, VERIFIER):
                (root / "bin" / name).write_text(name)
            with patch.object(compare_kotlin, "verified_origin",
                              side_effect=lambda work, name: digest(work / "bin" / name)) as check:
                before = compare_kotlin.compilers(root)
                self.assertEqual([c.args[1] for c in check.call_args_list], [COMPILER, VERIFIER])
                for name in (COMPILER, VERIFIER):
                    binary = root / "bin" / name
                    binary.write_text("other")
                    self.assertNotEqual(before, compare_kotlin.compilers(root))
                    binary.write_text(name)

    def test_eight_reports(self):
        with tempfile.TemporaryDirectory() as tmp:
            reference, blood = (Path(tmp) / name for name in ("reference", "blood"))
            for folder in (reference, blood):
                folder.mkdir()
                for name in REPORTS:
                    (folder / name).write_text(name)
            self.assertEqual(len(REPORTS), 8)
            compare_reports(reference, blood)
            for name in REPORTS:
                f = blood / name
                f.write_text(name + "!")
                with self.assertRaises(ValueError):
                    compare_reports(reference, blood)
                f.unlink()
                with self.assertRaises(FileNotFoundError):
                    compare_reports(reference, blood)
                f.write_text(name)

    def test_missing_or_repeated_case(self):
        lines = ["path\tcategory\tkey\tdetail", "a.kt\tpass\t\t", "b.kt\tskip\t\t"]
        inventory(lines, 2)
        for bad in (lines[:-1], lines[:2] + [lines[1]], lines[1:]):
            with self.assertRaises(ValueError):
                inventory(bad, 2)

    def test_run_suite_enables_compiler_server(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            out = root / "out"
            out.mkdir()
            recorded = []

            def fake_run(cmd, **kwargs):
                recorded.append(cmd)
                (out / "box.tsv").write_text("path\tcategory\tkey\tdetail\n" + "".join(
                    f"case_{i}.kt\tpass\t\t\n" for i in range(compare_kotlin.CASES["box"])
                ))

            with patch.object(compare_kotlin.subprocess, "run", side_effect=fake_run):
                compare_kotlin.run_suite("box", root / "work", {}, root / "lib", root / "kotlin", root / "scratch", out)
            self.assertEqual(len(recorded), 1)
            self.assertIn("-serve=true", recorded[0])


if __name__ == "__main__":
    unittest.main()
