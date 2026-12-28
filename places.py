#!/usr/bin/env python3
"""Find a part of a record without constants for the places of fields. Runs after changes.py.

`X_Lock.embedded(p.h)` becomes `p.part { it => rt.place(mut it.Lock) }`: Blood itself says where the field is. Then all `rt.Field` constants go.
"""
from collections import defaultdict
from pathlib import Path
import re
import sys
from blood_text import code_only, end_of

ROOT = Path.cwd()
CONST = re.compile(r"^(?:pub |priv )?const (\w+): rt\.Field<([\w.]+), (.+)> = rt\.(?:first_field\(\)|after_field\((\w+)\))\n", re.M)
files = {path: path.read_text() for folder in ("compiler", "rt") for path in sorted((ROOT / folder).rglob("*.blood"))}
before = dict(files)
space_of = {path: (re.search(r"^namespace (\S+)", text, re.M) or [0, ""])[1].split(".")[-1] for path, text in files.items()}
records = {(space_of[path], m[1]): m[2].split(".")[-1] for path, text in files.items() for m in CONST.finditer(text)}
keywords = {(space_of[path], m[1]) for path, text in files.items() for m in re.finditer(r"(?:^|[{,]) *(?:pub |priv )?r#(\w+): ", text, re.M)}
NAME = r"((?:\w+\.)?[A-Z]\w*_\w+)"
parted = set()       # records whose handle needs `part`
done = defaultdict(int)


def known(path, name):
    """The namespace and record of a constant and the field that it stands for, or None."""
    space, short = name.rsplit(".", 1) if "." in name else (space_of[path], name)
    record = records.get((space, short))
    if not record:
        return None
    field = short[len(record) + 1:]
    return space, record, "r#" + field if (space, field) in keywords else field


def rewrite(path, pattern, make):
    """Replaces each call that a pattern finds, up to its closing bracket, from the last one to the first."""
    text = files[path]
    code = code_only(text)
    for m in reversed(list(re.finditer(pattern, code))):
        found = known(path, m[1])
        if not found:
            continue
        end = end_of(code, m.end() - 1)
        new, last = make(m, found, text[m.end():end], text, code, end)
        text = text[:m.start()] + new + text[last + 1:]
        code = code[:m.start()] + code_only(new) + code[last + 1:]
        done[pattern] += 1
    files[path] = text


def lending(text, code, at, owner, field):
    """The call of `part`. In a condition Blood wants the block in parentheses."""
    line = code[code.rfind("\n", 0, at) + 1:at]
    word = max((m.end() for m in re.finditer(r"\b(?:if|while|match|for)\b", line)), default=-1)
    in_condition = word >= 0 and line[word:].count("{") == line[word:].count("}")
    return f"{owner}.part({{ it => {field} }})" if in_condition else f"{owner}.part {{ it => {field} }}"


def owner_of(argument):
    """`p` for `p.h`."""
    if argument.startswith("if "):
        return "(" + re.sub(r"\.h }", " }", argument) + ")"
    assert argument.endswith(".h"), argument
    return argument[:-2]


def part(m, found, argument, text, code, end):
    space, record, field = found
    if record == "State" and space == "harness":
        return f"(rt.Ptr<State> {{ h: p.h }}).part {{ it => rt.place(mut it.{field}) }}", end
    parted.add((space, record))
    return lending(text, code, m.start(), owner_of(argument), f"rt.place(mut it.{field})"), end


def place_of(m, found, argument, text, code, end):
    space, record, field = found
    parted.add((space, record))
    return lending(text, code, m.start(), owner_of(argument[len("rt.addr("):-1]), f"rt.slot(mut it.{field})"), end


def cache(m, found, argument, text, code, end):
    space, record, field = found
    parted.add((space, record))
    return lending(text, code, m.start(), owner_of(argument.split(', ', 1)[1]), f"parallel.cache(mut it.{field})"), end


def slot(m, found, argument, text, code, end):
    rows, index = argument.split(", ", 1)
    assert text.startswith(".set(", end + 1)
    last = end_of(code, end + 5)
    return f"{rows}.update({index}) {{ it => it.{found[2]} = {text[end + 6:last]} }}", last


def direct(m, found, argument, text, code, end):
    space, record, field = found
    assert (space, record) == ("harness", "State"), (path, m[0])
    whole = "(rt.Ptr<State> { h: p.h })"
    return f"{whole}.get().{field}" if m[2] == "read" else f"{whole}.update {{ it => it.{field} = {argument.split(', ', 1)[1]} }}", end


