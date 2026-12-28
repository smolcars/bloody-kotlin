import unittest

from go_left import count, growth, measure, table


class GoLeft(unittest.TestCase):
    def test_counts_uses_in_code_only(self):
        lines, uses = measure("// rt.Go\nfn f(h: rt.Go, s: rt.Str) { gen.call_1(h); my.gen.x }\n  // gc_scope\nrt.gc_enter() // rt.Gopher\nstart.Go\n")
        self.assertEqual(lines, 5)
        self.assertEqual(uses, {"rt.Go": 1, "rt.Str": 1, "gen.*": 1, "gc_*": 1})

    def test_only_growth_of_the_whole_fails(self):
        old = count([("a/x.blood", "rt.Go rt.Go\n"), ("b/y.blood", "rt.Go\n")])
        moved = count([("a/x.blood", "rt.Go\n"), ("c/y.blood", "rt.Go rt.Go\n")])
        grown = count([("a/x.blood", "rt.Go\n"), ("b/y.blood", "rt.Go rt.Go rt.Go\n")])
        self.assertEqual(growth(old, moved), {})
        self.assertEqual(growth(old, grown), {"b": (1, 3)})

    def test_shows_the_share_of_lines_in_files_without_go(self):
        rows = list(table(count([("a/x.blood", "rt.Go\n"), ("a/y.blood", "fn f() {}\n\n\n")])))
        self.assertTrue(rows[2].startswith("| **All** | 4 | 75.0% | 1 |"))
        self.assertTrue(rows[3].startswith("| a | 4 | 75.0% | 1 |"))


if __name__ == "__main__":
    unittest.main()
