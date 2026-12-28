"""The code that used arena.Row before counts with u64."""
from collections import defaultdict
from pathlib import Path
import re

from grow import arguments, closing, head

ROW = re.compile(r"(?:pub |priv )?(\w+): (?:mut )?arena\.Row<")


STRUCT = re.compile(r"(?ms)^(?:pub |priv )?(?:linear )?struct (\w+)(?:<[^>\n]*>)? \{(\n.*?\n|[^\n]*)\}$")
FIELD = re.compile(r"(?m)(?:^|[,{]|\bpub |\bpriv )\s*(\w+): ([\w.]+|\[)")


# Names that stand for something else too, in a variable whose type isn't in the first line of the function.
YES = {("classfile/code_handles", "code", "locals"), ("check/javaload", "class", "methods"), ("check/javasignature", "class", "bounds"),
       ("classfile/class_handles", "c", "methods"), ("check/metro_members", "", "parameters"), ("classfile/annotation", "", "values"),
       ("codegen/edge", "", "visible"), ("codegen/edge", "", "invisible"), ("codegen/types", "", "lambdas"), ("check/javaload", "class", "bounds"),
       ("check/javaload", "written", "methods"), ("classfile/class", "", "parameters"), ("classfile/code", "c", "locals"),
       ("classfile/labels", "first", "stack"), ("classfile/labels", "state", "stack"), ("driver/workers", "", "failed"), ("check/kotlinbuiltin", "file", "methods"),
       ("check/kotlinpackage", "r", "classes"), ("check/kotlinpackage", "r", "parts")}
NO = {("classfile/pool", "", "starts"), ("library/annotated", "class", "methods")}


class Names:
    """The names that code gives to a list of the arena, and to nothing else."""

    def __init__(self, files):
        self.fields, self.of_struct = defaultdict(lambda: defaultdict(set)), defaultdict(dict)
        for path, old in files.items():
            for struct, body in STRUCT.findall(old):
                fields = {name: kind == "arena.Row" for name, kind in FIELD.findall(body)}
                self.of_struct[struct][path.parent] = fields
                for name, is_row in fields.items():
                    self.fields[name][path.parent].add(is_row)

    def test(self, path, old):
        """Whether a name in this file is such a list, by what is in front of it."""
        alone = {m[1] for m in ROW.finditer(old)} | set(re.findall(r"\blet (\w+)(?:: [^=\n]+)? = arena\.Row\b", old))
        other = set(re.findall(r"\b(\w+): (?:mut )?(?!(?:mut )?arena\.Row<)(?:[\w.]+<|\[)", old)) | set(re.findall(r"\blet (\w+) = (?!arena\.Row\b)", old))

        def is_row(s, i, name):
            owner = re.search(r"(\w+)(?:\.(?:now|get)\(\))?\.$", s[max(0, i - 60):i])
            hint = (f"{path.parent.name}/{path.stem}", owner[1] if owner else "", name)
            if hint in YES or hint in NO:
                return hint in YES
            if not re.search(r"[\w)\]]\.$", s[max(0, i - 2):i]):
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

        return is_row


def native(s, is_row):
    s = re.sub(r"\)\.at\((\w+)\.to_u64\(\)\)", r").at(\1)", s)
    at = 0
    pattern = re.compile(r"(?<![\w#])(\w+)\.(len|at|set|truncate)\(")
    while m := pattern.search(s, at):
        at = m.end()
        if not is_row(s, m.start(), m[1]):
            continue
        end = closing(s, m.end() - 1)
        inner = s[m.end():end - 1]
        if m[2] == "len":
            if s.startswith(".to_i64()", end):
                s = s[:end] + s[end + 9:]
            elif not re.match(r" (==|!=|>|<=) \d", s[end:]):
                s = f"{s[:m.end(1)]}.count.to_u64(){s[end:]}"
        elif m[2] == "at":
            if len(arguments(inner)) == 1:
                s = f"{s[:m.end(1)]}.view()[{inner}]{s[end:]}"
        else:
            i, comma, rest = inner.partition(",")
            i = i if i.isdigit() else f"{i}.to_i64()" if re.fullmatch(r"[\w.]+(\(\))?", i) else f"({i}).to_i64()"
            s = f"{s[:m.end()]}{i}{comma}{rest}{s[end - 1:]}"
    return s
