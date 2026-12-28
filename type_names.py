#!/usr/bin/env python3
"""type_names.py: names the one-letter fields of types.Type and makes an enum of its kinds, in the checkout that it runs in.

    t.K == types.Class && !t.N        t.kind == .Class && !t.is_nullable
    f.Ret_K() != types.Unit           f.Ret_kind() != .Unit
    match t.K { types.Int => .. }     match t.kind { .Int => .. }

`.P` and `.X` are a node's too. They are a type's if their value is a condition, or if the declaration of the variable says so.
It prints NOT FOUND for an edit by hand whose place is gone.
"""
from collections import Counter
from pathlib import Path
import re

FIELDS = {"K": "kind", "N": "is_nullable", "P": "is_platform", "D": "is_not_null", "E": "has_receiver", "X": "contexts", "B": "is_boxed",
          "M": "markers", "F": "may_be_mutable", "Q": "is_mutable", "C": "class", "A": "args"}
KINDS = ["Invalid", "Unit", "Nothing", "Null", "Bool", "Int", "Long", "Double", "Char", "Float", "Byte", "Short", "String", "Any", "Class", "Range",
         "TypeParam", "TypeVar"]
KIND = rf"types\.({'|'.join(KINDS)})\b"
# Records of a type's letters in other packages: K of @Metadata.
OTHER = ("compiler/classfile/", "compiler/kmeta/", "compiler/syntax/types.blood", "compiler/gen/", "compiler/metadump/", "compiler/psi/")
done = Counter()


def blank(text):
    """`text` with spaces for what is in strings and comments, so that places stay the same. Code in `${..}` stays."""
    out, i, stack = list(text), 0, []
    while i < len(text):
        c = text[i]
        inside = stack and stack[-1] == '"'
        if inside:
            if c == "\\":
                out[i] = " "
                if text[i + 1] != "\n":
                    out[i + 1] = " "
                i += 1
            elif text.startswith("${", i):
                stack.append("{")
                out[i] = " "
                i += 1
            elif c == '"':
                stack.pop()
            elif c != "\n":
                out[i] = " "
        elif c == '"':
            stack.append('"')
        elif c == "'" and (m := re.compile(r"'(\\.[^']*|[^'\\])'").match(text, i)):
            out[i + 1:m.end() - 1] = " " * (m.end() - i - 2)
            i = m.end() - 1
        elif text.startswith("//", i):
            end = text.find("\n", i)
            end = len(text) if end < 0 else end
            out[i:end] = " " * (end - i)
            i = end - 1
        elif stack and c == "{":
            stack.append("{")
        elif stack and c == "}":
            stack.pop()
        i += 1
    return "".join(out)


def opening(code, i):
    """The place where the expression that ends before `i` starts: names, calls, indices and `?`."""
    while i > 0:
        c = code[i - 1]
        if c in ")]":
            depth = 0
            while True:
                i -= 1
                depth += (code[i] in ")]}") - (code[i] in "([{")
                if depth == 0:
                    break
        elif c.isalnum() or c in "_.#?":
            i -= 1
        else:
            break
    return i


def closing(code, i):
    """The place after the bracket that closes the one at `i`."""
    depth = 0
    while True:
        depth += (code[i] in "([{") - (code[i] in ")]}")
        i += 1
        if depth == 0:
            return i


def is_flag(code, start, end):
    """Whether the value from `start` to `end` is used as a condition. None if that can't be seen."""
    before, after = code[:start].rstrip(" ")[-6:], code[end:end + 40].lstrip(" ")
    if before.endswith(("!", "&&", "||")) or re.search(r"\b(if|while)$", before) or after.startswith(("&&", "||", "== ", "!= ", "{")) or re.match(r"= (true|false)\b", after):
        return True
    return False if after[:1] == "." else None


def declared(code, start, name):
    """What the last declaration of `name` before `start` in its function says: the text of its type or of its value."""
    top = max(code.rfind("\nfn ", 0, start), code.rfind("\npub fn ", 0, start), code.rfind("\npriv fn ", 0, start), code.rfind("\ntest ", 0, start), 0)
    text, found = code[top:start], ""
    for m in re.finditer(rf"(?<![\w.]){re.escape(name)}: ([\w.<>]+)|\blet {re.escape(name)}(?:: ([\w.<>]+))? = ([^\n]*)", text):
        found = m.group(1) or m.group(2) or m.group(3) or ""
    return found


