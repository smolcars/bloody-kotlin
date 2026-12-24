import tempfile
import unittest
from pathlib import Path

from check_server import peak_growth, program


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
