from pathlib import Path
import tempfile
import unittest

from build_blood import generated


class Generation(unittest.TestCase):
    def test_full_manifest(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            data = root / "app/gen"
            (data / "nested").mkdir(parents=True)
            stays = root / "stays.txt"
            stays.write_bytes(b"keep")
            with self.assertRaises(ValueError):
                generated(root)
            a, b = data / "one.blood", data / "nested/two.blood"
            a.write_bytes(b"one")
            b.write_bytes(b"two")
            digest = generated(root)
            for file in (stays, a, b):
                old = file.read_bytes()
                file.write_bytes(b"other")
                self.assertNotEqual(digest, generated(root))
                file.write_bytes(old)
            b.rename(data / "two.blood")
            self.assertNotEqual(digest, generated(root))
            (data / "two.blood").unlink()
            self.assertNotEqual(digest, generated(root))
            b.write_bytes(b"two")
            self.assertEqual(digest, generated(root))


if __name__ == "__main__":
    unittest.main()
