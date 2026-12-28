import json
import os
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

from artifacts import COMPILER, digest, test_environment, verified_origin


class CompilerOrigin(unittest.TestCase):
    def test_stale_blood_build(self):
        with tempfile.TemporaryDirectory() as tmp:
            work = Path(tmp)
            (work / "bin").mkdir()
            binary = work / "bin" / COMPILER
            path = binary.with_suffix(".json")
            binary.write_bytes(b"native executable")
            source = dict(target=COMPILER, sources="source", hook="hook", blood="version", builder="script")
            good = dict(source, sha256=digest(binary))
            with patch("artifacts.inputs", return_value=source):
                path.write_text(json.dumps(good))
                self.assertEqual(verified_origin(work), good)
                for key in good:
                    path.write_text(json.dumps(dict(good, **{key: "wrong"})))
                    with self.assertRaises(ValueError):
                        verified_origin(work)
                path.write_text(json.dumps(good))
                binary.write_bytes(b"different")
                with self.assertRaises(ValueError):
                    verified_origin(work)

    def test_temporary_folder(self):
        with tempfile.TemporaryDirectory() as tmp:
            work = Path(tmp).resolve()
            (work / "tmp").mkdir()
            with patch.dict(os.environ, {}, clear=True):
                env = test_environment(work)
                for key in ("TMP", "TEMP", "TMPDIR"):
                    self.assertEqual(env[key], str(work / "tmp"))
                (work / "link").symlink_to(work.parent)
                for forbidden in (work.parent, work / "link"):
                    os.environ["TMPDIR"] = str(forbidden)
                    with self.assertRaises(ValueError):
                        test_environment(work)


if __name__ == "__main__":
    unittest.main()
