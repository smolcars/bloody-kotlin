"""The code that used arena.Bytes before counts with u64, and called the comparison `same`."""
from collections import defaultdict
import re

STRUCT = re.compile(r"(?ms)^(?:pub |priv )?(?:linear )?struct (\w+)(?:<[^>\n]*>)? \{(\n.*?\n|[^\n]*)\}$")
FIELD = re.compile(r"(?m)(?:^|[,{]|\bpub |\bpriv )\s*(\w+): ([\w.]+|\[)")
MINE = re.compile(r"\b(\w+): (?:mut )?arena\.Bytes\b(?!\.)|\blet (\w+)(?:: [^=\n]+)? = arena\.Bytes\b")
OTHER = re.compile(r"\b(\w+): (?:mut )?(?!(?:mut )?arena\.Bytes\b)(?:[\w.]+<|\[|[A-Za-z][\w.]*)|\blet (\w+) = (?!arena\.Bytes\b)")


def head(s, i):
    """The first line of the function around `i`."""
    start = max(s.rfind(f"\n{word}fn ", 0, i) for word in ("", "pub ", "priv ")) + 1
    return s[start:s.index("\n", start)] if start else ""


def flat(found):
    return {a or b for a, b in found}


def in_text(s, i):
    """Whether something is in a comment or a literal, and not in the code that a literal contains."""
    line = s[s.rfind("\n", 0, i) + 1:i]
    state, at = ["code"], 0
    while at < len(line):
        if state[-1] == "text":
            if line[at] == "\\":
                at += 1
            elif line[at] == '"':
                state.pop()
            elif line.startswith("${", at):
                state.append("{")
                at += 1
        elif m := re.compile(r"'(?:\\[^\n][^'\n]*|[^'\\\n])'").match(line, at):
            at = m.end() - 1
        elif line[at] == '"':
            state.append("text")
        elif line.startswith("//", at):
            return True
        elif line[at] == "{":
            state.append("{")
        elif line[at] == "}" and len(state) > 1:
            state.pop()
        at += 1
    return state[-1] == "text"


class Names:
    """The names that code gives to native bytes, and to nothing else."""

    def __init__(self, files):
        self.fields, self.of_struct = defaultdict(lambda: defaultdict(set)), defaultdict(dict)
        for path, old in files.items():
            for struct, body in STRUCT.findall(old):
                fields = {name: kind == "arena.Bytes" for name, kind in FIELD.findall(body)}
                self.of_struct[struct][path.parent] = fields
                for name, mine in fields.items():
                    self.fields[name][path.parent].add(mine)

    def test(self, path, old):
        """Whether a name in this file is such a text, by what is in front of it."""
        alone, other = flat(MINE.findall(old)), flat(OTHER.findall(old))

        def is_text(s, i, name):
            owner = re.search(r"(\w+)(?:\.(?:now|get)\(\))?\.$", s[max(0, i - 60):i])
            if not re.search(r"[\w)\]]\.$", s[max(0, i - 2):i]):
                line = head(s, i)
                if re.search(rf"\b{name}: (?:mut )?arena\.Bytes\b", line):
                    return True
                return name in alone - other
            kind = owner and re.search(rf"\b{owner[1]}: (?:mut )?(?:(\w+)\.)?(\w+?)(?:Ptr)?\b(?!\.)", head(s, i))
            if kind:
                known = self.of_struct.get(kind[2], {})
                package = path.parent.parent / kind[1] if kind[1] else path.parent
                if name in known.get(package, {}):
                    return known[package][name]
            places = self.fields.get(name, {})
            here = places.get(path.parent) or set().union(*places.values())
            return here == {True}

        return is_text


# Packages where `.text()` and `.same()` belong to native bytes, and the places that are something else.
OURS = ("check", "classfile", "codegen", "driver", "library", "inline")
NOT = {"text": r"\b(?:(?<!\w\.)s\.now\(\)|(?<!\.)map|why|problem|position|debug|debug\(\)|Nullness|settings|map\.get\(\)|declared_variance\([^\n]*\))$",
       "same": r"\b(a|there|omitted|known|a\[i\]|values\.at\(i\)|system\.types|t|types)$"}
HERE = {("check/richerrors", "same"): False, ("classfile/type", "same"): True, ("classfile/class", "same"): True,
        ("library/declared", "same"): True, ("inline/inline", "text"): False, ("classfile/code_handles", "text"): True}


def rest(s, path):
    """The calls after something else than a name."""
    if path.parent.name not in OURS:
        return s
    for call, new in (("text", ""), ("same", ".eq(")):
        end = r"\.text\(\)(?!\.view_of)" if call == "text" else r"\.same\("
        known = HERE.get((f"{path.parent.name}/{path.stem}", call))

        def change(m):
            if in_text(s, m.start()):
                return m[0]
            before = s[s.rfind("\n", 0, m.start()) + 1:m.start()]
            mine = not re.search(r"\b[A-Z]\w*$", before) and (known if known is not None else not re.search(NOT[call], before))
            return new if mine else m[0]

        s = re.sub(rf"(?<=[\w)\]]){end}", change, s)
    return s


def native(s, is_text):
    # The code of a method was the only one behind a call.
    s = re.sub(r"\.Code\(\)\.len\(\)(\.to_i64\(\))?", lambda m: ".Code().len()" if m[1] else ".Code().view().len()", s)
    pattern, at = re.compile(r"(?<![\w#])(\w+)\.(len|same|text)\("), 0
    while m := pattern.search(s, at):
        at = m.end()
        if in_text(s, m.start()) or not is_text(s, m.start(), m[1]):
            continue
        if m[2] == "same":
            s = f"{s[:m.end(1)]}.eq({s[m.end():]}"
        elif m[2] == "text" and s[m.end()] == ")" and not s.startswith(".view_of", m.end() + 1):
            s = s[:m.end(1)] + s[m.end() + 1:]
        elif m[2] == "len" and s.startswith(").to_i64()", m.end()):
            s = s[:m.end() + 1] + s[m.end() + 10:]
        elif m[2] == "len" and not re.match(r"\) (==|!=|>|<=) \d", s[m.end():]):
            s = f"{s[:m.end(1)]}.view().len({s[m.end():]}"
    return s
