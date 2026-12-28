"""Turns `x = x.push(v)` into `x.push(v)`, and any other use of the longer list into `x.with(v)`."""
from collections import Counter
import re

done = Counter()
GROW = r"push_all|push2|push3|push_zeros|append_bytes|append_rune|push"
VALUE = {"push": "with", "push_all": "with_all", "append_rune": "with_rune", "append_bytes": "with_values"}
PLACE = {"push": "push", "push_all": "push_all", "append_rune": "push_rune", "append_bytes": "append"}
PATH = r"[\w#]+(?:\.[\w#]+)*"


def closing(s, i):
    pairs, depth, quoted = {"(": ")", "<": ">", "[": "]", "{": "}"}, 0, False
    opener, closer = s[i], pairs[s[i]]
    while i < len(s):
        c = s[i]
        if quoted:
            if c == "\\":
                i += 1
            elif c == '"':
                quoted = False
        elif c == '"':
            quoted = True
        elif c == "'" and re.match(r"'(\\.|[^\\'])'", s[i:i + 4]):
            i += len(re.match(r"'(\\.|[^\\'])'", s[i:i + 4])[0]) - 1
        elif c == "/" and s[i:i + 2] == "//":
            i = s.index("\n", i)
        elif c == opener:
            depth += 1
        elif c == closer and not (c == ">" and s[i - 1] in "-="):
            depth -= 1
            if depth == 0:
                return i + 1
        i += 1
    raise ValueError(s[:80])


def arguments(s):
    """Splits what is between the brackets of a call."""
    out, start, i = [], 0, 0
    while i < len(s):
        if letter := re.compile(r"'(\\.|[^\\'])'").match(s, i):
            i = letter.end()
            continue
        if s[i] in "([{":
            i = closing(s, i)
            continue
        if s[i] == '"':
            i = re.compile(r'"(?:[^"\\]|\\.)*"').match(s, i).end()
            continue
        if s[i] == ",":
            out.append(s[start:i].strip())
            start = i + 1
        i += 1
    return [*out, s[start:].strip()]


def raw(text):
    return f"{text}.raw()" if re.fullmatch(r"[\w.#]+(\(.*\))?(\.\w+\(.*\))*", text, re.S) else f"({text}).raw()"


def call(kind, args, words):
    if kind in ("push2", "push3"):
        return ("with_values" if words is VALUE else "append"), f"[{args}]"
    if kind == "push_zeros":
        return ("with_all" if words is VALUE else "push_all"), f"arena.Row.zeros({args})"
    return words[kind], args


def mentions(path, args):
    return re.search(rf"(?<![\w.]){re.escape(path.split('.')[0])}\b(?!: )", args)


def in_text(s, i):
    line = s[s.rfind("\n", 0, i) + 1:i]
    return len(re.findall(r'(?<!\\)"', re.sub(r"'\\?.'", "", line))) % 2 == 1 or "//" in line


def strings(s):
    """rt.push_str(list, text)"""
    while m := re.search(r"(?<![\w.])(?:rt\.)?push_str\(", s):
        i = m.start()
        end = closing(s, m.end() - 1)
        dst, text = arguments(s[m.end():end - 1])
        s = f"{s[:i]}{dst}.append_bytes({raw(text)}){s[end:]}"
        done["texts"] += 1
    return s


def places(s):
    """x = x.push(v)"""
    pattern = re.compile(rf"(?m)(?P<before>^[ ]*|\{{ |=> |else )(?P<x>{PATH}) = (?P=x)(?=\.(?:{GROW})\()")
    at = 0
    while m := pattern.search(s, at):
        at = m.end()
        if in_text(s, m.start("x")):
            continue
        calls, i = [], m.end()
        while c := re.compile(rf"\.({GROW})\(").match(s, i):
            end = closing(s, c.end() - 1)
            calls.append((c[1], s[c.end():end - 1]))
            i = end
        if not re.match(r"\n| \}|$| //", s[i:]) or any(mentions(m["x"], args) for _, args in calls) or len(calls) > 1 and m["before"].strip():
            done["kept"] += 1
            continue
        new = f"\n{m['before']}".join("{}.@{}({})".format(m["x"], *call(kind, args, PLACE)) for kind, args in calls)
        s = s[:m.start("x")] + new + s[i:]
        at = m.start("x") + len(new)
        done["places"] += 1
    return s


def statement(s, i):
    """Whether the call at `i` stands alone, as those that change a list in place do."""
    line = s[s.rfind("\n", 0, i) + 1:i]
    receiver = re.search(r"(?:^\s*|\{ |=> |else )((?:[\w#]+)(?:\.[\w#]+|\[[^\]]*\]|\([^()]*\))*)$", line)
    end = closing(s, s.index("(", i))
    return bool(receiver) and not re.match(r"\s*return\b(?!.*\{ \w+ => )", line) and bool(re.match(r"\??(\n| \}|$| //|,\n|; )", s[end:]))


