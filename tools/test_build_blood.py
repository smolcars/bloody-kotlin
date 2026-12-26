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

    def test_incremental_stage_preserves_cache_and_skips_unchanged(self):
        work = self.root / "work"
        work.mkdir()
        (self.root / "tools").mkdir(exist_ok=True)
        (self.root / "tools/build_blood.py").touch()
        (self.root / "hook").touch()
        calls = []

        def fake_build(command, cwd, check):
            calls.append(cwd)
            (cwd / ".blood").mkdir(exist_ok=True)
            (cwd / ".blood/cache.marker").write_text("kept")
            out = Path(command[command.index("-o") + 1])
            out.write_text("built-binary")

        def fake_check_output(command, **kwargs):
            if command == ["blood", "--version"]:
                return "blood 0.0.23 (fixture)"
            return "2.5.0\n"

        with patch.dict(os.environ), patch.object(build_blood, "ROOT", self.root), patch(
                "apps.artifacts.ROOT", self.root), patch("apps.artifacts.HOOK", self.root / "hook"), patch(
                "subprocess.check_output", side_effect=fake_check_output), patch(
                "subprocess.run", side_effect=fake_build):
            build_blood.build(work, COMPILER)
            self.assertEqual(len(calls), 1)
            stage = calls[0]
            untouched = stage / "rt/heap.blood"
            mtime_before = untouched.stat().st_mtime_ns
            # Second build with unchanged sources skips invoking blood build.
            build_blood.build(work, COMPILER)
            self.assertEqual(len(calls), 1)
            # Editing one file rebuilds while keeping .blood cache and untouched file mtime.
            (self.root / "compiler/check/resolve.blood").write_text("edited")
            build_blood.build(work, COMPILER)
            self.assertEqual(len(calls), 2)
            self.assertEqual(calls[1], stage)
            self.assertEqual((stage / ".blood/cache.marker").read_text(), "kept")
            self.assertEqual(untouched.stat().st_mtime_ns, mtime_before)
            # --clean wipes the stage and rebuilds even when inputs are unchanged.
            build_blood.build(work, COMPILER, clean=True)
            self.assertEqual(len(calls), 3)

    def test_blood_version_change_invalidates_stage_cache(self):
        work = self.root / "work"
        work.mkdir()
        (self.root / "tools").mkdir(exist_ok=True)
        (self.root / "tools/build_blood.py").touch()
        (self.root / "hook").touch()
        version = ["blood 0.0.23 (v1)"]
        saw_old_marker = []

        def fake_build(command, cwd, check):
            saw_old_marker.append((cwd / ".blood/old.marker").exists())
            (cwd / ".blood").mkdir(exist_ok=True)
            (cwd / ".blood/old.marker").write_text("v1")
            Path(command[command.index("-o") + 1]).write_text("bin")

        def fake_check_output(command, **kwargs):
            return version[0] if command == ["blood", "--version"] else "2.5.0\n"

        with patch.dict(os.environ), patch.object(build_blood, "ROOT", self.root), patch(
                "apps.artifacts.ROOT", self.root), patch("apps.artifacts.HOOK", self.root / "hook"), patch(
                "subprocess.check_output", side_effect=fake_check_output), patch(
                "subprocess.run", side_effect=fake_build):
            build_blood.build(work, COMPILER)
            version[0] = "blood 0.0.23 (v2)"
            build_blood.build(work, COMPILER)
        self.assertEqual(saw_old_marker, [False, False])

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
