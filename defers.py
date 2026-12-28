#!/usr/bin/env python3
"""Turn Go's deferred calls into Blood's `defer {}`: python3 defers.py [REPOSITORY]. Safe to run again."""
import re, sys
from collections import Counter
from pathlib import Path

ROOT = Path(sys.argv[1] if len(sys.argv) > 1 else ".")
SKIP = ("compiler/syntax/", "compiler/psi/", "compiler/lower/", "compiler/gen/")
files = {f.relative_to(ROOT).as_posix(): f.read_text() for f in (ROOT / "compiler").rglob("*.blood")}
before = dict(files)
FN = re.compile(r"^(?:pub |priv )?fn (\S+?)\((.*?)\)[^\n]*\{\n(.*?)^\}\n", re.M | re.S)
CALL = re.compile(r"^( *)rt\.defer_call\((.*)\)$")
CASES = "compiler/gen/call.blood"
case = {n: f for n, f in re.findall(r"priv fn call_case(\d+)\(f: rt\.Func\) needs \{ rt\.Go \} \{ (\S+?)\(f\.env\(\)\) \}\n", files[CASES])}
where = {}
for p, s in files.items():
    ns = re.search(r"^namespace (\S+)", s, re.M)
    for m in FN.finditer(s):
        if ns: where[f"{ns[1]}.{m[1]}"] = (p, m[2], m[3])
report = Counter()
notes = []


def split(text):
    """The parts between commas that aren't inside brackets."""
    parts, depth, start, quoted, i = [], 0, 0, False, 0
    while i < len(text):
        c = text[i]
        if quoted:
            if c == "\\": i += 1
            elif c == '"': quoted = False
        elif c == '"': quoted = True
        elif c in "([{<" and not (c == "<" and text[i + 1:i + 2] in " <="): depth += 1
        elif c in ")]}>" and not (c == ">" and text[i - 1:i] in " =-"): depth -= 1
        elif c == "," and depth == 0:
            parts.append(text[start:i].strip()); start = i + 1
        i += 1
    return parts + [text[start:].strip()]


def env(e):
    """The types and the values that a call gets, or None."""
    m = re.fullmatch(r"rt\.Ptr\.(?:at|new)<(.*)\.h", e)
    if not m: return None
    parts, text = [], m[1]
    depth = 1
    for i, c in enumerate(text):
        if c == "<": depth += 1
        elif c == ">" and text[i - 1] not in "-=": depth -= 1
        if depth == 0: break
    kind, args = text[:i], text[i + 2:-1]
    if m[0].startswith("rt.Ptr.at"): args = ", ".join(split(args)[1:])
    if kind.startswith("("):
        return split(kind[1:-1]), split(args[1:-1])
    return [kind], [args]


def callee(name):
    """The parameters and the statements of a deferred function."""
    if name not in where: return None
    p, params, body = where[name]
    if params != "env: u32": return None
    first, _, rest = body.partition("\n")
    m = re.fullmatch(r" *let (\(.*?\)|\w+) = (.*)", first)
    if not m or "env" not in m[2] or re.search(r"\benv\b", rest): return None
    names = split(m[1][1:-1]) if m[1][0] == "(" else [m[1]]
    if t := re.fullmatch(r"\(rt\.Ptr<(.*)> \{ h: env \}\)\.get\(\)", m[2]):
        return names, None, rest
    if t := re.fullmatch(r"([\w.]+(?:<.*>)?) \{ h: env \}", m[2]):
        return names, t[1], rest
    return None


def zero(kind):
    if kind == "bool": return "false"
    if re.fullmatch(r"[iu]\d+", kind): return "0" + kind
    return kind + " {}"


def rename(body, old, new):
    return re.sub(rf"(?<![\w.]){re.escape(old)}\b(?!: )", lambda _: new, body)


