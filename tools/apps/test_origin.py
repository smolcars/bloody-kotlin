import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

from artifacts import COMPILER, VERIFIER, digest, verified_origin


class CompilerOrigin(unittest.TestCase):
    def test_stale_blood_build(self):
        with tempfile.TemporaryDirectory() as tmp:
            work = Path(tmp)
            (work / "bin").mkdir()
            for target in (COMPILER, VERIFIER):
                binary = work / "bin" / target
                path = binary.with_suffix(".json")
                binary.write_bytes(b"native executable")
                source = dict(target=target, sources="source", hook="hook", blood="version", builder="script")
                good = dict(source, sha256=digest(binary))
                with patch("artifacts.inputs", return_value=source):
                    path.write_text(json.dumps(good))
                    self.assertEqual(verified_origin(work, target), good)
                    for key in good:
                        path.write_text(json.dumps(dict(good, **{key: "wrong"})))
                        with self.assertRaises(ValueError):
                            verified_origin(work, target)
                    path.write_text(json.dumps(good))
                    binary.write_bytes(b"different")
                    with self.assertRaises(ValueError):
                        verified_origin(work, target)


if __name__ == "__main__":
    unittest.main()
