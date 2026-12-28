"""What differs in the class files, why a shape is refused, how JetBrains' grows, and which merge added memory."""
import json, os, re, shutil, subprocess, sys, tempfile, time
from pathlib import Path
import run as b

def classes(binary, args):
    out = Path(tempfile.mkdtemp(dir=b.WORK / "tmp"))
    subprocess.run([str(binary), "-jvm-target", "17", "-d", str(out), *args], cwd=b.SRC, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    return out, {str(f.relative_to(out)): f.read_bytes() for f in out.rglob("*") if f.is_file()}

def difference(name, args):
    a, old = classes(b.OLD, args)
    c, new = classes(b.NEW, args)
    different = sorted(f for f in old.keys() | new.keys() if old.get(f) != new.get(f))
    print(f"\n{name}: {len(different)} of {len(old)} class files differ: {different[:12]}", flush=True)
    shown = 0
    for f in different:
        if not f.endswith(".class") or f not in old or f not in new: continue
        texts = [re.sub(r"#\d+", "#", subprocess.run(["javap", "-p", "-c", "-s", str(d / f)], stdout=subprocess.PIPE, text=True).stdout).splitlines() for d in (a, c)]
        import difflib
        lines = [l for l in difflib.unified_diff(*texts, lineterm="", n=2)][:26]
        if lines:
            print(f, *lines, sep="\n   "); shown += 1
        if shown == 4: break
    if not shown and different:
        f = different[0]
        texts = [subprocess.run(["javap", "-p", "-v", str(d / f)], stdout=subprocess.PIPE, text=True).stdout.splitlines() for d in (a, c)]
        import difflib
        print(f, *[l for l in difflib.unified_diff(*texts, lineterm="", n=1)][:40], sep="\n   ")
    shutil.rmtree(a); shutil.rmtree(c)

def refused():
    print("\nfirst messages of the refused shapes")
    for n in (500, 2000, 4000):
        for shape in ("lambdas in a function", "smart casts in a row", "pairs of mapOf", "lists in listOf", "calls in a chain", "suspend calls", "string templates"):
            (b.SRC / "shape/S.kt").write_text(b.shapes(n)[shape])
            row = b.run(b.NEW, ["-cp", b.STDLIB, "shape/S.kt"])
            if row[3]: print(n, shape, "|", row[4].strip().splitlines()[0][:200])

def jetbrains():
    print("\nJetBrains' compiler, seconds with its start, at 250, 500, 1000, 2000 and ours")
    for shape in ("elements of listOf", "pairs of mapOf", "lists in listOf", "overloads", "extensions of a name", "lambdas in a function"):
        row = []
        for n in (250, 500, 1000, 2000):
            (b.SRC / "shape/S.kt").write_text(b.shapes(n)[shape])
            out = tempfile.mkdtemp(dir=b.WORK / "tmp")
            start = time.perf_counter()
            r = subprocess.run([os.environ["KOTLIN_HOME"] + "/bin/kotlinc", "-nowarn", "-jvm-target", "17", "-d", out, "shape/S.kt"], cwd=b.SRC, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
            t = time.perf_counter() - start
            row.append(f"{t:.1f}{'' if r.returncode == 0 else '!' + r.stdout.strip()[:60]} / {b.run(b.NEW, ['-cp', b.STDLIB, 'shape/S.kt'])[0]:.2f}")
            shutil.rmtree(out)
        print(f"{shape:24}", " | ".join(row), flush=True)

def along(found):
    commits = subprocess.check_output(["git", "log", "--first-parent", "--reverse", "--format=%H %s", "97c79fa52..36af75642"], cwd=b.ROOT, text=True).splitlines()
    print("\npeak MiB (least of 3) and CPU s after each merge that CI kept a build of (without LTO)")
    last = None
    for line in commits:
        sha, title = line.split(" ", 1)
        folder = b.WORK / "along"
        shutil.rmtree(folder, ignore_errors=True)
        folder.mkdir()
        subprocess.run(["git", "worktree", "remove", "--force", "/work/w/c"], cwd=b.ROOT, stderr=subprocess.DEVNULL)
        subprocess.run(["git", "worktree", "add", "-q", "--detach", "/work/w/c", sha], cwd=b.ROOT, check=True)
        env = dict(os.environ, BLOODY_KOTLIN_LTO="off")
        key = subprocess.run([sys.executable, "tools/ci_store.py", "key", "bloody-kotlin", "/work/w/c"], cwd=b.ROOT, env=env, stdout=subprocess.PIPE, text=True).stdout.strip()
        got = subprocess.run([sys.executable, "tools/ci_store.py", "get", f"bin-bloody-kotlin-{key}", str(folder)], cwd=b.ROOT, env=env, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        if got.returncode: 
            continue
        binary = folder / "bloody-kotlin"
        binary.chmod(0o755)
        cells = []
        for name in ("statements", "generic 100", "large 251", "java quarter"):
            rows = [b.run(binary, sum(found[name], [])) for _ in range(3)]
            cells.append(f"{min(r[2] for r in rows):6.0f} {min(r[1] for r in rows):5.2f}{'' if rows[0][3] == 0 else '!'}")
        print(sha[:9], " | ".join(cells), title[:80], flush=True)

shutil.rmtree(b.SRC, ignore_errors=True)
b.SRC.mkdir()
b.OUT.mkdir(exist_ok=True)
found = b.workloads()
(b.OUT / "workloads.json").write_text(json.dumps(found))
(b.SRC / "shape").mkdir()
for s, n in (("pairs of mapOf", 2000), ("lists in listOf", 2000), ("overloads", 4000), ("extensions of a name", 4000), ("lambdas in a function", 2000)):
    (b.SRC / f"shape/{s.replace(' ', '_')}.kt").write_text(b.shapes(n)[s])
difference("statements", sum(found["statements"], []))
difference("java", sum(found[next(k for k in found if re.fullmatch(r"java \d+", k))], []))
refused()
jetbrains()
along(found)
