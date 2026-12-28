#!/usr/bin/env python3
"""Compare what two builds of our compiler wrote, as recorded by tools/record_outputs.py.

Prints a report in Markdown whose first line is the result. A difference isn't a failure, because some
changes are meant to make one. --details gets the class files and the full text of each difference.
"""
import argparse
from collections import Counter, defaultdict
import difflib
import json
from pathlib import Path
import re
import shutil
import subprocess
import tempfile

from record_outputs import SUITES

LISTED, SHOWN, LINES = 300, 40, 40
KEPT, CLASSES = 100, 10  # Each javap takes a fifth of a second.
UNFINISHED = "didn't finish"
SLOW, SECONDS, MEMORY = 1.8, 5, 200
# shortcut: one and the same compiler writes this class of a program in two valid ways, from run to run. Remove when its cause is fixed.
VARYING = {"case-elvis_of_literals-/src/Main.kt": "P.class",
           "box/6784/m0/src/objectInsideDelegation.kt": "ObjectInsideDelegationKt.class"}


def finished(rows):
    """One row per compile. The first of its two only counts if the process was killed before the second."""
    begun = None
    for row in rows:
        if begun and ("code" not in row or row["id"] != begun["id"]):
            yield dict(begun, code=UNFINISHED, out="", err="", files={}, cpu=0, peak=0)
        begun = None if "code" in row else row
        if begun is None:
            yield row
    if begun:
        yield dict(begun, code=UNFINISHED, out="", err="", files={}, cpu=0, peak=0)


class Record:
    def __init__(self, folder):
        self.folder = folder
        self.suites = [suite for suite in SUITES if (folder / f"{suite}.done").exists()]
        self.programs = defaultdict(list)
        for file in sorted(folder.glob("*.jsonl")):
            for row in finished(map(json.loads, file.read_text().splitlines())):
                if row["suite"] in self.suites:
                    row["data"] = file.with_suffix(".bin")
                    self.programs[row["suite"], row["id"]].append(row)
        # The order of equal compiles depends on which process had them.
        for rows in self.programs.values():
            rows.sort(key=lambda row: json.dumps(result(row)))

    def read(self, row, name):
        """A class file's bytes, if the program has it."""
        if name not in row["files"]:
            return None
        _, start, size = row["files"][name]
        with row["data"].open("rb") as stream:
            stream.seek(start)
            return stream.read(size)


def result(row):
    return [row["code"], row["out"], row["err"], sorted((name, sha) for name, (sha, *_) in row["files"].items())]


def changed_files(old, new):
    names = old["files"].keys() | new["files"].keys()
    return sorted(name for name in names if old["files"].get(name, [None])[0] != new["files"].get(name, [None])[0])


def kind(old, new):
    """Say in a few words how the results differ."""
    a, b = old["code"], new["code"]
    if a != b:
        if b not in (0, 1):
            return "crashes or takes too long now"
        if a not in (0, 1):
            return "crashed or took too long before"
        return "accepted now" if b == 0 else "refused now"
    parts = []
    if (old["out"], old["err"]) != (new["out"], new["err"]):
        parts.append("other messages")
    if changed_files(old, new):
        parts.append("other class files")
    return " and ".join(parts)


def varies(old, new):
    known = VARYING.get(new["name"])
    return kind(old, new) == "other class files" and changed_files(old, new) == [known] and known in old["files"] and known in new["files"]


def messages(row):
    return (row["out"] + row["err"]).splitlines()


def disassemble(data, name, scratch):
    """The class as text without the numbers of its constants, which move together."""
    if data is None:
        return []
    if not name.endswith(".class") or not shutil.which("javap"):
        return [f"{len(data)} bytes"]
    file = scratch / "A.class"
    file.write_bytes(data)
    done = subprocess.run(["javap", "-p", "-c", "-v", file], capture_output=True, text=True, errors="replace")
    if done.returncode:
        return [f"{len(data)} bytes that javap can't read: {done.stderr.strip()}"]
    printed = done.stdout
    body = re.split(r"^Constant pool:\n(?:[ ]+#\d+ = .*\n)*", printed, maxsplit=1, flags=re.M)
    lines = [re.sub(r"#\d+(:\d+)?", "#", line).rstrip() for line in "".join(body).splitlines()]
    return [line for line in lines if not re.match(r"Classfile |  Last modified|  SHA-256|  Compiled from", line)]


def explain(old_record, new_record, old, new, folder, scratch):
    """The differences of one program as text. Its class files go into the folder too."""
    lines = list(difflib.unified_diff(messages(old), messages(new), "old messages", "new messages", lineterm="", n=0))
    if old["code"] != new["code"]:
        lines.insert(0, f"exit code {old['code']} -> {new['code']}")
    for i, name in enumerate(changed_files(old, new)):
        sides = [record.read(row, name) for record, row in ((old_record, old), (new_record, new))]
        if i < CLASSES:
            texts = [disassemble(data, name, scratch) for data in sides]
            found = list(difflib.unified_diff(*texts, f"old {name}", f"new {name}", lineterm="", n=2))
            lines += found or [f"{name}: only the order or the numbers of its constants differ"]
        else:
            lines.append(f"{name}: differs too, not disassembled")
        for side, data in zip(("old", "new"), sides):
            if folder and data is not None:
                target = folder / side / name
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_bytes(data)
    if folder:
        folder.mkdir(parents=True, exist_ok=True)
        (folder / "difference.txt").write_text("\n".join(lines) + "\n", errors="surrogateescape")
    return lines


