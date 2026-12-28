"""What is written down about the layout of a struct matches the struct.

The collector follows only the words that an rt.typed or rt.new_typed
allocation marks 1, so a field that moved to a word marked 0 is freed while it
is in use. The type table in the startup data has the offsets of the fields, by
which compiler/inspect copies and compares syntax trees. Nothing else notices
that either is wrong.
"""
import ast
import math
import re
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent
ROOT = REPO / "compiler"
SCALARS = {"bool": 1, "u8": 1, "i8": 1, "u16": 2, "i16": 2, "u32": 4, "i32": 4, "f32": 4, "u64": 8, "i64": 8, "f64": 8, "char": 4}
# Size, alignment and references.
REFERENCES = {"rt.Str": (8, 8, [0]), "rt.Func": (8, 8, [4]), "rt.Iface": (16, 8, [8]), "rt.Slice": (16, 8, [0]), "handle": (4, 4, [0])}
# Fields that are numbers in the source but hold a handle.
HANDLES = {"shared.Target.handle", "schedule.Token.h", "cmap.Table.entries", "classpath.Path.totals", "display.MethodCall.gate"}
# What the allocations hold that only give a number of bytes, by what they are passed to or else the function they are in.
PLAIN = {
    **dict.fromkeys(["shared.Counter", "shared.Count", "shared.Sequence", "shared.Flag", "shared.Mutex", "shared.RWLock", "parallel.Group"], "u64"),
    "parallel.single": "(u32, handle, u64, rt.Func)",  # done, the panic, a lock and the work
    "classpath.Path": "[u64; 6]",
    "text.Writer.at": "rt.Slice<u8>",
}
STRUCT = re.compile(r"^(?:pub |priv )?struct (\w+)(<[^>\n]*>)? \{(?:([^\n]*)\}$|\n(.*?)^\})", re.M | re.S)

SYNTAX = "github.com/barteo/kotlin-compiler-go/internal/syntax"
# What the checker fills in, so that copies of a tree that isn't checked yet can lack it.
NOT_IN_TABLE = {
    "CallableRef.Other", "Error.Kept", "FunDecl.InlineAccessor", "FunDecl.TypedAccessor", "IntLit.Arith", "Lambda.InferredRet", "Member.Invoked",
}
# Fields that no struct has any more. Their bytes are padding.
ONLY_IN_TABLE = {"Catch.Quoted", "File.AmbiguousLT", "File.BadAnnotationArg"}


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


def closing(text, start):
    """Where the bracket ends that opens before start."""
    depth = 1
    return next((i for i in range(start, len(text)) if (depth := depth + (text[i] in "([{") - (text[i] in ")]}")) == 0), len(text))


