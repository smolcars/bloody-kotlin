import re
from collections import defaultdict
from pathlib import Path

# A function that only writes one field, also one of a record inside of the record.
SETTER = re.compile(r"^(?:pub |priv )?fn (\w+Ptr)\.(set_\w+)\((\w+): [\w.<>]+, (?:move )?(\w+): .*?\) needs \{ arena\.Memory \} \{ ((?:\w+\.)?\w+)((?:\.child\([\w.]+\))*)\.write\(\3\.h, \4\) \}\n", re.M)
ANY = re.compile(r"^\s*(?:pub |priv )?fn ((?:\w+(?:<[^>(\n]*>)?\.)+)(set_\w+)(?:<[^(\n]*>)?\(", re.M)


def way_of(m, field):
    """The path from the record to the field that a setter writes; `field` gives the name for a constant."""
    return ".".join(field(step) for step in [m[5], *re.findall(r"\.child\(([\w.]+)\)", m[6])])


def unclear_setters(root):
    """The names of setters that write different fields, depending on the type, or do more on one type."""
    ways, declared = defaultdict(set), defaultdict(int)
    for path in [*(Path(root) / "compiler").rglob("*.blood"), *(Path(root) / "rt").rglob("*.blood")]:
        text = path.read_text()
        for m in SETTER.finditer(text):
            ways[m[2]].add(way_of(m, lambda step: step.split(".")[-1].split("_", 1)[1]))
            declared[m[2]] -= 1
        for m in ANY.finditer(text):
            declared[m[2]] += 1
    return {name for name, all_ways in ways.items() if len(all_ways) > 1 or declared[name]}

# A function that only reads one field. The script for the reads left those that are called as `types.ClassSymPtr.Name(c)`.
GETTER = re.compile(r"^(?:pub |priv )?fn (\w+Ptr)\.((?:r#)?\w+)\((\w+): \w+\) -> [^{]+ needs \{ arena\.Memory \} \{ ((?:\w+\.)?\w+)((?:\.child\([\w.]+\))*)\.read\(\3\.h\) \}\n", re.M)
