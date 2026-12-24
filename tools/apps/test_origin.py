import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

from run import verified_origin


class CompilerOrigin(unittest.TestCase):
    def test_stale_blood_build(self):
        with tempfile.TemporaryDirectory() as tmp:
            work = Path(tmp)
            (work / "bin").mkdir()
            path = work / "bin/bloody-kotlin.json"
            source = dict(kc="kc", tree="patched", hook="init", sha256="binary")
            good = dict(source, generated="ab" * 32, blood="inputs")
            with patch("run.provenance", side_effect=lambda *_: source.copy()), patch("run.blood_inputs", return_value="inputs"):
                path.write_text(json.dumps(good))
                self.assertEqual(verified_origin(work, work, "blood", "binary"), good)
                for key in good:
                    path.write_text(json.dumps(dict(good, **{key: "wrong"})))
                    with self.assertRaises(ValueError):
                        verified_origin(work, work, "blood", "binary")
                path.write_text(json.dumps(source))
                with self.assertRaises(ValueError):
                    verified_origin(work, work, "blood", "binary")


if __name__ == "__main__":
    unittest.main()
