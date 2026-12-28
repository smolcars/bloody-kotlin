import os
from pathlib import Path
import re
import tempfile
import unittest
from unittest.mock import patch

import compare_generated
from compare_generated import (HEADER, LEVELS, NESTED, REFUSED, SLOW, Compilers, generate, generate_trees, judge,
                               nested, program, read_known, tree_statement)


class Generated(unittest.TestCase):
    def test_a_seed_always_gives_the_same_statements(self):
        first = generate(1, 200)
        self.assertEqual(first, generate(1, 200))
        self.assertEqual(first, generate(1, 300)[:200])
        self.assertNotEqual(first, generate(2, 200))
        self.assertEqual(len(set(first)), 200)
        self.assertFalse([text for text in first if "%" in text or "\n" in text])

    def test_a_seed_always_gives_the_same_trees(self):
        first = generate_trees(1, 200)
        self.assertEqual(first, generate_trees(1, 300)[:200])
        self.assertNotEqual(first, generate_trees(2, 200))
        self.assertEqual(len(set(first)), 200)
        self.assertFalse([text for text in first if re.search(r"%|\n| & ", tree_statement(text).replace("m and", ""))])

    def test_nesting(self):
        for name in NESTED:
            text = nested(name)
            self.assertNotIn("%", text)
            self.assertGreaterEqual(max(text.count("("), text.count("{")), LEVELS)

    def test_known_differences_belong_to_the_default_run(self):
        ran = {*generate(1, compare_generated.COUNT), *(f"tree: {text}" for text in generate_trees(1, compare_generated.TREES)),
               *(f"nested: {name}" for name in NESTED)}
        self.assertEqual([name for name in read_known() if name not in ran], [])

    def test_judge(self):
        results = {"same": ("Long 1", "Long 1"), "both": (f"{REFUSED}:\tx", f"{REFUSED}:\ty"),
                   "new": ("Long 1", "Integer 1"), "known": ("Long 1", f"{REFUSED}:\tz"),
                   "gone": ("Long 1", "Long 1"), "other": ("Long 1", SLOW), "crash": ("Long 1", "crashed:\ta")}
        known = {"known": ("Long 1", REFUSED), "gone": ("Long 1", REFUSED), "other": ("Long 1", REFUSED), "crash": ("Long 1", "crashed"), "not run": ("a", "b")}
        different, new, changed = judge(results, known)
        self.assertEqual(sorted(different), ["crash", "known", "new", "other"])
        self.assertEqual(new, ["new"])
        self.assertEqual(changed, ["gone", "other"])

    def test_statements_are_told_apart(self):
        """One is refused, one crashes the compiler and one prints."""
        class Fake(Compilers):
            def compile(self, binary, source, out):
                lines = source.read_text().splitlines()
                self.keys = [line.split()[1][1:] for line in lines if line.startswith("class T")]
                refused = [i for i, line in enumerate(lines, 1)
                           if "bad" in line or "alone" in line and len(self.keys) == 1]
                if refused:
                    return 1, f"/x/Main.kt:{refused[0]}:5: no\n/x/Main.kt:1:1: warning: w"
                together = all(any(word in line for line in lines) for word in ("left", "right"))
                if len(self.keys) == 1 and any("slow" in line for line in lines):
                    return None, SLOW
                return (2, "panic") if together or any("crash" in line for line in lines) else (0, "")

            def run(self, out):
                return "".join(f"\n#{key} Long  {i};" for key in self.keys for i in (1, 2)) + "\n#end "

        with tempfile.TemporaryDirectory() as tmp:
            fake = Fake.__new__(Fake)
            with patch.dict(os.environ, TMPDIR=tmp):
                found = fake.outcomes("ours", "prelude", {0: "good", 1: "bad", 2: "crash", 3: "good"})
                together = fake.outcomes("ours", "prelude", {0: "good", 1: "left", 2: "right"})
                mixed = fake.outcomes("ours", "prelude", {0: "left slow", 1: "right"})
                alone = fake.outcomes("ours", "prelude", {0: "left alone", 1: "right"})
        self.assertEqual(found, {0: "Long  1; | Long  2;", 1: f"{REFUSED}:\tno", 2: "crashed:\tpanic", 3: "Long  1; | Long  2;"})
        self.assertEqual(judge({"p": ("refused: a", "refused: b")}, {})[1], ["p"])
        self.assertEqual(mixed, {0: SLOW, 1: "crashed:\tpanic"})
        self.assertEqual(alone, {0: f"{REFUSED}:\tno", 1: "crashed:\tpanic"})
        self.assertEqual([key for key, outcome in together.items() if outcome == "crashed:\tpanic"], [1])

    def test_outcomes_of_nesting(self):
        class Fake(Compilers):
            def __init__(self, code, text):
                self.code, self.text = code, text

            def compile(self, binary, source, out):
                return self.code, self.text

            def run(self, out):
                return self.text

        long = "x" * 400
        with tempfile.TemporaryDirectory() as tmp, patch.dict(os.environ, TMPDIR=tmp):
            for code, text, expected in ((0, f"a  C@1f\n{long}\n\n#end ", f"a  C@\\n{long}\\n"), (None, "", SLOW),
                                         (1, "no", f"{REFUSED}:\tno"), (-11, "x", "crashed:\tx")):
                self.assertEqual(Fake(code, text).nested("ours", "overload"), expected)

    def test_places(self):
        text, places = program("one\ntwo", {7: "p(1)"})
        self.assertEqual(places, {3: 7})
        self.assertIn("p(1)", text.splitlines()[2])

    def test_list_of_known_differences(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "known.tsv"
            for bad in ("", "x\n", HEADER + "\na\tb\n", HEADER + "\na\tb\tc" * 2):
                path.write_text(bad)
                with self.assertRaises((ValueError, TypeError)):
                    read_known(path)


if __name__ == "__main__":
    unittest.main()
