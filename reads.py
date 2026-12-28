#!/usr/bin/env python3
"""Read fields through the whole record: `p.Name()` becomes `p.get().Name`.

    python3 ask.py . DB map.tsv     # Blood says which function each call means
    python3 reads.py map.tsv

A getter only loads one field at its offset. LLVM makes the same single load of `p.get().Name`. See records.md.
"""
from collections import Counter, defaultdict
from pathlib import Path
import re
import sys
from survey import GETTER

ROOT = Path.cwd()
CONST = re.compile(r"^(?:pub |priv )?const (\w+): rt\.Field<([\w.]+), (.+)> = rt\.(?:first_field\(\)|after_field\((\w+)\))\n", re.M)
LEAD = r"^((?:(?:///|@).*\n)*)"       # the comment and the attributes above a getter, which go with it
WHOLE = re.compile(r"\bget_\(")

files = {path: path.read_text() for folder in ("compiler", "rt", "tools/verification") for path in sorted((ROOT / folder).rglob("*.blood"))}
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
    assert name.startswith(record + "_"), name
    plain = name[len(record) + 1:]
    known = structs[space, record]
    return plain if plain in known else "r#" + plain if "r#" + plain in known else sys.exit(f"{record} has no field {plain}")


getters = {}     # (file, line) of the getter -> how to read it from the record
for path, text in files.items():
    space = space_of[path]
    for m in GETTER.finditer(text):
        steps = [m[4], *re.findall(r"\.child\(([\w.]+)\)", m[5])]
        getters[path.relative_to(ROOT).as_posix(), text.count("\n", 0, m.start())] = (m[1], m[2], ".".join(field(space, step) for step in steps))

# Who has a function of a name: the getter's way for getters, None for the others.
owners = defaultdict(dict)
for path, text in files.items():
    name = path.relative_to(ROOT).as_posix()
    for m in re.finditer(r"^[ \t]*(?:pub |priv )?fn ((?:\w+(?:<[^>(\n]*>)?\.)+)(?:r#)?(\w+)(?:<[^(\n]*>)?\(", text, re.M):
        way = getters.get((name, text.count("\n", 0, m.start())))
        owners[m[2]][space_of[path], re.sub(r"<.*?>", "", m[1]).rstrip(".")] = way and way[2]
HEAD = re.compile(r"^(?:pub |priv )?fn |^test ")


def in_text(before):
    """Whether a place in a line is in a comment or in a literal, outside `${..}`."""
    inside, depth, at = [], 0, 0
    while at < len(before):
        c = before[at]
        if inside and inside[-1] == "text":
            if c == "\\": at += 1
            elif c == '"': inside.pop()
            elif before[at:at + 2] == "${": inside.append("code"); at += 1
        elif before[at:at + 2] == "//": return True
        elif c == '"': inside.append("text")
        elif c == "'" and re.match(r"'(\\.|[^\\])'", before[at:]): at += 3 if before[at + 1] == "\\" else 2
        elif c == "{" and inside: inside.append("code")
        elif c == "}" and inside: inside.pop()
        at += 1
    return bool(inside) and inside[-1] == "text"




def is_unclear(called, way, types):
    """Whether one of these types has a field at `way` too, but its function `called` does something else. Blood check couldn't tell then."""
    return any(other != way and owner.endswith("Ptr") and way.split(".")[0] in structs.get((space, owner[:-3]), set())
               for (space, owner), other in owners[called].items() if (space, owner) in types)


rows = [row.split("\t") for row in Path(sys.argv[1]).read_text().splitlines()]
calls, unknown, guessed, tried = defaultdict(list), [], 0, 0
lines_of = {path.relative_to(ROOT).as_posix(): text.split("\n") for path, text in files.items()}
types = defaultdict(set)        # (file, first line of the function, variable) -> types that Blood's answers show
# What blood check said about calls that nothing else explains: file, line of code, function, type. See hints.py.
HINTS = Path(__file__).parent / "hints.tsv"
hints = {tuple(row.split("\t")[:3]): row.split("\t")[3] for row in HINTS.read_text().splitlines()} if HINTS.exists() else {}
first = lambda lines, at: next((i for i in range(at, -1, -1) if HEAD.match(lines[i])), 0)
for name, line, column, called, target in rows:
    if target.count(".") >= 2:
        before = lines_of[name][int(line)][:int(column)]
        m = re.search(r"(?<![\w.)])(\w+)\.$", before)
        if m:
            types[name, first(lines_of[name], int(line)), m[1]].add(tuple(target.rsplit(".", 1)[0].split(".", 1)))
