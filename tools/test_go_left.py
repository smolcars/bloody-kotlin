import unittest

from go_left import count, growth, measure, table


class GoLeft(unittest.TestCase):
    def test_counts_uses_in_code_only(self):
        lines, uses = measure("// rt.Func\nfn f(h: rt.Func, s: rt.Iface) { gen.call_1(h); my.gen.x }\n  // @overflow(wrap)\n@overflow(wrap) // rt.Functor\nstart.Func\n")
        self.assertEqual(lines, 5)
        self.assertEqual(uses, {"rt.Func": 1, "rt.Iface": 1, "gen.*": 1, "Wrapping": 1})

    def test_counts_each_field_of_a_record_once(self):
        _, uses = measure("priv const A: rt.Field<R, u32> = rt.first_field()\npriv const B: rt.Field<R, bool> = rt.after_field(A)\n")
        self.assertEqual(uses, {"Fields": 2})

    def test_only_growth_of_the_whole_fails(self):
        old = count([("a/x.blood", "rt.Func rt.Func\n"), ("b/y.blood", "rt.Func\n")])
        moved = count([("a/x.blood", "rt.Func\n"), ("c/y.blood", "rt.Func rt.Func\n")])
        grown = count([("a/x.blood", "rt.Func\n"), ("b/y.blood", "rt.Func rt.Func rt.Func\n")])
        self.assertEqual(growth(old, moved), {})
        self.assertEqual(growth(old, grown), {"b": (1, 3)})

    def test_shows_the_share_of_lines_in_files_without_go(self):
        rows = list(table(count([("a/x.blood", "rt.Func\n"), ("a/y.blood", "fn f() {}\n\n\n")])))
        self.assertTrue(rows[2].startswith("| **All** | 4 | 75.0% | 1 |"))
        self.assertTrue(rows[3].startswith("| a | 4 | 75.0% | 1 |"))


if __name__ == "__main__":
    unittest.main()
