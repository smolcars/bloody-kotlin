#!/usr/bin/env python3
"""bytes.py: replaces rt.Str with arena.Bytes in the checkout that it runs in."""
import hashlib
from pathlib import Path
import re
import shutil
import subprocess

from names import Names, native, in_text, rest as other_calls

HERE = Path(__file__).resolve().parent
METHODS = ("eq|has_prefix|has_suffix|contains|contains_rune|replace_all|replace|split_after|split_n|split|cmp|cut_prefix|cut_suffix|cut|"
           "trim_prefix|trim_suffix|last_index|count|first_rune|last_rune|duplicate|concat3|concat|len|is_empty|to_str|raw|bytes|at|sub|from|is")


def closing(s, i):
    """The place behind the bracket that closes the one at `i`."""
    pairs, depth, opener = {"(": ")", "<": ">", "[": "]", "{": "}"}, 0, s[i]
    token = re.compile(r'"(?:[^"\\\n]|\\.)*"|\'(?:[^\'\\\n]|\\[^\n][^\'\n]*)\'|//[^\n]*|->|=>|.', re.S)
    while i < len(s):
        t = token.match(s, i)[0]
        if t == opener:
            depth += 1
        elif t == pairs[opener]:
            depth -= 1
            if not depth:
                return i + 1
        i += len(t)
    raise ValueError(s[:80])


def arguments(s):
    out, start, i = [], 0, 0
    text = re.compile(r'"(?:[^"\\\n]|\\.)*"|\'(?:[^\'\\\n]|\\[^\n][^\'\n]*)\'|//[^\n]*')
    while i < len(s):
        if m := text.match(s, i):
            i = m.end()
        elif s[i] in "([{":
            i = closing(s, i)
        else:
            if s[i] == ",":
                out.append(s[start:i].strip())
                start = i + 1
            i += 1
    return [*out, s[start:].strip()] if s[start:].strip() else out


def receiver(s):
    """The expression as something that a `.` can follow."""
    i = re.match(r"[A-Za-z_#][\w#]*", s)
    if not i or i[0] in ("if", "match", "move", "try", "mut"):
        return f"({s})"
    i = i.end()
    while i < len(s):
        if s[i] in "([":
            i = closing(s, i)
        elif s[i] == "<" and re.match(r"<[^<>()\n]*(<[^<>()\n]*>[^<>()\n]*)*>[({]", s[i:]):
            i = closing(s, i)
        elif m := re.compile(r"\.[\w#]+").match(s, i):
            i = m.end()
        else:
            return f"({s})"
    return s


def calls(s, name, change):
    """Rewrites each call of a function. `change` gets the arguments and gives the new code, or None."""
    pattern, at = re.compile(rf"(?<![\w.]){name}\("), 0
    while m := pattern.search(s, at):
        at = m.end()
        if in_text(s, m.start()):
            continue
        end = closing(s, m.end() - 1)
        new = change(m, arguments(s[m.end():end - 1]))
        if new is not None:
            s = s[:m.start()] + new + s[end:]
            at = m.start()
    return s


def place(x, text):
    """A place in `text` that was counted with u64."""
    if re.fullmatch(rf"\d+|{re.escape(text)}\.len\(\)( - \d+)?", x):
        return x
    if x.endswith(".to_u64()"):
        return x[:-9] + ".to_i64()"
    if m := re.fullmatch(r"(\w+)( [+-] \d+)", x):
        return f"{m[1]}.to_i64(){m[2]}"
    return f"{x}.to_i64()" if re.fullmatch(r"[\w.]+(\(\))?", x) else f"({x}).to_i64()"


def parts(s):
    """Native code took a part of a text with places as u64."""
    pattern, at = re.compile(r"(?<![\w.])((?!(?:rt\.)?Key\b)[a-z]\w*(?:\.\w+)*)\.part\("), 0
    while m := pattern.search(s, at):
        at = m.end()
        end = closing(s, m.end() - 1)
        a = [x.replace(f"{m[1]}.view().len()", f"{m[1]}.len()") for x in arguments(s[m.end():end - 1])]
        if len(a) == 2:
            new = f"from({place(a[0], m[1])})" if a[1] == f"{m[1]}.len()" else f"sub({place(a[0], m[1])}, {place(a[1], m[1])})"
            s = f"{s[:m.end(1)]}.{new}{s[end:]}"
    return s


LITERAL = r'b?"(?:[^"\\\n]|\\.)*"|(?:\w+\.)?[A-Z][A-Z_0-9]+'


