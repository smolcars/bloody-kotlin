#!/usr/bin/env python3
"""tables.py: replaces rt.Map with arena.Table in the checkout that it runs in, and prints what it left.

    let (v, ok) = m.get2(k); if ok { .. }        if m.find(k) is .Some(v) { .. }
    let i = m.first(); while i >= 0 { .. }       let walk = m.walk(); while walk.next() is .Some((key, value)) { .. }
"""
from collections import Counter
from pathlib import Path
import re
import shutil

HERE = Path(__file__).resolve().parent
done = Counter()


def note(what, path, line, text):
    print(f"{what}: {path}:{line} {text.strip()[:140]}")


def closing(s, i):
    """The place after the bracket that closes the one at `i`."""
    pairs, depth, quoted = {"(": ")", "<": ">", "[": "]", "{": "}"}, 0, False
    opener, closer = s[i], pairs[s[i]]
    while i < len(s):
        c = s[i]
        if c == "\\" and quoted:
            i += 1
        elif c == '"':
            quoted = not quoted
        elif not quoted and c == opener:
            depth += 1
        elif not quoted and c == closer and not (c == ">" and s[i - 1] in "-="):
            depth -= 1
            if depth == 0:
                return i + 1
        i += 1
    raise ValueError(s[:80])


def outer(s):
    """`s` without strings and without what is in brackets."""
    out, depth, quoted, i = "", 0, False, 0
    while i < len(s):
        c = s[i]
        if c == "\\" and quoted:
            i += 1
        elif c == '"':
            quoted = not quoted
        elif not quoted:
            depth += c in "([{"
            if depth == 0:
                out += c
            depth -= c in ")]}"
        i += 1
    return out


def width(line):
    return len(line) - len(line.lstrip())


def uses(name, text):
    return len(re.findall(rf"(?<![\w.]){re.escape(name)}\b(?!: )", text)) if name != "_" else 0


def changes(name, text):
    return re.search(rf"(?m)(^|\{{ )\s*{re.escape(name)}(\.\w+)* ([-+*/|&]|<<)?= ", text) or re.search(rf"\bmut {re.escape(name)}\b", text)


def end_of(lines, i):
    """The number of the line after the block that starts on line `i`, with its `else`."""
    if not lines[i].rstrip().endswith("{"):
        return i + 1
    j = i + 1
    while not (lines[j].strip() and width(lines[j]) <= width(lines[i])):
        j += 1
    return end_of(lines, j) if lines[j].rstrip().endswith("{") else j + 1


def scope(lines, i, names):
    """The lines after `i` that can see its names."""
    j = i + 1
    while j < len(lines) and (not lines[j].strip() or width(lines[j]) >= width(lines[i])):
        j += 1
    out = lines[i + 1:j]
    for n, line in enumerate(out):
        if width(line) == width(lines[i]) and re.match(rf"\s*let \(?[\w, ]*\b({'|'.join(map(re.escape, names))})\b[\w, ]*\)? = ", line):
            return out[:n], line.split(" = ", 1)[1]
    return out, ""


# Loops

def fresh(names, text):
    return next(n for n in names if not re.search(rf"\b{n}\b", text))


