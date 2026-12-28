#!/usr/bin/env python3
"""Ask Blood's language server which function each call `x.name()` means, for the names of setters that don't say which field they write.

    python3 ask.py CHECKOUT DB OUT [WORKERS] [--known MAP COMMIT]

Writes a line `file<tab>line<tab>column<tab>name<tab>function` per call, and `-` for what the server can't tell. With --known it takes the
answers for the files that are as in COMMIT from its MAP, and asks about the others.
"""
import json, os, queue, re, subprocess, sys, threading, time
from pathlib import Path
from survey import unclear_setters

root, db, out = Path(sys.argv[1]).resolve(), sys.argv[2], sys.argv[3]
workers = int(sys.argv[4]) if len(sys.argv) > 4 and sys.argv[4].isdigit() else 1
names = unclear_setters(root)
known = {}
if "--known" in sys.argv:
    at = sys.argv.index("--known")
    changed = subprocess.run(["git", "diff", "--name-only", "--no-renames", sys.argv[at + 2]], cwd=root, check=True, capture_output=True, text=True).stdout.split()
    for row in Path(sys.argv[at + 1]).read_text().splitlines():
        if (name := row.split("\t", 1)[0]) not in changed:
            known.setdefault(name, []).append(row)
sites = []
for path in sorted([*(root / "compiler").rglob("*.blood"), *(root / "rt").rglob("*.blood")]):
    if path.relative_to(root).as_posix() in known:
        continue
    asked = []
    for number, line in enumerate(path.read_text().split("\n")):
        for match in re.finditer(r"\.(set_\w+)\(", line):
            if match[1] in names:
                asked.append((number, len(line[:match.start(1)].encode("utf-16-le")) // 2, match[1]))
    if asked:
        sites.append((path, asked))
if os.environ.get("LIMIT"):
    sites = sites[:int(os.environ["LIMIT"])]
print(sum(len(a) for _, a in sites), "calls in", len(sites), "files", flush=True)
todo = queue.Queue()
for item in sorted(sites, key=lambda item: -len(item[1])):
    todo.put(item)
answers, lock, began = [], threading.Lock(), time.time()


def work(index):
    server = subprocess.Popen(["blood", "lsp", *(["--db", db] if db != "-" else [])], cwd=root, stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                              stderr=open(f"{out}.err{index}", "wb"))

    def send(message):
        data = json.dumps({"jsonrpc": "2.0", **message}).encode()
        server.stdin.write(b"Content-Length: %d\r\n\r\n" % len(data) + data)
        server.stdin.flush()

    def receive():
        length = 0
        while (line := server.stdout.readline().strip()):
            key, _, value = line.partition(b":")
            if key.lower() == b"content-length":
                length = int(value)
        if not length:
            raise EOFError(f"server {index} ended: {server.poll()}")
        return json.loads(server.stdout.read(length))

    def ask(number, method, params):
        send({"id": number, "method": method, "params": params})
        while True:
            answer = receive()
            if answer.get("id") == number and "method" not in answer:
                return answer
            if "id" in answer and "method" in answer:
                send({"id": answer["id"], "result": None})

    print("initialize", json.dumps(ask(0, "initialize", {"processId": None, "rootUri": root.as_uri(), "capabilities": {}}))[:600], round(time.time() - began, 1), flush=True)
    send({"method": "initialized", "params": {}})
    number = 0
    while True:
        try:
            path, asked = todo.get_nowait()
        except queue.Empty:
            break
        start, uri, found = time.time(), path.as_uri(), []
        send({"method": "textDocument/didOpen", "params": {"textDocument": {"uri": uri, "languageId": "blood", "version": 1, "text": path.read_text()}}})
        for line, column, name in asked:
            number += 1
            answer = ask(number, "textDocument/definition", {"textDocument": {"uri": uri}, "position": {"line": line, "character": column}})
            place = answer.get("result")
            place = place[0] if isinstance(place, list) and place else place
            if number <= 3:
                print(name, json.dumps(answer)[:400], flush=True)
            target = (place.get("uri") or place.get("targetUri"), (place.get("range") or place.get("targetSelectionRange"))["start"]["line"]) if place else ("", -1)
            found.append((path.relative_to(root).as_posix(), line, column, name, target[0].replace(root.as_uri() + "/", ""), target[1]))
        send({"method": "textDocument/didClose", "params": {"textDocument": {"uri": uri}}})
        with lock:
            answers.extend(found)
            print(path.relative_to(root), len(asked), f"{time.time() - start:.1f} s", sum(1 for f in found if f[5] < 0), "unknown", flush=True)
    server.stdin.close()
    server.wait()


threads = [threading.Thread(target=work, args=(i,)) for i in range(workers)]
for t in threads: t.start()
for t in threads: t.join()
texts = {}


def function(name, line):
    """The function that is declared in a line, as `types.FunSymPtr.Name`."""
    path = root / name
    if line < 0 or path.is_absolute() and not path.is_relative_to(root) or not path.is_file():
        return "-" if line < 0 else "outside"
    lines = texts.setdefault(name, path.read_text().split("\n"))
    space = next((l.split()[1] for l in lines if l.startswith("namespace ")), "")
    declared = re.match(r"\s*(?:pub |priv )?fn ((?:\w+(?:<[^>(]*>)?\.)*)(?:r#)?(\w+)", lines[line])
    return f"{space.split('.')[-1]}.{re.sub('<.*?>', '', declared[1])}{declared[2]}" if declared else "other"


rows = ["\t".join(map(str, (*a[:4], function(a[4], a[5])))) for a in answers] + [row for all_rows in known.values() for row in all_rows]
Path(out).write_text("".join(row + "\n" for row in sorted(rows)))
print(len(answers), "answers,", sum(1 for a in answers if a[5] < 0), "unknown,", round(time.time() - began), "s")
