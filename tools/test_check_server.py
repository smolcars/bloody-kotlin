import os
import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from unittest import mock

from check_server import _JvmVerifier, Server, program


class ServerWorkload(unittest.TestCase):
    def test_a_server_that_ends_is_started_again(self):
        with tempfile.TemporaryDirectory() as directory:
            fake = Path(directory) / "fake"
            fake.write_text(f"#!{sys.executable}\nimport json, os\ninput()\n"
                            "print(json.dumps(dict(code=0, out='', exit=True)))\n")
            fake.chmod(0o700)
            with Server(fake, directory) as server:
                for _ in range(3):
                    server.request([])
            self.assertEqual((server.started, server.proc), (3, None))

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

    def test_jvm_verifier_isolates_classloaders_verifies_bytecode_and_recovers(self):
        if not shutil.which("javac") or not shutil.which("java"):
            self.skipTest("JDK tools unavailable")
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            tmpdir = os.environ.get("TMPDIR", str(root))
            home = os.environ.get("HOME", str(root))
            javac_flags = [
                "javac", "-J-XX:-UsePerfData",
                "-J-Djava.io.tmpdir=" + tmpdir,
                "-J-Duser.home=" + home,
            ]
            for name, body in (
                ("v1", 'System.err.println("ignored"); System.out.println("one");'),
                ("v2", 'System.out.println("two");'),
                ("boom", 'throw new IllegalStateException("runtime boom");'),
                ("badverify", 'int x = 1; System.out.println(x);'),
            ):
                out = root / name
                out.mkdir()
                src = out / "Sample.java"
                src.write_text(f"public class Sample {{ public static void main(String[] args) {{ {body} }} }}\n")
                subprocess.run([*javac_flags, "-d", str(out), str(src)], check=True)
            # Mutate iconst_1; istore_1 (04 3c) -> aconst_null; istore_1 (01 3c) to force VerifyError.
            cls_file = root / "badverify/Sample.class"
            raw = cls_file.read_bytes()
            patched = raw.replace(b"\x04\x3c", b"\x01\x3c", 1)
            self.assertNotEqual(raw, patched)
            cls_file.write_bytes(patched)

            verifier_dir = root / "verifier"
            verifier_dir.mkdir()
            with _JvmVerifier(verifier_dir) as verifier:
                self.assertIsNotNone(verifier._proc)
                pid = verifier._proc.pid
                self.assertEqual(verifier.run(root, "v1", "Sample"), "one")
                self.assertEqual(verifier.run(root, "v2", "Sample"), "two")
                with self.assertRaisesRegex(RuntimeError, "runtime boom"):
                    verifier.run(root, "boom", "Sample")
                with self.assertRaisesRegex(RuntimeError, "VerifyError"):
                    verifier.run(root, "badverify", "Sample")
                # Same live verifier JVM survives both runtime exceptions and VerifyError.
                self.assertEqual(verifier._proc.pid, pid)
                self.assertEqual(verifier.run(root, "v1", "Sample"), "one")

    def test_jvm_verifier_fallback_on_javac_error_and_single_fallback_on_eof(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            for err in (OSError("no javac"), subprocess.TimeoutExpired(["javac"], 60)):
                with mock.patch("check_server.subprocess.run", side_effect=err), \
                        mock.patch("check_server.run_jvm", return_value="fallback-ok") as fallback:
                    with _JvmVerifier(root) as verifier:
                        self.assertIsNone(verifier._proc)
                        self.assertEqual(verifier.run(root, "cp", "MainKt"), "fallback-ok")
                    fallback.assert_called_once_with(root, "cp", "MainKt")

            # Transport EOF invokes fallback exactly once even if run_jvm raises OSError.
            with mock.patch("check_server.subprocess.run", side_effect=OSError("skip")):
                with _JvmVerifier(root) as verifier:
                    fake_proc = mock.MagicMock()
                    fake_proc.poll.return_value = None
                    verifier._proc = fake_proc
                    with mock.patch.object(_JvmVerifier, "_readline_deadline", return_value=None), \
                            mock.patch("check_server.run_jvm", side_effect=OSError("fallback boom")) as fallback:
                        with self.assertRaisesRegex(OSError, "fallback boom"):
                            verifier.run(root, "cp", "MainKt")
                        fallback.assert_called_once_with(root, "cp", "MainKt")
