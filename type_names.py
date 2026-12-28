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
# The numbers that become enums, with the names of their variants.
ENUMS = {name: ("Kind", name) for name in KINDS}
ENUMS |= {"Inv": ("Variance", "Invariant"), "Out": ("Variance", "Out"), "In": ("Variance", "In"), "Star": ("Variance", "Star")}
ENUMS |= {name: ("VariableKind", name) for name in ("Local", "Param", "Global", "Prop", "Static", "BackingField")}
BUILTINS = """Println Print StrLength StrIsEmpty StrUppercase StrLowercase StrSubstring ToInt ToLong ToDouble ToChar ToFloat ToByte ToShort ToString StrGet
StrToCharArray StrPlus NewString CharCode CharMethod NewInstance MapSet EntryKey EntryValue Bitwise OperatorFun IsInitialized RefName Require Check ErrorCall
Todo RequireNotNull CheckNotNull ArrayGet ArraySet ArraySize ArrayClone ArrayNew ArrayInit ArrayLiteral ToTypedArray EnumValues EnumValueOf TypeOf ThenToString
SuspendIntrinsic ComposeKey UnsafeCoerce EnumEntries""".split()
ENUMS |= {"NotBuiltin": ("Builtin", "None"), **{name: ("Builtin", name) for name in BUILTINS}}
NUMBER = rf"(?<![\w.])types\.({'|'.join(ENUMS)})\b"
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
            elif text.startswith("$$", i):
                out[i:i + 2] = "  "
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
    # Only the number of context parameters is counted or compared, and a node's position is where the lowering is.
    if letter == "X" and re.match(r" [<>]=? |\.to_[iu]\d+\(", code[end:end + 9]):
        return True
    if code.startswith(" = l.position(", end):
        return False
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
        if re.match(r"types\.Type$|Type$|types\.Type \{|type_of\(", said) or re.search(r"\.(Type|Ret|Recv|T|get_|Nullable|NonNull|Platform|Flex|This|T)\(\)$|\.T$|_types?\b.*\)$", said):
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
    # An argument's variance.
    for m in re.finditer(r"\.(V)\b|\bArg \{ (V)(?=: )|\bArg \{ T: [^{}\n]*, (V)(?=: )|(?<=\bArg_)(V)\b|(?<=\bcapt_)(V)\b", code):
        if not other or path.startswith("compiler/syntax/"):
            place = next(m.span(n) for n in range(1, 6) if m.group(n))
            edits.append((*place, "variance"))
    # A letter of a type behind a handle.
    for m in re.finditer(r"\.(set_)?([KNPDFCA])\(", code):
        start = opening(code, m.start())
        if not other and (m.group(2) != "P" or declared(code, start, code[start:m.start()]).startswith("types.TypePtr")) and not re.search(r"Meta|\.Kotlin\(\)$", code[start:m.start()]):
            edits.append((m.start(2), m.end(2), FIELDS[m.group(2)]))

    for start, end, name in sorted(set(edits), reverse=True):
        text = text[:start] + name + text[end:]
        done[name] += 1
    # A comment that names one: `types.Type.Q`.
    text = re.sub(r"\btypes\.Type\.([KNPDEXBMFQCA])\b(?!\()", lambda m: f"types.Type.{FIELDS[m.group(1)]}", text)
    return text if path.startswith("compiler/gen/") else variants(path, text) if path != "compiler/types/const.blood" else text


