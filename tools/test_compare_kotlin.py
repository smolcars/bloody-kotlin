from pathlib import Path
import tempfile
import unittest

from compare_kotlin import REPORTS, compare_reports, inventory


class Conformance(unittest.TestCase):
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


if __name__ == "__main__":
    unittest.main()
