"""README's table: programs of 31 and 301 generated files, compiled by JetBrains' compiler and ours, started fresh and kept running."""
import json, os, shutil, statistics, subprocess, sys, tempfile, time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import check_server

WORK = Path("/work/w")
KC, OUT = WORK / "kc", WORK / "results"
HOME = os.environ["KOTLIN_HOME"]
STDLIB, JAR = HOME + "/lib/kotlin-stdlib.jar", HOME + "/lib/kotlin-compiler.jar"
sha = subprocess.check_output(["git", "rev-parse", "--short=12", (ROOT / "bench/commits").read_text().split()[-1]], cwd=ROOT, text=True).strip()
OURS, THEIRS = "Blood", "JetBrains"
# The heap limit of JetBrains' compiler, and whether this only tries what that does.
HEAP, TRIAL = os.environ.get("HEAP", "2g"), os.environ.get("TRIAL")
FRESH = {OURS: [str(KC / f"kc-{sha}"), "-j", "4"], THEIRS: [HOME + "/bin/kotlinc", "-Xbackend-threads=4"]}
KEPT = {OURS: [str(KC / f"kc-{sha}"), "-serve"], THEIRS: ["java", f"-Xmx{HEAP}", "-Dkotlin.environment.keepalive=true", *os.environ.get("JVM", "").split(), "-cp", f"{WORK}/kept:{JAR}", "Kept"]}
OPTIONS = {OURS: ["-j", "4"], THEIRS: ["-Xbackend-threads=4"]}
EXPECTED = {30: "checksum: 83958", 300: "checksum: 1158257"}


def fresh(command, args, folder):
    start = time.perf_counter()
    p = subprocess.Popen([*command, *args], cwd=folder, env=dict(os.environ, JAVA_OPTS=f"-Xmx{HEAP}"))
    _, status, use = os.wait4(p.pid, 0)
    wall = time.perf_counter() - start
    p.returncode = os.waitstatus_to_exitcode(status)
    if p.returncode:
        raise SystemExit(f"{command[0]} ended with {p.returncode}")
    return wall, use.ru_utime + use.ru_stime, use.ru_maxrss / 1024


def main():
    OUT.mkdir(exist_ok=True)
    (WORK / "kept").mkdir(exist_ok=True)
    subprocess.run(["javac", "-cp", JAR, "-d", str(WORK / "kept"), str(ROOT / "bench/Kept.java")], check=True)
    records = []
    for count, fresh_rounds, kept_rounds in ((300, 0, 9),) if TRIAL else ((30, 10, 20), (300, 6, 12)):
        folder = Path(tempfile.mkdtemp(dir=WORK / "tmp"))
        sources = check_server.program(folder, count)
        args = ["-classpath", STDLIB, "-jvm-target", "17", *sources]
        rows = {}

        def note(kind, name, row, out):
            if check_server.run_jvm(folder, f"{out}{os.pathsep}{STDLIB}", "MainKt") != EXPECTED[count]:
                raise SystemExit("Wrong program result")
            shutil.rmtree(folder / out)
            rows.setdefault((kind, name), []).append(row)

        for i in range(fresh_rounds):
            for name in list(FRESH)[::-1] if i % 2 else FRESH:
                note("started fresh", name, fresh(FRESH[name], ["-d", "out", *args], folder), "out")
        servers = {}
        for name, command in KEPT.items():
            if TRIAL and name == OURS:
                continue
            servers[name] = check_server.Server(command[0], folder)
            servers[name].command = command
        for i in range(kept_rounds):
            for name in list(servers)[::-1] if i % 2 else servers:
                note("kept running", name, servers[name].request(["-d", "out", *OPTIONS[name], *args]), "out")
        for name, server in servers.items():
            server.close()
        for (kind, name), all_rows in rows.items():
            # The later half of the compiles of one that keeps running: it's warm then.
            counted = all_rows[len(all_rows) // 2:] if kind == "kept running" else all_rows
            wall, cpu, _ = (statistics.median(c) for c in zip(*counted))
            peak = max(r[2] for r in all_rows) if kind == "kept running" else statistics.median(r[2] for r in counted)
            more = f", {servers[name].started} processes" if kind == "kept running" else ""
            print(f"{count + 1} files, {kind}: {name:9} {wall:6.2f} s {cpu:6.2f} s CPU {peak:6.0f} MiB  ({len(counted)} of {len(all_rows)} compiles{more})", flush=True)
            records.append(dict(files=count + 1, kind=kind, compiler=name, rows=all_rows))
        shutil.rmtree(folder)
    (OUT / "readme.json").write_text(json.dumps(records))


main()