def variants(path, text):
    """The numbers of a group as variants of its enum: `.Class` where the compiler knows the enum, or else `types.Kind.Class`."""
    code, edits = blank(text), []
    for m in re.finditer(NUMBER, code):
        enum, variant = ENUMS[m.group(1)]
        before, after = code[max(0, m.start() - 300):m.start()], code[m.end():m.end() + 400]
        known = (re.search(r"(==|!=| is|\{ is) $|[\w)] is ([\w.]+ \| )+$", before)
                 or re.search(r"[{,(\s]\w+: $", before) and not re.search(r"\blet \w+: $", before)
                 or re.match(rf"(\s*\|\s*{NUMBER})*( if [^\n]*?)?\s*=>", after) and not re.search(r"=> $", before))
        edits.append((m.start(), m.end(), "." + variant if known else f"types.{enum}.{variant}"))
    for start, end, name in reversed(edits):
        text = text[:start] + name + text[end:]
        done["variant"] += 1
    text = re.sub(r"(\.Builtin\(\)) (==|!=) 0\b", r"\1 \2 .None", text)
    return re.sub(r"\b([\w.#]+\.kind) == \.Invalid \|\| \1 == 0\b", r"\1 == .Invalid", text)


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
ENUMS_OF_SYMBOLS = """
/// How an argument or a type parameter varies.
@derive(Copy, Eq, Hash, std.Enum)
@repr(u8)
pub enum Variance {
    Invariant
    Out
    In
    /// The argument `*`, which has no type.
    Star
}

/// What declares a variable.
@derive(Copy, Eq, Hash, std.Enum)
@repr(u8)
pub enum VariableKind {
    /// In the body of a function.
    Local
    Param
    /// A property of a file.
    Global
    /// One of a class.
    Prop
    /// One of an object or a Java class, in a static field.
    Static
    /// `field` in an accessor.
    BackingField
}
"""
BUILTIN = f"""/// The functions and properties that kc compiles itself, without a call or with one of another method.
namespace types

@derive(Copy, Eq, Hash, std.Enum)
@repr(u8)
pub enum Builtin {{
    /// Any other.
    None
{"".join(f"    {name}{chr(10)}" for name in BUILTINS)}}}
"""
BY_HAND = [
    ("compiler/check/callexpr.blood", "priv fn assertion(name: rt.Str) -> Option<u8>", "priv fn assertion(name: rt.Str) -> Option<types.Builtin>"),
    ("compiler/check/arrayfuns.blood", "name: str, builtin: u8,", "name: str, builtin: types.Builtin,"),
    ("compiler/check/builtinmember.blood", "conversion(name: rt.Str) -> Option<(u8,", "conversion(name: rt.Str) -> Option<(types.Builtin,"),
    ("compiler/check/builtinmember.blood", "struct BuiltIn { builtin: u8,", "struct BuiltIn { builtin: types.Builtin,"),
    ("compiler/check/inline_functions.blood", "    Builtin(u8)\n", "    Builtin(types.Builtin)\n"),
    ("compiler/check/inline_functions.blood", "f.set_Builtin(0)", "f.set_Builtin(.None)"),
    ("compiler/check/builtinmember.blood", "is_deprecated_conversion(typ: types.Type, builtin: u8)", "is_deprecated_conversion(typ: types.Type, builtin: types.Builtin)"),
    ("compiler/types/types.blood", "\n@repr(C)\n@derive(Copy)\npub struct Arg {", ENUMS_OF_SYMBOLS + "\n@repr(C)\n@derive(Copy)\npub struct Arg {"),
    ("compiler/types/types.blood", "impl rt.Key for Type {", """impl rt.Key for Variance {
    @inline(always) fn parts(_k: Self) -> u64 { 1 }
    @inline(always) fn part(k: Self, _i: u64) -> rt.Part { rt.Part.of_bits(k.index()) }
}
impl rt.Key for Type {"""),
    ("compiler/types/arguments.blood", "pub fn declaredVar(c: types.ClassSymPtr, i: i64) -> u8", "pub fn declaredVar(c: types.ClassSymPtr, i: i64) -> types.Variance"),
    ("compiler/check/call.blood", "rt.load<u8>(types.ArgsPtr.List(a.args).addr(i)) != .Invariant", "types.ArgsPtr.Get(a.args, i).variance != .Invariant"),
    ("compiler/check/kotlintype.blood", "fn variance(wire: i32) -> u8", "fn variance(wire: i32) -> types.Variance"),
    ("compiler/check/kotlinpackage.blood", "f: types.FunSymPtr) -> Option<u8>", "f: types.FunSymPtr) -> Option<types.Builtin>"),
    ("compiler/check/lambda.blood", "nestedRecv_f1(k: u8,", "nestedRecv_f1(k: types.Kind,"),
    ("compiler/check/lambda.blood", "nestedRecv_f2(k: u8,", "nestedRecv_f2(k: types.Kind,"),
    # A `match` that names all variants needs no other arm.
    ("compiler/check/typecheck.blood", "c.u().ext().javaSource(v.Owner())\n        }\n        _ => {}\n    }\n    return false\n}", "c.u().ext().javaSource(v.Owner())\n        }\n    }\n}"),
    ("compiler/check/warn_java.blood", "captured_name(given.argument)) }\n        _ => {}\n", "captured_name(given.argument)) }\n"),
    ("compiler/check/warn_javaflow.blood", ".Unsaid } }\n                _ => false\n", ".Unsaid } }\n"),
    ("compiler/codegen/expr.blood", "g.getProp(g.thisClass(), sym)\n                }\n            }\n            _ => {}\n", "g.getProp(g.thisClass(), sym)\n                }\n            }\n"),
    # A text that only stands for the type, and records that know nothing of `types`.
    ("compiler/check/context_parameters.blood", "$text${a.Variance()}$", "$text${a.Variance().index()}$"),
    ("compiler/check/described_annotations.blood", "\"${a.Variance()} $", "\"${a.Variance().index()} $"),
    ("compiler/check/operatorof.blood", "$text${a.Variance().to_u64()} $", "$text${a.Variance().index()} $"),
    ("compiler/check/bounds.blood", "checks.NamedBound { kind: t.kind,", "checks.NamedBound { kind: t.kind.index().to_u8(),"),
    ("compiler/check/types.blood", "    k: u8 = 0,\n    pad0_: [u8; 3] = [0; 3],\n    c: types.ClassSymPtr", "    k: types.Kind = .Invalid,\n    pad0_: [u8; 3] = [0; 3],\n    c: types.ClassSymPtr"),
    ("compiler/check/collectionliteral.blood", "let t5_ = 0u8\n", "let t5_ = types.Builtin.None\n"),
    ("compiler/check/call.blood", "    let t4_ = pt.X\n    plain.has_receiver = t3_\n    plain.X = t4_\n", "    let t4_ = pt.contexts\n    plain.has_receiver = t3_\n    plain.contexts = t4_\n"),
    ("compiler/codegen/arrays.blood", "array_member_type(member: u8,", "array_member_type(member: types.Builtin,"),
    ("compiler/check/supertype_search.blood", "is_boxed_as_class(kind: u8)", "is_boxed_as_class(kind: types.Kind)"),
    ("compiler/check/variance.blood", "declared_variance(variance: u8)", "declared_variance(variance: types.Variance)"),
    ("compiler/codegen/metadata_types.blood", "projection(variance: u8)", "projection(variance: types.Variance)"),
    ("compiler/codegen/metadata_types.blood", "== .Star { types.Variance.Star } else { 0 }", "== .Star { .Star } else { .Invariant }"),
    ("compiler/check/invisible_members.blood", "name: rt.Str, kind: u8)", "name: rt.Str, kind: types.VariableKind)"),
    ("compiler/codegen/signature_writer.blood", "wildcards: Wildcards, forced: bool) -> u8", "wildcards: Wildcards, forced: bool) -> types.Variance"),
    ("compiler/lower/types.blood", "    first: u8 = types.Variance.Invariant", "    first: types.Variance = .Invariant"),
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
    ("compiler/check/lambda.blood", "(w.kind >= types.Kind.Bool && w.kind <= types.Kind.String)", "(w.kind == .String || types.IsPrimitiveKind(w.kind))"),
    ("compiler/check/inline_declarations.blood", "t.kind == .Unit || t.kind >= types.Kind.Bool && t.kind <= types.Kind.Any", "t.kind is .Unit | .String | .Any || types.IsPrimitiveKind(t.kind)"),
    ("compiler/check/stability.blood", "bound.kind >= types.Kind.Bool && bound.kind <= types.Kind.String", "bound.kind == .String || types.IsPrimitiveKind(bound.kind)"),
    ("compiler/check/operator.blood", "rt.load<u8>(c.argTypes(probe).addr(0)) == .Nothing", "c.argTypes(probe).at(0).kind == .Nothing"),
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
        text = variants("", re.sub(rf"(?m)^pub const ({'|'.join(ENUMS)}): u8 = \d+\n", "", text))
    if path == "compiler/types/types.blood":
        text = text.replace("    V: u8 = 0,", "    variance: types.Variance = .Invariant,").replace("    Var: u8 = 0,", "    Var: types.Variance = .Invariant,")
        text = text.replace("rt.Field<types.Arg, u8> = rt.first_field()", "rt.Field<types.Arg, types.Variance> = rt.first_field()")
        text = text.replace("rt.Field<types.TypeParamSym, u8> = rt.after_field(TypeParamSym_Name)", "rt.Field<types.TypeParamSym, types.Variance> = rt.after_field(TypeParamSym_Name)")
        text = text.replace("    Kind: u8 = 0,", "    Kind: types.VariableKind = .Local,").replace("VarSym_Kind: rt.Field<types.VarSym, u8>", "VarSym_Kind: rt.Field<types.VarSym, types.VariableKind>")
        text = re.sub(r"(VarSymPtr\.(?:set_)?Kind\(p: VarSymPtr(?:, v: |\) -> ))u8", r"\1types.VariableKind", text)
    if path in ("compiler/types/types.blood", "compiler/syntax/types.blood", "compiler/check/types.blood"):
        text = re.sub(r"(Ptr\.(?:capt_variance|variance|Variance|Var|set_Variance|set_Var)\(p: \w+(?:, v: |\) -> ))u8", r"\1types.Variance", text)
        text = text.replace("    Variance: u8 = 0,", "    Variance: types.Variance = .Invariant,")
        text = re.sub(r"(const Type(?:Param|Arg)_Variance: rt\.Field<[\w.]+, )u8>", r"\1types.Variance>", text)
    if path.startswith("compiler/types/") or path in ("compiler/codegen/signature_writer.blood", "compiler/check/alias.blood", "compiler/check/infer.blood", "compiler/check/subtyping.blood"):
        text = re.sub(r"(?m)^((?:pub |priv )?fn (?:variance_of\(v|Variance_String\(v|[^\n]*?\b(?:variance|side|declared|pos)): )u8", r"\1types.Variance", text)
        text = re.sub(r"(?m)^((?:pub |priv )?fn [^\n]*?\b(?:variance|side): )u8", r"\1types.Variance", text)
    if path in ("compiler/types/types.blood", "compiler/syntax/types.blood", "compiler/check/types.blood"):
        text = re.sub(r"(?m)^    (Builtin|builtin): u8 = 0,", r"    \1: types.Builtin = .None,", text)
        text = re.sub(r"(const \w+_Builtin: rt\.Field<[\w.]+, )u8>", r"\1types.Builtin>", text)
        text = re.sub(r"(Ptr\.(?:set_)?Builtin\(p: \w+(?:, v: |\) -> ))u8", r"\1types.Builtin", text)
    if path == "compiler/check/types.blood":
        text = text.replace("pub struct Sig {\n    b: u8 = 0,", "pub struct Sig {\n    b: types.Builtin = .None,").replace("Sig_b: rt.Field<check.Sig, u8>", "Sig_b: rt.Field<check.Sig, types.Builtin>")
        text = text.replace("fn SigPtr.b(p: SigPtr) -> u8", "fn SigPtr.b(p: SigPtr) -> types.Builtin")
    text = re.sub(r"(?m)^((?:pub |priv )?fn (?:assertion_kind|CheckerPtr\.assertCall|isArrayFactory|needs_value)\([^\n]*?\bbuiltin: )u8", r"\1types.Builtin", text)
    # An accessor of a kind that a record holds.
    return re.sub(r"(fn \w+Ptr\.\w*kind\(p: \w+\) -> )u8( needs \{ [\w. ]+ \} \{ \w+\.(?:embedded|child)\()", r"\1types.Kind\2", text)


def after_the_lists_and_texts(text):
    """As it is once the scripts for lists and texts have run."""
    return text.replace("rt.Slice<", "arena.Row<").replace("rt.Str", "arena.Bytes")


def main():
    if Path("compiler/types/builtin.blood").exists():
        raise SystemExit("this checkout has the names already")
    for file in sorted(p for root in ("compiler", "tests") for p in Path(root).rglob("*.blood")):
        text = file.read_text()
        if file.name == "text.blood" and file.parent.name == "gen":
            continue
        new = record(str(file), rewrite(str(file), text))
        if new != text:
            file.write_text(new)
    Path("compiler/types/builtin.blood").write_text(BUILTIN)
    for path, old, new in BY_HAND:
        text = Path(path).read_text() if Path(path).exists() else ""
        if text.count(old) != 1:
            old, new = (after_the_lists_and_texts(t) for t in (old, new))
        if text.count(old) != 1:
            print(f"NOT FOUND: {path}: {old.splitlines()[0][:140]}")
        else:
            Path(path).write_text(text.replace(old, new))
    print(dict(done))


main()
