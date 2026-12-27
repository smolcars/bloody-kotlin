"""Check how the compiler treats files, pipes and its environment: errors, exit codes and modes."""
import argparse
import json
import os
import re
from pathlib import Path
import resource
import signal
import stat
import subprocess
import sys
import tempfile
import threading

from apps.artifacts import COMPILER, ROOT, verified_origin, workspace

LINUX = sys.platform == "linux"
EXPECTED = ROOT / "tests/files.tsv"
GOOD = "class Main { fun one(): Int = 1 }\n"


class Files:
    """Runs one compiler in a directory of its own for each case."""

    def __init__(self, compiler, root):
        self.compiler, self.root, self.dir, self.seen, self.good = compiler, root, None, {}, {}

    def case(self, name):
        self.name = name
        self.dir = self.root / name.replace(" ", "-")
        self.dir.mkdir()
        (self.dir / "a.kt").write_text(GOOD)
        return self.dir

    def run(self, *args, stdin=None, **options):
        environment = {"HOME": str(self.dir), "TMPDIR": str(self.dir), "PATH": "/nonexistent"}
        environment.update(options.pop("env", {}))
        # These two only work as the first argument.
        first = [] if args[0] in ("-serve", "-kotlin-version") else ["-no-jdk"]
        done = subprocess.run([self.compiler, *first, *args], cwd=self.dir, env=environment, input=stdin,
                              stdout=options.pop("stdout", subprocess.PIPE), stderr=options.pop("stderr", subprocess.PIPE),
                              timeout=60, **options)
        return done.returncode, self.clean(done.stdout), self.clean(done.stderr)

    def clean(self, data):
        text = (data or b"").decode("utf-8", "backslashreplace").replace(str(self.dir), "DIR")
        return re.sub("(n{100,}/?)+", "LONG", text)

    def add(self, result, *more):
        self.seen[self.name] = [*result, *more]

    def output(self, folder="out"):
        """The mode and name of each output, and whether it differs from what the good file gave."""
        root = self.dir / folder
        return [f"{stat.filemode(p.lstat().st_mode)} {p.relative_to(root)}{'' if p.is_dir() else self.compare(p)}"
                for p in sorted(root.rglob("*"))] if root.is_dir() else None

    def compare(self, file):
        data, good = file.read_bytes(), self.good.get(file.name)
        if good is None or data == good: return "" if data else " empty"
        return " cut" if good.startswith(data) else " different"


def limit(size):
    def apply():
        # A write past the limit stores what fits, and the next one fails.
        signal.signal(signal.SIGXFSZ, signal.SIG_IGN)
        resource.setrlimit(resource.RLIMIT_FSIZE, (size, size))
    return apply


def inputs(f):
    f.case("missing file"); f.add(f.run("-d", "out", "none.kt"))
    f.case("missing directory"); f.add(f.run("-d", "out", "none/a.kt"))
    d = f.case("empty directory"); (d / "empty").mkdir(); f.add(f.run("-d", "out", "empty"))
    d = f.case("good file"); result = f.run("-d", "out", "a.kt")
    f.good = {p.name: p.read_bytes() for p in d.glob("out/**/*") if p.is_file()}
    f.add(result, f.output(), f.good["Main.class"][:4].hex())
    d = f.case("directory with sources"); (d / "s/t").mkdir(parents=True)
    (d / "s/a.kt").write_text("class A"); (d / "s/t/b.kt").write_text("class B"); (d / "s/c.txt").write_text("class C")
    f.add(f.run("-d", "out", "s"), f.output())
    d = f.case("directory called like a source"); (d / "x.kt").mkdir(); f.add(f.run("-d", "out", "x.kt"))
    f.case("file as a directory"); f.add(f.run("-d", "out", "a.kt/b.kt"))
    d = f.case("broken link"); (d / "l.kt").symlink_to("gone.kt"); f.add(f.run("-d", "out", "l.kt"))
    d = f.case("link loop"); (d / "l.kt").symlink_to("l.kt"); f.add(f.run("-d", "out", "l.kt"))
    d = f.case("link to a source"); (d / "l.kt").symlink_to("a.kt"); f.add(f.run("-d", "out", "l.kt"), f.output())
    f.case("long name"); f.add(f.run("-d", "out", "n" * 300 + ".kt"))
    f.case("long path"); f.add(f.run("-d", "out", "/".join(["n" * 200] * 30) + ".kt"))
    d = f.case("deep path"); deep = Path(*["n" * 100] * 6); (d / deep).mkdir(parents=True); (d / deep / "b.kt").write_text("class B")
    f.add(f.run("-d", str(deep / "out"), str(deep / "b.kt")), f.output(deep / "out"))
    d = f.case("empty file"); (d / "e.kt").write_text(""); f.add(f.run("-d", "out", "e.kt"), f.output())
    d = f.case("error in a file"); (d / "e.kt").write_text("fun f(): Int = nothing\n"); f.add(f.run("-d", "out", "e.kt"), f.output())
    d = f.case("named pipe"); os.mkfifo(d / "p.kt")
    # In parts, so that one read doesn't get everything.
    writer = threading.Thread(target=feed, args=(d / "p.kt", [b"class ", b"// " + b"x" * 200000 + b"\n", b"Main"]), daemon=True)
    writer.start(); f.add(f.run("-d", "out", "p.kt"), f.output()); writer.join(10)
    if LINUX:
        d = f.case("name that is not text"); name = b"\xff\xfe.kt"
        with open(os.path.join(os.fsencode(d), name), "w") as out: out.write("fun f(): Int = nothing\n")
        f.add(f.run("-d", "out", name))
    d = f.case("unreadable file"); (d / "a.kt").chmod(0); f.add(f.run("-d", "out", "a.kt"))
    d = f.case("unreadable directory"); (d / "s").mkdir(); (d / "s").chmod(0); f.add(f.run("-d", "out", "s")); (d / "s").chmod(0o700)