def walks(path, lines):
    i = 0
    while i < len(lines):
        m = re.match(r"(\s*)(?:let )?(\S+) = (.*)\.first\(\)$", lines[i])
        if not m or lines[i + 1].strip() != f"while {m[2]} >= 0 {{":
            i += 1
            continue
        indent, at, table = m[1], m[2], m[3]
        end = next(j for j in range(i + 2, len(lines)) if lines[j] == indent + "}")
        step = f"{at} = {table}.next({at})"
        early = [n for n in range(i + 2, end - 1) if lines[n].strip() == step and lines[n + 1].strip() != "continue"]
        if early and re.search(r"\.(set|delete|clear|set_all|copy_entries)\(|: arena|\b[a-zA-Z_.]*\(.*" + re.escape(table), "\n".join(lines[early[0]:end])):
            note("STEPS FIRST", path, i + 1, lines[i])
        body = [l for l in lines[i + 2:end] if l.strip() != f"{at} = {table}.next({at})"]
        if re.search(rf"(?<![\w.]){re.escape(table)}\.(set|delete|clear)\(", "\n".join(body)) or changes(table, "\n".join(body)):
            note("CHANGES ITSELF", path, i + 1, lines[i])
        names = {}
        for part, choices in (("key", ("key", "found_key", "that_key")), ("value", ("value", "found_value", "that_value"))):
            whole = f"{table}.{part}_at({at})"
            text = "\n".join(body)
            if whole not in text:
                names[part] = "_"
                continue
            n = next(n for n, l in enumerate(body) if whole in l)
            own = re.fullmatch(rf"{indent}    let (\w+|r#\w+) = {re.escape(whole)}", body[n])
            if own and not uses(own[1], "\n".join(body[:n])) and own[1] not in names.values():
                names[part] = own[1]
                body[n:n + 1] = [f"{indent}    let {own[1]} = {own[1]}"] if changes(own[1], text) else []
            else:
                names[part] = fresh(choices, text + table)
            body = [l.replace(whole, names[part]) for l in body]
        if uses(at, "\n".join(body)) or not body:
            note("LOOP", path, i + 1, lines[i])
            i += 1
            continue
        start = i
        before = re.fullmatch(rf"{indent}let {re.escape(table)} = (.*)", lines[i - 1])
        if before and not uses(table, "\n".join(body)) and not uses(table, "\n".join(scope(lines, end, [table])[0])):
            table, start = before[1], i - 1
        walk = "walk" if not re.search(r"(?<![\w.])walk\b(?![(.])", "\n".join(body)) else "steps"
        shown = "_" if set(names.values()) == {"_"} else f"({names['key']}, {names['value']})"
        lines[start:end] = [f"{indent}let {walk} = {table}.walk()", f"{indent}while {walk}.next() is .Some({shown}) {{", *body]
        done["loops"] += 1
        i = start + 2
    return lines


# let (value, there) = table.get2(key)

def lookup(path, lines, i):
    m = re.match(r"(\s*)let \((\S+), (\S+)\) = (.*)\.get2(\(.*\))$", lines[i])
    if not m or closing(m[5], 0) != len(m[5]):
        return
    indent, value, there, table, key = m.groups()
    find, has = f"{table}.find{key} is .Some({value})", f"{table}.has{key}"
    rest, last = scope(lines, i, [n for n in (value, there) if n != "_"])
    text = "\n".join(rest) + "\n" + last
    following = rest[0] if rest else ""
    once = uses(there, text) == 1
    condition = re.fullmatch(rf"{indent}(if|return) (.*)", following)

    def replace(count, *new):
        lines[i:i + 1 + count] = new

    if there == "_":
        done["get"] += 1
        return replace(0, f"{indent}let {value} = {table}.get{key}")
    if value == "_" or not uses(value, text):
        done["has"] += 1
        for sign in ("", "!"):
            if once and following.startswith(f"{indent}if {sign}{there} "):
                return replace(1, following.replace(f"if {sign}{there} ", f"if {sign}{has} ", 1))
        return replace(0, f"{indent}let {there} = {has}")
    if once and condition and re.match(rf"\(?{there}\)?( && |  ?\{{|$)", condition[2]) and "||" not in outer(following.split("{")[0] if condition[1] == "if" else following):
        end = end_of(rest, 0) if condition[1] == "if" else len(rest)
        block = end if not re.search(rf"^{indent}\}} else", "\n".join(rest[1:end]), re.M) else next(n for n in range(1, end) if re.match(rf"{indent}\}} else", rest[n]))
        inside, after = "\n".join(rest[:block]), "\n".join(rest[block:]) + last
        one_line = following.rstrip().endswith("}")
        if one_line and "} else {" in following:
            inside, more = following.rsplit("} else {", 1)
            after += more
        if not uses(value, after) and not (changes(value, inside) and one_line):
            done["if there"] += 1
            new = following.replace(there, find, 1)
            return replace(1, new, *([f"{indent}    let {value} = {value}"] if changes(value, inside) else []))
    if once and re.match(rf"{indent}if \(?!{there}\)? \{{", following):
        end = end_of(rest, 0)
        block = rest[:end]
        final = block[0][block[0].index("{") + 1:] if end == 1 else block[-2]
        if not any(re.match(rf"{indent}\}} else", l) for l in block) and "} else {" not in block[0] and re.match(r"\s*(return|continue|break)\b", final) and not uses(value, "\n".join(block)):
            done["else"] += 1
            head = f"{indent}let .Some({value}) = {table}.find{key} else {{" + block[0][block[0].index("{") + 1:]
            own = [f"{indent}let {value} = {value}"] if changes(value, "\n".join(rest[end:])) else []
            return replace(end, head, *block[1:], *own)
    done["read"] += 1


# Names

def in_text(line, i):
    return len(re.findall(r'(?<!\\)"', line[:i])) % 2 == 1


