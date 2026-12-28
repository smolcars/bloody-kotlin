import unittest

from check_tests import lost, programs


class Lost(unittest.TestCase):
    def test_only_named_tests_may_go(self):
        before = programs(["tests/cases/x.kt", "tests/cases/x/one.kt", "tests/cases/xy.kt", "tests/cases/z.kt"])
        now = programs(["tests/cases/new.kt", "tests/cases/z.kt"])
        self.assertEqual(lost(before, now, {("tests/cases", "x")}), [("tests/cases", "xy")])
        self.assertEqual(lost(before, now, {("tests/cases", "x"), ("tests/cases", "xy")}), [])

    def test_programs(self):
        files = ["tests/cases/a.kt", "tests/fixtures/checks/b/x/y.kt", "tests/fixtures/checks/b/z.kt", "tests/fixtures/testdata/run/c.kt",
                 "tests/fixtures/testdata/run/c.out", "tests/fixtures/testdata/run/c.jvm17.out", "tests/fixtures/testdata/lib/d/app/main.kt",
                 "tests/fixtures/testdata/gen_expected.sh", "tests/fixtures/psi/testdata/e.kt", "tests/baseline/removed.tsv"]
        run = "tests/fixtures/testdata/run"
        self.assertEqual(programs(files), {("tests/cases", "a"), ("tests/fixtures/checks", "b/x/y"), ("tests/fixtures/checks", "b/z"),
                                                         (run, "c"), (run, "c.jvm17"), ("tests/fixtures/testdata/lib", "d/app/main")})


if __name__ == "__main__":
    unittest.main()
