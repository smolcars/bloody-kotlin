from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

import compare_kotlin

from apps.artifacts import COMPILER, VERIFIER, digest
from compare_kotlin import REPORTS, compare_reports, inventory


class Conformance(unittest.TestCase):
    def test_compare_both_verified_executables(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "bin").mkdir()
            for name in (COMPILER, VERIFIER):
                (root / "bin" / name).write_text(name)
            with patch.object(compare_kotlin, "verified_origin",
                              side_effect=lambda work, name: digest(work / "bin" / name)) as check:
                before = compare_kotlin.compilers(root)
                self.assertEqual([c.args[1] for c in check.call_args_list], [COMPILER, VERIFIER])
                for name in (COMPILER, VERIFIER):
                    binary = root / "bin" / name
                    binary.write_text("other")
                    self.assertNotEqual(before, compare_kotlin.compilers(root))
                    binary.write_text(name)

    def test_eight_reports(self):
        with tempfile.TemporaryDirectory() as tmp:
            reference, blood = (Path(tmp) / name for name in ("reference", "blood"))
            for folder in (reference, blood):
                folder.mkdir()
                for name in REPORTS:
                    (folder / name).write_text(name)
            self.assertEqual(len(REPORTS), 8)
            compare_reports(reference, blood)
            for name in REPORTS:
                f = blood / name
                f.write_text(name + "!")
                with self.assertRaises(ValueError):
                    compare_reports(reference, blood)
                f.unlink()
                with self.assertRaises(FileNotFoundError):
                    compare_reports(reference, blood)
                f.write_text(name)

    def test_missing_or_repeated_case(self):
        lines = ["path\tcategory\tkey\tdetail", "a.kt\tpass\t\t", "b.kt\tskip\t\t"]
        inventory(lines, 2)
        for bad in (lines[:-1], lines[:2] + [lines[1]], lines[1:]):
            with self.assertRaises(ValueError):
                inventory(bad, 2)

    def test_run_suite_enables_compiler_server(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            out = root / "out"
            out.mkdir()
            recorded = []

            def fake_run(cmd, **kwargs):
                recorded.append(cmd)
                (out / "box.tsv").write_text("path\tcategory\tkey\tdetail\n" + "".join(
                    f"case_{i}.kt\tpass\t\t\n" for i in range(compare_kotlin.CASES["box"])
                ))

            with patch.object(compare_kotlin.subprocess, "run", side_effect=fake_run):
                compare_kotlin.run_suite("box", root / "work", {}, root / "lib", root / "kotlin", root / "scratch", out)
            self.assertEqual(len(recorded), 1)
            self.assertIn("-serve=true", recorded[0])

    def test_parse_shard_validation(self):
        self.assertEqual(compare_kotlin.parse_shard("0/1"), (0, 1))
        self.assertEqual(compare_kotlin.parse_shard("1/2"), (1, 2))
        for bad in ("", "0", "0/0", "2/2", "-1/2", "1/2/3", "x/y"):
            with self.assertRaises(ValueError):
                compare_kotlin.parse_shard(bad)

    def test_shard_partition_and_expected_reports_match_real_baseline(self):
        base = compare_kotlin.BASELINE
        for mode, total in compare_kotlin.CASES.items():
            # 0/1 round-trips every path.
            paths_all, all_set = compare_kotlin.shard_suite_paths(base, mode, (0, 1))
            self.assertEqual(len(paths_all), total)
            self.assertEqual(set(paths_all), all_set)
            # N=2 and N=4 partition all paths cleanly with zero gaps or overlaps.
            for count in (2, 4):
                seen = set()
                for index in range(count):
                    part, _ = compare_kotlin.shard_suite_paths(base, mode, (index, count))
                    self.assertTrue(part)
                    self.assertFalse(seen & set(part))
                    seen.update(part)
                self.assertEqual(seen, all_set)
            # Empty shard fails immediately.
            with self.assertRaisesRegex(ValueError, "Empty shard"):
                compare_kotlin.shard_suite_paths(base, mode, (total, total + 1))

        # Every report round-trips byte-for-byte on 0/1 and sums to exact row count on 2 shards.
        for name in REPORTS:
            mode = "box" if name.startswith("box") else "diagnostics"
            paths_all, all_set = compare_kotlin.shard_suite_paths(base, mode, (0, 1))
            self.assertEqual(
                compare_kotlin.expected_report_bytes(base, name, all_set, paths_all),
                (base / name).read_bytes(),
                f"0/1 mismatch for {name}",
            )
            p0, _ = compare_kotlin.shard_suite_paths(base, mode, (0, 2))
            p1, _ = compare_kotlin.shard_suite_paths(base, mode, (1, 2))
            b0 = compare_kotlin.expected_report_bytes(base, name, all_set, p0)
            b1 = compare_kotlin.expected_report_bytes(base, name, all_set, p1)
            raw_lines = (base / name).read_bytes().splitlines()
            if name in compare_kotlin._MAIN_HEADER_REPORTS:
                # Verify empty shard produces header + "\n\n" matching bench/conformance/main.blood.
                if b0 == raw_lines[0] + b"\n\n":
                    rows0 = 0
                else:
                    rows0 = len(b0.splitlines()) - 1
                rows1 = 0 if b1 == raw_lines[0] + b"\n\n" else len(b1.splitlines()) - 1
                self.assertEqual(rows0 + rows1, len(raw_lines) - 1)
            elif name in compare_kotlin._TSV_HEADER_REPORTS:
                self.assertEqual((len(b0.splitlines()) - 1) + (len(b1.splitlines()) - 1), len(raw_lines) - 1)
            else:
                self.assertEqual(len(b0.splitlines()) + len(b1.splitlines()), len(raw_lines))

    def test_compare_reports_with_suite_subsets_detects_diffs_and_orphans(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            ref, blood = root / "ref", root / "blood"
            ref.mkdir()
            blood.mkdir()
            (ref / "diagnostics.tsv").write_text(
                "path\tcategory\tkey\tdetail\n"
                "a.kt\taccepts valid\t\t\n"
                "b.kt\trejects invalid\t\t\n"
            )
            (ref / "diagnostics-missed.tsv").write_text(
                "path\tfile:line\tname\tcause\n"
                "b.kt\tb.kt:1\tERR\tenvironment\n"
            )
            (ref / "diagnostics-stray.tsv").write_text(
                "b.kt\trejects invalid\tb.kt:2\tSTRAY\tmsg\n"
            )
            # Shard 0 owns only a.kt: missed has header + "\n\n", stray is empty.
            (blood / "diagnostics.tsv").write_text("path\tcategory\tkey\tdetail\na.kt\taccepts valid\t\t\n")
            (blood / "diagnostics-missed.tsv").write_text("path\tfile:line\tname\tcause\n\n")
            (blood / "diagnostics-stray.tsv").write_text("")
            subsets = {"diagnostics": ({"a.kt", "b.kt"}, ["a.kt"])}
            names = ["diagnostics.tsv", "diagnostics-missed.tsv", "diagnostics-stray.tsv"]
            compare_kotlin.compare_reports(ref, blood, names, suite_subsets=subsets)

            # A stray row on shard 0 fails immediately.
            (blood / "diagnostics-stray.tsv").write_text("a.kt\taccepts valid\ta.kt:1\tBAD\tmsg\n")
            with self.assertRaises(ValueError):
                compare_kotlin.compare_reports(ref, blood, names, suite_subsets=subsets)
            (blood / "diagnostics-stray.tsv").write_text("")

            # An orphan baseline row not in suite inventory fails immediately.
            (ref / "diagnostics-stray.tsv").write_text("orphan.kt\trejects invalid\tx:1\tE\tm\n")
            with self.assertRaisesRegex(ValueError, "missing from suite inventory"):
                compare_kotlin.compare_reports(ref, blood, names, suite_subsets=subsets)
            (ref / "diagnostics-stray.tsv").write_text("b.kt\trejects invalid\tb.kt:2\tSTRAY\tmsg\n")

            # Swapped rows across shards in primary or detail baselines fail canonical order checks.
            (ref / "diagnostics.tsv").write_text(
                "path\tcategory\tkey\tdetail\n"
                "b.kt\trejects invalid\t\t\n"
                "a.kt\taccepts valid\t\t\n"
            )
            with self.assertRaisesRegex(ValueError, "canonical path order"):
                compare_kotlin.compare_reports(ref, blood, ["diagnostics.tsv"], suite_subsets=subsets)
            (ref / "diagnostics.tsv").write_text(
                "path\tcategory\tkey\tdetail\n"
                "a.kt\taccepts valid\t\t\n"
                "b.kt\trejects invalid\t\t\n"
            )
            (ref / "diagnostics-missed.tsv").write_text(
                "path\tfile:line\tname\tcause\n"
                "b.kt\tb.kt:1\tERR\tenvironment\n"
                "a.kt\ta.kt:1\tERR\tenvironment\n"
            )
            with self.assertRaisesRegex(ValueError, "canonical line order"):
                compare_kotlin.compare_reports(ref, blood, ["diagnostics-missed.tsv"], suite_subsets=subsets)
            (ref / "diagnostics-stray.tsv").write_text(
                "b.kt\trejects invalid\tb.kt:2\tSTRAY\tmsg\n"
                "a.kt\taccepts valid\ta.kt:1\tSTRAY\tmsg\n"
            )
            with self.assertRaisesRegex(ValueError, "canonical tree-walk order"):
                compare_kotlin.compare_reports(ref, blood, ["diagnostics-stray.tsv"], suite_subsets=subsets)

    def test_shard_suite_paths_rejects_swapped_baseline_rows(self):
        with tempfile.TemporaryDirectory() as tmp:
            ref = Path(tmp)
            lines = (compare_kotlin.BASELINE / "box.tsv").read_text().splitlines()
            swapped = [lines[0], lines[2], lines[1], *lines[3:]]
            (ref / "box.tsv").write_text("\n".join(swapped) + "\n")
            with self.assertRaisesRegex(ValueError, "canonical path order"):
                compare_kotlin.shard_suite_paths(ref, "box", (0, 2))

    def test_run_suite_with_shard_passes_native_shard_flag_and_checks_inventory(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            out, scratch = root / "out", root / "scratch"
            out.mkdir()
            scratch.mkdir()
            recorded = []

            def fake_run(cmd, **kwargs):
                recorded.append(cmd)
                (out / "box.tsv").write_text("path\tcategory\tkey\tdetail\na.kt\tpass\t\t\nb.kt\tskip\t\t\n")

            with patch.object(compare_kotlin.subprocess, "run", side_effect=fake_run):
                compare_kotlin.run_suite("box", root / "work", {}, root / "lib", root / "kotlin",
                                         scratch, out, shard=(0, 2), expected_count=2)
            self.assertEqual(len(recorded), 1)
            self.assertIn("-shard", recorded[0])
            self.assertEqual(recorded[0][recorded[0].index("-shard") + 1], "0/2")
            self.assertNotIn("-list", recorded[0])

            # Newly discovered extra test (3 instead of 2) fails inventory check immediately.
            def fake_extra(cmd, **kwargs):
                (out / "box.tsv").write_text(
                    "path\tcategory\tkey\tdetail\na.kt\tpass\t\t\nb.kt\tskip\t\t\nc.kt\tpass\t\t\n"
                )

            with patch.object(compare_kotlin.subprocess, "run", side_effect=fake_extra):
                with self.assertRaisesRegex(ValueError, "Incomplete or duplicate"):
                    compare_kotlin.run_suite("box", root / "work", {}, root / "lib", root / "kotlin",
                                             scratch, out, shard=(0, 2), expected_count=2)

            # Missing test from shard output fails inventory check.
            def fake_short(cmd, **kwargs):
                (out / "box.tsv").write_text("path\tcategory\tkey\tdetail\na.kt\tpass\t\t\n")

            with patch.object(compare_kotlin.subprocess, "run", side_effect=fake_short):
                with self.assertRaisesRegex(ValueError, "Incomplete or duplicate"):
                    compare_kotlin.run_suite("box", root / "work", {}, root / "lib", root / "kotlin",
                                             scratch, out, shard=(0, 2), expected_count=2)


if __name__ == "__main__":
    unittest.main()
