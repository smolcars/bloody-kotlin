import contextlib
import io
import os
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch

from check import APPS, ROOT, checks, environment, run_all


class Check(unittest.TestCase):
    def test_checks_name_real_tools(self):
        with_apps, without = dict(checks("sources", APPS)), dict(checks("sources", []))
        self.assertEqual(len(with_apps) - len(without), len(APPS))
        for command in with_apps.values():
            if command[0] == sys.executable and command[1] != "-m":
                self.assertTrue((ROOT / command[1]).is_file(), command)
        pinned = [line.split("\t")[0] for line in (ROOT / "docs/apps.tsv").read_text().splitlines()]
        self.assertEqual(set(pinned) - set(APPS), {"ha", "streetcomplete"})

    def test_temporary_files_stay_in_the_work_folder(self):
        work, inputs = Path("/work/w"), {"KOTLIN_HOME": "/work/w/kotlinc"}
        for inherited, expected in (("/var/folders/tmp", "/work/w/tmp"), ("", "/work/w/tmp"), ("/work/w/../tmp", "/work/w/tmp"),
                                    ("/work/w", "/work/w/tmp"), ("/work/w/tmp/a", "/work/w/tmp/a")):
            with patch.dict(os.environ, TMPDIR=inherited, BLOOD_CACHE_DIR="/elsewhere", KC_KOTLINC_CACHE="/elsewhere"):
                env = environment(work, inputs)
            self.assertEqual([env[name] for name in ("TMPDIR", "BLOOD_CACHE_DIR", "KC_KOTLINC_CACHE")],
                             [expected, "/work/w/cache/blood", "/work/w/cache"])

    def test_failures(self):
        def command(code):
            return [sys.executable, "-c", f"print('line'); raise SystemExit({code})"]

        with tempfile.TemporaryDirectory() as tmp, contextlib.redirect_stdout(io.StringIO()) as out:
            self.assertEqual(run_all([("a", command(0)), ("b", command(1)), ("c", command(0))], None, Path(tmp)), ["b"])
            self.assertIn("ok   c", out.getvalue())
            self.assertEqual(run_all([("a build", command(3)), ("b", command(1))], None, Path(tmp)), ["a build"])


if __name__ == "__main__":
    unittest.main()