def belongs(code, start, dot, letter):
    """Whether the `.P` or `.X` at `dot` is a type's. None if unsure."""
    receiver, end = code[start:dot], dot + 1 + len(letter)
    if code[end] == ".":
        return False
    if code[end:end + 6] in (" != 0 ", " == 0 "):
        return True
    if letter == "X" and "types" not in code[max(0, start - 9):start]:
        return re.match(r"types\.Type(?!Param|Arg)", declared(code, start, receiver)) is not None
    if re.match(r" = (?!=)", code[end:end + 4]) or receiver == "part":
        return True
    if letter == "P" and is_flag(code, start, end):
        return True
    if re.search(r"(\.T|\.Type\(\)|\.Ret\(\)|\.Recv\(\)|\.get_\(\)|\.Nullable\(\)|\.NonNull\(\))$", receiver):
        return True
    if re.fullmatch(r"[\w#]+", receiver):
        said = declared(code, start, receiver)
        if re.match(r"types\.Type$|Type$|types\.Type \{", said) or re.search(r"\.(Type|Ret|Recv|T|get_|Nullable|NonNull|Platform|Flex|This|T)\(\)$|\.T$|_types?\b.*\)$", said):
            return True
        if re.match(r"syntax\.", said) or re.search(r"\.(at|get)\([^()]*\)$|\.last\(\)$", said):
            return False
    return is_flag(code, start, end) or False


def rewrite(path, text):
    code, edits = blank(text), []
    ours = path.startswith("compiler/types/")
    other = path.startswith(OTHER)

    # A field that is read or set, in a comment too: the comments say `t.N` and `types.Type.Q`.
    for m in re.finditer(r"\.([KNPDEXBMFQCA])\b(?!\()", code):
        letter, start = m.group(1), opening(code, m.start())
        receiver = code[start:m.start()]
        if not receiver or receiver in ("rt", "syntax", "types") or receiver[0].isupper() and "(" not in receiver and not receiver.startswith("Type"):
            continue
        if letter in "PX":
            if path.startswith("compiler/syntax/") or not ours and not belongs(code, start, m.start(), letter):
                continue
        elif other:
            continue
        edits.append((m.start(1), m.end(1), FIELDS[letter]))

    # A type that is written out.
    for m in re.finditer(r"\btypes\.Type \{(?=[^\n]*?[KNPDEXBMFQCA.])" + (r"|(?<![\w.])Type \{" if ours else ""), code):
        if re.search(r"(struct|impl|for|->) $", code[max(0, m.start() - 8):m.start()]):
            continue
        end, depth = closing(code, m.end() - 1), 0
        for i in range(m.end(), end - 1):
            depth += (code[i] in "([{") - (code[i] in ")]}")
            if depth == 0 and (f := re.compile(r"([KNPDEXBMFQCA])(?=: )").match(code, i)) and code[i - 1] in " {\n":
                edits.append((f.start(1), f.end(1), FIELDS[f.group(1)]))

    # An accessor of one letter of a type that a record holds, and its field.
    for m in re.finditer(r"\b(?!KotlinMeta_|Header_)(\w+_)([KNPDEXBMFQCA])\b", code):
        if m.group(2) not in "PX" or m.group(1) in ("Ret_", "T_", "Recv_", "ret_", "want_") or m.group(1) == "Type_" and (m.group(2) == "P" or ours):
            if m.group(1) != "set_":
                edits.append((m.start(2), m.end(2), FIELDS[m.group(2)]))
    # A letter of a type behind a handle.
    for m in re.finditer(r"\.(set_)?([KNPDFCA])\(", code):
        start = opening(code, m.start())
        if not other and (m.group(2) != "P" or "types.TypePtr" in declared(code, start, code[start:m.start()])) and "Meta" not in code[start:m.start()]:
            edits.append((m.start(2), m.end(2), FIELDS[m.group(2)]))

    for start, end, name in sorted(set(edits), reverse=True):
        text = text[:start] + name + text[end:]
        done[name] += 1
    return kinds(path, text) if not path.startswith("compiler/gen/") else text


def kinds(path, text):
    """Kinds as an enum's variants."""
    code, edits = blank(text), []
    # After a comparison, or in a type that is written out.
    for m in re.finditer(rf"(?:\b|_)kind(?:\(\))? (?:==|!=) {KIND}|\bkind: {KIND}", code):
        name = m.group(1) or m.group(2)
        edits.append((m.end() - len(name) - 6, m.end() - len(name) - 1))
    for m in re.finditer(rf"(?:\b|_)kind(?:\(\))? is {KIND}(?: \| {KIND})*", code):
        edits += [(k.start(), k.start() + 5) for k in re.compile(KIND).finditer(code, m.start(), m.end())]
    # The arms of a match on a kind.
    for m in re.finditer(r"\bmatch [^\n{]*(?:\b|_)kind(?:\(\))? \{", code):
        i, end, depth = m.end(), closing(code, m.end() - 1) - 1, 0
        while i < end:
            if depth == 0 and (k := re.compile(KIND).match(code, i)) and re.match(r"[^\n{]*?(=>|\n\s*\|)", code[k.end():]) and "=>" not in code[code.rfind("\n", 0, i):i]:
                edits.append((k.start(), k.start() + 5))
                i = k.end()
                continue
            depth += (code[i] in "([{") - (code[i] in ")]}")
            i += 1
    for start, end in sorted(set(edits), reverse=True):
        assert text[start:end] == "types", text[start - 20:end + 20]
        text = text[:start] + text[end:]
        done["variant"] += 1
    return re.sub(rf"(?<![\w.]){KIND}", r"types.Kind.\1", text) if not path.endswith("types/const.blood") else text


