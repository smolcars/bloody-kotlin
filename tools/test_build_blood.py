from pathlib import Path
import tempfile
import unittest

from apps.artifacts import COMPILER, VERIFIER, fingerprint, sources


class BuildInputs(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name).resolve()
        for name in ("workspace.blood", "rt/heap.blood", "compiler/check/resolve.blood",
                     "compiler/main.blood", "compiler/entry.blood", "tools/verification/entry.blood"):
            file = self.root / name
            file.parent.mkdir(parents=True, exist_ok=True)
            file.write_text(name)

    def test_one_implementation(self):
        compiler = sources(self.root, COMPILER)
        verifier = sources(self.root, VERIFIER)
        self.assertEqual(compiler.keys(), verifier.keys())
        self.assertEqual([path.as_posix() for path in verifier if compiler[path] != verifier[path]],
                         ["compiler/entry.blood"])
        for name in ("workspace.blood", "compiler/check/resolve.blood", "rt/heap.blood"):
            a, b = fingerprint(compiler), fingerprint(verifier)
            (self.root / name).write_text("changed")
            self.assertNotEqual(a, fingerprint(compiler))
            self.assertNotEqual(b, fingerprint(verifier))

    def test_rename_removal_and_links(self):
        before = fingerprint(sources(self.root, COMPILER))
        file = self.root / "compiler/check/resolve.blood"
        renamed = file.rename(file.with_name("other.blood"))
        self.assertNotEqual(before, fingerprint(sources(self.root, COMPILER)))
        renamed.unlink()
        self.assertNotEqual(before, fingerprint(sources(self.root, COMPILER)))
        file.symlink_to(self.root / "workspace.blood")
        with self.assertRaises(ValueError):
            sources(self.root, COMPILER)


if __name__ == "__main__":
    unittest.main()
