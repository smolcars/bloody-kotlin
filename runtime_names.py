#!/usr/bin/env python3
"""Give the runtime's functions the names that Blood's own library uses. Run it in the root of a checkout, as often as you like.
names.md says how to move an open branch."""
from pathlib import Path
import re
import subprocess

TEXTS = {   # methods of texts and lists, which have these names nowhere else
    "has_prefix": "starts_with", "has_suffix": "ends_with", "trim_prefix": "without_prefix", "trim_suffix": "without_suffix",
    "contains_rune": "contains_char", "first_rune": "first_char", "last_rune": "last_char", "rune_at": "char_at", "from_rune": "from_char",
    "with_rune": "with_char", "map_runes": "map_chars", "valid_rune": "is_char", "rune_width": "char_width", "rune_start": "starts_char",
    "put_rune": "put_char", "decode_rune": "decode_char", "check_runes": "check_chars", "RUNE_ERROR": "REPLACEMENT_CHAR",
}
THREADS = {"try_go": "try_start_work", "go_up_to": "start_work_up_to", "go": "start_work"}
BY_HAND = {  # changes on lines that the names change too, so that a merge finds them in your files
    "tools/proof/check_sources.blood": [("PURE: [str; 13]", "PURE: [str; 14]"), ('"concat3", "erase",', '"concat3", "without", "with_at",')],
    "rt/arena/bytes_tests.blood": [("// Every rune survives", "// Every character survives")],
}
WORDS = re.compile(rf"(?<![\w$])({'|'.join(TEXTS)})\b")
BOOT = re.compile(r"\b((?:rt\.)?boot)\((?:\"\"|\"h\"|\[\]), ")

for name in subprocess.run(["git", "ls-files", "*.blood"], capture_output=True, text=True, check=True).stdout.split():
    path = Path(name)
    if not path.exists() or name.startswith("tests/"):
        continue
    old = text = path.read_text()
    text = WORDS.sub(lambda m: TEXTS[m[1]], text)
    text = BOOT.sub(r"\1(", text)
    if name.startswith("rt/") or name == "compiler/parallel/work.blood":
        text = re.sub(r"(?<![\w.\"])((?:rt\.)?)(try_go|go_up_to|go)\((?!\))", lambda m: m[1] + THREADS[m[2]] + "(", text)
    if name.startswith("compiler/javasrc/"):
        text = re.sub(r"(?<![\w.])rune\(", "char_at(", text)
    for before, after in BY_HAND.get(name, []):
        text = text.replace(before, after)
    if text != old:
        path.write_text(text)
        print(name)
if Path("compiler/text/runes.blood").exists():
    subprocess.run(["git", "mv", "compiler/text/runes.blood", "compiler/text/characters.blood"], check=True)
