"""Reading Blood code as text."""
import re
import sys


def code_only(text):
    """The text with its comments and literals blanked, except for the code in `${..}`."""
    out, inside, at = list(text), [], 0
    while at < len(text):
        c = text[at]
        if inside and inside[-1] in ("text", "raw"):
            if inside[-1] == "text" and (c == "\\" or text.startswith("$$", at)):
                out[at] = out[at + 1] = " "
                at += 2
                continue
            if c == '"':
                inside.pop()
            elif text.startswith("${", at) and inside[-1] == "text":
                inside.append("code")
                out[at] = " "
                at += 2
                continue
            elif c != "\n":
                out[at] = "_"
        elif text.startswith("//", at):
            end = text.find("\n", at)
            end = len(text) if end < 0 else end
            out[at:end] = " " * (end - at)
            at = end
            continue
        elif c == '"':
            inside.append("raw" if at and text[at - 1] == "r" and not (at > 1 and (text[at - 2].isalnum() or text[at - 2] == "_")) else "text")
        elif c == "'" and (m := re.match(r"'(?:\\u\{\w+\}|\\x\w\w|\\.|[^\\'])'", text[at:])):
            out[at + 1:at + len(m[0]) - 1] = "_" * (len(m[0]) - 2)
            at += len(m[0])
            continue
        elif c == "{" and inside:
            inside.append("code")
        elif c == "}" and inside:
            inside.pop()
        at += 1
    return "".join(out)


def end_of(code, at):
    """Where the bracket that opens at a place closes."""
    depth = 0
    for i in range(at, len(code)):
        depth += (code[i] in "([{") - (code[i] in ")]}")
        if depth == 0:
            return i
    sys.exit("a bracket never closes")


def start_of(code, end):
    """Where the expression starts that ends before a place: names, `.`, calls and indexes."""
    at = end
    while at > 0:
        c = code[at - 1]
        if c in ")]":
            depth, at = 1, at - 1
            while depth:
                at -= 1
                depth += (code[at] in ")]}") - (code[at] in "([{")
        elif c.isalnum() or c in "_.#":
            at -= 1
        elif c == ">" and re.search(r"\w<[\w., <>\[\]]*>$", code[:at]) and code[at:at + 1] in "({":
            at = re.search(r"<[\w., <>\[\]]*>$", code[:at]).start()
        else:
            break
    return at
