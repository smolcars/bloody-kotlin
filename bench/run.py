#!/usr/bin/env python3
"""Compare compilers on generated modules: wall time, CPU time and peak memory, and how each grows."""
import hashlib, json, os, random, re, shutil, statistics, subprocess, sys, tempfile, time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import check_server, compare_generated

WORK = Path("/work/w")
KC, OUT, SRC = WORK / "kc", WORK / "results", WORK / "src"
STDLIB = os.environ["KOTLIN_HOME"] + "/lib/kotlin-stdlib.jar"
JARS = sorted({p for k, v in os.environ.items() if re.fullmatch(r"KC_\w+_CP", k) for p in v.split(":") if p.endswith(".jar")}
              | {os.environ["KOTLIN_HOME"] + "/lib/kotlin-compiler.jar"})
sha = lambda c: subprocess.check_output(["git", "rev-parse", "--short=12", c], cwd=ROOT, text=True).strip()
OLD, NEW = KC / f"kc-{sha('e0537ff46')}", KC / f"kc-{sha('d77d43722')}"
BETWEEN = [KC / f"kc-{sha(c)}" for c in ("97c79fa52", "4604ba060~1", "5cd81afab", "36af75642")]


def run(binary, args, keep=False, limit=300):
    """Wall seconds, CPU seconds, peak MiB, exit code and what it printed."""
    out = tempfile.mkdtemp(dir=WORK / "tmp")
    with tempfile.TemporaryFile() as log:
        start = time.perf_counter()
        p = subprocess.Popen([str(binary), "-jvm-target", "17", "-d", out, *args], stdout=log, stderr=log, cwd=SRC)
        timer = __import__("threading").Timer(limit, p.kill)
        timer.start()
        _, status, use = os.wait4(p.pid, 0)
        wall = time.perf_counter() - start
        timer.cancel()
        p.returncode = os.waitstatus_to_exitcode(status)
        log.seek(0)
        text = log.read().decode(errors="replace")
    digest = classes = None
    if keep:
        files = sorted(f for f in Path(out).rglob("*") if f.is_file())
        digest = hashlib.sha256(b"".join(str(f.relative_to(out)).encode() + hashlib.sha256(f.read_bytes()).digest() for f in files)).hexdigest()[:12]
        classes = len(files)
    shutil.rmtree(out)
    return wall, use.ru_utime + use.ru_stime, use.ru_maxrss / 1024, p.returncode, text, digest, classes


def write(name, files):
    folder = SRC / name
    folder.mkdir(parents=True)
    for file, text in files.items():
        (folder / file).write_text(text)
    return [f"{name}/{f}" for f in sorted(files)]


def accepted(name, header, lines, per_file, cp):
    """The lines that both compilers accept, each a declaration of its own, in files of `per_file`."""
    lines = list(lines)
    for turn in range(60):
        shutil.rmtree(SRC / name, ignore_errors=True)
        parts = [lines[i:i + per_file] for i in range(0, len(lines), per_file)]
        sources = write(name, {f"F{n:04}.kt": header(n) + "\n".join(part) + "\n" for n, part in enumerate(parts)})
        bad = set()
        for binary in (OLD, NEW):
            _, _, _, code, text, *_ = run(binary, ["-cp", cp, *sources])
            if code == 0:
                continue
            skip = {n: header(n).count("\n") for n in range(len(parts))}
            seen = {(int(f), int(l) - skip[int(f)] - 1) for f, l in re.findall(r"F(\d{4})\.kt:(\d+):\d+: (?!warning)", text)}
            if code != 1 or not seen or any(l < 0 for _, l in seen):
                print(name, binary.name, "exit", code, text[-1500:])
                raise SystemExit("cannot tell which line fails")
            bad |= {f * per_file + l for f, l in seen}
        if not bad:
            print(name, len(lines), "declarations in", len(parts), "files after", turn, "turns", flush=True)
            return sources
        lines = [line for i, line in enumerate(lines) if i not in bad]
    raise SystemExit(f"{name}: too many turns")


def prefixed(name, count):
    folder = SRC / name
    folder.mkdir(parents=True)
    return [f"{name}/{f}" for f in check_server.program(folder, count)]


