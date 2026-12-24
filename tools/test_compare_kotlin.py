from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

import compare_kotlin

from compare_kotlin import REPORTS, compare_reports, inventory


class Conformance(unittest.TestCase):
    def test_compare_both_verified_executables(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "bin").mkdir()
            (root / "bin/kc").write_bytes(b"go")
            (root / "bin/bloody-kotlin").write_bytes(b"blood")
            with patch.object(compare_kotlin, "verified_origin", return_value={}) as check:
                before = compare_kotlin.compilers(root, root)
                self.assertEqual([c.args[2] for c in check.call_args_list], ["go", "blood"])
                for name in ("kc", "bloody-kotlin"):
                    binary = root / "bin" / name
                    saved = binary.read_bytes()
                    binary.write_bytes(b"other")
                    self.assertNotEqual(before, compare_kotlin.compilers(root, root))
                    binary.write_bytes(saved)

    def test_eight_reports(self):
        with tempfile.TemporaryDirectory() as tmp:
            go, blood = (Path(tmp) / name for name in ("go", "blood"))
            for folder in (go, blood):
                folder.mkdir()
                for name in REPORTS:
                    (folder / name).write_text(name)
            self.assertEqual(len(REPORTS), 8)
            compare_reports(go, blood)
            for name in REPORTS:
                f = blood / name
                f.write_text(name + "!")
                with self.assertRaises(ValueError):
                    compare_reports(go, blood)
                f.unlink()
                with self.assertRaises(FileNotFoundError):
                    compare_reports(go, blood)
                f.write_text(name)

    def test_missing_or_repeated_case(self):
        lines = ["path\tcategory\tkey\tdetail", "a.kt\tpass\t\t", "b.kt\tskip\t\t"]
        inventory(lines, 2)
        for bad in (lines[:-1], lines[:2] + [lines[1]], lines[1:]):
            with self.assertRaises(ValueError):
                inventory(bad, 2)


if __name__ == "__main__":
    unittest.main()
