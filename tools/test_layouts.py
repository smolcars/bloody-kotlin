"""The layouts of structs that code relies on, and other lists that have to match the code."""
import re
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent
ROOT = REPO / "compiler"
SCALARS = {"bool": 1, "u8": 1, "i8": 1, "u16": 2, "i16": 2, "u32": 4, "i32": 4, "f32": 4, "u64": 8, "i64": 8, "f64": 8, "char": 4}
# Size and alignment.
REFERENCES = {"arena.Bytes": (8, 8), "arena.Row": (16, 8)}
ENUM = re.compile(r"^(?:pub |priv )?enum (\w+) \{(.*?)\}$", re.M | re.S)
STRUCT = re.compile(r"^(?:pub |priv )?struct (\w+)(<[^>\n]*>)? \{(?:([^\n]*)\}$|\n(.*?)^\})", re.M | re.S)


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
        self.structs, self.parameters, self.enums = {}, {}, {}
        self.sources = [p.read_text() for top in (REPO / "rt", ROOT) for p in sorted(top.rglob("*.blood"))]
        for text in self.sources:
            package = re.search(r"^namespace ([\w.]+)", text, re.M)
            for name, body in ENUM.findall(re.sub(r"//[^\n]*", "", text)):
                if re.fullmatch(r"[\w.,\s()]*", body):
                    self.enums[f"{package[1].split('.')[-1]}.{name}"] = [split(values) for values in re.findall(r"\w+(?:\((.*?)\))?", body)]
            for name, parameters, line, body in STRUCT.findall(text):
                name = f"{package[1].split('.')[-1] if package else ''}.{name}"
                self.parameters[name] = [p.split(":")[0] for p in split(parameters[1:-1])]
                # The end of a line can separate fields, too.
                self.structs[name] = re.sub(r"(?<=[^\s,])\s*\n(?=\s*(?:pub )?\w+: )", ",\n", re.sub(r"//[^\n]*", "", line or body).strip())
        self.layouts = {}

    def of(self, kind, package):
        """The size and the alignment of a type."""
        if kind in SCALARS:
            return SCALARS[kind], SCALARS[kind]
        if m := re.fullmatch(r"\[(.+); (\d+)\]", kind):
            size, align = self.of(m[1], package)
            return size * int(m[2]), align
        base = kind.split("<")[0]
        if base in REFERENCES:
            return REFERENCES[base]
        if kind.startswith("("):
            return self.struct(split(kind[1:-1]), package)
        if base == "Option":  # an enum, too: a byte that says whether there is a value, and then the value
            return self.struct(["u8", kind[len("Option<"):-1]], package)
        name = ".".join(f"{package}.{base}".split(".")[-2:])
        if name in self.enums:  # a byte that says which, and then room for the values of each
            size, align = map(max, zip((0, 1), *(self.struct(values, name.split(".")[0]) for values in self.enums[name])))
            return self.struct(["u8", f"[u{8 * align}; {-(-size // align)}]"], package)
        if name not in self.structs:
            raise KeyError(f"{name}: this test can only read structs and enums")
        if (kind, package) not in self.layouts:
            if re.fullmatch(r"\s*(?:pub )?h: u32(?: = 0)?,?\s*", self.structs[name]):  # a handle
                self.layouts[kind, package] = (4, 4)
            else:
                self.layouts[kind, package] = self.struct(self.fields(kind, package), name.split(".")[0])
        return self.layouts[kind, package]

    def fields(self, kind, package):
        """The types of a struct's fields, with what stands for its parameters."""
        base, _, given = kind.partition("<")
        name = ".".join(f"{package}.{base}".split(".")[-2:])
        given = [a if a in SCALARS or a[0] in "([" or "." in a.split("<")[0] else f"{package}.{a}" for a in split(given[:-1])]
        stands = dict(zip(self.parameters.get(name, []), given))
        kinds = []
        for field in split(self.structs[name]):
            _, kind = field.split(":", 1)
            kinds.append(kind.split("=")[0].strip())
        return [re.sub(r"(?<![\w.])\w+\b", lambda m: stands.get(m[0], m[0]), k) for k in kinds]

    def place(self, name, path):
        """Where a field is in a struct and its type, given as the names that lead to it. None if the struct has no such field."""
        package, at = name.split(".")[0], 0
        for step in path:
            if name not in self.structs:
                return None
            before = []
            for field, kind in zip(split(self.structs[name]), self.fields(name, package)):
                if re.match(rf"(?:pub |priv )?{re.escape(step)}:", field):
                    align = self.of(kind, package)[1]
                    at += -(-self.end(before, package) // align) * align
                    name = ".".join(f"{package}.{kind.split('<')[0]}".split(".")[-2:])
                    package = name.split(".")[0]
                    break
                before.append(kind)
            else:
                return None
        return at, kind

    def end(self, fields, package):
        at = 0
        for field in fields:
            size, align = self.of(field, package)
            at = -(-at // align) * align + size
        return at

    def struct(self, fields, package):
        at, most = 0, 1
        for field in fields:
            size, align = self.of(field, package)
            at, most = -(-at // align) * align + size, max(most, align)
        return -(-at // most) * most, most


class LayoutTest(unittest.TestCase):
    def test_enum_with_values(self):
        """The most bytes and the strictest alignment can be those of different values."""
        layouts = Layouts()
        layouts.enums = {"a.Mixed": [[], ["u32", "u32", "u32"], ["u64"]], "a.Even": [["u32"], ["u32", "u32"]], "a.Bare": [[], []]}
        self.assertEqual([layouts.of(name, "a") for name in ("Mixed", "Even", "Bare")], [(24, 8), (12, 4), (1, 1)])

    def test_fields_used_as_handles(self):
        """A handle counts in steps of 8 bytes, so a field that code makes one of has to start at a multiple of 8."""
        layouts = Layouts()
        # `parallel.cache` makes a handle of the field that it gets. The code doesn't say which record `it` is, so this
        # looks at all records that lend a part and have the field.
        records = set()
        for source in layouts.sources:
            package = re.search(r"^namespace ([\w.]+)", source, re.M)
            for name in re.findall(r"\bfn (\w+)Ptr\.part<|\brt\.Ptr<([\w.]+)> \{[^{}]*\}\)\.part\b", source):
                records.add(".".join(f"{package[1]}.{name[0] or name[1]}".split(".")[-2:]))
        self.assertGreater(len(records), 20)
        paths = {path for source in layouts.sources for path in re.findall(r"\b(rt\.place|parallel\.cache)\(mut it\.([\w.#]+)\)", re.sub(r"//[^\n]*", "", source))}
        self.assertGreater(len(paths), 20)
        wrong, unknown = [], []
        for use, path in sorted(paths):
            found = {name: layouts.place(name, path.split(".")) for name in sorted(records)}
            places = {name: field[0] for name, field in found.items() if field and (use == "rt.place" or "Storage<" in field[1])}
            if not places:
                unknown.append(path)
            wrong += [f"{name}.{path} starts at {at}" for name, at in places.items() if at % 8]
        self.assertEqual(unknown, [])
        self.assertEqual(wrong, [])

    def test_parts_of_trees(self):
        """Walks and copies of syntax trees see the fields that compiler/syntax/parts.blood lists."""
        structs, listed = Layouts().structs, (ROOT / "syntax" / "parts.blood").read_text()
        kinds = re.findall(r"^    (\w+),$", listed.split("enum RecordKind {")[1].split("\n}")[0], re.M)
        # The others say that a node has no record.
        kinds = [kind for kind in kinds if f"syntax.{kind}" in structs]
        self.assertGreater(len(kinds), 70)
        missing = []
        for kind in kinds:
            body = re.search(rf"^        \.{kind} => (?:rt\.lend<{kind}, \(\)>\(at\) )?\{{(.*?)(?: \}}|^        \}})$", listed[listed.index("pub fn parts("):], re.M | re.S)[1]
            for field in split(structs[f"syntax.{kind}"]):
                name, value = (p.strip() for p in field.split("=")[0].split(":", 1))
                names = set(re.findall(r"arena\.(?:Row<(?!library\.)|Table)|types\.(?:Type|TypePtr|VarSymPtr|FunSymPtr)\b|syntax\.\w+", value))
                if names and not re.search(rf"\bit\.{name}\b", body):
                    missing.append(f"{kind}.{name}")
        # Tables that a declaration gets complete and that nothing changes, so copies share them.
        self.assertEqual(missing, ["ClassDecl.PluginData", "FunDecl.Once", "FunDecl.InPlace", "FunDecl.AtLeastOnce"])


if __name__ == "__main__":
    unittest.main()