def unary(s, name, method):
    """name(a, b..) -> a.method(b..)"""
    while name + "(" in s:
        i = s.index(name + "(")
        end = closing(s, i + len(name))
        first, _, others = s[i + len(name) + 1:end - 1].partition(", ")
        s = f"{s[:i]}{first}.{method}({others}){s[end:]}"
    return s


def rename(s):
    while "rt.native.map_clone<" in s:
        i = s.index("rt.native.map_clone<")
        args = closing(s, i + 19)
        end = closing(s, args)
        s = f"{s[:i]}{s[args + 1:end - 1]}.duplicate(){s[end:]}"
    while "rt.Map.make<" in s:
        i = s.index("rt.Map.make<")
        args = closing(s, i + 11)
        end = closing(s, args)
        types, count = s[i + 11:args], s[args + 1:end - 1]
        s = s[:i] + (f"arena.Table.new{types}()" if count in ("0", "") else f"arena.Table.with_room{types}({count})") + s[end:]
    for old, new in (("copy_entries", "set_all"), ("keys", "keys"), ("same_entries", "same_entries")):
        s = unary(s, "rt.Map." + old, new)
    s = re.sub(r"\brt\.Map\b(?=[<.])", "arena.Table", s)
    while m := re.search(r"\.get2\(", s):
        end = closing(s, m.end() - 1)
        s = f"{s[:m.start()]}.has({s[m.end():end]}{s[end + 2:]}" if s[end:end + 2] == ".1" else f"{s[:m.start()]}.read({s[m.end():]}"
    s = s.replace(".copy_entries(", ".set_all(")
    lines = s.split("\n")
    for n, line in enumerate(lines):
        lines[n] = re.sub(r"\.delete\(", lambda m: m[0] if in_text(line, m.start()) else ".remove(", line)
    return "\n".join(lines)


# Tables of one function that only say what was seen

FUNCTION = re.compile(r"(?m)^(?:pub |priv )?fn [^\n]*\{\n(?:.*\n)*?\}\n")
hashed = set()


def sets(s):
    def function(m):
        t = m[0]
        for d in list(re.finditer(r"(?m)^( *)let (\w+) = arena\.Table\.new<([^\n]*), bool>\(\)\n", t)):
            name, key = d[2], d[3]
            if not re.fullmatch(r"[iu]\d+|(\w+\.)?\w*[A-Z]\w*", key) or key in ("rt.Str", "types.Type", "check.Key_2") or t.count(f"let {name} = ") > 1:
                continue
            rest = t.replace(d[0], "")
            found = [rest[u.end():] for u in re.finditer(rf"(?<![\w.]){name}\b(?!: )", rest)]
            if not found or not all(re.match(r"\.(get|has|set)\(", u) for u in found):
                continue
            if not all(u[closing(u, 4) - 7:closing(u, 4)] == ", true)" for u in found if u.startswith(".set(")):
                continue
            t = t.replace(d[0], f"{d[1]}let {name} = Set.new<{key}>()\n")
            t = re.sub(rf"(?<![\w.]){name}\.(get|has)\(", f"{name}.contains(", t)
            while u := re.search(rf"(?<![\w.]){name}\.set\(", t):
                end = closing(t, u.end() - 1)
                t = f"{t[:u.start()]}let _ = {name}.insert({t[u.end():end - 7]}){t[end:]}"
            # if seen.contains(x) { .. }, and then seen.insert(x)
            t = re.sub(rf"(?m)^( *)if {name}\.contains\(([\w.()]+)\) \{{((?: [^\n]* \}}|(?:\n\1 +[^\n]*)+\n\1\}}))\n\1let _ = {name}\.insert\(\2\)$",
                       rf"\1if !{name}.insert(\2) {{\3", t)
            if key[0] not in "iu" or "." in key:
                hashed.add(key)
            done["sets"] += 1
        return t
    return FUNCTION.sub(function, s)


def hash_keys():
    """Lets the keys of those sets be hashed."""
    if "syntax.Node" in hashed:
        hashed.add("syntax.RecordKind")
    for key in sorted(hashed):
        package, _, name = key.rpartition(".")
        for path in Path("compiler").rglob("*.blood"):
            old = path.read_text()
            if f"namespace {package}\n" not in old:
                continue
            new = re.sub(rf"(@derive\(Copy)(?:, Eq)?((?:, (?!Hash)[\w.]+)*\)\n(?:pub |priv )?(?:struct|enum) {name} )", r"\1, Eq, Hash\2", old)
            if new != old or re.search(rf"@derive\([^)]*Hash[^)]*\)\n(pub |priv )?(?:struct|enum) {name} ", old):
                path.write_text(new)
                break
        else:
            print("NOT HASHED:", key)