PRIMITIVE = ".Bool | .Int | .Long | .Double | .Char | .Float | .Byte | .Short"
ENUM = """/// What a type is. A type parameter's or variable's symbol and an intersection's are in the type's class.
@derive(Copy, Eq, Hash, std.Enum)
@repr(u8)
pub enum Kind {
    /// The type of wrong code. Its other fields tell why it has none.
    Invalid
    Unit
    Nothing
    /// The type of `null`.
    Null
    Bool
    Int
    Long
    Double
    Char
    Float
    Byte
    Short
    String
    Any
    Class
    Range
    TypeParam
    TypeVar
}

"""
BY_HAND = [
    ("compiler/types/kinds.blood", "/// The descriptor of a primitive type, the class", ENUM + "/// The descriptor of a primitive type, the class"),
    ("compiler/types/kinds.blood", "PrimOf(k: u8)", "PrimOf(k: types.Kind)"),
    ("compiler/types/kinds.blood", "IsPrimitiveKind(k: u8) -> bool { types.Kind.Bool <= k && k <= types.Kind.Short }",
     f"IsPrimitiveKind(k: types.Kind) -> bool {{ k is {PRIMITIVE} }}"),
    ("compiler/types/kinds.blood", "DescKind(d: u8) -> u8", "DescKind(d: u8) -> types.Kind"),
    ("compiler/types/kinds.blood", "BoxKind(name: rt.Str) -> u8", "BoxKind(name: rt.Str) -> types.Kind"),
    ("compiler/types/kinds.blood", "IDKind(id: rt.Str) -> u8", "IDKind(id: rt.Str) -> types.Kind"),
    ("compiler/types/kinds.blood", "Kind_ClassID(k: u8)", "Kind_ClassID(k: types.Kind)"),
    ("compiler/types/kinds.blood", "Kind_Name(k: u8)", "Kind_Name(k: types.Kind)"),
    ("compiler/types/types.blood", "impl rt.Key for Type {", """impl rt.Key for Kind {
    @inline(always) fn parts(_k: Self) -> u64 { 1 }
    @inline(always) fn part(k: Self, _i: u64) -> rt.Part { rt.Part.of_bits(k.index()) }
}
impl rt.Key for Type {"""),
    ("compiler/types/const.blood", "pub const primArrays: rt.Ptr<arena.Table<u8, types.ClassSymPtr>> = rt.Ptr<arena.Table<u8, types.ClassSymPtr>>",
     "pub const primArrays: rt.Ptr<arena.Table<types.Kind, types.ClassSymPtr>> = rt.Ptr<arena.Table<types.Kind, types.ClassSymPtr>>"),
    ("compiler/process/variables.blood", "PRIMITIVE_ARRAYS: rt.Variable<arena.Table<u8,", "PRIMITIVE_ARRAYS: rt.Variable<arena.Table<types.Kind,"),
    ("compiler/types/array.blood", "arena.Table.new<u8, types.ClassSymPtr>()", "arena.Table.new<types.Kind, types.ClassSymPtr>()"),
    ("compiler/check/infertypes.blood", "[(u8, infer.ClassId); 12]", "[(types.Kind, infer.ClassId); 12]"),
    ("compiler/check/infertypes.blood", "t.kind.to_u64()", "t.kind.index()"),
    ("compiler/check/binary.blood", "arena.Table.with_room<u8, rt.Str>(3)\nt1_.set(types.Kind.Int,", "arena.Table.with_room<types.Kind, rt.Str>(3)\nt1_.set(types.Kind.Int,"),
    ("compiler/check/lambda.blood", "pub fn nestedRecv(params: rt.Slice<types.Type>, k: u8)", "pub fn nestedRecv(params: rt.Slice<types.Type>, k: types.Kind)"),
    ("compiler/check/lambda.blood", "rt.Ptr.new<(u8, types.TypeParamSymPtr)>((k, r))", "rt.Ptr.new<(types.Kind, types.TypeParamSymPtr)>((k, r))"),
    ("compiler/check/lambda.blood", "let (k, r) = (rt.Ptr<(u8, types.TypeParamSymPtr)> { h: env }).get()", "let (k, r) = (rt.Ptr<(types.Kind, types.TypeParamSymPtr)> { h: env }).get()"),
    ("compiler/check/lambda.blood", "(w.kind >= types.Kind.Bool && w.kind <= types.Kind.String)", "(w.kind == .String || types.IsPrimitiveKind(w.kind))"),
    ("compiler/check/inline_declarations.blood", "t.kind == .Unit || t.kind >= types.Kind.Bool && t.kind <= types.Kind.Any", "t.kind is .Unit | .String | .Any || types.IsPrimitiveKind(t.kind)"),
    ("compiler/check/stability.blood", "bound.kind >= types.Kind.Bool && bound.kind <= types.Kind.String", "bound.kind == .String || types.IsPrimitiveKind(bound.kind)"),
    ("compiler/check/java.blood", "(types.Type.Q)", "(types.Type.is_mutable)"),
    ("compiler/check/subtype.blood", "(see types.Type.F)", "(see types.Type.may_be_mutable)"),
    ("compiler/check/subtype.blood", "(types.Type.Q)", "(types.Type.is_mutable)"),
    ("compiler/check/operator.blood", "rt.load<u8>(c.argTypes(probe).addr(0)) == types.Kind.Nothing", "c.argTypes(probe).at(0).kind == .Nothing"),
    ("compiler/check/typecheck.blood", "pub fn javaMappedKind(name: rt.Str) -> u8", "pub fn javaMappedKind(name: rt.Str) -> types.Kind"),
    ("compiler/check/metro_types.blood", "    kind: u8\n", "    kind: types.Kind\n"),
    ("compiler/check/metro_types.blood", ".Basic { number: t.kind }", ".Basic { number: t.kind.index().to_u8() }"),
    ("compiler/check/warn_atomic.blood", "better_for(class: AtomicClass, kind: u8)", "better_for(class: AtomicClass, kind: types.Kind)"),
    ("compiler/check/serial_types.blood", "serial_primitive(kind: u8)", "serial_primitive(kind: types.Kind)"),
    ("compiler/codegen/expr.blood", "pub fn boxClass(k: u8)", "pub fn boxClass(k: types.Kind)"),
    ("compiler/codegen/signature.blood", "collection_role(name: [u8], result: u8,", "collection_role(name: [u8], result: types.Kind,"),
]


