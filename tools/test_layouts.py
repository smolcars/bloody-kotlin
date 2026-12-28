"""What is written down about the layout of a struct matches the struct.

The type table in the startup data has the offsets of the fields, by which
compiler/inspect finds them. Nothing else notices when
they are wrong.
"""
import ast
import re
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent
ROOT = REPO / "compiler"
SCALARS = {"bool": 1, "u8": 1, "i8": 1, "u16": 2, "i16": 2, "u32": 4, "i32": 4, "f32": 4, "u64": 8, "i64": 8, "f64": 8, "char": 4}
# Size and alignment.
REFERENCES = {"rt.Str": (8, 8), "rt.Func": (8, 8), "rt.Iface": (16, 8), "rt.Slice": (16, 8)}
ENUM = re.compile(r"^(?:pub |priv )?enum (\w+) \{(.*?)\}$", re.M | re.S)
STRUCT = re.compile(r"^(?:pub |priv )?struct (\w+)(<[^>\n]*>)? \{(?:([^\n]*)\}$|\n(.*?)^\})", re.M | re.S)

SYNTAX = "github.com/barteo/kotlin-compiler-go/internal/syntax"
# The records that failing tests print. Those with nodes in them have other offsets than the table says.
PRINTED = ("Import", "Lost", "Pos", "Span")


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

    def struct(self, fields, package):
        at, most = 0, 1
        for field in fields:
            size, align = self.of(field, package)
            at, most = -(-at // align) * align + size, max(most, align)
        return -(-at // most) * most, most

    def offsets(self, name):
        """The offset and the size of each field of a struct but for the padding."""
        package, at, found = name.split(".")[0], 0, {}
        for field in split(self.structs[name]):
            field, kind = (p.strip() for p in field.split("=")[0].split(":", 1))
            size, align = self.of(kind, package)
            at = -(-at // align) * align
            if not re.fullmatch(r"pad\d+_", field):
                found[field] = (at, size)
            at += size
        return found


class TypeTable:
    """The structs in the type table, which compiler/inspect/types.blood reads."""

    def __init__(self):
        data, texts = ((ROOT / "gen" / f"{name}.blood").read_text() for name in ("data", "text"))
        self.words = {}
        for name, body in re.findall(r"^priv const (\w+): \[u64; \d+\] = \[(.*?)\]", data, re.M | re.S):
            at = re.search(rf"store_words\((\w+), {name}\)", data)[1]
            at = int(at if at.isdigit() else re.search(rf"const {at}: u64 = (\d+)", data)[1])
            self.words.update((at + 8 * i, int(word)) for i, word in enumerate(re.findall(r"\d+", body)))
        self.texts = [(int(at), ast.literal_eval(text).encode()) for at, text in re.findall(r'^    \((\d+), ("(?:[^"\\]|\\.)*")\),$', texts, re.M)]
        types = (ROOT / "inspect" / "types.blood").read_text()
        table = 8 * int(re.search(r"const TABLE: [^\n]*\{ h: (\d+) \}", types)[1])
        self.records = [self.read(table, 8) + 144 * i for i in range(self.read(table + 8, 4))]

    def read(self, at, size):
        return self.words.get(at & ~7, 0) >> 8 * (at & 7) & (1 << 8 * size) - 1

    def text(self, at):
        value = self.read(at, 8)
        start, size = value >> 28, value & 0xFFFFFFF
        return next((t[start - at:start - at + size].decode() for at, t in self.texts if size and at <= start and start + size <= at + len(t)), "")

    def size(self, record):
        return self.read(record + 104, 8)

    def structs(self, package):
        """The name, the size, and the offset and the size of each field of the structs of a package."""
        for record in self.records:
            if self.read(record + 140, 1) != 25 or self.text(record + 16) != package:
                continue
            first = self.read(record + 24, 8)
            fields = [first + 40 * i for i in range(self.read(record + 32, 4))]
            yield self.text(record), self.size(record), {self.text(f): (self.read(f + 32, 8), self.size(8 * self.read(f + 24, 4))) for f in fields}


class LayoutTest(unittest.TestCase):
    def test_enum_with_values(self):
        """The most bytes and the strictest alignment can be those of different values."""
        layouts = Layouts()
        layouts.enums = {"a.Mixed": [[], ["u32", "u32", "u32"], ["u64"]], "a.Even": [["u32"], ["u32", "u32"]], "a.Bare": [[], []]}
        self.assertEqual([layouts.of(name, "a") for name in ("Mixed", "Even", "Bare")], [(24, 8), (12, 4), (1, 1)])

    def test_fields_used_as_handles(self):
        """A handle counts in steps of 8 bytes, so a field that code makes one of has to start at a multiple of 8."""
        layouts = Layouts()
        offsets, wrong, used = {}, [], 0
        for source in layouts.sources:
            package = re.search(r"^namespace ([\w.]+)", source, re.M)
            for name, kind, before in re.findall(r"^(?:pub |priv )?const (\w+): rt\.Field<[\w.]+, (.+)> = rt\.(?:first_field\(\)|after_field\((\w+)\))$", source, re.M):
                size, align = layouts.of(kind, package[1].split(".")[-1])
                at = offsets[package[1], before][1] if before else 0
                at = -(-at // align) * align
                offsets[package[1], name] = (at, at + size)
        for source in layouts.sources:
            package = re.search(r"^namespace ([\w.]+)", source, re.M)
            # `parallel.cache` makes a handle of the field that it gets.
            fields = re.findall(r"\b(?:(\w+)\.)?(?:(\w+)\.child\()?(\w+_\w+)\)?\.embedded\(", source) + re.findall(r"\bparallel\.cache\((?:(\w+)\.)?(?:(\w+)\.child\()?(\w+_\w+)\)?,", source)
            for where, outer, inner in fields:
                at = sum(offsets[where or package[1], name][0] for name in (outer, inner) if name)
                used += 1
                if at % 8:
                    wrong.append(f"{inner} starts at {at}")
        uses = sum(len(re.findall(r"(?<!\bfield)\.embedded\(|\bparallel\.cache\(", source)) for source in layouts.sources)
        self.assertEqual(used, uses)
        self.assertEqual(sorted(set(wrong)), [])

    def test_parts_of_trees(self):
        """Walks and copies of syntax trees see the fields that compiler/syntax/parts.blood lists."""
        structs, listed = Layouts().structs, (ROOT / "syntax" / "parts.blood").read_text()
        kinds = re.findall(r"^    (\w+),$", listed.split("enum RecordKind {")[1].split("\n}")[0], re.M)
        # The others say that a node has no record.
        kinds = [kind for kind in kinds if f"syntax.{kind}" in structs]
        self.assertGreater(len(kinds), 70)
        missing = []
        for kind in kinds:
            body = re.search(rf"^        \.{kind} => \{{(.*?)(?: \}}|^        \}})$", listed[listed.index("pub fn parts("):], re.M | re.S)[1]
            for field in split(structs[f"syntax.{kind}"]):
                name, value = (p.strip() for p in field.split("=")[0].split(":", 1))
                names = set(re.findall(r"rt\.Slice|arena\.Table|types\.(?:Type|TypePtr|VarSymPtr|FunSymPtr)\b|syntax\.\w+", value))
                if names and not re.search(rf"\b{kind}_{name}\b", body):
                    missing.append(f"{kind}.{name}")
        # Tables that a declaration gets complete and that nothing changes, so copies share them.
        self.assertEqual(missing, ["ClassDecl.PluginData", "FunDecl.Once", "FunDecl.InPlace", "FunDecl.AtLeastOnce"])

    def test_numbered_callbacks(self):
        """A callback that code makes by its number has a case in compiler/gen/call.blood. A merge can lose one, and
        then the first call of it ends the compiler."""
        cases = set(re.findall(r"^ +(\d+) =>", (ROOT / "gen" / "call.blood").read_text(), re.M))
        made = {(number, p.name) for p in ROOT.rglob("*.blood") if "_test" not in str(p) and p.parent.name != "harness"
                for number in re.findall(r"\brt\.Func\.of\((\d+),", p.read_text())}
        self.assertGreater(len(made), 0)
        self.assertEqual([m for m in sorted(made) if m[0] not in cases], [])

    def test_type_table(self):
        layouts, wrong, checked = Layouts(), [], 0
        for name, size, fields in TypeTable().structs(SYNTAX):
            if name.split(".")[1] not in PRINTED:
                continue
            self.assertEqual((name, size, fields), (name, layouts.of(name, "syntax")[0], layouts.offsets(name)))
            checked += 1
        self.assertEqual(checked, len(PRINTED))


if __name__ == "__main__":
    unittest.main()