def workloads():
    template = (ROOT / "bench/generic.kt.in").read_text()
    found = {"small": (["-cp", STDLIB], write("small", {"Main.kt": 'fun main() = println("hello")\n'}))}
    for n in (25, 100, 400):
        found[f"generic {n}"] = (["-cp", STDLIB], write(f"generic{n}", {f"G{i:03}.kt": template.replace("{i}", str(i)) for i in range(n)}))
    random.seed(1)
    statements = compare_generated.generate(1, 3000)
    prelude = compare_generated.PRELUDE.read_text()
    lines = [f"class T{k} {{ fun run(yes: Boolean) {{ {compare_generated.VALUES}; {t} }} }}" for k, t in enumerate(statements)]
    found["statements"] = (["-cp", STDLIB], accepted("statements", lambda n: f"package s{n}\n" + prelude.rstrip().replace("\nimport", "\nimport") + "\n", lines, 3000, STDLIB))
    for n in (30, 250, 1000):
        found[f"large {n + 1}"] = (["-cp", STDLIB], prefixed(f"large{n}", n))
    cp = ":".join([STDLIB, *JARS])
    text = subprocess.run(["java", str(ROOT / "bench/JavaUses.java"), "8000", *JARS], stdout=subprocess.PIPE, text=True, check=True).stdout
    java = accepted("java", lambda n: f"package j{n}\n", text.splitlines(), 40, cp)
    found[f"java {len(java)}"] = (["-cp", cp], java)
    found["java quarter"] = (["-cp", cp], java[::4])
    found["java small"] = (["-cp", cp], ["small/Main.kt"])
    return found


def compare(name, binaries, args, rounds, records):
    results = {b: [] for b in binaries}
    digests = {b: run(b, args, keep=True)[3:] for b in binaries}
    for r in range(rounds):
        for b in binaries[::-1] if r % 2 else binaries:
            row = run(b, args)
            if row[3]:
                print(name, b.name, "exit", row[3], row[4][-300:])
            results[b].append(row[:3])
    base = None
    for b in binaries:
        median = [statistics.median(c) for c in zip(*results[b])]
        base = base or median
        ratio = " ".join(f"{m / o:5.2f}" for m, o in zip(median, base))
        print(f"{name:22} {b.name[3:12]} {median[0]:8.3f} s {median[1]:8.3f} s {median[2]:8.1f} MiB  x {ratio}  exit {digests[b][0]} "
              f"classes {digests[b][3]} {digests[b][2]}  wall {min(x[0] for x in results[b]):.3f}-{max(x[0] for x in results[b]):.3f}", flush=True)
        records.append(dict(name=name, binary=b.name, median=median, rows=results[b], digest=digests[b][2], classes=digests[b][3]))


