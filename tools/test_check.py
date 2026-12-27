import contextlib
import io
from pathlib import Path
import sys
import tempfile
import unittest

from check import APPS, ROOT, checks, run_all


class Check(unittest.TestCase):
    def test_checks_name_real_tools(self):
        with_apps, without = dict(checks("sources", True)), dict(checks("sources", False))
        self.assertEqual(len(with_apps) - len(without), len(APPS))
        for command in with_apps.values():
            if command[0] == sys.executable and command[1] != "-m":
                self.assertTrue((ROOT / command[1]).is_file(), command)
        pinned = [line.split("\t")[0] for line in (ROOT / "docs/apps.tsv").read_text().splitlines()]
        self.assertEqual(set(pinned) - set(APPS), {"ha", "streetcomplete"})

    def test_failures(self):
        def command(code):
            return [sys.executable, "-c", f"print('line'); raise SystemExit({code})"]

        with tempfile.TemporaryDirectory() as tmp, contextlib.redirect_stdout(io.StringIO()) as out:
            self.assertEqual(run_all([("a", command(0)), ("b", command(1)), ("c", command(0))], None, Path(tmp)), ["b"])
            self.assertIn("ok   c", out.getvalue())
            self.assertEqual(run_all([("a build", command(3)), ("b", command(1))], None, Path(tmp)), ["a build"])


if __name__ == "__main__":
    unittest.main()