def feed(path, parts):
    with open(path, "wb", buffering=0) as out:
        for part in parts: out.write(part)


def arguments(f):
    f.case("missing argument file"); f.add(f.run("@none"))
    d = f.case("directory as argument file"); (d / "s").mkdir(); f.add(f.run("@s"))
    d = f.case("argument file"); (d / "args").write_text("-d out 'a.kt'"); f.add(f.run("@args"), f.output())
    f.case("arguments from a pipe"); f.add(f.run("@/dev/stdin", stdin=b"-d out a.kt" + b" " * 100000), f.output())
    d = f.case("missing class path entry"); f.add(f.run("-cp", "none.jar:none", "-d", "out", "a.kt"), f.output())
    d = f.case("broken class path entry"); (d / "x.jar").write_text("no zip"); f.add(f.run("-cp", "x.jar", "-d", "out", "a.kt"), f.output())


def outputs(f):
    d = f.case("output folder is a file"); (d / "out").write_text(""); f.add(f.run("-d", "out", "a.kt"))
    d = f.case("output below a file"); (d / "out").write_text(""); f.add(f.run("-d", "out/x", "a.kt"))
    f.case("new folders"); f.add(f.run("-d", "out/x/y", "a.kt"), f.output())
    f.case("private modes"); f.add(f.run("-d", "out", "a.kt", umask=0o077), f.output())
    f.case("open modes"); f.add(f.run("-d", "out", "a.kt", umask=0), f.output())
    d = f.case("existing output"); (d / "out").mkdir(); (d / "out/Main.class").write_bytes(b"x" * 100000); (d / "out/Main.class").chmod(0o640)
    f.add(f.run("-d", "out", "a.kt"), f.output())
    d = f.case("output is a folder"); (d / "out/Main.class").mkdir(parents=True); f.add(f.run("-d", "out", "a.kt"))
    d = f.case("output through a link"); (d / "out").mkdir(); (d / "out/Main.class").symlink_to("../real"); f.add(f.run("-d", "out", "a.kt"), f.output(), (d / "real").is_file())
    f.case("size limit"); f.add(f.run("-d", "out", "a.kt", preexec_fn=limit(100)), f.output(), (f.dir / "out/Main.class").stat().st_size)
    if LINUX:
        d = f.case("full disk"); (d / "out").mkdir(); (d / "out/Main.class").symlink_to("/dev/full"); f.add(f.run("-d", "out", "a.kt"))
        # The class file then gets the descriptor of the standard output.
        d = f.case("full disk without standard output"); (d / "out").mkdir(); (d / "out/Main.class").symlink_to("/dev/full")
        f.add(f.run("-d", "out", "a.kt", preexec_fn=lambda: os.close(1)))
        with open("/dev/full", "wb") as full:
            f.case("full disk for messages"); f.add(f.run("none.kt", stderr=full))
            f.case("full disk for the version"); f.add(f.run("-kotlin-version", stdout=full))
    d = f.case("folder without write access"); (d / "out").mkdir(); (d / "out").chmod(0o500); f.add(f.run("-d", "out", "a.kt")); (d / "out").chmod(0o700)
    d = f.case("file without write access"); (d / "out").mkdir(); (d / "out/Main.class").write_text(""); (d / "out/Main.class").chmod(0o400); f.add(f.run("-d", "out", "a.kt"))


