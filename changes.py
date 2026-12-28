#!/usr/bin/env python3
"""Change fields in place: `p.set_Name(v)` becomes `p.update { it => it.Name = v }`.

    python3 ask.py . DB map.tsv     # Blood says which function a call means, where the name alone doesn't
    python3 changes.py map.tsv

`update` lends the record where it lies, so only the changed fields are stored. Nothing else may use the record while it is lent. So a value that
gives the record to a call comes before the block, and changes share a block only if all their values are plain.
"""
from collections import Counter, defaultdict
from pathlib import Path
import re
import sys
from blood_text import code_only, end_of, start_of
from survey import GETTER, SETTER, unclear_setters, way_of

ROOT = Path.cwd()
CONST = re.compile(r"^(?:pub |priv )?const (\w+): rt\.Field<([\w.]+), (.+)> = rt\.(?:first_field\(\)|after_field\((\w+)\))\n", re.M)
files = {path: path.read_text() for folder in ("compiler", "rt") for path in sorted((ROOT / folder).rglob("*.blood"))}
before = dict(files)
space_of = {path: (re.search(r"^namespace (\S+)", text, re.M) or [0, ""])[1].split(".")[-1] for path, text in files.items()}
consts = {(space_of[path], m[1]): m[2] for path, text in files.items() for m in CONST.finditer(text)}
structs = {}
for path, text in files.items():
    for m in re.finditer(r"^(?:pub |priv )?struct (\w+)[^{\n]*\{(.*?)\}$", text, re.M | re.S):
        structs[space_of[path], m[1]] = set(re.findall(r"(?:^\s*|[{,] ?)(?:pub |priv )?((?:r#)?\w+):(?!:)", m[2], re.M))


def field(space, name):
    """The field that a constant stands for."""
    if "." in name:
        space, name = name.rsplit(".", 1)
    record = consts[space, name].split(".")[-1]
    plain = name[len(record) + 1:]
    known = structs[space, record]
    return plain if plain in known else "r#" + plain if "r#" + plain in known else sys.exit(f"{record} has no field {plain}")


setters, by_name = {}, defaultdict(set)      # `types.FunSymPtr.set_Name` -> the field's way
for path, text in files.items():
    for m in SETTER.finditer(text):
        way = way_of(m, lambda step: field(space_of[path], step))
        setters[f"{space_of[path]}.{m[1]}.{m[2]}"] = way
        by_name[m[2]].add(way)
unclear = unclear_setters(ROOT)
HINTS = Path(__file__).parent / "hints.tsv"
hints = {tuple(row.split("\t")[:3]): row.split("\t")[3] for row in HINTS.read_text().splitlines()} if HINTS.exists() else {}
answers = {}
for row in Path(sys.argv[1]).read_text().splitlines():
    name, line, column, called, target = row.split("\t")
    answers[name, int(line), int(column)] = target


kinds = defaultdict(set)      # a field's name -> the types of the fields with that name, where they are declared
for path, text in files.items():
    for m in re.finditer(r"^(?:pub |priv )?struct \w+[^{\n]*\{(.*?)\}$", text, re.M | re.S):
        for name, kind in re.findall(r"(?:^\s*|[{,] ?)(?:pub |priv )?((?:r#)?\w+): ([\w.]+)", m[1], re.M):
            kinds[name].add((space_of[path], kind))
variants = {(space_of[path], m[1]): set(re.findall(r"^    (?:/// .*\n    )*(\w+)", m[2], re.M)) | set(re.findall(r"[{,] *(\w+)", "{" + m[2]))
            for path, text in files.items() for m in re.finditer(r"^(?:pub |priv )?enum (\w+)[^{\n]*\{(.*?)\}$", text, re.M | re.S)}


def named(path, way, value):
    """`.Some(x)` with the name of its type, which a variable needs."""
    variant = re.match(r"\.(\w+)", value)
    if not variant:
        return value
    if variant[1] in ("Some", "None"):
        return "Option" + value
    owners = {key for space, kind in kinds[way.split(".")[-1]] for key in [(space, kind) if "." not in kind else tuple(kind.rsplit(".", 1))] if variant[1] in variants.get(key, ())}
    if len(owners) != 1:
        sys.exit(f"{path}: which type is {value}? {owners}")
    space, kind = owners.pop()
    return (kind if space == space_of[path] else f"{space}.{kind}") + value