class Layouts:
    def __init__(self):
        self.structs, self.parameters = {}, {}
        self.files = {p.read_text(): p.relative_to(REPO) for top in (REPO / "rt", ROOT) for p in sorted(top.rglob("*.blood"))}
        self.sources = list(self.files)
        for text in self.sources:
            package = re.search(r"^namespace ([\w.]+)", text, re.M)
            for name in re.findall(r"^(?:pub |priv )?enum (\w+) \{\s*\w+(?:,\s*\w+)*,?\s*\}$", re.sub(r"//[^\n]*", "", text), re.M):
                self.structs[f"{package[1].split('.')[-1]}.{name}"] = "tag: u8"
            for name, parameters, line, body in STRUCT.findall(text):
                name = f"{package[1].split('.')[-1] if package else ''}.{name}"
                self.parameters[name] = [p.split(":")[0] for p in split(parameters[1:-1])]
                # The end of a line can separate fields, too.
                self.structs[name] = re.sub(r"(?<=[^\s,])\s*\n(?=\s*(?:pub )?\w+: )", ",\n", re.sub(r"//[^\n]*", "", line or body).strip())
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
        if kind.startswith("("):
            return self.struct(split(kind[1:-1]), package)
        name = ".".join(f"{package}.{base}".split(".")[-2:])
        if name not in self.structs:
            raise KeyError(f"{name}: this test can only read structs and enums without values")
        if (kind, package) not in self.layouts:
            if re.fullmatch(r"\s*(?:pub )?h: u32(?: = 0)?,?\s*", self.structs[name]):  # a handle
                self.layouts[kind, package] = (4, 4, [0])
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
            field, kind = field.split(":", 1)
            kinds.append("handle" if f"{name}.{field.split()[-1]}" in HANDLES else kind.split("=")[0].strip())
        return [re.sub(r"(?<![\w.])\w+\b", lambda m: stands.get(m[0], m[0]), k) for k in kinds]

    def gaps(self, kind, package):
        """The size of a type, and which of its bytes belong to no field."""
        base = kind.split("<")[0]
        if kind.startswith("("):
            fields = split(kind[1:-1])
            size = self.struct(fields, package)[0]
        elif m := re.fullmatch(r"\[(.+); (\d+)\]", kind):
            fields, size = [m[1]] * int(m[2]), self.of(kind, package)[0]
        else:
            size = self.of(kind, package)[0]
            if kind in SCALARS or base in REFERENCES:
                return size, set()
            fields = self.fields(kind, package)
            package = base.split(".")[-2] if "." in base else package
        at, free = 0, set(range(size))
        for field in fields:
            at = -(-at // self.of(field, package)[1]) * self.of(field, package)[1]
            length, inner = self.gaps(field, package)
            free -= {at + b for b in range(length) if b not in inner}
            at += length
        return size, free

    def allocations(self, source):
        """The type of each typed allocation, the bytes before it, its size if that is a number, its layout string, and where it is.

        The type is None if this can't tell it, and the string is empty if it isn't in the call. The runtime's own calls, without rt., are left out.
        """
        package = re.search(r"^namespace ([\w.]+)", source, re.M)[1].split(".")[-1]
        # Brackets in comments and in other strings don't count.
        code = re.sub(r"""'(?:\\.|[^'\\\n])'|"(?:\\.|[^"\\\n])*"|//[^\n]*""", lambda m: m[0] if re.fullmatch('"[01]+"', m[0]) else '""', source)
        starts = [m.start() for m in re.finditer(r"^(?: *(?:pub |priv )?fn|(?:pub |priv )?(?:test|const)) ", code, re.M)]
        for m in re.finditer(r"\brt\.(new_)?typed\b", code):
            line = f"{self.files.get(source, package)}:{code.count(chr(10), 0, m.start()) + 1}: {code[m.start():].splitlines()[0]}"
            before = code[max((s for s in starts if s < m.start()), default=0):m.start()]
            given = re.compile(r"(?:<(.+?)>)? ?\(").match(code, m.end())
            if not given:
                yield None, 0, None, "", line
                continue
            first, bits, *_ = [*split(code[given.end():closing(code, given.end())]), "", ""]
            kind, start, size = given[1], 0, None
            if m[1]:
                parameters = before[before.find("(") + 1:closing(before, before.find("(") + 1)] if re.match(r" *(?:pub |priv )?fn ", before) else ""
                kinds = re.findall(r"^([\w.]+) \{", first) or re.findall(rf"\b{re.escape(first)} = ([\w.]+) \{{", before) or [
                    p.split(": ", 1)[1] for p in split(parameters) if p.startswith(f"{first}: ")]
                kind = kind or (kinds[0] if len(set(kinds)) == 1 else None)
            elif sized := re.fullmatch(r"(8 \+ )?std\.mem\.size_of<(.+)>\(\)", first):
                kind, start = sized[2], 8 if sized[1] else 0
            elif re.fullmatch(r"\d+(?: \* \d+)?", first):
                size = math.prod(map(int, first.split(" * ")))
                function = re.match(r" *(?:pub |priv )?fn ([\w.]+)", before)
                user = re.search(r"([\w.]+)(?:\(| \{ \w+: )$", before) or function
                if made := re.match(r"(?:pub |priv )?fn [\w.]+\.new_\(v: ([^\n]+?)\) -> ", before) or re.search(r"rt\.Ptr\.at<((?:(?!rt\.Ptr\.at<)[^\n])+)>\($", before):
                    kind = made[1]
                else:
                    kind = PLAIN.get(f"{package}.{user[1]}") if user else None
            yield kind, start, size, bits.strip('"') if re.fullmatch('"[01]+"', bits) else "", line

    def struct(self, fields, package):
        at, most, refs = 0, 1, []
        for field in fields:
            size, align, inner = self.of(field, package)
            at = -(-at // align) * align
            refs += [at + r for r in inner]
            at, most = at + size, max(most, align)
        return -(-at // most) * most, most, refs

    def offsets(self, name):
        """The offset and the size of each field of a struct but for the padding."""
        package, at, found = name.split(".")[0], 0, {}
        for field in split(self.structs[name]):
            field, kind = (p.strip() for p in field.split("=")[0].split(":", 1))
            size, align, _ = self.of(kind, package)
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
    def test_no_gaps(self):
        """The collector also reads the bytes of a record that belong to no field, and Blood may leave an old handle there.

        This checks the typed records and the values that are made once, but not the variables of closures.
        """
        layouts = Layouts()
        found, checked = set(), 0
        for source in layouts.sources:
            package = re.search(r"^namespace ([\w.]+)", source, re.M)
            code = re.sub(r"//[^\n]*", "", source)
            # The collector reads all of a value without a layout.
            kinds = [(kind, bits[start // 8:]) for kind, start, _, bits, _ in layouts.allocations(source) if kind and bits] if "rt." in source else []
            for m in re.finditer(r"(?:\bparallel\.Lazy(?:\.new|\.at)?|\.once|\bmemo)<", code):
                depth = 1
                end = next(i for i in range(m.end(), len(code)) if (depth := depth + (code[i] in "<(") - (code[i] in ">)")) == 0)
                kinds.append((code[m.end():end], ""))
            for kind, bits in kinds:
                if re.search(r"(?<![\w.])[KTV]\b", kind):  # in a generic function
                    continue
                size, gaps = layouts.gaps(kind, package[1].split(".")[-1])
                checked += 1
                if any(not bits or bits[b // 8] == "1" for b in gaps):
                    found.add(f"{kind} has no field for its bytes {sorted(gaps)} of {size}")
        self.assertGreater(checked, 280)
        self.assertEqual(sorted(found), [])

    def test_typed_allocations(self):
        """Each word with a reference is marked 1, and no other word.

        A type that the call names itself, as in size_of<T>, is taken as given.
        """
        layouts = Layouts()
        wrong, checked = [], 0
        for source in layouts.sources:
            package = re.search(r"^namespace ([\w.]+)", source, re.M)[1].split(".")[-1] if "rt." in source else ""
            for kind, start, size, bits, call in layouts.allocations(source) if re.search(r"\brt\.(?:new_)?typed\b", source) else []:
                checked += 1
                if kind is None or not bits:
                    wrong.append(f"{call}: write the layout string in the call" if kind else
                                 f"{call}: can't tell the type. Name it with std.mem.size_of<T>() or rt.new_typed<T>, or add it to PLAIN")
                    continue
                try:
                    has, _, refs = layouts.of(kind, package)
                except KeyError as e:
                    wrong.append(f"{call}: {e.args[0]}")
                    continue
                marked = {(start + r) // 8 for r in refs}
                want = "".join("1" if word in marked else "0" for word in range(-(-(start + has) // 8)))
                if size not in (None, start + has) or len(bits) != len(want):
                    wrong.append(f"{call}: {kind} needs {start + has} bytes and {len(want)} digits")
                elif missing := [w for w in range(len(want)) if want[w] > bits[w]]:
                    wrong.append(f"{call}: {kind} has references in the words {missing}, which need a 1")
                elif bits != want:
                    words = [w for w in range(len(want)) if want[w] < bits[w]]
                    wrong.append(f"{call}: the words {words} of {kind} are marked, but no field there is a known reference. If a number "
                                 "there holds a handle, keep the 1 and add the field to HANDLES. Only change it to 0 if nothing there does")
        self.assertGreater(checked, 300)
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

    def test_type_table(self):
        layouts, wrong, checked = Layouts(), [], 0
        for name, size, fields in TypeTable().structs(SYNTAX):
            if name not in layouts.structs:  # a private one, which no tree has
                continue
            real, short = layouts.offsets(name), name.split(".")[1]
            if size != layouts.of(name, "syntax")[0]:
                wrong.append(f"{name} has {layouts.of(name, 'syntax')[0]} bytes, {size} in the table")
            for field in sorted({*real, *fields}):
                known = NOT_IN_TABLE if field not in fields else ONLY_IN_TABLE if field not in real else ()
                if real.get(field) != fields.get(field) and f"{short}.{field}" not in known:
                    wrong.append(f"{name}.{field} is at {real.get(field)}, in the table at {fields.get(field)}")
            checked += 1
        self.assertGreater(checked, 80)
        self.assertEqual(wrong, [])


if __name__ == "__main__":
    unittest.main()