by_name = {f"{space_of[ROOT / path]}.{way[0]}.{way[1].removeprefix('r#')}": way for (path, _), way in getters.items()}
for name, line, column, called, target in rows:
    line, column = int(line), int(column)
    if target != "-":
        getter = by_name.get(target)
        if getter:
            assert getter[1].replace("r#", "") == called, (name, line, called, getter)
            calls[name].append((line, column, called, getter[2]))
        continue
    text = lines_of[name][line]
    # In a comment or a literal, or a function of the type itself, `Flow.start()`.
    if in_text(text[:column]) or re.search(r"(?<!\w)(?:[a-z]\w*\.)?[A-Z]\w*\.(?:r#)?$", text[:column]) and not re.search(r"\)\.[A-Z]\w*\.(?:r#)?$", text[:column]):
        continue
    # Blood can't tell inside of some closures. What else is called on the variable says which types it can have.
    m = re.search(r"(?<![\w.)])(\w+)\.$", text[:column])
    ways = {None}
    if m:
        start = first(lines_of[name], line)
        same_line = set(re.findall(rf"(?<![\w.)]){m[1]}\.(?:r#)?(\w+)\(", text))
        fits = set(owners[called])
        for other in same_line:
            fits &= set(owners[other])
        seen = types[name, start, m[1]] & fits
        ways = {owners[called][t] for t in (seen if len(seen) == 1 else fits)}
        if len(ways) == 1 and None not in ways and is_unclear(called, *ways, fits):
            ways = {None}
    if (name, text.strip(), called) in hints:
        ways = {way for (_, owner), way in owners[called].items() if owner == hints[name, text.strip(), called].split(".")[-1]}
    if len(ways) == 1 and None in ways and (name, text.strip(), called) in hints:
        continue        # a real function
    # Blood check rejects a wrong guess, unless a type has a field and also a real function of this name.
    plain = Counter(way for way in owners[called].values() if way).most_common(1)
    if len(ways) != 1 and plain and not is_unclear(called, plain[0][0], owners[called]) and (name, text.strip(), called) not in hints:
        ways = {plain[0][0]}
        tried += 1
    if len(ways) == 1 and None not in ways:
        calls[name].append((line, column, called, ways.pop()))
        guessed += 1
    else:
        unknown.append((name, line + 1, called, text.strip()))

left = []              # what is unknown: file, line as it is now, line as it was, function
for path, text in files.items():
    lines = text.split("\n")
    for line, column, called, way in sorted(calls[path.relative_to(ROOT).as_posix()], reverse=True):
        old = lines[line]
        units = old.encode("utf-16-le")
        column = len(units[:2 * column].decode("utf-16-le"))
        column -= 2 if old[column - 2:column] == "r#" else 0
        head, tail = old[:column], old[column:]
        assert head.endswith(".") and re.match(rf"(r#)?{called}\(\)", tail), (path, line, old)
        lines[line] = head + "get()." + way + tail[tail.index("()") + 2:]
    files[path] = "\n".join(lines)
    left += [(name, lines[line - 1].strip(), text.split("\n")[line - 1].strip(), called) for name, line, called, _ in unknown if name == path.relative_to(ROOT).as_posix()]
if "--left" in sys.argv:
    Path(sys.argv[sys.argv.index("--left") + 1]).write_text("".join("\t".join(row) + "\n" for row in left))

# The getters go, except those that something Blood could not tell us about may still call.
kept_names = set() if "--strict" in sys.argv else {row[2] for row in unknown}
named = Counter()      # `Type.name` that isn't a declaration
for text in files.values():
    named.update((m[1], m[2]) for m in re.finditer(r"\b(\w+Ptr)\.(?:r#)?(\w+)\b(?!\(\w+: )", text))
removed = 0
about = {}             # (namespace, record, field) -> what the getter's comment says about it
DROP = re.compile(LEAD + GETTER.pattern[1:].replace(r"\3", r"\4"), re.M)
for path, text in files.items():
    def drop(m):
        global removed
        name = m[3].replace("r#", "")
        if name in kept_names or named[m[2], name]:
            return m[0]
        removed += 1
        comment = [line for line in m[1].split("\n") if line.startswith("///")]
        if comment:
            last = re.findall(r"[\w.]+", m[6].replace(".child", ""))[-1] if m[6] else m[5]
            space, last = last.rsplit(".", 1) if "." in last else (space_of[path], last)
            about[space, consts[space, last].split(".")[-1], field(space, last)] = comment
        return ""
    files[path] = DROP.sub(drop, text)

# A getter's comment moves to its field, if that has none.
for (space, record, name), comment in about.items():
    for path, text in files.items():
        if space_of[path] == space:
            m = re.search(rf"^(?:pub |priv )?struct {record}\b[^{{\n]*\{{\n(?:.*\n)*?(?=    (?:pub |priv )?{name}:)", text, re.M)
            if m:
                if not text[:m.end()].split("\n")[-2].lstrip().startswith("//"):
                    files[path] = text[:m.end()] + "".join(f"    {line}\n" for line in comment) + text[m.end():]
                break
    else:
        sys.exit(f"no field {record}.{name} for its comment")

# `get_` reads the whole record already. Now every record has it, under its natural name.
have = {(space_of[path], m) for path, text in files.items() for m in re.findall(r"fn (\w+Ptr)\.get_?\(", text)}
read = {(space_of[ROOT / path], way[0]) for (path, _), way in getters.items()}
for path, text in files.items():
    space = space_of[path]
    text = WHOLE.sub("get(", text)
    for pointer in re.findall(r"^pub struct (\w+Ptr) \{ h: u32 = 0 \}\n", text, re.M):
        record = pointer[:-3]
        if (space, pointer) in have or (space, record) not in structs:
            if (space, pointer) not in have and (space, pointer) in read:
                sys.exit(f"{space}.{pointer} needs a `get` by hand")
            continue
        whole = f"@inline(always)\npub fn {pointer}.get(p: {pointer}) -> {record} needs {{ arena.Memory }} {{ (rt.Ptr<{record}> {{ h: p.h }}).get() }}\n"
        at = re.search(rf"^pub fn {pointer}\.is_nil\(.*\n", text, re.M) or re.search(rf"^pub struct {pointer} .*\n", text, re.M)
        text = text[:at.end()] + whole + text[at.end():]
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
    path.write_text(text)
print(f"{sum(map(len, calls.values()))} reads, {removed} of {len(getters)} getters and {total} of {len(consts)} constants gone, {guessed} of the reads by what else is called on the variable, {tried} for blood check to confirm, {len(unknown)} calls unknown")
for row in unknown[:400] if '-v' in sys.argv else []:
    print("  unknown", *row[:3], row[3][:150])