def walk(path):
    """The parts of the syntax tree's records: each arm lends its record once."""
    text = files[path]
    if "rt.Field" not in text:
        return
    text = re.sub(r"priv fn handle_of<R, T>.*\n", "/// A handle to another record, as a number.\npriv fn handle_of<T>(mut field: T) -> rt.Slot<u32> needs { arena.Memory } { rt.Slot<u32> { address: rt.address(mut field) } }\n", text)
    text, count = re.subn(r"priv fn list<R, T>\(.*\n.*\n\}\n", "priv fn list<T>(mut field: arena.Row<T>, f: (Part) -> ()) -> Elements needs { arena.Memory } { list_at<T>(rt.address(mut field), f) }\n", text)
    assert count == 1, path
    lines, record, out = text.split("\n"), None, []
    for line in lines:
        names = [m[1] for m in re.finditer(NAME, line) if known(path, m[1])]
        if names:
            of = {known(path, name)[1] for name in names}
            assert len(of) == 1, line
            line = re.sub(NAME + r"\.of\(at\)", lambda m: f"rt.slot(mut it.{known(path, m[1])[2]})", line)
            line = re.sub(r"handle_of\(" + NAME + r", at\)", lambda m: f"handle_of(mut it.{known(path, m[1])[2]})", line)
            line = re.sub(r"list\(" + NAME + r", at, f\)", lambda m: f"list(mut it.{known(path, m[1])[2]}, f)", line)
            line = re.sub(r"at \+ " + NAME + r"\.offset", lambda m: f"rt.address(mut it.{known(path, m[1])[2]})", line)
            assert not [m for m in re.finditer(NAME, line) if known(path, m[1])], line
            record = of.pop()
            one = re.match(r"( +)(\.\w+ => )\{ (.*) \}$", line)
            if one:
                line = f"{one[1]}{one[2]}rt.lend<{record}, ()>(at) {{ it => {one[3]} }}"
            else:
                back = next((i for i in range(len(out) - 1, -1, -1) if re.fullmatch(r"        \.\w+ => (?:\{|rt\.lend<\w+, \(\)>\(at\) \{ it =>)", out[i])), None)
                if re.match(" {12}", line):
                    out[back] = re.sub(r"=> \{$", f"=> rt.lend<{record}, ()>(at) {{ it =>", out[back])
                    assert f"<{record}, ()>" in out[back], line
        out.append(line)
    text = "\n".join(out)
    start = text.index("pub fn file_parts(")
    head, body = text[:start], text[start:]
    end = body.index("\n}\n")
    whole = body[:end].split("\n")
    first = next(i for i, line in enumerate(whole) if "mut it." in line)
    last = max(i for i, line in enumerate(whole) if "mut it." in line)
    whole[first:last + 1] = ["    file.part { it =>", *("    " + line for line in whole[first:last + 1]), "    }"]
    whole = [line for line in whole if line != "    let at = rt.addr(file.h)"]
    parted.add(("syntax", "File"))
    files[path] = head + "\n".join(whole) + body[end:]


# A lock whose constants have names of their own.
for path, text in files.items():
    if path.relative_to(ROOT).as_posix() == "compiler/check/omitted_types.blood":
        files[path] = text.replace("OWNER_OF_LOCK.embedded(l.h)", "(rt.Ptr<TypeLockState> { h: l.h }).part { it => rt.place(mut it.owner) }")

