import unittest

from check_tests import expected, lost, programs


class Lost(unittest.TestCase):
    def test_only_named_tests_may_go(self):
        before = expected(["a\tpass\tTestX\na\tpass\tTestX/one\na\tpass\tTestXY\n", "b\tpass\tTestZ\nb\tskip\tTestS\n"])
        now = expected(["a\tpass\tTestNew\n", "b\tskip\tTestZ\n"])
        self.assertEqual(lost(before, now, {("a", "TestX")}), [("a", "TestXY"), ("b", "TestS"), ("b", "TestZ")])
        self.assertEqual(lost(before, now, {("a", "TestX"), ("a", "TestXY"), ("b", "TestZ"), ("b", "TestS")}), [])
        self.assertEqual(lost(before, {**before, ("b", "TestS"): "pass"}, set()), [])

    def test_programs(self):
        files = ["tests/cases/a.kt", "tests/fixtures/checks/b/x/y.kt", "tests/fixtures/checks/b/z.kt", "tests/fixtures/testdata/run/c.kt",
                 "tests/fixtures/testdata/run/c.out", "tests/fixtures/testdata/run/c.jvm17.out", "tests/fixtures/testdata/lib/d/app/main.kt",
                 "tests/fixtures/testdata/gen_expected.sh", "tests/fixtures/psi/testdata/e.kt", "tests/baseline/removed.tsv"]
        run = "tests/fixtures/testdata/run"
        self.assertEqual(programs(files), dict.fromkeys([("tests/cases", "a"), ("tests/fixtures/checks", "b/x/y"), ("tests/fixtures/checks", "b/z"),
                                                         (run, "c"), (run, "c.jvm17"), ("tests/fixtures/testdata/lib", "d/app/main")], "pass"))


if __name__ == "__main__":
    unittest.main()
