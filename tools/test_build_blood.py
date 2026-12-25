import os
from pathlib import Path
import subprocess
import tempfile
import unittest
from unittest.mock import patch

import build_blood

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

    def run_build(self, compile_):
        work = self.root / "work"
        (work / "bin").mkdir(parents=True, exist_ok=True)
        binary = work / "bin" / COMPILER
        binary.write_text("previous")
        with patch.dict(os.environ), patch.object(build_blood, "ROOT", self.root), patch(
                "apps.artifacts.ROOT", self.root), patch("apps.artifacts.HOOK", self.root / "hook"), patch(
                "subprocess.check_output", return_value="blood 0.0.23 (fixture)"), patch(
                "subprocess.run", side_effect=compile_):
            (self.root / "tools/build_blood.py").touch()
            (self.root / "hook").touch()
            try:
                build_blood.build(work, COMPILER)
            finally:
                self.assertEqual(binary.read_text(), "previous")
                self.assertFalse(binary.with_suffix(".json").exists())
                self.assertEqual(list((work / "tmp").iterdir()), [])

    def test_staged_edits_are_isolated_and_rejected(self):
        path = "compiler/check/resolve.blood"

        def edit(command, cwd, check):
            (cwd / path).write_text("changed in stage")

        with self.assertRaisesRegex(ValueError, "Inputs changed"):
            self.run_build(edit)
        self.assertEqual((self.root / path).read_text(), path)

    def test_edit_during_build(self):
        def edit(command, cwd, check):
            (self.root / "rt/heap.blood").write_text("changed at source")

        with self.assertRaisesRegex(ValueError, "Inputs changed"):
            self.run_build(edit)

    def test_failed_compile_keeps_previous_binary(self):
        def fail(command, cwd, check):
            (cwd / COMPILER).write_text("partial")
            raise subprocess.CalledProcessError(1, command)

        with self.assertRaises(subprocess.CalledProcessError):
            self.run_build(fail)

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
