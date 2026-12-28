import unittest

from check_tests import lost, passing


class Lost(unittest.TestCase):
    def test_only_named_tests_may_go(self):
        before = passing(["a\tpass\tTestX\na\tpass\tTestX/one\na\tpass\tTestXY\n", "b\tpass\tTestZ\nb\tskip\tTestS\n"])
        now = passing(["a\tpass\tTestNew\n", "b\tskip\tTestZ\n"])
        self.assertEqual(lost(before, now, {("a", "TestX")}), [("a", "TestXY"), ("b", "TestZ")])
        self.assertEqual(lost(before, now, {("a", "TestX"), ("a", "TestXY"), ("b", "TestZ")}), [])
        self.assertEqual(lost(before, before | now, set()), [])


if __name__ == "__main__":
    unittest.main()
