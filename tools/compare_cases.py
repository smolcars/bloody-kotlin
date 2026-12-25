#!/usr/bin/env python3
"""Compile each case in tests/cases with both compilers and compare what the programs do.

A case is one file. `// FILE: name` starts each source; text before the first one is Main.kt.
Sources under `lib/` form a library that Main uses. Every mix of compilers has to work then.
The library's classes of package `hidden` aren't there when Main compiles, only when it runs.
The program is the `main` in Main.kt. Header lines before any code can say
  // PLUGIN: serialization    also compose or metro, on both sides
  // REJECT: text             both must refuse Main, and our message must contain the text
  // LIBRARY: metro           it has Metro's declarations, which JetBrains' plugin reads only from
                              its own classes: don't try ours with it
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import os
from pathlib import Path
import re
import subprocess
import tempfile

from apps.artifacts import ROOT, workspace

CASES = ROOT / "tests/cases"
OURS, JETBRAINS = "ours", "jetbrains"
PLUGINS = {"serialization": ("KC_SERIALIZATION_CP", "kotlinx-serialization-compiler-plugin.jar"),
           "compose": ("KC_COMPOSE_CP", "compose-compiler-plugin.jar"),
           "metro": ("KC_METRO_CP", None)}


def read(path):
    """Split a case into its header options and its library and program sources."""
    options, lib, main, name = {}, {}, {}, "Main.kt"
    for line in path.read_text().splitlines(keepends=True):
        if match := re.match(r"// (PLUGIN|REJECT|LIBRARY): (.*)", line):
            options[match[1]] = match[2]
        elif match := re.match(r"// FILE: (\S+)", line):
            name = match[1]
        else:
            files = lib if name.startswith("lib/") else main
            files[name] = files.get(name, "") + line
    return options, lib, {k: v for k, v in main.items() if v.strip()}


def run(*args):
    result = subprocess.run([str(a) for a in args], stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
    return result.returncode, "\n".join(l for l in result.stdout.splitlines() if "JAVA_TOOL_OPTIONS" not in l)


def compile_module(who, binary, plugin, sources, classpath, out):
    kotlin = Path(os.environ["KOTLIN_HOME"])
    args = [binary] if who == OURS else [kotlin / "bin/kotlinc", "-no-stdlib"]
    if plugin and who == OURS:
        args.append(f"-{plugin}")
    elif plugin:
        jar = PLUGINS[plugin][1]
        args.append(f"-Xplugin={kotlin / 'lib' / jar if jar else os.environ['KC_METRO_PLUGIN']}")
    code, text = run(*args, "-jvm-target", "17", "-cp", classpath, "-d", out, *sources)
    java = [s for s in sources if s.suffix == ".java"]
    if code == 0 and java:
        code, text = run("javac", "-proc:none", "-cp", f"{out}:{classpath}", "-d", out, *java)
    return code, text


def outcomes(path, binary, ours_only):
    """Yield the compilers used, whether Main compiled, and the compiler's or the program's output."""
    options, lib, main = read(path)
    plugin = options.get("PLUGIN")
    base = str(Path(os.environ["KOTLIN_HOME"]) / "lib/kotlin-stdlib.jar")
    if plugin:
        base += ":" + os.environ[PLUGINS[plugin][0]]
    who = [OURS] if ours_only else [JETBRAINS, OURS]
    with tempfile.TemporaryDirectory(prefix="case-", dir=os.environ["TMPDIR"]) as scratch:
        root = Path(scratch)
        for name, text in {**lib, **main}.items():
            (root / "src" / name).parent.mkdir(parents=True, exist_ok=True)
            (root / "src" / name).write_text(text)
        libs = {}
        for a in who if lib else []:
            out = root / f"lib-{a}"
            code, text = compile_module(a, binary, plugin, [root / "src" / n for n in lib], base, out)
            if code:
                yield (a,), False, text
            else:
                (root / f"hidden-{a}").mkdir()
                if (out / "hidden").exists():
                    (out / "hidden").rename(root / f"hidden-{a}/hidden")
                libs[a] = f"{base}:{out}"
        for a, b in [(a, b) for a in libs for b in who] if lib else [(None, b) for b in who]:
            if (a, b) == (OURS, JETBRAINS) and options.get("LIBRARY") == "metro":
                continue
            classpath, out = libs[a] if lib else base, root / f"main-{a}-{b}"
            code, text = compile_module(b, binary, plugin, [root / "src" / n for n in main], classpath, out)
            if code == 0 and "REJECT" not in options:
                start = next(out.rglob("MainKt.class")).relative_to(out).with_suffix("")
                code, text = run("java", "-Xverify:all", "-cp", f"{out}:{classpath}:{root / f'hidden-{a}'}", ".".join(start.parts))
                yield (a, b), True, f"exit {code}\n{text}"
            else:
                yield (a, b), code == 0, text


def check(path, binary, ours_only):
    """Return a list of differences from JetBrains."""
    expected = read(path)[0].get("REJECT")
    problems, reference = [], None
    for who, compiled, text in outcomes(path, binary, ours_only):
        label = " then ".join(w for w in who if w)
        if len(who) == 1:
            problems.append(f"{label}: the library did not compile\n{text}")
        elif expected is not None:
            if compiled:
                problems.append(f"{label}: accepted invalid code")
            elif who[-1] == OURS and expected not in text:
                problems.append(f"{label}: expected '{expected}'\n{text}")
        elif not compiled:
            problems.append(f"{label}: did not compile\n{text}")
        elif text.startswith("exit 0\n") is False:
            problems.append(f"{label}: the program failed\n{text}")
        elif set(who) <= {None, JETBRAINS}:
            reference = text
        elif not ours_only and text != reference:
            problems.append(f"{label}: printed\n{text}\ninstead of\n{reference}")
    return problems


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("names", nargs="*", help="Cases to run instead of all")
    parser.add_argument("--compiler", type=Path, help="Another build of our compiler")
    parser.add_argument("--ours-only", action="store_true", help="Only check that ours works, for a quick look")
    args = parser.parse_args()
    binary = args.compiler or workspace() / "bin/bloody-kotlin"
    paths = sorted(CASES.glob("*.kt"))
    if args.names:
        paths = [CASES / f"{name}.kt" for name in args.names]
    if not paths:
        raise ValueError("No cases")
    failed = 0
    with ThreadPoolExecutor(4) as pool:
        for path, problems in zip(paths, pool.map(lambda p: check(p, binary, args.ours_only), paths)):
            failed += bool(problems)
            print(f"{'FAIL' if problems else 'ok'} {path.stem}", *(p[:1500] for p in problems), sep="\n  ", flush=True)
    print(f"{len(paths) - failed} of {len(paths)} cases match")
    raise SystemExit(bool(failed))


if __name__ == "__main__":
    main()
