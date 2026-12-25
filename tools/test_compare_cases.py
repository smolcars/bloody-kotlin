import unittest
from pathlib import Path
from tempfile import TemporaryDirectory
from unittest.mock import patch

import compare_cases


class Cases(unittest.TestCase):
    def problems(self, text, outcomes):
        with TemporaryDirectory() as directory:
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


if __name__ == "__main__":
    unittest.main()
