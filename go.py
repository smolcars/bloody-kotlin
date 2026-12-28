#!/usr/bin/env python3
"""Replace `rt.Go` by `arena.Memory`. With --drop, take it from the functions that surely don't need it, too.

Both are the same bundle. A function surely doesn't need it if it calls nothing by a name under which
any function needs it, uses no address, and calls no service. Blood's check decides about the rest.
Run it in a clean checkout. See go.md.
"""
from pathlib import Path
import re
import sys

ROOT = Path.cwd()
FILES = [path for folder in ("compiler", "rt", "tools/verification") for path in sorted((ROOT / folder).rglob("*.blood"))]
MEMORY = r"(?:rt\.Go|arena\.Memory|Memory|Go)"
NEEDS = re.compile(r" needs \{ " + MEMORY + r" \}")
HEAD = re.compile(r"^(?:pub |priv )?fn ((?:[\w]+(?:<[^\n(]*?>)?\.)*)(\w+)", re.M)
RAW = re.compile(r"\bstd\.(?:ffi|os|sys|rt|mem\.Arena)\b|\bC\.\w|\bThread\.|\bprovide\b|\bfork\b")
TYPES = r"(?:<[^<>(){}\n]*(?:<[^<>(){}\n]*>[^<>(){}\n]*)*>)?"
# What follows a name with `<` can be types or a comparison. It counts as a call, which is safe.
CALL = re.compile(rf"((?:\w+{TYPES}\.)*)([A-Za-z_]\w*)(?=[<(])")
PASSED = re.compile(r"[(,] *((?:\w+\.)*)([A-Za-z_]\w*)(?=[,)])")
SPACE = re.compile(r"^namespace (?:[\w.#]+\.)?([\w#]+)", re.M)


def code_only(text):
    """The text without comments on lines of their own. Literals stay: code in them counts, and a word too many is safe."""
    return re.sub(r"^\s*//[^\n]*", "", text, flags=re.M)


def functions(text):
    """Start, end, type and name of each function that begins at the start of a line. It ends before the next item."""
    for match in HEAD.finditer(text):
        following = re.compile(r"\n(?=[^\s})])").search(text, match.start())
        yield match.start(), following.start() if following else len(text), re.sub(r"<.*>", "", match[1]).rstrip(".").split(".")[-1], match[2]


def native(path):
    return "arena" if re.search(r"^namespace arena$", path.read_text(), re.M) else "rt" if re.search(r"^namespace rt$", path.read_text(), re.M) else ""


def rename(path, text):
    space = native(path)
    name = "Memory" if space == "arena" else "arena.Memory"
    text = re.sub(r"\brt\.Go\b", name, text)
    if space == "rt":
        text = re.sub(r"(needs \{[^}\n]*?)(?<![\w.])Go\b", rf"\1{name}", text)
    return text


def called(body, space, plain, methods):
    """The names that the code calls or passes on: `package.name`, `Type.name`, or `.name` for a method of an unknown type."""
    names = set()
    for before, name in CALL.findall(body) + PASSED.findall(body):
        parts = re.sub(r"<[^<>]*>", "", re.sub(r"<[^<>]*>", "", before)).rstrip(".").split(".")
        if parts == [""]:
            names.add((space, name))
            if name in methods:
                names.add(("", name))
        elif (parts[-1], name) in plain:
            names.add((parts[-1], name))
        else:
            names.add(("", name))
    # A call can begin a line, or follow an answer.
    names |= {("", name) for name in re.findall(rf"(?:^\s*|[)\]}}])\.(\w+)(?=[<(])", body, re.M)}
    # A closure can be the only argument.
    names |= {("", name) for name in re.findall(rf"\.(\w+){TYPES} \{{", body)}
    return names | {(space, name) for name in re.findall(rf"(?<![.\w])([a-z_]\w*){TYPES} \{{", body)}


