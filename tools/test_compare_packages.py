import json
import unittest

from compare_packages import MODULE, blood_results, compare, go_results


class Outcomes(unittest.TestCase):
    def setUp(self):
        events = [("start", ""), ("run", "TestA"), ("run", "TestA/sub"),
                  ("skip", "TestA/sub"), ("pass", "TestA"), ("pass", "")]
        self.go = [json.dumps(dict(Package=MODULE + "pkg", Action=a, Test=t)) for a, t in events]
        self.blood = ["=== RUN   TestA", "=== RUN   TestA/sub", "--- SKIP: TestA/sub",
                      "--- PASS: TestA", "PASS"]

    def test_match(self):
        self.assertEqual(go_results(self.go)["pkg"], blood_results(self.blood))

    def test_different(self):
        expected = go_results(self.go)["pkg"]
        for lines in (self.blood[:1] + self.blood[3:],
                      [line.replace("SKIP", "PASS") for line in self.blood]):
            with self.assertRaises(ValueError):
                compare("pkg", expected, blood_results(lines))

    def test_incomplete_or_duplicate(self):
        for results, lines in ((go_results, self.go), (blood_results, self.blood)):
            for bad in ([], lines[:-1], lines[:2] + lines[1:], lines[:-2] + lines[-1:]):
                with self.assertRaises(ValueError):
                    results(bad)


if __name__ == "__main__":
    unittest.main()
