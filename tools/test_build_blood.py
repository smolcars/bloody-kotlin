import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch

import build_blood

from apps.artifacts import COMPILER, fingerprint, lto_mode, sources, verified_origin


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

    def _prepare_work(self):
        work = self.root / "work"
        work.mkdir(exist_ok=True)
        (self.root / "tools").mkdir(exist_ok=True)
        (self.root / "tools/build_blood.py").write_text("# builder v1\n")
        (self.root / "hook").write_text("hook")
        return work

    @staticmethod
    def _write_exec(path, text="built-binary with rt.stack_bytes"):
        path.write_text(text)
        path.chmod(0o755)

    def run_build(self, compile_):
        def version(command, **kwargs):
            return "blood 0.0.25 (fixture)" if command == ["blood", "--version"] else "2.5.0\n"

        work = self.root / "work"
        (work / "bin").mkdir(parents=True, exist_ok=True)
        binary = work / "bin" / COMPILER
        self._write_exec(binary, "previous")
        with patch.dict(os.environ), patch.object(build_blood, "ROOT", self.root), patch(
                "apps.artifacts.ROOT", self.root), patch("apps.artifacts.HOOK", self.root / "hook"), patch(
                "subprocess.check_output", side_effect=version), patch(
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

        def edit(command, cwd, check, **kwargs):
            (cwd / path).write_text("changed in stage")

        with self.assertRaisesRegex(ValueError, "Inputs changed"):
            self.run_build(edit)
        self.assertEqual((self.root / path).read_text(), path)

    def test_edit_during_build(self):
        def edit(command, cwd, check, **kwargs):
            (self.root / "rt/heap.blood").write_text("changed at source")

        with self.assertRaisesRegex(ValueError, "Inputs changed"):
            self.run_build(edit)

    def test_failed_compile_keeps_previous_binary(self):
        def fail(command, cwd, check, **kwargs):
            out = Path(command[command.index("-o") + 1])
            out.write_text("partial")
            # Child temp files written under TMPDIR must also be cleaned on failure.
            (Path(kwargs["env"]["TMPDIR"]) / "blood-publish-temp").write_text("temp")
            raise subprocess.CalledProcessError(1, command)

        with self.assertRaises(subprocess.CalledProcessError):
            self.run_build(fail)

    def test_incremental_stage_preserves_cache_and_cleans_child_tmp(self):
        work = self._prepare_work()
        saw_marker = []
        calls = []

        def fake_build(command, cwd, check, **kwargs):
            calls.append((cwd, kwargs))
            saw_marker.append((cwd / ".blood/cache.marker").exists())
            (cwd / ".blood").mkdir(exist_ok=True)
            (cwd / ".blood/cache.marker").write_text("kept")
            # Simulate Blood writing stray files into its inherited TMPDIR.
            child_tmp = Path(kwargs["env"]["TMPDIR"])
            self.assertNotEqual(child_tmp, work / "tmp")
            (child_tmp / "blood-publish-123").write_text("leftover")
            self._write_exec(Path(command[command.index("-o") + 1]))

        def fake_check_output(command, **kwargs):
            return "blood 0.0.25 (fixture)" if command == ["blood", "--version"] else "2.5.0\n"

        with patch.dict(os.environ), patch.object(build_blood, "ROOT", self.root), patch(
                "apps.artifacts.ROOT", self.root), patch("apps.artifacts.HOOK", self.root / "hook"), patch(
                "subprocess.check_output", side_effect=fake_check_output), patch(
                "subprocess.run", side_effect=fake_build):
            build_blood.build(work, COMPILER)
            self.assertEqual(len(calls), 1)
            self.assertEqual(list((work / "tmp").iterdir()), [])
            stage = calls[0][0]
            untouched = stage / "rt/heap.blood"
            mtime_before = untouched.stat().st_mtime_ns
            # Second build with unchanged executable + receipt skips blood build.
            build_blood.build(work, COMPILER)
            self.assertEqual(len(calls), 1)
            # Removing +x on the binary must bypass the fast path and rebuild.
            (work / "bin" / COMPILER).chmod(0o644)
            build_blood.build(work, COMPILER)
            self.assertEqual(len(calls), 2)
            self.assertTrue(os.access(work / "bin" / COMPILER, os.X_OK))
            # Corrupt non-UTF-8 receipt must recover by rebuilding instead of crashing.
            (work / "bin" / COMPILER).with_suffix(".json").write_bytes(b"\xff\xfe")
            build_blood.build(work, COMPILER)
            self.assertEqual(len(calls), 3)
            # Editing one file rebuilds while keeping .blood cache and untouched file mtime.
            (self.root / "compiler/check/resolve.blood").write_text("edited")
            build_blood.build(work, COMPILER)
            self.assertEqual(len(calls), 4)
            self.assertEqual(untouched.stat().st_mtime_ns, mtime_before)
            # --clean wipes the stage and rebuilds from scratch.
            build_blood.build(work, COMPILER, clean=True)
            self.assertEqual(len(calls), 5)
            self.assertEqual(list((work / "tmp").iterdir()), [])
        self.assertEqual(saw_marker, [False, True, True, True, False])

    def test_stamp_invalidation_on_version_builder_and_failed_provenance(self):
        work = self._prepare_work()
        version = ["blood 0.0.25 (v1)"]
        saw_marker = []
        fail_next = [False]
        swap_version_mid_build = [False]

        def fake_build(command, cwd, check, **kwargs):
            saw_marker.append((cwd / ".blood/old.marker").exists())
            (cwd / ".blood").mkdir(exist_ok=True)
            (cwd / ".blood/old.marker").write_text("marker")
            if fail_next[0]:
                fail_next[0] = False
                raise subprocess.CalledProcessError(1, command)
            if swap_version_mid_build[0]:
                swap_version_mid_build[0] = False
                version[0] = "blood 0.0.25 (v2)"
            self._write_exec(Path(command[command.index("-o") + 1]))

        def fake_check_output(command, **kwargs):
            return version[0] if command == ["blood", "--version"] else "2.5.0\n"

        with patch.dict(os.environ), patch.object(build_blood, "ROOT", self.root), patch(
                "apps.artifacts.ROOT", self.root), patch("apps.artifacts.HOOK", self.root / "hook"), patch(
                "subprocess.check_output", side_effect=fake_check_output), patch(
                "subprocess.run", side_effect=fake_build):
            build_blood.build(work, COMPILER)
            # Blood version change wipes .blood.
            version[0] = "blood 0.0.25 (v2)"
            build_blood.build(work, COMPILER)
            # Builder script change wipes .blood.
            (self.root / "tools/build_blood.py").write_text("# builder v2\n")
            build_blood.build(work, COMPILER)
            # Failed compile invalidates the stamp so the next retry starts with a clean .blood.
            (self.root / "compiler/check/resolve.blood").write_text("v3")
            fail_next[0] = True
            with self.assertRaises(subprocess.CalledProcessError):
                build_blood.build(work, COMPILER)
            build_blood.build(work, COMPILER)
            # Toolchain change during build rejects publication and does NOT leave a valid v1 stamp.
            version[0] = "blood 0.0.25 (v1)"
            swap_version_mid_build[0] = True
            with self.assertRaisesRegex(ValueError, "Inputs changed"):
                build_blood.build(work, COMPILER)
            version[0] = "blood 0.0.25 (v1)"
            build_blood.build(work, COMPILER)
        self.assertEqual(saw_marker, [False, False, False, True, False, False, False])

    def test_symlinked_stage_and_cache_are_rejected_without_touching_external_files(self):
        work = self._prepare_work()
        outside = self.root / "outside"
        outside.mkdir()
        sentinel = outside / "keep.txt"
        sentinel.write_text("important")
        stage_root = work / "stage"
        stage_root.mkdir()
        (stage_root / COMPILER).symlink_to(outside)

        with patch.dict(os.environ), patch.object(build_blood, "ROOT", self.root), patch(
                "apps.artifacts.ROOT", self.root), patch("apps.artifacts.HOOK", self.root / "hook"), patch(
                "subprocess.check_output", return_value="blood 0.0.25 (fixture)"):
            for clean in (False, True):
                with self.assertRaisesRegex(ValueError, "symlinked stage"):
                    build_blood.build(work, COMPILER, clean=clean)
                self.assertEqual(sentinel.read_text(), "important")

        # Also reject a symlinked .blood cache inside a real stage directory.
        (stage_root / COMPILER).unlink()
        (stage_root / COMPILER).mkdir()
        (stage_root / COMPILER / ".blood").symlink_to(outside)
        with patch.dict(os.environ), patch.object(build_blood, "ROOT", self.root), patch(
                "apps.artifacts.ROOT", self.root), patch("apps.artifacts.HOOK", self.root / "hook"), patch(
                "subprocess.check_output", return_value="blood 0.0.25 (fixture)"):
            with self.assertRaisesRegex(ValueError, "symlinked stage"):
                build_blood.build(work, COMPILER)
            self.assertEqual(sentinel.read_text(), "important")

    def test_hardlinked_staged_file_and_directory_stamp_recover_safely(self):
        work = self._prepare_work()
        outside = self.root / "outside_file.blood"
        outside.write_text("external-data")
        stage = work / "stage" / COMPILER
        (stage / "rt").mkdir(parents=True)
        # Hard-link a staged file to an external file; syncing must break the link, not overwrite outside.
        os.link(outside, stage / "rt/heap.blood")
        # Directory at stamp path and deeply nested JSON receipt must both recover cleanly.
        (work / "stage" / f"{COMPILER}.stamp").mkdir()
        (work / "bin").mkdir(exist_ok=True)
        self._write_exec(work / "bin" / COMPILER, "old")
        (work / "bin" / COMPILER).with_suffix(".json").write_text("[" * 2000 + "]" * 2000)

        def fake_build(command, cwd, check, **kwargs):
            self._write_exec(Path(command[command.index("-o") + 1]))

        def fake_check_output(command, **kwargs):
            return "blood 0.0.25 (fixture)" if command == ["blood", "--version"] else "2.5.0\n"

        with patch.dict(os.environ), patch.object(build_blood, "ROOT", self.root), patch(
                "apps.artifacts.ROOT", self.root), patch("apps.artifacts.HOOK", self.root / "hook"), patch(
                "subprocess.check_output", side_effect=fake_check_output), patch(
                "subprocess.run", side_effect=fake_build):
            build_blood.build(work, COMPILER)
        self.assertEqual(outside.read_text(), "external-data")
        self.assertEqual((stage / "rt/heap.blood").stat().st_nlink, 1)
        self.assertEqual((stage / "rt/heap.blood").read_text(), "rt/heap.blood")

    def test_child_inherits_stage_lock_on_posix(self):
        if build_blood.fcntl is None:
            self.skipTest("POSIX flock unavailable")
        work = self._prepare_work()
        real_run = subprocess.run
        observed_pass_fds = []

        def fake_build(command, cwd, check, **kwargs):
            fds = kwargs.get("pass_fds", ())
            observed_pass_fds.append(fds)
            self.assertEqual(len(fds), 1)
            fd = fds[0]
            lock_path = work / "stage" / f"{COMPILER}.lock"
            # Verify a real child process inherits the lock fd and another open sees it locked.
            probe = real_run(
                [sys.executable, "-c",
                 f"import fcntl, os\n"
                 f"os.fstat({fd})\n"
                 f"f = open({str(lock_path)!r}, 'a+')\n"
                 f"try:\n"
                 f"  fcntl.flock(f.fileno(), fcntl.LOCK_EX | fcntl.LOCK_NB)\n"
                 f"  raise SystemExit(2)\n"
                 f"except BlockingIOError:\n"
                 f"  raise SystemExit(0)\n"],
                pass_fds=(fd,),
            )
            self.assertEqual(probe.returncode, 0)
            self._write_exec(Path(command[command.index("-o") + 1]))

        def fake_check_output(command, **kwargs):
            return "blood 0.0.25 (fixture)" if command == ["blood", "--version"] else "2.5.0\n"

        with patch.dict(os.environ), patch.object(build_blood, "ROOT", self.root), patch(
                "apps.artifacts.ROOT", self.root), patch("apps.artifacts.HOOK", self.root / "hook"), patch(
                "subprocess.check_output", side_effect=fake_check_output), patch(
                "subprocess.run", side_effect=fake_build):
            build_blood.build(work, COMPILER)
        self.assertEqual(len(observed_pass_fds), 1)

    def test_every_source_counts(self):
        for name in ("workspace.blood", "compiler/entry.blood", "rt/heap.blood"):
            before = fingerprint(sources(self.root))
            (self.root / name).write_text("changed")
            self.assertNotEqual(before, fingerprint(sources(self.root)))

    def test_names_of_functions_have_to_be_there(self):
        def compile_(command, cwd, check, **kwargs):
            self._write_exec(Path(command[command.index("-o") + 1]), "stripped")

        with self.assertRaisesRegex(ValueError, "no names"):
            self.run_build(compile_)

    def test_rename_removal_and_links(self):
        before = fingerprint(sources(self.root))
        file = self.root / "compiler/check/resolve.blood"
        renamed = file.rename(file.with_name("other.blood"))
        self.assertNotEqual(before, fingerprint(sources(self.root)))
        renamed.unlink()
        self.assertNotEqual(before, fingerprint(sources(self.root)))
        file.symlink_to(self.root / "workspace.blood")
        with self.assertRaises(ValueError):
            sources(self.root)

    def test_lto_mode_controls_build_receipt_stamp_and_blood_cache_isolation(self):
        work = self._prepare_work()
        seen_cmds = []
        seen_caches = []
        saw_marker = []

        def fake_build(command, cwd, check, **kwargs):
            seen_cmds.append(command)
            seen_caches.append(kwargs["env"]["BLOOD_CACHE_DIR"])
            saw_marker.append((cwd / ".blood/lto.marker").exists())
            (cwd / ".blood").mkdir(exist_ok=True)
            (cwd / ".blood/lto.marker").write_text("kept")
            self._write_exec(Path(command[command.index("-o") + 1]))

        def fake_check_output(command, **kwargs):
            return "blood 0.0.25 (fixture)" if command == ["blood", "--version"] else "2.5.0\n"

        with patch.dict(os.environ, {"BLOOD_CACHE_DIR": "/outside/cache"}), patch.object(
                build_blood, "ROOT", self.root), patch("apps.artifacts.ROOT", self.root), patch(
                "apps.artifacts.HOOK", self.root / "hook"), patch(
                "subprocess.check_output", side_effect=fake_check_output), patch(
                "subprocess.run", side_effect=fake_build):
            os.environ.pop("BLOODY_KOTLIN_LTO", None)
            self.assertEqual(lto_mode(), "thin")
            with self.assertRaisesRegex(ValueError, "Unsupported LTO mode"):
                lto_mode("full")

            # Default builds with --lto thin and isolates BLOOD_CACHE_DIR inside work.
            build_blood.build(work, COMPILER)
            self.assertEqual(seen_cmds[-1][seen_cmds[-1].index("--lto") + 1], "thin")
            self.assertEqual(seen_caches[-1], str(work / "cache/blood"))
            self.assertEqual(verified_origin(work, COMPILER)["lto"], "thin")

            # Switching to --lto off via env invalidates the stage stamp and records lto="off".
            os.environ["BLOODY_KOTLIN_LTO"] = "off"
            with self.assertRaisesRegex(ValueError, "build options"):
                verified_origin(work, COMPILER)
            build_blood.build(work, COMPILER)
            self.assertEqual(seen_cmds[-1][seen_cmds[-1].index("--lto") + 1], "off")
            self.assertEqual(verified_origin(work, COMPILER)["lto"], "off")

            # Rebuilding with the same mode is up to date; explicit lto="thin" rebuilds cleanly
            # without mutating BLOODY_KOTLIN_LTO for in-process callers.
            build_blood.build(work, COMPILER)
            self.assertEqual(len(seen_cmds), 2)
            build_blood.build(work, COMPILER, lto="thin")
            self.assertEqual(seen_cmds[-1][seen_cmds[-1].index("--lto") + 1], "thin")
            self.assertEqual(os.environ.get("BLOODY_KOTLIN_LTO"), "off")
            os.environ.pop("BLOODY_KOTLIN_LTO", None)
            self.assertEqual(verified_origin(work, COMPILER)["lto"], "thin")
        self.assertEqual(saw_marker, [False, False, False])


if __name__ == "__main__":
    unittest.main()