def surely_free(texts):
    """The functions, as (path, start), that nothing makes need memory."""
    rows = []
    for path, text in texts.items():
        found = SPACE.search(text)
        space = found[1] if found else ""
        for start, end, owner, name in functions(text):
            whole = text[start:end]
            body = code_only(whole)
            rows.append(dict(path=path, start=start, space=space, name=name, own={(owner or space, name), ("", name)} if owner else {(space, name)},
                             can=bool(NEEDS.search(whole)), needs=bool(re.search(r" needs \{", body)),
                             body=body[body.find("("):], raw=bool(RAW.search(NEEDS.sub("", body)))))
    plain = {key for row in rows for key in row["own"] if key[0]}
    methods = {row["name"] for row in rows if ("", row["name"]) in row["own"]}
    for row in rows:
        row["calls"] = called(row["body"], row["space"], plain, methods)
    held = {id(row): row for row in rows if row["needs"]}
    while True:
        names = {}
        for row in held.values():
            for key in row["own"]:
                names[key] = names.get(key, 0) + 1
        free = [key for key, row in held.items() if row["can"] and not row["raw"]
                and not any(names.get(call, 0) > (call in row["own"]) for call in row["calls"])]
        if not free:
            break
        for key in free:
            del held[key]
    return {(row["path"], row["start"]) for row in rows if row["needs"] and id(row) not in held}


def main():
    texts = {path: path.read_text() for path in FILES}
    free = surely_free(texts) if "--drop" in sys.argv else set()
    renamed = sum(len(re.findall(r"\brt\.Go\b", text)) for text in texts.values())
    for path, text in texts.items():
        for start in sorted((start for where, start in free if where == path), reverse=True):
            text = text[:start] + NEEDS.sub("", text[start:], count=1)
        new = rename(path, text)
        if path.relative_to(ROOT).as_posix() == "rt/heap.blood":
            old = "/// What every generated function needs.\npub bundle Go = { std.Unsafe, C, Thread }\n"
            assert old in new
            new = new.replace(old, "")
        if path.relative_to(ROOT).as_posix() == "rt/arena/ref.blood":
            old = "/// What it takes to use such memory.\n/// shortcut: it is the shared heap of the translated code, until that is gone.\n"
            assert old in new
            new = new.replace(old, "/// What it takes to use such memory. The part of it that belongs to the calling thread is in its block.\n")
        if new != texts[path]:
            path.write_text(new)
    for name, old, new in (
        ("docs/PLAN.md", "nothing that imitates Go, and no code uses `rt.Go`, `rt.Iface` or\n`rt.Func`. `rt.Map`, `rt.Slice` and `rt.Str` are gone already. On 2026-12-28, 18,600 of 413,000 lines were in\npackages without any of these. Several",
         "nothing that imitates Go, no code uses `rt.Iface` or `rt.Func`, and no record is\nread and written field by field at offsets (`rt.Field`). `rt.Map`, `rt.Slice`\nand `rt.Str` are gone.\n\nThe name `rt.Go` is gone too, but not what it stood for: nearly every function\nstill needs the shared memory of the arena, and says so with\n`needs { arena.Memory }`. That ends only where code works on values instead of\nplaces in memory. Several"),
        ("docs/PLAN.md", "[go_left.py](../tools/go_left.py) counts the uses of the Go runtime in each\npackage.",
         "[go_left.py](../tools/go_left.py) counts what is left of Go in each package: the\nfields of records at offsets, interfaces, callbacks, `gen`, `typeid`, and\n`@overflow(wrap)`, which marks most translated functions. It doesn't count the\nneed for memory."),
        ("docs/PLAN.md", "can't use `rt.Go` from around it", "can't use `arena.Memory` from around it"),
        ("docs/INFERENCE.md", "Nothing is on the\n`rt.Go` heap.", "Nothing is on the\nheap of `rt`."),
    ):
        text = (ROOT / name).read_text()
        assert old in text, (name, old)
        (ROOT / name).write_text(text.replace(old, new))
    print(f"{renamed} uses renamed, {len(free)} functions need no memory")
    if "-v" in sys.argv:
        for path, start in sorted(free):
            print(" ", path.relative_to(ROOT), texts[path][start:].split("\n")[0][:150])


main()
