import unittest

from check_tests import expected, lost


class Lost(unittest.TestCase):
    def test_only_named_tests_may_go(self):
        before = expected(["a\tpass\tTestX\na\tpass\tTestX/one\na\tpass\tTestXY\n", "b\tpass\tTestZ\nb\tskip\tTestS\n"])
        now = expected(["a\tpass\tTestNew\n", "b\tskip\tTestZ\n"])
        self.assertEqual(lost(before, now, {("a", "TestX")}), [("a", "TestXY"), ("b", "TestS"), ("b", "TestZ")])
        self.assertEqual(lost(before, now, {("a", "TestX"), ("a", "TestXY"), ("b", "TestZ"), ("b", "TestS")}), [])
        self.assertEqual(lost(before, {**before, ("b", "TestS"): "pass"}, set()), [])


if __name__ == "__main__":
    unittest.main()