def costs(record, shared):
    """Processor seconds and highest memory of each suite, for the programs that both have."""
    found = {}
    for suite in record.suites:
        rows = [row for (s, i), rows in record.programs.items() if s == suite and (s, i) in shared for row in rows]
        found[suite] = sum(row["cpu"] for row in rows), max((row["peak"] for row in rows), default=0)
    return found


def compare(old, new, names, details=None):
    """Return the result in one line and the whole report."""
    suites = [suite for suite in SUITES if suite in old.suites and suite in new.suites]
    broken = [suite for suite in SUITES if suite not in suites]
    keys = [{key for key in record.programs if key[0] in suites} for record in (old, new)]
    shared = keys[0] & keys[1]
    different = [(a, b) for key in sorted(shared) for a, b in zip(old.programs[key], new.programs[key]) if result(a) != result(b)]
    uneven = sum(len(old.programs[key]) != len(new.programs[key]) for key in shared)
    # A compile that neither side finished says nothing about its output.
    unfinished = sum(a["code"] == b["code"] == UNFINISHED for key in shared for a, b in zip(old.programs[key], new.programs[key]))
    count = -unfinished + sum(min(len(old.programs[key]), len(new.programs[key])) for key in shared)
    only = [sorted({record.programs[key][0]["name"] for key in side - shared}) for record, side in zip((old, new), keys)]

    varying = sum(varies(a, b) for a, b in different)
    real = len(different) - varying
    line = "identical" if not real else f"{real} of {count:,} compiles differ"
    if not count:
        line = "nothing was compared"
    elif not real:
        line += f": {count - varying:,} compiles gave the same class files, messages and exit codes"
    if varying:
        line += f". {varying} more differ, which is known to happen without a change"
    if unfinished:
        line += f". {unfinished} took too long on both sides and can't be compared"
    if uneven:
        line += f". {uneven} programs were compiled more often on one side"
    if any(only):
        line += f". Not compared, because the program is new or changed: {len(only[0])} only in {names[0]}, {len(only[1])} only in {names[1]}"
    if broken:
        line += f". NOT COMPARED, because a side broke or is missing: {', '.join(broken)}"
    report = [f"Compiler output, {names[0]} -> {names[1]}: {line}", ""]
    for suite, (cpu, peak) in costs(new, shared).items():
        before = costs(old, shared).get(suite)
        if before and cpu > SECONDS and cpu > SLOW * before[0]:
            report.append(f"**Warning:** {suite} took {cpu:.0f} s of processor time instead of {before[0]:.0f} s.")
        if before and peak > MEMORY and peak > SLOW * before[1]:
            report.append(f"**Warning:** {suite} took up to {peak} MB of memory instead of {before[1]} MB.")
    for side, extra in zip(names, only):
        if extra:
            report += [f"Compiled only with {side}, because the program is new or changed: {len(extra)}", "",
                       *(f"- `{name}`" for name in extra[:20]), *(["- ..."] if len(extra) > 20 else []), ""]
    if different:
        different.sort(key=lambda pair: varies(*pair))
        what = lambda a, b: kind(a, b) + (" (known to vary without a change)" if varies(a, b) else "")
        kinds = Counter(what(a, b) for a, b in different)
        report += ["| What | Compiles |", "| --- | ---: |", *(f"| {name} | {n} |" for name, n in kinds.most_common()), ""]
        report += [f"- `{b['name']}`: {what(a, b)}" + (f", {', '.join(f'`{f}`' for f in changed_files(a, b)[:4])}" if changed_files(a, b) else "")
                   for a, b in different[:LISTED]]
        if len(different) > LISTED:
            report.append(f"- and {len(different) - LISTED} more")
        report.append("")
        with tempfile.TemporaryDirectory() as scratch:
            for i, (a, b) in enumerate(different):
                folder = details / f"{i:04}-{re.sub(r'[^A-Za-z0-9_.-]+', '-', b['name'])[-100:]}" if details else None
                if i >= (KEPT if folder else SHOWN):
                    break
                lines = explain(old, new, a, b, folder, Path(scratch))
                if i < SHOWN:
                    fence = "`" * 5
                    more = [f"... {len(lines) - LINES} more lines"] if len(lines) > LINES else []
                    report += [f"<details><summary>{b['name']}</summary>", "", f"{fence}diff", *(text[:300] for text in lines[:LINES]), *more, fence, "</details>", ""]
    return line, "\n".join(report) + "\n"


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("old", type=Path, help="Record of the build to compare with")
    parser.add_argument("new", type=Path, help="Record of the build to check")
    parser.add_argument("--names", nargs=2, default=("old", "new"), metavar=("OLD", "NEW"), help="What to call them")
    parser.add_argument("--details", type=Path, help="Folder for the differences in full")
    parser.add_argument("--line", type=Path, help="File for the result in one line")
    args = parser.parse_args()
    line, report = compare(Record(args.old), Record(args.new), args.names, args.details)
    if args.line:
        args.line.write_text(line + "\n")
    print(report.encode("utf-8", "replace").decode(), end="")


if __name__ == "__main__":
    main()