def record(path, text):
    """The record itself, and the numbers of the kinds."""
    if path == "compiler/types/types.blood":
        top, rest = text.split("pub const Type_", 1) if "pub const Type_" in text else (text, "")
        for letter, name in FIELDS.items():
            top = re.sub(rf"(?m)^    {letter}: ", f"    {name}: ", top)
        text = top.replace("    kind: u8 = 0,", "    kind: types.Kind = .Invalid,") + ("pub const Type_" + rest if rest else "")
        text = text.replace("rt.Field<types.Type, u8> = rt.first_field()", "rt.Field<types.Type, types.Kind> = rt.first_field()")
        text = re.sub(r"(pub fn TypePtr\.(?:set_)?)([KNPDFCA])\(", lambda m: m.group(1) + FIELDS[m.group(2)] + "(", text)
        text = text.replace("fn TypePtr.kind(p: TypePtr) -> u8", "fn TypePtr.kind(p: TypePtr) -> types.Kind")
    if path == "compiler/types/const.blood":
        text = re.sub(rf"(?m)^pub const ({'|'.join(KINDS)}): u8 = \d+\n", "", text)
        text = re.sub(rf"(?<![\w.]){KIND}", r"types.Kind.\1", text)
    # An accessor of a kind that a record holds.
    return re.sub(r"(fn \w+Ptr\.\w*kind\(p: \w+\) -> )u8( needs \{ [\w. ]+ \} \{ \w+\.(?:embedded|child)\()", r"\1types.Kind\2", text)


def main():
    for file in sorted(p for root in ("compiler", "tests") for p in Path(root).rglob("*.blood")):
        text = file.read_text()
        if file.name == "text.blood" and file.parent.name == "gen":
            continue
        new = record(str(file), rewrite(str(file), text))
        if new != text:
            file.write_text(new)
    for path, old, new in BY_HAND:
        text = Path(path).read_text()
        if text.count(old) != 1:
            print(f"NOT FOUND: {path}: {old.splitlines()[0][:140]}")
        Path(path).write_text(text.replace(old, new))
    print(dict(done))


main()