def method(m, a):
    if m[1] == "eq":
        for x, y in (a, a[::-1]):
            if t := re.fullmatch(r'(?:rt|arena)\.text\(("(?:[^"\\\n]|\\.)*")\)', y):
                return f"{receiver(x)}.is({t[1]})"
            if y == "arena.Bytes {}":
                return f"{receiver(x)}.is_empty()"
    return f"{receiver(a[0])}.{m[1]}({', '.join(a[1:])})"


def convert(s, own, here):
    """`own` is what stands before `Str`, and `here` what has to stand before `Bytes`."""
    s = re.sub(rf"(?<![\w.]){own}Str(?: \{{ v: 0 \}}| \{{\}}|\.empty\(\))(?=\.\w)", f"({here}Bytes {{}})", s)
    s = re.sub(rf"(?<![\w.]){own}Str(?: \{{ v: 0 \}}| \{{\}}|\.empty\(\))", f"{here}Bytes {{}}", s)
    s = calls(s, rf"{own}Str\.({METHODS})", method)
    s = calls(s, rf"{own}Str\.(?:of|copy_bytes)", lambda m, a: f"{here}Bytes.of({a[0]})" if len(a) == 1 else None)
    s = calls(s, rf"{own}Str\.from_bytes", lambda m, a: f"{here}Bytes.of({receiver(a[0])}.view())")
    s = calls(s, rf"{own}Str\.unsafe_of", lambda m, a: f"{receiver(a[0])}.finished()")
    s = calls(s, rf"{here}Bytes\.of_text", lambda m, a: a[0])
    s = calls(s, rf"{here}Bytes\.lasting", lambda m, a: f"{here}text({a[0]})" if re.fullmatch(LITERAL, a[0]) else None)
    s = re.sub(r"(?<![\w.])rt\.text\(", f"{here}text(", s)
    s = re.sub(rf"(?<![\w.]){own}Str\b(?!:)", f"{here}Bytes", s)
    s = s.replace(".eq(arena.Bytes {})", ".is_empty()").replace(".unsafe_bytes()", ".shared()")
    return re.sub(r"(?<!tableShared\(\))(?<!frame_address\(0\))\.raw\(\)", ".view()", s)


def edit(path, *pairs):
    s = Path(path).read_text()
    for old, new in pairs:
        assert old in s, (path, old)
        s = s.replace(old, new)
    Path(path).write_text(s)


def cut(path, start, end, new=""):
    s = Path(path).read_text()
    i = s.index(start)
    j = s.index(end, i) if end else len(s)
    Path(path).write_text(s[:i] + new + s[j:])


def git(*args):
    subprocess.run(["git", *args], check=True)


def runtime():
    # These are replaced by hand-written files, so a change in them has to go there, too.
    replaced = b"".join(Path(name).read_bytes() for name in ("rt/str.blood", "rt/str_tests.blood", "rt/text.blood"))
    assert hashlib.sha256(replaced).hexdigest()[:16] == "29db7c96eb9ace59", "the files that this replaces have changed"
    source = Path("rt/str.blood").read_text()
    parts = [("/// What Go puts in the place", "/// `string(r)`"), ("/// Writes a rune as UTF-8", "/// The rune that starts at byte"),
             ("/// One Unicode scalar.", "/// `[]rune(s)`")]
    kept = "".join(source[source.index(a):source.index(b)] for a, b in parts).replace("What Go puts in the place", "What stands in the place")
    for old, new in (("str", "bytes"), ("text", "text"), ("str_tests", "bytes_tests")):
        git("mv", f"rt/{old}.blood", f"rt/arena/{new}.blood")
    utf8 = Path("rt/utf8.blood").read_text()
    utf8 = re.sub(r"(?ms)^pub fn Str\.\w+\([^\n]* \}\n\n?|^pub fn Str\.is_utf8.*?^\}\n\n?", "", utf8)
    Path("rt/utf8.blood").write_text(utf8.rstrip() + "\n\n" + kept.rstrip() + "\n")
    edit("rt/os_windows.blood", ("decode_rune(s, i)", "s.rune_at(i)"))
    edit("rt/thread_tests.blood", ("{ text(T_LITERAL[", "{ arena.text(T_LITERAL["))
    edit("rt/value.blood", ("`bits` are a `Str`", "`bits` are the word of a text"))
    edit("compiler/javasrc/handles.blood", ("handles, rt.Str and classfile.Info", "handles and classfile.Info"))
    edit("compiler/codegen/edge.blood", ("The same for code that still has its texts from Go.", "The same for a list and texts of the arena."))
    edit("rt/thread_tests.blood", ("        14 => {\n", (HERE / "large_job.blood").read_text() + "        14 => {\n"))
    tests = Path("rt/thread_tests.blood")
    tests.write_text(tests.read_text().rstrip() + "\n\n" + (HERE / "large_test.blood").read_text())
    edit("rt/arena/ref_tests.blood", (".same(", ".eq("))
    cut("rt/arena/ref.blood", "/// Bytes that live until the compile ends", None)
    edit("rt/bytes.blood", ("priv fn at_ptr", "pub fn at_ptr"))
    cut("rt/literal.blood", "/// Only for a literal", "@inline(never)", "/// The copy of a literal, for `arena.text`. Other bytes may move or change.\n")
    edit("rt/literal.blood", ("priv fn text_of", "pub fn text_of"))