for path in files:
    name = path.relative_to(ROOT).as_posix()
    if name == "compiler/syntax/parts.blood":
        walk(path)
        continue
    if name == "rt/field.blood":
        continue
    rewrite(path, NAME + r"\.embedded\(", part)
    rewrite(path, NAME + r"\.of\((?=rt\.addr\([\w.()]+\.h\)\))", place_of)
    rewrite(path, r"\bparallel\.cache\((?=" + NAME + ")", cache)
    rewrite(path, NAME + r"\.slot\(", slot)
    rewrite(path, NAME + r"\.(read|write)\(", direct)
    text = files[path]
    # A field of a record in a record, read and written in one function.
    m = re.search(r"    let (\w+) = " + NAME + r"\.child\(" + NAME + r"\)\n", text)
    if m:
        way = known(path, m[2])[2] + "." + known(path, m[3])[2]
        text = text.replace(m[0], "").replace(f"{m[1]}.read(p.h)", f"p.get().{way}")
        text = re.sub(rf"\b{m[1]}\.write\(p\.h, (.*)\)$", lambda w: f"p.update {{ it => it.{way} = {w[1]} }}", text, flags=re.M)
    # Tests of the constants themselves. The size of these records and what they hold is still checked.
    def only_sizes(m):
        pairs = list(zip(m[1].split(", "), m[2].split(", ")))
        kept = [f"{left} == {right}" for left, right in pairs if not left.endswith(".offset")]
        return f"{m[0][:len(m[0]) - len(m[0].lstrip())]}assert {' && '.join(kept)}\n" if kept else ""
    text = re.sub(r"^ *assert \((\w+_\w+\.offset(?:, [^()]+(?:\(\))?)*)\) == \(([\d, ]+)\)\n", only_sizes, text, flags=re.M)
    files[path] = text

# The cache that a record holds.
for path, text in files.items():
    if path.relative_to(ROOT).as_posix() == "compiler/parallel/cache.blood":
        files[path] = re.sub(r"/// The cache that a record holds in `field`\.\n@inline\(always\)\npub fn cache<.*\n", """/// The cache that a record holds: `p.part { it => parallel.cache(mut it.known) }`.
@inline(always)
pub fn cache<K, V>(mut field: Storage<K, V>) -> Cache<K, V> needs { arena.Memory } { Cache<K, V> { h: rt.place(mut field) } }
""", text)

# One table whose constants have short names.
for path, text in files.items():
    if path.relative_to(ROOT).as_posix() == "compiler/types/marker.blood" and "NUMBERS.read" in text:
        for old, new in (
            ("let table = types.markerTab.h\n", "let table = types.markerTab\n"), ("Mutex { h: table }", "Mutex { h: table.h }"),
            ("NUMBERS.read(table)", "table.get().numbers"), ("NUMBERS.write(table, numbers)", "table.update { it => it.numbers = numbers }"),
            ("SETS.read(table)", "table.get().sets"), ("SETS.write(table, sets.with(set))", "table.update { it => it.sets = sets.with(set) }"),
            ("SETS.read(types.markerTab.h)", "types.markerTab.get().sets"),
        ):
            assert text.count(old) == 1, old
            text = text.replace(old, new)
        get = re.search(r"^pub fn MarkerTablePtr\.get.*\n", text, re.M)
        files[path] = text[:get.end()] + "pub fn MarkerTablePtr.update(p: MarkerTablePtr, change: (mut MarkerTable) -> ()) needs { arena.Memory } { (rt.Ptr<MarkerTable> { h: p.h }).update(change) }\n" + text[get.end():]

# The functions that lend a part.
got = set()
for path, text in files.items():
    for space, record in sorted(parted):
        if space_of[path] != space:
            continue
        m = re.search(rf"^(?:pub |priv )?fn {record}Ptr\.update\(.*\n", text, re.M) or re.search(rf"^(?:pub |priv )?fn {record}Ptr\.get\(.*\n", text, re.M)
        if m:
            text = text[:m.end()] + f"pub fn {record}Ptr.part<R: std.Copy>(p: {record}Ptr, find: (mut {record}) -> R) -> R needs {{ arena.Memory }} {{ (rt.Ptr<{record}> {{ h: p.h }}).part(find) }}\n" + text[m.end():]
            done["part"] += 1
            got.add((space, record))
    text, gone = CONST.subn("", text)
    done["constants"] += gone
    files[path] = text
if done["part"] != len(parted):
    sys.exit(f"{len(parted)} records need `part`, {done['part']} got it, not {sorted(set(parted) - got)}")

for path, text in files.items():
    if text != before[path]:
        path.write_text(text)
rest = [f"{path.relative_to(ROOT)}: {line.strip()[:160]}" for path, text in files.items() if path.name != "field.blood" for line in text.split("\n") if "rt.Field<" in line or any(known(path, m[1]) for m in re.finditer(NAME, code_only(line)))]
if not rest:
    (ROOT / "rt/field.blood").unlink(missing_ok=True)
print(f"{done['constants']} constants gone, {done['part']} records with `part`, {len(rest)} lines still use one")
print("\n".join(rest[:20]))
