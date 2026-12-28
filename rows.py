#!/usr/bin/env python3
"""rows.py: replaces rt.Slice with arena.Row in the checkout that it runs in, and prints what it left."""
from pathlib import Path
import re
import shutil
import subprocess

from grow import done, lists
from native import Names, native
from runtime import code, edit, fields, runtime, types

HERE = Path(__file__).resolve().parent


def rest():
    """The places that no rule covers."""
    edit("compiler/check/trees.blood", ("items.len.", "items.count."), ("items.off", "items.at"),
         ("{ off: copy, len: items.len, cap: items.len }", "{ at: copy, count: items.count, room: items.count }"))
    edit("compiler/codegen/signature_writer.blood", ("return w.out.with('*')", "return w.out.push('*')"))
    # A method of a type from another package now.
    edit("compiler/classfile/code_handles.blood", ("fn arena.Ref.check(p", "fn stop_if_full(p"), ("    constants.check()", "    stop_if_full(constants)"), ("code.get().pool.check()", "stop_if_full(code.get().pool)"))
    edit("compiler/classfile/class_handles.blood", ("class.get().constants.check()", "stop_if_full(class.get().constants)"))
    edit("rt/os_tests.blood", ("kinds, err).len == 0", "kinds, err).len() == 0"), ("env.len.to_i64()", "env.len()"), ("names.len == 2 && n.len == 2", "names.count == 2 && n.count == 2"))
    edit("rt/str_tests.blood", ("raw.off", "raw.at"))
    edit("compiler/syntax/parts.blood", ("items.off", "items.at"), ("items.len.", "items.count."))
    for path in ("NOTICE.md", "docs/INDEPENDENCE.md"):
        text = Path(path).read_text()
        Path(path).write_text(re.sub(r"rt/(order|scan)\.blood", r"rt/arena/\1.blood", text))
    edit("docs/PLAN.md", ("`rt.Str` or `rt.Slice`. `rt.Map` is gone already.", "or `rt.Str`. `rt.Map` and `rt.Slice` are gone already."), ("`rt.Iface`, `rt.Func`,", "`rt.Iface`, `rt.Func`"))
    edit("compiler/interop/interop_test_.blood", ("r#view = arena.Row.lasting<u8>(p.h, 2)", "r#view = arena.Row.lit<u8>(rt.addr(p.h), 2)"),
         (" || r#view.cap() != 2", ""), (" || !arena.Row.lasting<u8>((rt.Ptr<u8> {}).h, 0).is_nil()", ""), ("part.off", "part.at"), ("{}).off", "{}).at"))
    edit("tools/test_layouts.py", ('"rt.Slice": (16, 8)', '"arena.Row": (16, 8)'), (r"rt\.Slice|arena\.Table", r"arena\.(?:Row<(?!library\.)|Table)"))

def main():
    runtime()
    files = sorted([*Path("compiler").rglob("*.blood"), *Path("rt").rglob("*.blood")])
    rows = Names({path: path.read_text() for path in files if path.parts[0] == "compiler"})
    for path in files:
        inside = path.parent == Path("rt/arena")
        if inside and path.name != "table.blood" and path.name != "table_tests.blood":
            continue
        own = r"(?:rt\.)?" if path.parts[0] == "rt" else r"rt\."
        here = "" if inside else "arena."
        old = path.read_text()
        is_row = None if path.parts[0] == "rt" else rows.test(path, old)
        s = lists(old, here + "Row") if re.search(r"Slice\b|push|sub3", old) else old
        s = code(s, lambda p: types(p, here, own))
        if is_row:
            s = native(s, is_row)
        s = re.sub(r"\{ let (t\d+_) = ([^;{}\n]+); (arena\.Row\.zeros<[^{}\n]*?>)\(\1\) \}", r"\3(\2)", s)
        s = re.sub(r"\brt\.slice_of\b(?=[<(])", "arena.Row.of", s)  # those between the parts of a text
        s = re.sub(r"(Row<[\w.]+> \{) off: ([^{}\n]*?), len: (\d+), cap: (\d+) \}", r"\1 at: \2, count: \3, room: \4 }", s)
        if path.parts[0] == "rt" and not inside:
            s = code(s, fields)
        s = re.sub(r"\brt\.seq\.(?=(?:repeated|erase|reverse|insert|compact|search|ordered|compare_ints)\b)", "arena.Row.", s)
        s = s.replace("rt.seq.first_true", "arena.first_true")
        if s != old:
            path.write_text(s)
    for f in (HERE / "arena").glob("*.blood"):
        shutil.copy(f, f"rt/arena/{f.name}")
    rest()
    print(dict(done))
    shutil.copy(HERE / "lost_values.py", "tools/test_lost_values.py")
    raise SystemExit(subprocess.run(["python3", "-m", "unittest", "tools/test_lost_values.py"]).returncode)


main()