def convert(p, name, lines):
    """One function's lines, or why not."""
    text = "\n".join(lines)
    if "rt.recovering(" in text: return "recovers"
    if "let mark_ = rt.defer_mark()" not in text: return "has its own mark"
    count = 0
    n = 0
    while n < len(lines):
        m = CALL.match(lines[n])
        if not m:
            n += 1; continue
        pad = m[1]
        f = re.fullmatch(r"rt\.Func\.of\((\w+), (.*)\)", m[2])
        if not f or f[1] not in case: return f"unknown call {m[2][:50]}"
        c = callee(case[f[1]])
        if not c: return f"callee {case[f[1]]}"
        names, kind, body = c
        got = env(f[2])
        if kind is None and got: kinds, values = got
        elif kind and f[2].endswith(".h"): kinds, values = [kind], [f[2][:-2]]
        else: return f"env {f[2][:60]} for {case[f[1]]}"
        if len(names) != len(values): return f"{names} for {values}"
        openers, depth = [], len(pad)
        for k in range(n - 1, 0, -1):
            d = len(lines[k]) - len(lines[k].lstrip())
            if lines[k].strip() and d < depth:
                openers.append((k, lines[k].strip())); depth = d
            if depth == 4 and openers or len(pad) == 4: break
        # Go's `switch` with a `break` became a `loop` that runs once.
        if any(re.match(r"(for|while)\b", o) or o == "loop {" and name != "CheckerPtr_narrowing_body" for _, o in openers): return "in a loop"
        if any(re.search(r"\{ .*=>$", o) for _, o in openers): return "in a closure"
        nested = len(pad) > 4
        top = openers[-1][0] if nested else n
        # The first statement of a chain such as `} else {`.
        while nested and lines[top].startswith("    }"):
            top -= 1
            while not re.match(r"    \S", lines[top]): top -= 1
        count += 1
        ends = "\n".join(lines[n + 1:])
        head = "\n".join(lines[:top])
        local = set(re.findall(r"\blet (\w+)", body)) | {x for t in re.findall(r"\blet \((.*?)\)", body) for x in split(t)}
        saved, hoisted, block = [], [], body.rstrip("\n")
        mapping = []
        for i, (a, v, t) in enumerate(zip(names, values, kinds)):
            if a == "_" or not re.search(rf"(?<![\w.]){a}\b", body): continue
            plain = re.fullmatch(r"\w+", v) and not v[0].isdigit() and v not in local
            stable = plain and not re.search(rf"(^\s*{v}(\.\w+)* [-+*|&]?= |\bmut {v}\b|\(.*\b{v}\b.*\) = )", ends, re.M)
            # A new variable of the same name in between, or one that only the block knows.
            seen = plain and (not nested or re.search(rf"^    let {v}\b|^    let \([^)]*\b{v}\b", head, re.M) or re.search(rf"\b{v}: ", lines[0])) \
                and not (nested and re.search(rf"\blet (\([^)]*)?\b{v}\b", "\n".join(lines[top:n])))
            if stable and seen:
                mapping.append((a, v)); continue
            new = f"{a.rstrip('_')}_at{count}_"
            mapping.append((a, new))
            if nested:
                hoisted.append(f"    let {new}: {t} = {zero(t)}")
                saved.append(f"{pad}{new} = {v}")
            else:
                saved.append(f"{pad}let {new} = {v}")
        for a, new in mapping: block = rename(block, a, f"\0{new}\0")
        block = block.replace("\0", "")
        block = "\n".join(l for l in block.split("\n"))
        stated = [l for l in block.split("\n") if l.strip()]
        if re.search(r"\breturn\b", block): return f"{case[f[1]]} returns early"
        if nested:
            flag = f"deferred{count}_"
            inner = [f"    let {flag} = false", *hoisted]
            if len(stated) == 1: inner.append(f"    defer {{ if {flag} {{ {stated[0].strip()} }} }}")
            else: inner += ["    defer {", f"        if {flag} {{", *("        " + l for l in stated), "        }", "    }"]
            lines[n:n + 1] = [*saved, f"{pad}{flag} = true"]
            lines[top:top] = inner
            n += len(inner)
        else:
            inner = [f"    defer {{ {stated[0].strip()} }}"] if len(stated) == 1 else ["    defer {", *("    " + l for l in stated), "    }"]
            lines[n:n + 1] = [*saved, *inner]
        report["nested" if nested else "plain"] += 1
        used.add(f[1])
    drop = {"    let mark_ = rt.defer_mark()", "    defer { rt.defer_end(mark_) }"}
    lines[:] = [l for l in lines if l not in drop]
    if not any("frame_." in l for l in lines):
        lines[:] = [l for l in lines if not re.fullmatch(r"    let frame_ = rt\.frame\(\d+\)|    defer \{ rt\.unframe\(frame_\) \}", l)]
    return None


used = set()
for p in sorted(files):
    if p.startswith(SKIP) or "defer_call" not in files[p]: continue
    out, at, s = [], 0, files[p]
    for m in FN.finditer(s):
        if "rt.defer_call(" not in m[0]: continue
        lines = m[0].split("\n")
        if why := convert(p, m[1], lines): notes.append(f"{p}: {m[1]}: {why}")
        else:
            out += [s[at:m.start()], "\n".join(lines)]; at = m.end()
    files[p] = "".join(out) + s[at:]

# The functions and their numbers that nobody uses now.
# A number means something else in the calls with arguments, so only these say that `gen.call` runs it.
numbers = set(re.findall(r"(?:defer_call|recovering|submit|prepare|go|on_panic|undoable|gen\.call)\(rt\.Func\.of\((\d+)\b", "\n".join(files.values())))
for n in sorted(used, key=int):
    if n in numbers:
        notes.append(f"case {n} ({case[n]}) is still used"); continue
    s = files[CASES]
    s = re.sub(rf"(?:@inline\(never\)\n)?(?:@overflow\(wrap\)\n)?priv fn call_case{n}\(.*\n\n?", "", s)
    files[CASES] = re.sub(rf"\n        {n} => \{{ call_case{n}\(.*", "", s)
    report["cases"] += 1
words = Counter(w for s in files.values() for w in re.findall(r"\w+", s))
for n in used - numbers:
    p, _, _ = where[case[n]]
    s = files[p]
    short = case[n].rsplit(".", 1)[1]
    m = re.search(rf"^(?:pub |priv )?fn (?:\w+\.)*{short}\(env: u32\)[^\n]*\{{\n.*?^\}}\n\n?", s, re.M | re.S)
    if words[short] > 1 or not m:
        notes.append(f"{case[n]} stays: {words[short]} uses"); continue
    lines = s[:m.start()].split("\n")[:-1]
    while lines and lines[-1].startswith(("//", "@")): lines.pop()
    files[p] = "\n".join(lines) + "\n" + s[m.end():]
    report["functions"] += 1
for p, s in files.items():
    if s != before[p]: (ROOT / p).write_text(s)
print(dict(report)); print("\n".join(notes))