CALL = re.compile(r"\.(set_\w+)\(")
LEAVES = re.compile(r"(?<!\?)\?(?!\?)|\b(?:return|fail|break|continue)\b")
left, done = [], Counter()


def plain(code):
    """Whether a value has no calls and reads no records."""
    return not re.search(r"\w[(<]|\)\.|\.get\b|\{ *\w+ *=>", re.sub(r'\barena\.(?:Row|Table)<[^{}]*> \{\}|\barena\.text\("_*"\)|\barena\.Table\.new<[\w., <>]*>\(\)', "", code))


originals = {}


def changed(path, text, places):
    """The text with the setters at these places rewritten. It goes from right to left, so a change never moves a place that is still to come."""
    code = originals[path] = code_only(text)
    for at, way in sorted(places.items(), reverse=True):
        m = CALL.match(code, at)
        begin, end = start_of(code, at), end_of(code, m.end() - 1)
        line = code.rfind("\n", 0, at) + 1
        owner, value, value_code = text[begin:at], text[m.end():end], code[m.end():end]
        assert owner, (path, text[line:end])
        own = re.compile(rf"(?<![\w.)]){re.escape(owner)}\.get\(\)\.")
        if re.fullmatch(r"\w+", owner) and not re.search(r"\w[(<]", re.sub(r"\.get\(\)", "", value_code)):
            value = own.sub("it.", value)
        first, last = "", None
        root = re.match(r"\w+", owner)
        # `l.reports` is lent from `l` itself, unless a record comes in between.
        lent = root and re.fullmatch(r"\w+(?:\.\w+)+", owner) and re.search(rf"(?<![\w.)]){root[0]}\.\w+\(", value_code)
        # A call that gets the record may change it, or read it after LLVM moved the store.
        given = root and re.search(rf"(?<![\w.)]){root[0]}\.(?!get\(\))(?:r#)?\w+\(|[(,\[] *{root[0]}(?= *[,)\]])", value_code)
        # Blood can't build a function that calls itself from a block.
        own_name = re.findall(r"^(?:pub |priv )?fn (?:\w+\.)*(\w+)[<(]", code[:at], re.M)[-1:]
        given = given or own_name and re.search(rf"\b{own_name[0]}\(", value_code)
        if LEAVES.search(value_code) or lent or given:
            around = originals[path][originals[path].rfind("\n}\n", 0, at) + 1:originals[path].find("\n}\n", at)]
            held = "new_value" if re.search(r"(?<![\w.])value\b(?! *:)", around) else "value"
            value = named(ROOT / path, way, value)
            indent, rest = re.match(" *", text[line:])[0], text[end + 1:].split("\n", 1)[0]
            if not text[line:begin].strip() and not rest.strip():
                first, value = f"let {held} = {value}\n{indent}", held
            elif text[line:begin].endswith(("{ ", "{ => ")) and rest.startswith(" }"):
                # The block of one line gets lines of its own.
                first, value, begin, last = f"\n{indent}    let {held} = {value}\n{indent}    ", held, begin - 1, f"\n{indent}"
            elif text[line:begin].endswith("=> ") and rest.strip() in ("", ","):
                first, value, last = f"{{\n{indent}    let {held} = {value}\n{indent}    ", held, f"\n{indent}}}"
                end -= 1
            else:
                sys.exit(f"{path}: a value that leaves the function in the middle of a line: {text[line:end + 1]}")
            done["apart"] += 1
        step = re.fullmatch(rf"it\.{re.escape(way)} ([+-]) ([\w.]+)", value)
        new = f"{first}{owner}.update {{ it => it.{way} " + (f"{step[1]}= {step[2]} }}" if step else f"= {value} }}")
        if last is not None:
            new, end = new + last, end + 1        # the space before the closing bracket too
        text = text[:begin] + new + text[end + 1:]
        code = code[:begin] + code_only(new) + code[end + 1:]
        done["changes"] += 1
    return text


