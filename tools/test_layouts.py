"""The layout string of each rt.typed allocation matches its struct.

The collector follows only the words marked 1, so a field that moved to a word
marked 0 is freed while it is in use. Nothing else notices that.
"""
import re
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent
ROOT = REPO / "compiler"
SCALARS = {"bool": 1, "u8": 1, "i8": 1, "u16": 2, "i16": 2, "u32": 4, "i32": 4, "f32": 4, "u64": 8, "i64": 8, "f64": 8, "char": 4}
# Size, alignment and references.
REFERENCES = {"rt.Str": (8, 8, [0]), "rt.Func": (8, 8, [4]), "rt.Iface": (16, 8, [8]), "rt.Slice": (16, 8, [0])}
STRUCT = re.compile(r"^(?:pub |priv )?struct (\w+)(?:<[^>\n]*>)? \{(?:([^\n]*)\}$|\n(.*?)^\})", re.M | re.S)


def split(text):
    """The comma-separated parts of text, at depth 0."""
    parts, depth, start = [], 0, 0
    for i, c in enumerate(text):
        if c in "<[({":
            depth += 1
        elif c in ">])}" and text[i - 1] != "-":
            depth -= 1
        elif c == "," and depth == 0:
            parts.append(text[start:i])
            start = i + 1
    return [p.strip() for p in [*parts, text[start:]] if p.strip()]


class Layouts:
    def __init__(self):
        self.structs = {}
        self.sources = [p.read_text() for top in (REPO / "rt", ROOT) for p in sorted(top.rglob("*.blood")) if p.name != "text.blood"]
        for text in self.sources:
            package = re.search(r"^namespace ([\w.]+)", text, re.M)
            for name in re.findall(r"^pub enum (\w+) \{ \w+(?:, \w+)* \}$", text, re.M):
                self.structs[f"{package[1].split('.')[-1]}.{name}"] = "tag: u32"
            for name, line, body in STRUCT.findall(text):
                self.structs[f"{package[1].split('.')[-1] if package else ''}.{name}"] = re.sub(r"//[^\n]*", "", line or body)
        self.layouts = {}

    def of(self, kind, package):
        """Size, alignment and the byte offsets of the references of a type."""
        if kind in SCALARS:
            return SCALARS[kind], SCALARS[kind], []
        if m := re.fullmatch(r"\[(.+); (\d+)\]", kind):
            size, align, refs = self.of(m[1], package)
            return size * int(m[2]), align, [i * size + r for i in range(int(m[2])) for r in refs]
        base = kind.split("<")[0]
        if base in REFERENCES:
            return REFERENCES[base]
        name = ".".join(f"{package}.{base}".split(".")[-2:])
        if name not in self.layouts:
            fields = [[p.strip() for p in f.split("=")[0].split(":", 1)] for f in split(self.structs[name])]
            if fields == [["h", "u32"]]:  # a handle
                self.layouts[name] = (4, 4, [0])
            else:
                self.layouts[name] = self.struct([kind for _, kind in fields], name.split(".")[0])
        return self.layouts[name]

    def struct(self, fields, package):
        at, most, refs = 0, 1, []
        for field in fields:
            size, align, inner = self.of(field, package)
            at = -(-at // align) * align
            refs += [at + r for r in inner]
            at, most = at + size, max(most, align)
        return -(-at // most) * most, most, refs


class LayoutTest(unittest.TestCase):
    def test_typed_allocations(self):
        layouts = Layouts()
        # A constant's comment has the start of its text, which TEXT has whole.
        strings = {n: (int(v) & (1 << 28) - 1, t.rstrip(".")) for n, v, t in re.findall(r'^pub const (s_[01]\w*): rt.Str = rt.Str \{ v: (\d+) \} // "([01]+(?:\.\.\.)?)"$', (ROOT / "lit/strings.blood").read_text(), re.M)}
        text = " ".join(re.findall("[01]+", (ROOT / "gen/text.blood").read_text()))
        wrong, checked = [], 0
        for source in layouts.sources:
            package = re.search(r"^namespace ([\w.]+)", source, re.M)
            for kind, size, name, own in re.findall(r'\.new_\(v: ([^\n]+?)\) -> [^\n]*\n[^\n]*rt\.typed\((\d+), (?:lit\.(s_\w+)|rt\.Str\.of\("(\w+)"\))\)', source):
                length, start = strings.get(name, (len(own), own))
                places = [own] if own else re.findall(f"(?=({start}[01]{{{length - len(start)}}}))", text)
                want, _, refs = layouts.of(kind, package[1].split(".")[-1])
                needed = {r // 8 for r in refs}
                if int(size) != want or length != -(-want // 8) or not any(all(p[w] == "1" for w in needed) for p in places):
                    wrong.append(f"{kind} is allocated with {size} bytes and {places}, its struct has {want} and references in {sorted(needed)}")
                checked += 1
        self.assertGreater(checked, 300)
        self.assertEqual(wrong, [])


if __name__ == "__main__":
    unittest.main()