def pipes(f):
    def closed():
        reader, writer = os.pipe(); os.close(reader); return writer
    for name, args in (("version", ["-kotlin-version"]), ("server", ["-serve"])):
        f.case(f"closed output for the {name}"); end = closed()
        f.add(f.run(*args, stdout=end, stdin=json.dumps(["-no-jdk", "-d", "out", "a.kt"]).encode() + b"\n")); os.close(end)
    f.case("closed output for messages"); end = closed(); f.add(f.run("none.kt", stderr=end)); os.close(end)
    f.case("no standard streams"); f.add(f.run("-d", "out", "a.kt", preexec_fn=lambda: os.closerange(0, 3)), f.output())
    f.case("version"); f.add(f.run("-kotlin-version"))
    d = f.case("many messages"); (d / "e.kt").write_text("".join(f"fun f{i}(): Int = nothing{i}\n" for i in range(3000)))
    code, out, err = f.run("-d", "out", "e.kt"); f.add((code, out, err.count("\n"), err.splitlines()[-1:]))


def server(f):
    def lines(*requests): return b"".join(json.dumps(r).encode() + b"\n" for r in requests)
    one = ["-no-jdk", "-d", "out", "a.kt"]
    f.case("server"); f.add(f.run("-serve", stdin=lines(one, ["-no-jdk", "none.kt"], ["@none"], one)), f.output())
    f.case("server without a last newline"); f.add(f.run("-serve", stdin=lines(one)[:-1]), f.output())
    f.case("server with a bad request"); f.add(f.run("-serve", stdin=b"[1\n"))
    f.case("server with a long request"); f.add(f.run("-serve", stdin=lines(one).replace(b",", b"," + b" " * 300000)), f.output())
    # The compiler looks at these variables. A server keeps those that it started with.
    for name, env in (("no variables", {}), ("a broken JDK", {"JAVA_HOME": "jdk"}), ("bad Kotlin home", {"KOTLIN_HOME": "/nonexistent"}), ("bad Java home", {"JAVA_HOME": "/nonexistent"}),
                      ("empty homes", {"KOTLIN_HOME": "", "JAVA_HOME": "", "PATH": ""})):
        for run, args, stdin in (("command", ["-d", "out", "a.kt"], None), ("command with a JDK", ["-no-jdk=false", "-d", "out", "a.kt"], None),
                                 ("server", ["-serve"], lines(one, one[1:]))):
            d = f.case(f"{run} with {name}"); (d / "jdk/lib").mkdir(parents=True); (d / "jdk/lib/modules").write_text("no image")
            f.add(f.run(*args, env=env, stdin=stdin))


def results(compiler, root):
    files = Files(str(compiler), root)
    for part in (inputs, arguments, outputs, pipes, server): part(files)
    return {name: json.dumps(result) for name, result in files.seen.items()}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--base", type=Path, help="another compiler that has to behave the same")
    parser.add_argument("--print", action="store_true", help="show what the compiler does in each case, as tests/files.tsv has it for Linux")
    args = parser.parse_args()
    if not os.geteuid(): parser.error("root may read and write everything. Use another user")
    work = workspace()
    verified_origin(work)
    os.umask(0o022)
    with tempfile.TemporaryDirectory(dir=work / "tmp") as tmp:
        tmp = Path(tmp).resolve()
        (tmp / "new").mkdir(); (tmp / "old").mkdir()
        new = results(work / "bin" / COMPILER, tmp / "new")
        if args.print:
            for name, result in new.items(): print(name, result, sep="\t")
        elif args.base or LINUX:
            old = results(args.base.resolve(), tmp / "old") if args.base else dict(line.split("\t") for line in EXPECTED.read_text().splitlines())
            different = [name for name in new | old if new.get(name) != old.get(name)]
            for name in different: print(f"{name}\n  old {old.get(name)}\n  new {new.get(name)}")
            if different: sys.exit(f"{len(different)} of {len(new)} cases differ")
            print(f"{len(new)} cases are the same")
        else:
            parser.error("tests/files.tsv is for Linux. Name an older compiler with --base")


if __name__ == "__main__":
    main()
