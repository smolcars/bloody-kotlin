"""Finds calls such as `list.with(value)` whose result nobody uses. They change nothing, and Blood doesn't report them."""

import re
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent
# Functions whose value is what counts. `with` in particular looks like `push`, which changes its list.
PURE = "with|with_all|with_values|with_rune|clipped|clipped_part|duplicate|concat|concat3|erase|compact|remove_matching|replace_all"
PAIRS = {"(": ")", "[": "]", "{": "}"}


def blank(source):
    """The source without what is in texts and comments, at the same places."""
    pattern = r'"(?:[^"\\\n]|\\.)*"|\'(?:[^\'\\\n]|\\.[^\'\n]*)\'|//[^\n]*'
    return re.sub(pattern, lambda m: "_" * len(m[0]) if m[0][0] != "/" else " " * len(m[0]), source)


class Code:
    def __init__(self, source):
        self.text = blank(source)
        self.partner, open_ = {}, []
        for i, c in enumerate(self.text):
            if c in PAIRS:
                open_.append(i)
            elif c in PAIRS.values() and open_ and PAIRS[self.text[open_[-1]]] == c:
                self.partner[i] = open_.pop()
                self.partner[self.partner[i]] = i

    def start(self, i):
        """Where the statement begins that `i` is in, and what stands before it."""
        while i > 0:
            c = self.text[i - 1]
            if c in ")]}" and i - 1 in self.partner:
                i = self.partner[i - 1]
            elif c in "([{\n;" or self.text[max(0, i - 3):i] == "=> ":
                return i, "=>" if c == " " else c
            else:
                i -= 1
        return 0, "\n"

    def is_lost(self, first, end):
        """Whether nobody uses the value of the expression in these places."""
        start, before = self.start(first)
        if before in "([" or self.text[start:first].strip():
            return False
        after = re.compile(r"[ \n]*").match(self.text, end).end()
        if self.text[after:after + 1] != "}" and before != "=>":
            return bool(re.match(r" *(\n|;)", self.text[end:end + 200])) and self.text[after:after + 1] not in (".", "?")
        # It is the value of a block or of a branch.
        return self.is_block_lost(self.around(start))

    def around(self, i):
        """Where the block begins that `i` is in, or -1."""
        i -= 1
        while i >= 0 and self.text[i] != "{":
            i = self.partner[i] - 1 if self.text[i] in ")]}" and i in self.partner else i - 1
        return i

    def is_block_lost(self, block):
        if block not in self.partner:
            return False
        end = self.partner[block] + 1
        if re.match(r"\{ *(\w+|\([\w, ]+\))(, \w+)* =>", self.text[block:block + 80]):
            return False  # a callback
        start, before = self.start(block)
        head = self.text[start:block].strip()
        if before == "=>" and not head:
            return self.is_block_lost(self.around(start))
        while head.startswith("}") or head.startswith("else"):  # the other half of an `if`
            block = self.text.rindex("{", 0, start) if head.startswith("else") else self.partner[self.text.index("}", start)]
            start, _ = self.start(block)
            head = self.text[start:block].strip()
        flat = head
        while re.search(r"\([^()]*\)|\[[^\[\]]*\]", flat):
            flat = re.sub(r"\([^()]*\)|\[[^\[\]]*\]", "", flat)
        if re.match(r"(pub |priv )?fn ", flat):
            return "->" not in flat
        if re.match(r"(for|while|loop|test)\b", flat):
            return True
        if not re.match(r"(if|match|\} else|provide)\b", flat):
            return False
        whole = end
        while more := re.compile(r" else (?:if [^\n{]*)?\{").match(self.text, whole):
            whole = self.partner.get(more.end() - 1, len(self.text) - 1) + 1
        if flat.startswith("if") and whole == end and "} else" not in self.text[start:end]:
            return True
        return self.is_lost(start, whole)


def lost(source):
    """The lines with such calls."""
    code, lines = Code(source), []
    for call in re.finditer(rf"\.(?:{PURE})(?:<[^<>()\n]*>)?\(", code.text):
        end = code.partner.get(call.end() - 1)
        # A method with two values is another one, like that of a stack.
        if end is None or "," in re.sub(r"\([^()]*\)|\[[^\[\]]*\]|\{[^{}]*\}|<[^<>]*>", "", re.sub(r"\([^()]*\)", "", code.text[call.end():end])):
            continue
        first, i = call.start(), call.start()
        while i > 0 and (code.text[i - 1] in ")]" and i - 1 in code.partner or re.match(r"[\w.#]", code.text[i - 1])):
            i = code.partner[i - 1] if code.text[i - 1] in ")]" else i - 1
            first = i
        if code.is_lost(first, end + 1):
            lines.append(source.count("\n", 0, first) + 1)
    return lines


class LostValues(unittest.TestCase):
    def test_examples(self):
        used = ["fn f() -> T { a.with(b) }", "fn f() -> T {\n    a.with(b)\n}", "fn f() {\n    x = a.with(b)\n}", "fn f() {\n    g(a.with(b))\n}",
                "fn f() -> T {\n    if c { a.with(b) } else { a }\n}", "fn f() -> T {\n    match c {\n        1 => a.with(b)\n        _ => a\n    }\n}",
                "fn f() -> T {\n    match c {\n        1 => {\n            a.with(b)\n        }\n        _ => a\n    }\n}", "fn f() {\n    x = if c {\n        a.with(b)\n    } else { a }\n}", "fn f() {\n    return a.with(b)\n}", "fn f() {\n    a.with(b).go()\n}",
                "fn f() {\n    x.set(a.get().with(b))\n}", "fn f() {\n    \"a.with(b)\"\n    // a.with(b)\n    w.with(a, b)\n}"]
        for source in used:
            self.assertEqual(lost(source), [], source)
        unused = ["fn f() { a.with(b) }", "fn f() -> T {\n    a.with(b)\n    a\n}", "fn f() -> T {\n    for x in y { a.with(x) }\n    a\n}",
                  "fn f() -> T {\n    if c { a.with(b) }\n    a\n}", "fn f() -> T {\n    if c {\n        go()\n    } else {\n        a.b.with_all(b)\n    }\n    a\n}",
                  "fn f() -> T {\n    match c {\n        1 => a.with(b)\n        _ => {}\n    }\n    a\n}", "fn f() -> T {\n    match c {\n        1 => {\n            a.with(b)\n        }\n        _ => {}\n    }\n    a\n}", "fn f() {\n    a.with<T>(b)\n}", "fn f() {\n    a.at(1).with(\n        b)\n}",
                  "fn f() -> T {\n    if c { a.with(b); return a }\n    a\n}", "fn f() -> T {\n    if c {\n        a.with(b)\n    }\n    return a.any({ x => x })\n}"]
        for source in unused:
            self.assertEqual(len(lost(source)), 1, source)

    def test_sources(self):
        files = [*(REPO / "compiler").rglob("*.blood"), *(REPO / "rt").rglob("*.blood")]
        self.assertGreater(len(files), 500)
        self.assertEqual([f"{f.relative_to(REPO)}:{line}" for f in sorted(files) for line in lost(f.read_text())], [])


if __name__ == "__main__":
    unittest.main()
