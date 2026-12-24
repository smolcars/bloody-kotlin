"""Compile and run the Gate 2 program repeatedly in one compiler process."""
import argparse
from contextlib import ExitStack, contextmanager
import ctypes
import json
import os
from pathlib import Path
import select
import statistics
import subprocess
import sys
import tempfile
import time

from apps.artifacts import COMPILER, ROOT, digest, verified_origin, workspace


def program(root, count):
    templates = ROOT / "tests/fixtures/bench/gen"
    body = (templates / "file.kt.in").read_text()
    main = (templates / "main.kt.in").read_text()
    calls = []
    for i in range(count):
        j = (7 * i + 1) % count
        text = body.replace("{i}", str(i)).replace("{j}", str(j))
        text = text.replace("{p}", str(i % 10)).replace("{pj}", str(j % 10))
        (root / f"File{i}.kt").write_text(text)
        calls.append(f"    checksum += p{i % 10}.run{i}()\n")
    (root / "Main.kt").write_text(main.replace("{calls}", "".join(calls)))
    return sorted(p.name for p in root.glob("*.kt"))


def sampler(pid):
    if sys.platform == "darwin":
        lib = ctypes.CDLL("/usr/lib/libproc.dylib", use_errno=True)
        scale = (ctypes.c_uint32 * 2)()
        if ctypes.CDLL(None).mach_timebase_info(ctypes.byref(scale)):
            raise RuntimeError("Cannot read the clock scale")

        def sample():
            # rusage_info_v0 starts with a UUID and user/system times in ticks.
            info = (ctypes.c_uint64 * 64)()
            if lib.proc_pid_rusage(pid, 0, ctypes.byref(info)):
                raise OSError(ctypes.get_errno(), "proc_pid_rusage")
            return (info[2] + info[3]) * scale[0] / scale[1] / 1e9, info[8] / 2**20
    elif sys.platform == "linux":
        stat = Path(f"/proc/{pid}/stat")
        ticks = os.sysconf("SC_CLK_TCK")
        page = os.sysconf("SC_PAGE_SIZE")

        def sample():
            fields = stat.read_text().rsplit(")", 1)[1].split()
            return (int(fields[11]) + int(fields[12])) / ticks, int(fields[21]) * page / 2**20
    else:
        raise RuntimeError("Server memory check needs macOS or Linux")
    return sample


def request(server, sample, args):
    cpu, rss = sample()
    start = time.perf_counter()
    server.stdin.write(json.dumps(args) + "\n")
    server.stdin.flush()
    while not select.select([server.stdout], [], [], .005)[0]:
        if time.perf_counter() - start > 120:
            raise TimeoutError("Server did not reply")
        rss = max(rss, sample()[1])
    line = server.stdout.readline()
    wall = time.perf_counter() - start
    if not line:
        raise RuntimeError("Server closed before answering")
    end, after = sample()
    reply = json.loads(line)
    if reply != {"code": 0, "out": ""}:
        raise RuntimeError(f"Unexpected reply {reply!r}")
    return wall, end - cpu, max(rss, after)


def protocol(binary, root):
    """Pipelined requests must survive diagnostics and classpath eviction."""
    lib = str(Path(os.environ["KOTLIN_HOME"]) / "lib/kotlin-stdlib.jar")
    cmd = [binary, "-serve", "-libraries", "1"]
    (root / "Bad.kt").write_text('val a: Int = "wrong"\n')
    (root / "Client.kt").write_text('fun main() = println(example.value)\n')
    requests = []
    expected = []
    outputs = []

    def add(unit, output, cp=lib):
        requests.append(json.dumps(["-classpath", cp, "-jvm-target", "17", "-d", output, unit]))
        expected.append({"code": 0, "out": ""})

    for i in (1, 2):
        name = f"Lib{i}.kt"
        (root / name).write_text(f'package example\nconst val value = {i}\n')
        add(name, f"lib{i}")

    for i, version in enumerate((1, 1, 2, 1)):
        output = f"client{i}"
        cp = f"lib{version}{os.pathsep}{lib}"
        add("Client.kt", output, cp)
        outputs.append((os.pathsep.join((output, cp)), version))
        if i == 1:
            add("Bad.kt", "bad")
            expected[-1] = {"code": 1, "out": "Bad.kt:1:12: type mismatch: inferred type is String but Int was expected\n"}

    # Include whitespace and an unterminated final line. Read-ahead in the
    # server's buffered reader must survive a collection on an earlier line.
    batch = " \t\n" + "\n\n".join(requests)
    result = subprocess.run(cmd, input=batch, cwd=root, text=True, capture_output=True, timeout=120)
    if result.returncode or result.stderr or [json.loads(x) for x in result.stdout.splitlines()] != expected:
        raise RuntimeError(f"Pipeline failed: {result!r}")
    for cp, version in outputs:
        got = subprocess.check_output(["java", "-Xverify:all", "-cp", cp, "ClientKt"], cwd=root, text=True)
        if got.strip() != str(version):
            raise RuntimeError("Stale constant after switching libraries")

    malformed = subprocess.run(cmd, input="{\n", cwd=root, text=True, capture_output=True, timeout=15)
    if (malformed.returncode != 1 or malformed.stdout or
            malformed.stderr != 'kc -serve: request "{": unexpected end of JSON input\n'):
        raise RuntimeError("Malformed request did not terminate the server cleanly")
    print("Buffered input, diagnostics, library changes, EOF and invalid JSON passed")


