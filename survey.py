import re
from pathlib import Path

# A function that only reads one field, also one of a record inside of the record.
GETTER = re.compile(r"^(?:pub |priv )?fn (\w+Ptr)\.((?:r#)?\w+)\((\w+): \w+\) -> [^{]+ needs \{ arena\.Memory \} \{ ((?:\w+\.)?\w+)((?:\.child\([\w.]+\))*)\.read\(\3\.h\) \}\n", re.M)


def getters_of(root):
    """The names of these functions."""
    return {m[2].removeprefix("r#") for path in (Path(root) / "compiler").rglob("*.blood") for m in GETTER.finditer(path.read_text())}
