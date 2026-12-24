"""Exercise the patch series against a disposable local Git repository."""
from pathlib import Path
from subprocess import CalledProcessError
import tempfile
import unittest
from unittest.mock import patch

import patches
from patches import git, source


class PatchTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.work = Path(temp.name).resolve()
        (self.work / "tmp").mkdir()
        self.base = self.work / "src/kc"
        self.base.mkdir(parents=True)
        git(self.base, "init", "-q")
        (self.base / "file").write_text("original\n")
        git(self.base, "add", "file")
        git(self.base, "-c", "user.name=Fixture", "-c", "user.email=test@example.org",
            "commit", "--no-gpg-sign", "-qm", "fixture")
        self.pin = git(self.base, "rev-parse", "HEAD")
        self.series = self.work / "patches"
        self.series.mkdir()
        replacements = patch.multiple(patches, KC=self.pin, PATCHES=self.series)
        replacements.start()
        self.addCleanup(replacements.stop)
        self.change(2, "middle", "final")
        self.change(1, "original", "middle")

    def change(self, number, old, new):
        (self.series / f"{number:04}.patch").write_text(
            f"--- a/file\n+++ b/file\n@@ -1 +1 @@\n-{old}\n+{new}\n")

    def test_order_and_isolation(self):
        with self.assertRaises(FileNotFoundError):
            source(self.work)
        folder = source(self.work, create=True)
        self.assertEqual(source(self.work), folder)
        self.assertEqual(folder.name, "kc-" + git(folder, "write-tree"))
        self.assertEqual(git(folder, "remote"), "")
        self.assertEqual((folder / "file").read_text(), "final\n")
        self.assertEqual(git(self.base, "status", "--porcelain"), "")
        self.assertEqual((self.base / "file").read_text(), "original\n")
        self.change(3, "final", "later")
        self.assertNotEqual(folder, source(self.work, create=True))

    def test_drift(self):
        folder = source(self.work, create=True)
        extra = folder / "extra"
        extra.touch()
        with self.assertRaises(ValueError):
            source(self.work)
        extra.unlink()
        (folder / "file").write_text("edited\n")
        with self.assertRaises(ValueError):
            source(self.work)
        git(folder, "add", "file")
        with self.assertRaises(ValueError):
            source(self.work, create=True)

    def test_inapplicable_patch(self):
        self.change(2, "wrong", "final")
        with self.assertRaises(CalledProcessError):
            source(self.work, create=True)
        self.assertEqual(git(self.base, "status", "--porcelain"), "")
        self.assertEqual(list((self.work / "src").iterdir()), [self.base])