def head(s, i):
    """The first line of the function around `i`."""
    start = max(s.rfind(f"\n{word}fn ", 0, i) for word in ("", "pub ", "priv ")) + 1
    return s[start:s.index("\n", start)] if start else ""


def around(s, i):
    """The first lines of the blocks around `i`, from the inside out."""
    at = s.rfind("\n", 0, i) + 1
    depth = re.compile(r" *").match(s, at).end() - at
    while at > 0 and depth > 0:
        start = s.rfind("\n", 0, at - 1) + 1
        line, at = s[start:at - 1], start
        margin = len(line) - len(line.lstrip())
        if line.strip() and margin < depth:
            depth = margin
            yield line


def assigned(s, i, stop):
    """Whether the call at `i` is the last thing in a branch of `x = match ..` or `x = if ..`."""
    def indent(line):
        return len(line) - len(line.lstrip())
    at = s.rfind("\n", 0, i) + 1
    own = s[at:stop]
    after = s[stop + 1:s.find("\n", stop + 1)]
    if " => " not in own and indent(after) >= indent(own):
        return False
    while at > 0:
        start = s.rfind("\n", 0, at - 1) + 1
        line, at = s[start:at - 1], start
        if line.strip() and indent(line) < indent(own) and not re.match(r"\s*\} else ", line):
            return bool(re.match(r"\s*(let )?[\w.]+ = (match|if) .*\{$|\s*return (match|if) .*\{$", line))
    return False


def result(s, i):
    """Whether the call at `i` is the value of a function or of an `if`."""
    line = s[s.rfind("\n", 0, i) + 1:i]
    if re.match(r"\s*(let )?[\w.]+ = (if|match) ", line):
        return True
    end = closing(s, s.index("(", i))
    stop = s.index("\n", end)
    if assigned(s, i, stop):
        return True
    if not re.fullmatch(r"( \}( else \{.*\})?)?", s[end:stop]):
        return False
    # Only closing braces and the other branches of a `match` may follow.
    while not s.startswith("\n}\n", stop):
        start, stop = stop + 1, s.index("\n", stop + 1)
        if not re.fullmatch(r" +\}| +\S.* => .*", s[start:stop]):
            return False
    # Loops and callbacks have no value.
    own = re.sub(r"\{ \w+(, \w+)* => [^{}]*\}", "", s[s.rfind("\n", 0, i) + 1:i])
    if re.search(r"^\s*(for|while|loop)\b|\{ \w+ => ", own) or any(re.match(r"\s*(for|while|loop)\b", line) for line in around(s, i)):
        return False
    return "->" in head(s, i)


def values(s):
    at = 0
    pattern = re.compile(rf"\.({GROW})\(")
    while m := pattern.search(s, at):
        at = m.end()
        named = re.search(r"\bfn [\w.<>]*$", s[s.rfind("\n", 0, m.start()) + 1:m.start()])
        if m[1] == "push" and len(arguments(s[m.end():closing(s, m.end() - 1) - 1])) > 1:
            continue  # something else, like the stack of a walk
        if named or in_text(s, m.start()) or m[1] == "push" and statement(s, m.start()) and not result(s, m.start()):
            continue
        if m[1] in ("push2", "push3", "push_zeros"):
            end = closing(s, m.end() - 1)
            name, args = call(m[1], s[m.end():end - 1], VALUE)
            s = f"{s[:m.start()]}.{name}({args}){s[end:]}"
        else:
            s = f"{s[:m.start()]}.{VALUE[m[1]]}({s[m.end():]}"
        done["values"] += 1
        at = m.start() + 2
    return s


def makes(s, row):
    pattern = re.compile(r"(?<![\w.])(?:rt\.)?Slice\.make(?=[<(])")
    at = 0
    while m := pattern.search(s, at):
        at = m.end()
        if in_text(s, m.start()):
            continue
        i = closing(s, m.end()) if s[m.end()] == "<" else m.end()
        end = closing(s, i)
        kind, given = s[m.end():i], arguments(s[i + 1:end - 1])
        count, room = given
        new = f"{row}.zeros{kind}({count})" if count == room else f"{row}.with_room{kind}({room})" if count in ("0", "0i64") else f"{row}.zeros{kind}({room}).sub(0, {count})"
        s = s[:m.start()] + new + s[end:]
    return s


def parts(s):
    """x.sub3(a, b, b)"""
    at = 0
    while (i := s.find(".sub3(", at)) >= 0:
        end = closing(s, i + 5)
        a, b, c = arguments(s[i + 6:end - 1])
        at = i + 1
        if b == c:
            s = f"{s[:i]}.clipped_part({a}, {b}){s[end:]}"
        else:
            print("SUB3", s[i - 40:end].strip())
    return s


def lists(s, row):
    # The mark keeps `values` from the calls that `places` has made: they were assignments.
    return re.sub(r"\.@(\w+\()", r".\1", values(places(strings(parts(makes(s, row))))))