def shapes(n):
    r = range(n)
    return {
        "statements in a function": "fun f(a: Int): Int {\n var x = a\n" + "".join(f" x = x * 3 + {i}\n" for i in r) + " return x\n}\n",
        "locals in a function": "fun f(a: Int): Int {\n" + "".join(f" val v{i} = {'a' if i == 0 else f'v{i - 1}'} + {i}\n" for i in r) + f" return v{n - 1}\n}}\n",
        "lambdas in a function": "fun f(a: List<Int>): Int {\n var x = 0\n" + "".join(f" x += a.map {{ it + {i} }}.size\n" for i in r) + " return x\n}\n",
        "smart casts in a row": "fun f(a: Any?): Int {\n var x = 0\n" + "".join(f" if (a is String && a.length > {i}) x += a.length\n" for i in r) + " return x\n}\n",
        "functions": "".join(f"fun f{i}(a: Int): Int = a + {i}\n" for i in r),
        "calls of functions": "".join(f"fun f{i}(a: Int): Int = {'a' if i == 0 else f'f{i - 1}(a)'} + {i}\n" for i in r),
        "inferred in a chain": "".join(f"fun f{i}(a: Int) = {'a' if i == 0 else f'f{i // 2}(a)'} + {i}\n" for i in r),
        "overloads": "".join(f"class C{i}\nfun f(a: C{i}): Int = {i}\n" for i in range(n // 4)) + "fun g() {\n" + "".join(f" f(C{i}())\n" for i in range(n // 4)) + "}\n",
        "extensions of a name": "".join(f"class C{i}\nfun C{i}.f(): Int = {i}\n" for i in range(n // 4)) + "fun g() {\n" + "".join(f" C{i}().f()\n" for i in range(n // 4)) + "}\n",
        "classes": "".join(f"class C{i}(val a: Int) {{ fun f() = a + {i} }}\n" for i in r),
        "data classes": "".join(f"data class C{i}(val a: Int, val b: String, val c: List<Int>)\n" for i in r),
        "subclasses in a chain": "open class C0 { open fun f() = 0 }\n" + "".join(f"open class C{i} : C{i - 1}() {{ open fun f{i}() = f() }}\n" for i in range(1, min(n // 8, 400))),
        "members": "class C {\n" + "".join(f" fun f{i}(a: Int): Int = f{(i + 1) % n}(a) + {i}\n val p{i} = {i}\n" for i in r) + "}\n",
        "sealed when": "sealed class S\n" + "".join(f"class C{i}(val v: Int) : S()\n" for i in range(n // 4)) + "fun f(s: S): Int = when (s) {\n" + "".join(f" is C{i} -> s.v\n" for i in range(n // 4)) + "}\n",
        "enum entries": "enum class E { " + ", ".join(f"A{i}" for i in range(n // 2)) + " }\nfun f(e: E): Int = when (e) {\n" + "".join(f" E.A{i} -> {i}\n" for i in range(n // 2)) + "}\n",
        "when branches": "fun f(a: Int): String = when (a) {\n" + "".join(f" {i} -> \"v{i}\"\n" for i in r) + " else -> \"\"\n}\n",
        "else if": "fun f(a: Int): Int = " + "".join(f"if (a == {i}) {i + 7} else " for i in range(n // 4)) + "0\n",
        "elements of listOf": "val a = listOf(" + ", ".join(str(i) for i in r) + ")\n",
        "strings of listOf": "val a = listOf(" + ", ".join(f'"s{i}"' for i in r) + ")\n",
        "pairs of mapOf": "val a = mapOf(\n" + "".join(f' "k{i}" to {i},\n' for i in r) + ")\n",
        "lists in listOf": "val a = listOf(\n" + "".join(f' listOf({i}, {i + 1}),\n' for i in r) + ")\n",
        "lambdas in listOf": "val a = listOf<(Int) -> Int>(\n" + "".join(f" {{ it + {i} }},\n" for i in range(n // 2)) + ")\n",
        "calls in a chain": "fun f(a: List<Int>) = a" + "".join(f"\n .map {{ it + {i} }}" for i in range(n // 8)) + "\n",
        "sum": "fun f(a: Int): Int = a" + "".join(f" + {i}" for i in range(n // 4)) + "\n",
        "text": "fun f(a: Int): String = \"\"" + "".join(f" + \"s{i}\" + a" for i in range(n // 4)) + "\n",
        "nested lambdas": "fun f(a: Int): Int = " + "".join(f"a.let {{ x{i} -> " for i in range(n // 64)) + "a" + " }" * (n // 64) + "\n",
        "nested builders": "class B { fun b(f: B.() -> Unit) { f() } }\nfun f(b: B) { b.apply {\n" + "b {\n" * (n // 64) + "}\n" * (n // 64) + "} }\n",
        "generic calls in calls": "fun <T> id(x: T): T = x\nval a = " + "id(" * (n // 64) + "1" + ")" * (n // 64) + "\n",
        "inline functions": "inline fun <T> r(f: () -> T): T = f()\n" + "".join(f"fun f{i}(a: Int): Int = r {{ r {{ a + {i} }} }}\n" for i in range(n // 2)),
        "properties": "".join(f"val p{i} = {'0' if i == 0 else f'p{i - 1} + 1'}\n" for i in range(n // 2)),
        "suspend calls": "suspend fun s(a: Int): Int = a\nsuspend fun f(a: Int): Int {\n var x = a\n" + "".join(f" x += s({i})\n" for i in range(n // 8)) + " return x\n}\n",
        "try blocks": "fun f(a: Int): Int {\n var x = a\n" + "".join(f" try {{ x += {i} }} catch (e: Exception) {{ x-- }} finally {{ x++ }}\n" for i in range(n // 8)) + " return x\n}\n",
        "string templates": "fun f(a: Int) {\n" + "".join(f" println(\"$a and ${{a + {i}}}\")\n" for i in r) + "}\n",
        "imports and types": "".join(f"import java.util.{c}\n" for c in ("ArrayList", "HashMap", "TreeMap")) + "".join(f"fun f{i}(a: HashMap<String, ArrayList<TreeMap<Int, String>>>) = a[\"{i}\"]?.get(0)?.get({i})\n" for i in r),
    }


def growth(records):
    (SRC / "shape").mkdir(parents=True)
    sizes = (500, 1000, 2000, 4000)
    print(f"\n{'shape, each at ' + str(sizes):28} old CPU s, MiB | new CPU s, MiB | growth of CPU from the third to the fourth")
    texts = {n: shapes(n) for n in sizes}
    for shape in texts[sizes[0]]:
        row = {}
        for b in (OLD, NEW):
            row[b] = []
            for n in sizes:
                (SRC / "shape/S.kt").write_text(texts[n][shape])
                best = min((run(b, ["-cp", STDLIB, "shape/S.kt"], limit=60) for _ in range(3)), key=lambda x: x[1])
                row[b].append((best[1], best[2], best[3]))
        text = {b: " ".join(f"{c:6.2f}{'' if code == 0 else '!' + str(code)}" for c, _, code in v) + f" {v[-1][1]:6.0f}" for b, v in row.items()}
        g = {b: (v[-1][0] - .05) / max(v[-2][0] - .05, .001) for b, v in row.items()}
        print(f"{shape:26} | {text[OLD]} | {text[NEW]} | {g[OLD]:.1f} {g[NEW]:.1f} | x {row[NEW][-1][0] / row[OLD][-1][0]:.2f} {row[NEW][-1][1] / row[OLD][-1][1]:.2f}", flush=True)
        records.append(dict(shape=shape, old=row[OLD], new=row[NEW]))


def serve(records, count, rounds):
    folder = SRC / f"serve{count}"
    folder.mkdir(parents=True)
    sources = check_server.program(folder, count)
    args = ["-j", "4", "-classpath", STDLIB, "-jvm-target", "17", *sources]
    servers = {b: check_server.Server(b, folder) for b in (OLD, NEW)}
    rows = {b: [] for b in servers}
    for r in range(rounds):
        for b in list(servers)[::-1] if r % 2 else servers:
            fresh = servers[b].proc is None
            rows[b].append((*servers[b].request(["-d", f"out{r}", *args]), fresh))
        shutil.rmtree(folder / f"out{r}", ignore_errors=True)
    for b in servers:
        servers[b].close()
        for kind, chosen in (("first", [x for x in rows[b] if x[3]]), ("warm", [x for x in rows[b] if not x[3]])):
            if chosen:
                m = [statistics.median(c) for c in list(zip(*chosen))[:3]]
                print(f"serve {count + 1} files, {kind:5} {b.name[3:12]} {m[0]:.3f} s {m[1]:.3f} s {m[2]:.0f} MiB, {len(chosen)} requests, {servers[b].started} servers, highest {servers[b].peak:.0f} MiB", flush=True)
        records.append(dict(serve=count, binary=b.name, rows=rows[b], started=servers[b].started, peak=servers[b].peak))


def main():
    OUT.mkdir(exist_ok=True)
    shutil.rmtree(SRC, ignore_errors=True)
    SRC.mkdir()
    records = []
    found = workloads()
    (OUT / "workloads.json").write_text(json.dumps(found))
    print("\nmedians of 7 alternating runs: wall, CPU, peak")
    for name, (options, sources) in found.items():
        compare(name, [OLD, NEW], options + sources, 7, records)
    big = next(k for k in found if k.startswith("large 1001"))
    compare(big + " -j 1", [OLD, NEW], ["-j", "1", *sum(found[big], [])], 5, records)
    between = [OLD, *(b for b in BETWEEN if b.is_file()), NEW]
    print("\nalong the way, medians of 3")
    for name in ("small", "generic 100", "statements", "large 1001", next(k for k in found if re.fullmatch(r"java \d+", k))):
        compare(name, between, sum(found[name], []), 3, records)
    print()
    serve(records, 30, 30)
    serve(records, 1, 40)
    growth(records)
    (OUT / "records.json").write_text(json.dumps(records))


if __name__ == "__main__":
    main()
