import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest import mock

import check_server
from check_server import _JvmVerifier, peak_growth, program


class ServerWorkload(unittest.TestCase):
    def test_warm_growth_includes_interior_spike(self):
        peaks = [900, 800, 700, 220, 210, 200, 221, 300, 205, 211, 212]
        self.assertEqual(peak_growth([(0, 0, value) for value in peaks]), 80)

    def test_program_uses_all_packages_and_files(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            sources = program(root, 30)
            self.assertEqual(len(sources), 31)
            main = (root / "Main.kt").read_text()
            for i in range(30):
                self.assertIn(f"checksum += p{i % 10}.run{i}()", main)
                j = (7 * i + 1) % 30
                self.assertIn(f"import p{j % 10}.compute{j}\n", (root / f"File{i}.kt").read_text())

    def test_jvm_verifier_isolates_classloaders_and_reports_failures(self):
        if not shutil.which("javac") or not shutil.which("java"):
            self.skipTest("JDK tools unavailable")
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            for name, body in (
                ("v1", 'System.err.println("ignored"); System.out.println("one");'),
                ("v2", 'System.out.println("two");'),
                ("boom", 'throw new IllegalStateException("bad bytecode");'),
            ):
                out = root / name
                out.mkdir()
                src = out / "Sample.java"
                src.write_text(f"public class Sample {{ public static void main(String[] args) {{ {body} }} }}\n")
                subprocess.run(["javac", "-d", str(out), str(src)], check=True)
            verifier_dir = root / "verifier"
            verifier_dir.mkdir()
            with _JvmVerifier(verifier_dir) as verifier:
                self.assertIsNotNone(verifier._proc)
                self.assertEqual(verifier.run(root, "v1", "Sample"), "one")
                self.assertEqual(verifier.run(root, "v2", "Sample"), "two")
                with self.assertRaisesRegex(RuntimeError, "bad bytecode"):
                    verifier.run(root, "boom", "Sample")

    def test_jvm_verifier_falls_back_when_javac_unavailable(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            with mock.patch("check_server.subprocess.run", side_effect=OSError("no javac")), \
                    mock.patch("check_server.run_jvm", return_value="fallback-ok") as fallback:
                with _JvmVerifier(root) as verifier:
                    self.assertIsNone(verifier._proc)
                    self.assertEqual(verifier.run(root, "cp", "MainKt"), "fallback-ok")
                fallback.assert_called_once_with(root, "cp", "MainKt")