def edit(path, *pairs):
    p = Path(path)
    s = p.read_text() if p.exists() else ""
    for old, new in pairs:
        if s.count(old) != 1:
            print(f"NOT FOUND: {path}: {old[:90]!r}")
        s = s.replace(old, new)
    p.write_text(s)


def cut(path, start, end):
    p = Path(path)
    s = p.read_text()
    a = s.index(start)
    p.write_text(s[:a] + s[s.index(end, a):])


def runtime():
    """What the runtime and the value inspector had for tables."""
    for name in ("table", "table_tests"):
        shutil.copy(HERE / f"{name}.blood", f"compiler/arena/{name}.blood")
    for name in ("map", "map_tests"):
        Path(f"rt/{name}.blood").unlink()
    cut("rt/entries.blood", "/// Take a snapshot in iteration order", "pub fn Slice.sort_strings")
    cut("rt/entries.blood", "pub fn Map.sorted_keys", "test \"map copies")
    cut("rt/entries.blood", "            let a = Map.make", "            let names = ")
    edit("rt/entries.blood", ('test "map copies retain unrelated keys, preserve empty snapshots and compare present zero values"', 'test "sorted copies of lists"'),
         ("assert names.sorted_strings().same_items(keys, { x, y => Str.eq(x, y) })", 'let sorted = names.sorted_strings()\n            assert Str.eq(sorted.at(0), Str.of("a")) && Str.eq(sorted.at(1), Str.of("b"))'))
    Path("rt/entries.blood").rename("rt/sorted.blood")
    cut("rt/native.blood", "/// These read only the head of a map", "/// Writes to standard output.")
    cut("rt/native.blood", "/// maps.Clone.", "/// A random number,")
    edit("rt/native.blood", ("/// Memory, map and byte operations", "/// Memory and byte operations"))
    edit("rt/heap.blood", ("priv fn size_class(", "pub fn size_class("), ("Entries of a map and elements", "Entries of a table and elements"))
    edit("compiler/inspect/value.blood", ("rt.native.map_len(v.word().to_u32())", "arena.table_len(v.word().to_u32())"))
    edit("compiler/inspect/entries.blood",
         ("See Entry in rt/map.blood", "See Entry in arena/table.blood"),
         ("    handle: u32 = 0,\n    at: i64 = 0,\n    started: bool = false,\n", "    handle: u32,\n    walk: arena.Walk<(), ()>,\n"),
         ("    Entries { map: v, handle: v.word().to_u32() }", "    let handle = v.word().to_u32()\n    Entries { map: v, handle, walk: arena.table_walk(handle) }"),
         ("""    if it.at < 0 { return .None }
    it.at = if it.started { rt.native.map_next(it.handle, it.at) } else { rt.native.map_first(it.handle) }
    it.started = true
    if it.at < 0 { return .None }
""", "    let .Some(entry) = it.walk.next_entry() else { return .None }\n"),
         ("rt.native.map_entry(it.handle, it.at, size)", "arena.table_entry(it.handle, entry, size)"),
         ("rt.map_make(size, n)", "arena.table_new(size, n)"))
    p = Path("compiler/inspect/entries.blood")
    p.write_text(re.sub(r"\brt\.map_(lookup|place)\(", lambda m: "arena.table_" + {"lookup": "find", "place": "place"}[m[1]] + "(", p.read_text()))


def main():
    runtime()
    edit("tools/test_layouts.py", (r"rt\.Slice|rt\.Map|", r"rt\.Slice|arena\.Table|"), ("# Maps that a declaration", "# Tables that a declaration"))
    edit("compiler/check/metro_graphs.blood", ("        found = class.KProps().value_at(class.KProps().first()).Getter().Ret()\n", """        let walk = class.KProps().walk()
        if walk.next() is .Some((_, property)) { found = property.Getter().Ret() }
"""))
    for path in sorted([*Path("compiler").rglob("*.blood"), *Path("rt").rglob("*.blood")]):
        if path.parent == Path("compiler/arena"):
            continue
        old = path.read_text()
        lines = walks(path, old.split("\n"))
        i = 0
        while i < len(lines):
            if ".get2(" in lines[i]:
                lookup(path, lines, i)
            i += 1
        s = sets(rename("\n".join(lines)))
        for n, line in enumerate(s.split("\n")):
            if re.search(r"\brt\.Map\b|\.(key_at|value_at)\(|native\.map_|rt\.map_", line):
                note("LEFT", path, n + 1, line)
        if s != old:
            path.write_text(s)
    hash_keys()
    print(dict(done))


main()
