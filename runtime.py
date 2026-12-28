"""The first half of rows.py: moves compiler/arena below rt/, and the functions for lists from rt to arena."""
from pathlib import Path
import re
import subprocess

RT = Path("rt")
MOVED = ("slice", "predicates", "order", "scan", "sorted", "sequence")
ROW = "arena.Row"


def names(files):
    """The functions, types and constants that these files declare on their own."""
    out = set()
    for f in files:
        out |= set(re.findall(r"(?m)^(?:pub |priv )?(?:fn|struct|enum|const|trait|bundle) (\w+)\b(?!\.)", f.read_text()))
    return out


def code(text, change):
    """Applies `change` to what is neither a text nor a comment."""
    out = []
    for line in text.split("\n"):
        parts = re.split(r'("(?:[^"\\]|\\.)*"|\'(?:[^\'\\]|\\.)\'|//.*$)', line)
        out.append("".join(p if i % 2 else change(p) for i, p in enumerate(parts)))
    return "\n".join(out)


FREE = {"slice_of": "of", "slice_of_words": "of", "joined": "joined", "filled": "filled", "slice_at": "at_handle", "slice_from_ptr": "lasting"}
FIELDS = {"off": "at", "cap": "room"}


def types(s, here, own="rt\\."):
    """Slice -> Row. `here` is the prefix that the code needs for arena's names."""
    for old, new in FREE.items():
        s = re.sub(rf"(?<![\w.]){own}{old}\b(?=[<(])", f"{here}Row.{new}", s)
    s = re.sub(r"(?<![\w.])(?:rt\.)?Slice\.lit\b", f"{here}Row.lit", s)
    s = re.sub(r"(?<![\w.])(?:rt\.)?Slice\.nil<([^()\n]*)>\(\)", rf"{here}Row<\1> {{}}", s)
    s = re.sub(r"(?<![\w.])(?:rt\.)?Slice\.nil\(\)", f"{here}Row {{}}", s)
    s = re.sub(r"(?<![\w.])(?:rt\.)?Slice\b(?=[<.])", f"{here}Row", s)
    return s


def fields(s):
    s = re.sub(r"(Row<[^{}\n]*> \{) off: ([^{}\n]*?), len: ([^{}\n]*?), cap: ([^{}\n]*?) \}", r"\1 at: \2, count: \3, room: \4 }", s)
    s = re.sub(r"\b(s|r|t|b|a|p|dst|src|data|part|items)\.off\b", r"\1.at", s)
    s = re.sub(r"\b(s|r|t|b|a|p|dst|src|data|part|items)\.cap\b(?!\()", r"\1.room", s)
    return re.sub(r"\b(s|r|t|b|a|p|dst|src|data|part|items)\.len\b(?!\()", r"\1.count", s)


PANICS = """
/// Whether indexes are checked. A release that has passed all tests can turn it off.
pub const CHECK: bool = true

/// The index of an element of an array with `n` elements.
@inline(always)
pub fn index(i: i64, n: i64) -> u64 needs { Go } {
    if CHECK && i.to_u64() >= n.to_u64() { panic_index(i, n) }
    i.to_u64()
}

/// The end when a list can't have this many elements.
@inline(always)
pub fn panic_make() needs { Go } {
    make_panics()
    never()
}
@cold
priv fn make_panics() needs { Go } { panic_runtime(Str.of("makeslice: len out of range")) }
"""

MESSAGES = """
priv fn check_messages() needs { Go, std.test.Asserts } {
    assert index(2, 3) == 2
    assert index_message(3, 3).to_str() == "index out of range [3] with length 3" && index_message(-1, 3).to_str() == "index out of range [-1]"
    assert slice_message(0, 6, 5, "capacity").to_str() == "slice bounds out of range [:6] with capacity 5"
    assert slice_message(4, 2, 5, "capacity").to_str() == "slice bounds out of range [4:2]" && slice_message(-1, 3, 5, "length").to_str() == "slice bounds out of range [-1:]"
    assert slice_message(0, -1, 5, "length").to_str() == "slice bounds out of range [:-1]"
}

test "messages for wrong indexes" {
    provide { std.Unsafe, C } {
        let t = boot("", 0)
        provide { Thread.Live(t) } { check_messages() }
    }
}
"""


def edit(path, *pairs):
    s = Path(path).read_text()
    for old, new in pairs:
        assert old in s, (path, old)
        s = s.replace(old, new)
    Path(path).write_text(s)


def cut(path, start, end, more=0):
    s = Path(path).read_text()
    i = s.index(start)
    j = s.index(end, i) + more if end else len(s)
    Path(path).write_text(s[:i] + s[j:])


def git(*args):
    subprocess.run(["git", *args], check=True)


def runtime():
    """The runtime itself. What is below rt/arena is written by hand."""
    git("mv", "compiler/arena", "rt/arena")
    for name in MOVED:
        git("mv", f"rt/{name}.blood", f"rt/arena/{'row' if name == 'slice' else name}.blood")
    git("mv", "rt/slice_tests.blood", "rt/arena/row_tests.blood")
    output = Path("rt/output.blood")
    s = output.read_text()
    here = "\n/// Ends the program when there is no heap to work with."
    assert here in s
    output.write_text(s.replace(here, PANICS + here))
    Path("rt/output_tests.blood").write_text("namespace rt\n" + MESSAGES)
    edit("rt/bytes.blood", ("pub fn address_of(bytes: [u8]) -> u64 needs { Go } {\n    store<[u8]>(tb(TB_PAIR), move bytes)",
                            "pub fn address_of<T: std.Copy>(values: [T]) -> u64 needs { Go } {\n    store<[T]>(tb(TB_PAIR), move values)"),
         ("where bytes start", "where values start"))
    edit("rt/utf8.blood", ("priv fn scalar_count", "pub fn scalar_count"))
    for name in ("first_rune", "last_rune", "rune_count"):
        cut("rt/utf8.blood", f"pub fn Slice.{name}", "\n", 1)
    cut("rt/utf8.blood", "\npub fn Slice.append_rune", None)
