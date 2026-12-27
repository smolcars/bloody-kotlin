"""The layout string of each rt.typed and rt.new_typed allocation matches its struct.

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
                self.structs[f"{package[1].split('.')[-1]}.{name}"] = "tag: u8"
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
        wrong, checked = [], 0
        for source in layouts.sources:
            package = re.search(r"^namespace ([\w.]+)", source, re.M)
            sized = re.findall(r'\.new_\(v: ([^\n]+?)\) -> [^\n]*\n[^\n]*rt\.typed\((\d+), "([01]+)"\)', source)
            # rt.new_typed takes the size from the type.
            by_type = [(kind, None, bits) for kind, bits in re.findall(r'\.new_\(v: ([^\n]+?)\) -> [^\n]*rt\.new_typed\(v, "([01]+)"\)', source)]
            for kind, size, bits in sized + by_type:
                want, _, refs = layouts.of(kind, package[1].split(".")[-1])
                size = want if size is None else size
                needed = {r // 8 for r in refs}
                if int(size) != want or len(bits) != -(-want // 8) or not all(bits[w] == "1" for w in needed):
                    wrong.append(f"{kind} is allocated with {size} bytes and {bits}, its struct has {want} and references in {sorted(needed)}")
                checked += 1
        self.assertGreater(checked, 250)
        self.assertEqual(wrong, [])

    def test_fields_used_as_handles(self):
        """A handle counts in steps of 8 bytes, so a field that code makes one of has to start at a multiple of 8."""
        layouts = Layouts()
        offsets, wrong, used = {}, [], 0
        for source in layouts.sources:
            package = re.search(r"^namespace ([\w.]+)", source, re.M)
            for name, kind, before in re.findall(r"^(?:pub |priv )?const (\w+): rt\.Field<[\w.]+, (.+)> = rt\.(?:first_field\(\)|after_field\((\w+)\))$", source, re.M):
                size, align, _ = layouts.of(kind, package[1].split(".")[-1])
                at = offsets[package[1], before][1] if before else 0
                at = -(-at // align) * align
                offsets[package[1], name] = (at, at + size)
        for source in layouts.sources:
            package = re.search(r"^namespace ([\w.]+)", source, re.M)
            for where, outer, inner in re.findall(r"\b(?:(\w+)\.)?(?:(\w+)\.child\()?(\w+_\w+)\)?\.embedded\(", source):
                at = sum(offsets[where or package[1], name][0] for name in (outer, inner) if name)
                used += 1
                if at % 8:
                    wrong.append(f"{inner} starts at {at}")
        self.assertGreater(used, 200)
        self.assertEqual(sorted(set(wrong)), [])


if __name__ == "__main__":
    unittest.main()
