import hashlib
from pathlib import Path
import tempfile
import unittest
import zipfile

from fetch_inputs import download, pinned, unpack


class Inputs(unittest.TestCase):
    def test_every_input_is_pinned(self):
        rows = pinned()
        self.assertEqual(len({row["file"] for row in rows}), len(rows))
        for row in rows:
            self.assertRegex(row["sha256"], r"^[0-9a-f]{64}$")
            self.assertTrue(row["url"].startswith("https://") and row["url"].endswith(row["file"]), row)

    def test_only_the_pinned_content_is_used(self):
        with tempfile.TemporaryDirectory() as tmp:
            origin, folder = Path(tmp) / "origin.jar", Path(tmp) / "downloads"
            folder.mkdir()
            origin.write_text("good")
            row = {"file": "a.jar", "url": origin.as_uri(), "sha256": hashlib.sha256(b"good").hexdigest()}
            (folder / "a.jar").write_text("a cached copy that changed")
            self.assertEqual(download(row, folder).read_text(), "good")
            origin.write_text("bad")
            self.assertEqual(download(row, folder).read_text(), "good")
            (folder / "a.jar").unlink()
            with self.assertRaises(ValueError):
                download(row, folder)
            self.assertFalse((folder / "a.jar").exists())

    def test_android_library(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "lib-1.aar"
            with zipfile.ZipFile(path, "w") as archive:
                archive.writestr("classes.jar", "classes")
            jar = unpack(path, "0" * 64, Path(tmp))
            self.assertEqual((jar.name, jar.read_text()), ("lib-1.jar", "classes"))
            jar.write_text("changed")
            self.assertEqual(unpack(path, "0" * 64, Path(tmp)).read_text(), "classes")


if __name__ == "__main__":
    unittest.main()