@contextmanager
def server(binary, root):
    with subprocess.Popen([binary, "-serve"], text=True, cwd=root,
                          stdin=subprocess.PIPE, stdout=subprocess.PIPE) as proc:
        try:
            yield proc, sampler(proc.pid)
        finally:
            proc.stdin.close()
            try:
                proc.wait(timeout=15)
            except subprocess.TimeoutExpired:
                proc.kill()
                raise
        if proc.returncode or proc.stdout.read():
            raise RuntimeError("Server did not finish cleanly")


def peak_growth(rows):
    # Compare the whole run with the first three post-warmup peaks. Looking
    # only at the last sample could hide a spike or late memory pressure.
    peaks = [row[2] for row in rows[3:]]
    return max(peaks) - max(peaks[:3])


def benchmark(root, binaries, count, rounds):
    sources = program(root, count)
    stdlib = Path(os.environ["KOTLIN_HOME"]) / "lib/kotlin-stdlib.jar"
    args = ["-j", "4", "-classpath", str(stdlib), "-jvm-target", "17", *sources]
    expected = {30: "checksum: 83958", 300: "checksum: 1158257"}[count]
    records = {name: [] for name in binaries}
    with ExitStack() as stack:
        clients = {k: stack.enter_context(server(v, root)) for k, v in binaries.items()}
        for i in range(rounds):
            for name in (reversed(clients) if i % 2 else clients):
                folder = f"{name}{i}"
                row = request(*clients[name], ["-d", folder, *args])
                records[name].append(row)
                print(name, i + 1, *(round(x, 4) for x in row), flush=True)
                result = subprocess.check_output(["java", "-Xverify:all", "-cp",
                                                  folder + os.pathsep + str(stdlib), "MainKt"],
                                                 cwd=root, text=True, timeout=60)
                if result.strip() != expected:
                    raise RuntimeError("Wrong program result")
    if count == 300:
        return
    for name, rows in records.items():
        warm = rows[3:]
        print(name, "warm medians (wall s, CPU s, peak MiB)",
              *(round(statistics.median(c), 4) for c in zip(*warm)))
        growth = peak_growth(rows)
        print(name, "peak growth after warmup (MiB)", round(growth, 1))
        if name == "candidate" and growth > 64:
            raise RuntimeError("Repeated requests grew by more than 64 MiB")


if __name__ == "__main__":
    work = workspace()
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--baseline", type=Path, help="Interleave a previous binary for comparison")
    parser.add_argument("--rounds", type=int, default=24)
    options = parser.parse_args()
    if options.rounds < 9:
        parser.error("Need at least nine rounds")
    candidate = work / "bin" / COMPILER
    origin = verified_origin(work)
    binaries = {}
    if options.baseline:
        binaries["baseline"] = options.baseline.resolve(strict=True)
        print("baseline", digest(binaries["baseline"]))
    print("candidate", origin["sha256"])
    binaries["candidate"] = candidate
    with tempfile.TemporaryDirectory(dir=work / "tmp") as tmp:
        root = Path(tmp)
        for stage in ("warm", "large", "protocol"):
            (root / stage).mkdir()
        benchmark(root / "warm", binaries, 30, options.rounds)
        benchmark(root / "large", {"candidate": candidate}, 300, 2)
        protocol(candidate, root / "protocol")
    if verified_origin(work) != origin:
        raise RuntimeError("Compiler inputs changed during the measurement")