def main():
    runtime()
    files = sorted([*Path("compiler").rglob("*.blood"), *Path("rt").rglob("*.blood"), *Path("tools").rglob("*.blood")])
    finished = {f.name for f in (HERE / "arena").glob("*.blood")}
    names = Names({p: p.read_text() for p in files if p.parts[0] == "compiler"})
    for path in files:
        inside = path.parent == Path("rt/arena")
        if inside and path.name in finished:
            continue
        old = path.read_text()
        head = re.search(r"(?m)^namespace (\S+)", old)
        own, here = (r"(?:rt\.)?" if head and head[1] == "rt" else r"rt\."), ("" if inside else "arena.")
        s = other_calls(native(old, names.test(path, old)), path) if path.parts[0] == "compiler" else old
        kept = s.count(".raw()") if path.name == "literal.blood" else 0
        s = convert(s, own, here)
        if path.parts[0] == "compiler" and path.parent.name in ("check", "classfile", "codegen", "javasrc", "library"):
            s = parts(s)
        if kept:
            s = s.replace("s[0].to_i32(), 1).view()", "s[0].to_i32(), 1).raw()")
        if s != old:
            path.write_text(s)
    for f in (HERE / "arena").glob("*.blood"):
        shutil.copy(f, f"rt/arena/{f.name}")
    rest()


def rest():
    for path in [*Path("rt").rglob("*.blood"), Path("compiler/text/runes.blood")]:
        s = path.read_text()
        t = re.sub(r"(?<![\w.])(?:rt\.)?STR_MAX\b", "MAX_BYTES" if path.parent.name == "arena" else "arena.MAX_BYTES", s)
        if s != t:
            path.write_text(t)
    edit("rt/arena/ref_tests.blood", ("part(1, 3)", "sub(1, 3)"))
    edit("compiler/check/anon.blood", ("arena.Bytes.of(c.outside_header({ => c.local_prefix() }))", "c.outside_header({ => arena.Bytes.of(c.local_prefix()) })"))
    edit("compiler/check/infertypes.blood", ("""library(c: CheckerPtr, mut arena: infer.Types,""", """library(c: CheckerPtr, mut known: infer.Types,"""),
         ("if found.is_nil() { arena.any() } else { arena.plain(infer_class(found)) }", "if found.is_nil() { known.any() } else { known.plain(infer_class(found)) }"))
    edit("compiler/codegen/collection_methods.blood", ("end < name.len() &&", "end < name.view().len() &&"))
    edit("compiler/codegen/concat.blood", ('("text", text.len())', '("text", text.view().len())'), ('("constant", text.len())', '("constant", text.view().len())'))
    edit("compiler/codegen/data.blood", ("[1..descriptor.len()]", "[1..]"))
    edit("compiler/codegen/delegated.blood", ("[1..owner.len()]", "[1..]"))
    edit("compiler/codegen/default_methods.blood", ("called.len() - jvm", "called.view().len() - jvm"))
    edit("NOTICE.md", ("`rt/text.blood`", "`rt/arena/text.blood`"))
    edit("docs/INDEPENDENCE.md", ("../rt/text.blood) work on the runtime string representation", "../rt/arena/text.blood) work on texts in the arena"))
    edit("tools/test_layouts.py", ('"rt.Str": (8, 8)', '"arena.Bytes": (8, 8)'))
    edit("docs/PLAN.md", ("`rt.Iface`, `rt.Func`\nor `rt.Str`. `rt.Map` and `rt.Slice` are gone already.", "`rt.Iface` or\n`rt.Func`. `rt.Map`, `rt.Slice` and `rt.Str` are gone already."))


if __name__ == "__main__":
    main()