for path, text in files.items():
    name = path.relative_to(ROOT).as_posix()
    if ".set_" not in text or name == "rt/field.blood":
        continue
    places, lines = {}, text.split("\n")
    for m in CALL.finditer(code_only(text)):
        start, number = text.rfind("\n", 0, m.start()) + 1, text.count("\n", 0, m.start())
        if m[1] not in by_name or re.search(r"(?<![\w.])[A-Z]\w*$", text[start:m.start()]) or re.match(r"\s*(?:pub |priv )?fn ", lines[number]) and "{" not in text[start:m.start()]:
            continue
        if m[1] not in unclear:
            places[m.start()] = next(iter(by_name[m[1]]))
            continue
        target = answers.get((name, number, len(text[start:m.start() + 1].encode("utf-16-le")) // 2), "-")
        key = (name, lines[number].strip(), m[1])
        if target == "-" and key in hints:
            target = hints[key] if hints[key] == "real" else f"{hints[key]}.{m[1]}"
        if target == "-":
            # The parameter or the variable may say its type.
            owner = re.search(r"\w+$", text[start:m.start()])
            head = max((f.start() for f in re.finditer(r"^(?:pub |priv )?fn ", text[:start + 1], re.M)), default=0)
            kinds_of = set(re.findall(rf"\b{owner[0]}: ([\w.]+Ptr)\b|\blet {owner[0]} = ([\w.]+Ptr)\.new_\(", text[head:m.start()])) if owner and text[start:m.start()].rstrip().endswith(owner[0]) and not re.search(rf"[.\w]{owner[0]}$", text[start:m.start()]) else set()
            if len(kinds_of) == 1:
                kind = "".join(kinds_of.pop())
                target = f"{kind if '.' in kind else space_of[path] + '.' + kind}.{m[1]}"
        if target in setters:
            places[m.start()] = setters[target]
        elif target == "-":
            left.append((name, str(number + 1), m[1], lines[number].strip()))
    files[path] = changed(name, text, places)

# `types.ClassSymPtr.Name(c)` calls a function that only reads a field, `ClassSym_Name.read(p.h)` reads it by its place.
getters = {}
for path, text in files.items():
    for m in GETTER.finditer(text):
        way = ".".join(field(space_of[path], step) for step in [m[4], *re.findall(r"\.child\(([\w.]+)\)", m[5])])
        getters[space_of[path], m[1], m[2].removeprefix("r#")] = way
# Those that code still calls as `args.List()`, if only one function has the name.
for name in {name for _, _, name in getters}:
    declared = sum(len(re.findall(rf"\bfn (?:\w+(?:<[^>(\n]*>)?\.)+(?:r#)?{name}[(<]", text)) for text in files.values())
    ways = {way for (_, _, other), way in getters.items() if other == name}
    called = {path: [m for m in re.finditer(rf"(?<=[\w)\]])\.(?:r#)?{name}\(\)", code_only(text))] for path, text in files.items() if f"{name}()" in text}
    for path, calls in called.items():
        if calls and (len(ways) > 1 or declared != sum(other == name for _, _, other in getters)):
            continue        # if one of them is meant, blood check says so
        for m in reversed(calls):
            files[path] = files[path][:m.start()] + f".get().{min(ways)}" + files[path][m.end():]
            done["static"] += 1
DIRECT = re.compile(r"\b((?:\w+\.)?([A-Z]\w*)_\w+)\.(read|write)\((\w+)\.h(\)|, )")
STATIC = re.compile(r"(?<!\w)(?:(?<!\.)|(?<=\.\.))(?:(\w+)\.)?([A-Z]\w*Ptr)\.(?:r#)?(\w+)\(")
for path, text in files.items():
    code = code_only(text)
    for m in reversed(list(STATIC.finditer(code))):
        way = getters.get((m[1] or space_of[path], m[2], m[3]))
        if not way or re.search(r"\bfn $", code[:m.start()]):
            continue
        end = end_of(code, m.end() - 1)
        record = text[m.end():end]
        if start_of(code, end) != m.end():
            record = f"({record})"
        new = f"{record}.get().{way}"
        text, code = text[:m.start()] + new + text[end + 1:], code[:m.start()] + code_only(new) + code[end + 1:]
        done["static"] += 1
    text = GETTER.sub(lambda m: "" if (space_of[path], m[1], m[2].removeprefix("r#")) in getters else m[0], text)
    files[path] = text

# Changes of one record that follow each other share a block, if all values are plain and none reads the record.
ONE = re.compile(r"^( *)(\w+)\.update \{ it => (it\..*) \}$")
shared = 0
for path, text in files.items():
    if text == before[path]:
        continue
    out, group = [], []

    def close():
        global shared
        if len(group) == 1:
            out.append(group[0][0])
        elif group:
            m = group[0][1]
            out.append(f"{m[1]}{m[2]}.update {{ it =>")
            out.extend(f"{m[1]}    {one[1][3]}" for one in group)
            out.append(m[1] + "}")
            shared += len(group)
        group.clear()

    for line in text.split("\n"):
        m = ONE.match(line)
        if m and (";" in m[3] or code_only(m[3]).count("{") != code_only(m[3]).count("}") or ".update {" in m[3]):
            m = None
        if m and group and (m[1], m[2]) == (group[0][1][1], group[0][1][2]) and plain(code_only(re.sub(r"^it\.[\w.#]+ [+-]?= ", "", m[3]))) \
                and not re.search(rf"\b{m[2]}\b| [+-]= | = .*\bit\.", code_only(m[3])) and plain(code_only(re.sub(r"^it\.[\w.#]+ [+-]?= ", "", group[0][1][3]))):
            group.append((line, m))
            continue
        close()
        if m:
            group.append((line, m))
        else:
            out.append(line)
    close()
    files[path] = "\n".join(out)

# The setters go, and each record that had one gets `update`.
kept_names = {row[2] for row in left}
named = Counter()
for text in files.values():
    named.update((m[1], m[2]) for m in re.finditer(r"\b(\w+Ptr)\.(set_\w+)\b(?!\(\w+: )", text))
gone, updated = 0, 0
for path, text in files.items():
    changed_types = []

    def drop(m):
        global gone
        if m[2] in kept_names or named[m[1], m[2]]:
            return m[0]
        gone += 1
        changed_types.append(m[1])
        return ""
    text = SETTER.sub(drop, text)
    for pointer in dict.fromkeys(changed_types):
        record = pointer[:-3]
        whole = f"pub fn {pointer}.update(p: {pointer}, change: (mut {record}) -> ()) needs {{ arena.Memory }} {{ (rt.Ptr<{record}> {{ h: p.h }}).update(change) }}\n"
        at = re.search(rf"^(?:pub |priv )?fn {pointer}\.get\(.*\n", text, re.M)
        if not at:
            sys.exit(f"{path}: {pointer} has no `get`")
        text = text[:at.end()] + whole + text[at.end():]
        updated += 1
    files[path] = text

for path, text in files.items():
    code = code_only(text)
    for m in reversed(list(DIRECT.finditer(code))):
        name = m[1] if "." in m[1] else f"{space_of[path]}.{m[1]}"
        record = consts.get(tuple(name.split(".")))
        head = code[max(code.rfind("\n" + word, 0, m.start()) for word in ("fn ", "pub fn ", "priv fn ")):m.start()]
        # Only for a variable that the function takes as a record's handle.
        if not record or not re.search(rf"\b{m[4]}: (?:\w+\.)?{record.split('.')[-1]}Ptr\b", head.split("\n", 2)[1]):
            continue
        way, end = field(space_of[path], m[1]), end_of(code, m.end(3))
        new = f"{m[4]}.get().{way}" if m[3] == "read" else f"{m[4]}.update {{ it => it.{way} = {text[m.end():end]} }}"
        text, code = text[:m.start()] + new + text[end + 1:], code[:m.start()] + code_only(new) + code[end + 1:]
        done["direct"] += 1
    files[path] = text

# Constants after the last one that somebody uses go. The others say where the later ones are.
uses = Counter(word for text in files.values() for word in re.findall(r"\b\w+_\w+\b", text))
total = 0
for path, text in files.items():
    lost = set()
    for m in reversed(list(CONST.finditer(text))):
        if uses[m[1]] == 1:
            uses[m[1]] -= 1
            uses[m[4]] -= 1
            lost.add(m[1])
    files[path] = CONST.sub(lambda m: "" if m[1] in lost else m[0], text)
    total += len(lost)

for path, text in files.items():
    if text != before[path]:
        path.write_text(text)
print(f"{done['changes']} changes, {done['static']} reads by a type's function, {done['direct']} by a constant, {shared} of them in shared blocks, {done['apart']} values before their block, {gone} of {len(setters)} setters and {total} of {len(consts)} constants gone, "
      f"{updated} records with `update`, {len(left)} calls unknown")
if "--left" in sys.argv:
    Path(sys.argv[sys.argv.index("--left") + 1]).write_text("".join("\t".join(row) + "\n" for row in left))
