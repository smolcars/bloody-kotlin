#!/usr/bin/env python3
"""Run every check that a change to the compiler has to pass before it is merged.

It fetches the pinned inputs, builds the compiler and its test runner and runs the same checks as
CI, one at a time. --apps then builds the nine apps of docs/APPS.md, or those it names, with our
compiler and compares them with their reference reports. A failed check doesn't stop the others. Needs Blood and a JDK 21
on the path and BLOODY_KOTLIN_WORK.
"""
import argparse
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import time

from apps.artifacts import ROOT, workspace
from fetch_inputs import fetch

# Home Assistant and StreetComplete were held out and tried once.
APPS = ("noah", "mihon", "wikipedia", "libretube", "gallery", "tasks", "nia", "element", "blixt")


def python(script, *args):
    return [sys.executable, f"tools/{script}", *args]


def checks(sources, apps):
    """Each check's name and command. The builds come before what uses them."""
    yield "native tests", ["blood", "test"]
    yield "workspace check", ["blood", "check"]
    yield "tool tests", [sys.executable, "-m", "unittest", "discover", "-s", "tools"]
    yield "app tool tests", [sys.executable, "-m", "unittest", "discover", "-s", "tools/apps"]
    yield "tools build", ["sh", "-c", 'cd tools/proof && blood check && blood test && mkdir -p "$BLOODY_KOTLIN_WORK/bin" && blood build -o "$BLOODY_KOTLIN_WORK/bin/proof"']
    yield "compiler build", python("build_blood.py")
    yield "test runner build", python("build_blood.py", "--tests")
    yield "small programs", python("compare_cases.py")
    yield "programs of each kind", python("compare_programs.py")
    yield "options", python("check_options.py")
    yield "repeated compiles", ["proof", "check-repeats"]
    yield "servers and more workers", ["proof", "check-same"]
    yield "generated programs", python("compare_generated.py")
    yield "Kotlin conformance", python("compare_kotlin.py", sources)
    yield "package tests", python("compare_packages.py")
    for app in apps:
        yield f"app {app}", python("apps/run.py", app, "blood")


def environment(work, inputs):
    """The caller's environment with the inputs added and every temporary file and cache in the work folder."""
    env = {**os.environ, **inputs, "PYTHONDONTWRITEBYTECODE": "1"}
    for name, folder in (("TMPDIR", "tmp"), ("BLOOD_CACHE_DIR", "cache/blood"), ("KC_KOTLINC_CACHE", "cache")):
        path = Path(env.get(name, ""))
        if ".." in path.parts or work not in path.parents:  # macOS always sets TMPDIR to its own disk
            env[name] = str(work / folder)
    env["PATH"] = os.pathsep.join((str(work / "bin"), f"{env['KOTLIN_HOME']}/bin", env["PATH"]))
    return env


def run(name, command, env, log):
    """Run one check and print its result, with the end of its output when it fails."""
    start = time.monotonic()
    with log.open("wb") as stream:
        code = subprocess.run(command, cwd=ROOT, env=env, stdout=stream, stderr=subprocess.STDOUT).returncode
    lines = log.read_text(errors="replace").splitlines()
    print(f"{'FAIL' if code else 'ok  '} {name}, {time.monotonic() - start:.0f} s", *(lines[-30:] if code else lines[-1:]),
          sep="\n       ", flush=True)
    return code == 0


def run_all(commands, env, logs):
    """Return the names of the checks that failed. Nothing after a failed build would test the change."""
    failed = []
    for name, command in commands:
        if not run(name, command, env, logs / f"{name.replace(' ', '-')}.log"):
            failed.append(name)
            if name.endswith("build"):
                print("The checks after it did not run")
                break
    return failed


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--apps", nargs="*", action="extend", metavar="APP", help=f"Also build these apps, by default all of {', '.join(APPS)}")
    args = parser.parse_args()
    apps = [] if args.apps is None else list(dict.fromkeys(args.apps)) or APPS
    if set(apps) - set(APPS):
        parser.error(f"Expected apps among {', '.join(APPS)}")
    work = workspace()
    missing = [app for app in apps if not (work / f"results/{app}-reference.json").is_file()]
    if missing:
        parser.error(f"Build {', '.join(missing)} with JetBrains first, as docs/APPS.md describes")
    for folder in ("home", "results", "tmp"):
        (work / folder).mkdir(exist_ok=True)
    env = environment(work, fetch(work, True))
    logs = Path(tempfile.mkdtemp(prefix="check-", dir=work / "results"))
    print(f"Logs in {logs}", flush=True)
    start = time.monotonic()
    failed = run_all(checks(env["KOTLIN_SOURCE"], apps), env, logs)
    print("Failed: " + ", ".join(failed) if failed else "Everything passed", f"after {(time.monotonic() - start) / 60:.0f} minutes")
    raise SystemExit(bool(failed))


if __name__ == "__main__":
    os.umask(0o077)
    main()
