#!/usr/bin/env python3
"""Run one pinned debug build and its JVM unit tests on a disposable checkout."""
import argparse
import csv
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
from zipfile import ZipFile
from collections import Counter

from compat import prepare
from results import inspect, compare
from patches import KC, HOOK, git, source

HERE = Path(__file__).resolve().parent
REFERENCE = "16f389272d6bfd2a02dde9b2f5b99048de8a55ffa03877accb45ec46fba15b81"
with (HERE.parents[1] / "docs/apps.tsv").open() as stream:
    APPS = {name: fields for name, *fields in csv.reader(stream, delimiter="\t")}


def provenance(folder, digest):
    return dict(kc=KC, tree=git(folder, "write-tree"), sha256=digest,
                hook=hashlib.sha256((folder / HOOK).read_bytes()).hexdigest())


def blood_inputs():
    """Identify translator, overlays, runtime and compiler toolchain together."""
    root = HERE.parents[1]
    version = subprocess.check_output(["blood", "--version"], text=True).strip()
    if not version.startswith("blood 0.0.22 "):
        raise ValueError("Use Blood 0.0.22")
    files = [HERE.parent / f for f in ("build_blood.py", "translate.py", "escapes.py")]
    for folder in ("tools/blood", "tools/go2blood", "rt"):
        files.extend(sorted(f for f in (root / folder).rglob("*") if f.is_file()))
    digest = hashlib.sha256(version.encode())
    for file in files:
        digest.update(file.relative_to(root).as_posix().encode() + b"\0")
        digest.update(hashlib.sha256(file.read_bytes()).digest())
    return digest.hexdigest()


def verified_origin(work, folder, compiler, digest):
    data = provenance(folder, digest)
    if compiler == "blood":
        receipt = json.loads((work / "bin/bloody-kotlin.json").read_text())
        generated = receipt.get("generated")
        if not isinstance(generated, str) or len(generated) != 64 or len(bytes.fromhex(generated)) != 32:
            raise ValueError("Missing translated source digest")
        data.update(blood=blood_inputs(), generated=generated)
    else:
        receipt = json.loads((work / "bin/kc.json").read_text())
    if data != receipt:
        raise ValueError("Compiler, sources or Gradle hook differ from the recorded build")
    return data


def workspace():
    work = Path(os.environ["BLOODY_KOTLIN_WORK"])
    if not work.is_absolute() or not work.is_dir() or work.resolve() != work:
        raise ValueError("Need an existing absolute work folder")
    if not any(folder.is_mount() and folder.parent != folder for folder in work.parents):
        raise ValueError("Work folder must be on a mounted external volume")
    return work


def isolate(work):
    # The CLI runs third-party Gradle builds. Only forward the toolchain
    # and locale, never the caller's credentials, Git settings or JVM flags.
    keep = {"PATH", "LANG", "LC_ALL", "LC_CTYPE", "JAVA_HOME", "JAVA21_HOME", "JAVA25_HOME",
            "BLOODY_KOTLIN_WORK", "PYTHONDONTWRITEBYTECODE"}
    for key in set(os.environ) - keep:
        del os.environ[key]
    os.environ.update(HOME=str(work / "home"), TMPDIR=str(work / "tmp"),
                      TEMP=str(work / "tmp"), TMP=str(work / "tmp"),
                      XDG_CACHE_HOME=str(work / "cache"), GIT_TERMINAL_PROMPT="0",
                      GIT_CONFIG_NOSYSTEM="1", GIT_CONFIG_GLOBAL=os.devnull)


def clean_outputs(root, linked=False):
    # Only disposable, ignored Gradle output. Never follow a symlink or
    # remove tracked files, sources named "build", or nested repositories.
    ignored = git(root, "ls-files", "-z", "--others", "--ignored", "--exclude-standard",
                  "--directory", "--no-empty-directory")
    scripts = ("settings.gradle", "settings.gradle.kts", "build.gradle", "build.gradle.kts")

    def remove(base, folder):
        if folder.resolve() != folder or not folder.is_dir() or (folder / ".git").exists():
            raise ValueError("Expected disposable Gradle outputs")
        if not any((folder.parent / name).is_file() for name in scripts):
            return
        relative = str(folder.relative_to(base))
        if git(base, "ls-files", "--", relative):
            raise ValueError("Expected disposable Gradle outputs")
        if base != root and subprocess.run(["git", "check-ignore", "-q", "--", relative], cwd=base).returncode:
            raise ValueError("Expected disposable Gradle outputs")
        shutil.rmtree(folder)

    for entry in ignored.split("\0"):
        if entry.endswith("/") and Path(entry).name == "build":
            remove(root, root / entry)

    if linked:
        # Git collapses the ignored node_modules tree to one entry. Inspect
        # only the Android modules of the pinned, installed packages.
        checkout = root.parent
        packages = checkout / "node_modules"
        for pattern in ("*/android/build", "@*/*/android/build"):
            for folder in packages.glob(pattern):
                if any((part / ".git").exists() for part in folder.parents if checkout in part.parents):
                    raise ValueError("Expected disposable Gradle outputs")
                remove(checkout, folder)


def apks(project, variant):
    artifacts = {}
    for metadata in (project / "build/outputs/apk").rglob("output-metadata.json"):
        info = json.loads(metadata.read_text())
        if info["variantName"] != variant:
            continue
        for entry in info["elements"]:
            apk = (metadata.parent / entry["outputFile"]).resolve()
            if project not in apk.parents:
                raise ValueError("Unexpected APK path")
            with ZipFile(apk) as archive:
                if not {"AndroidManifest.xml", "classes.dex"} <= set(archive.namelist()):
                    raise ValueError("Missing app manifest or bytecode")
            artifacts[str(apk.relative_to(project))] = hashlib.sha256(apk.read_bytes()).hexdigest()
    if not artifacts:
        raise ValueError(f"No APK for {variant}")
    return artifacts


def environment(events, app, suites):
    rows = [e for e in events if e["kind"] == "environment"]
    if len(rows) != 1 or rows[0]["zone"] != "America/New_York":
        raise ValueError("Missing or unexpected build environment")
    row = rows[0]
    # Only the apps' Gradle conventions and plugin builds live outside the root build.
    included = {"mihon": ["build-logic"], "nia": ["build-logic"],
                "ha": ["build-logic"], "element": ["plugins"], "blixt": ["gradle-plugin"]}
    if row["includes"] != included.get(app, []):
        raise ValueError("Unexpected included builds")
    # Allow another flavor only if we ran the selected Android unit tests in that module.
    flavors = {"noah": ["Mainnet", "Signet"], "wikipedia": ["Alpha", "Beta", "Custom", "Fdroid", "Prod"],
               "tasks": ["Googleplay"], "gallery": ["Gplay"], "element": ["Gplay"],
               "nia": ["Prod"], "ha": ["Full"]}
    other = {f"test{flavor}DebugUnitTest" for flavor in flavors.get(app, [])}
    if app == "blixt":
        # React Native also exposes release and optimized debug tasks.
        other = {f"testChain{chain}{mode}{build}UnitTest"
                 for chain in ("regtest", "testnet", "signet", "mainnet")
                 for mode in ("Normal", "Fakelnd") for build in ("Debug", "DebugOptimized", "Release")}
    desktop = {"tasks": [":composeApp:desktopTest"], "streetcomplete": [":desktopApp:test", ":app:desktopTest"]}
    available = set(row["available"])
    if not set(suites) <= available:
        raise ValueError("Unit-test task absent from inventory")
    for task in sorted(available - set(suites)):
        project, _, name = task.rpartition(":")
        if app == "blixt":
            if project == ":app" and name in other and ":app:testChainregtestNormalDebugUnitTest" in suites:
                continue
            if name == "testReleaseUnitTest" and f"{project}:testDebugUnitTest" in suites:
                continue
            raise ValueError(f"unaccounted test task {task}")
        if task in desktop.get(app, []):
            continue
        if app == "ha" and name.endswith("DebugScreenshotTestDefaultTestSuite"):
            continue  # Separate Android screenshot verification and update tasks.
        if name in other and any(t.rpartition(":")[0] == project and t.endswith("DebugUnitTest") for t in suites):
            continue
        raise ValueError(f"unaccounted test task {task}")
    return {key: row[key] for key in ("zone", "jdk", "available", "includes")}


def audit(evidence, root, app, digest, reference, exit_code):
    if not evidence.exists():
        raise ValueError(f"Gradle failed ({exit_code}). See the private build log")
    events = [json.loads(line) for line in evidence.read_text().splitlines()]
    if not reference:
        events.extend(json.loads(f.read_text()) for f in evidence.parent.glob("compiled-*.json"))
    empty = set()
    if app == "element":
        # The ordinary test task excludes the Paparazzi screenshot classes.
        empty.add(":tests:uitests:testDebugUnitTest")
    if app == "ha":
        # This module has device tests only. Its empty JVM task still runs.
        target = ":microwakeword:compileDebugUnitTestKotlin"
        if not any(e["kind"] == "end" and e["task"] == target and
                   e["skipped"] == "NO-SOURCE" for e in events):
            raise ValueError("Expected no local Kotlin tests for the wake-word module")
        empty.add(":microwakeword:testDebugUnitTest")
    # Blixt links Android library projects from node_modules beside android/.
    sources = root.parent if app == "blixt" else root
    report = inspect(events, sources, digest, reference, allow_empty=app == "gallery",
                     exit_code=exit_code, empty_suites=empty)
    report["environment"] = environment(events, app, report["suites"])
    if app == "element" and len(report["modules"].get(":tests:uitests:compileDebugUnitTestKotlin", [])) != 7:
        raise ValueError("Expected all seven Element X screenshot module inputs")
    return report


def record_reference(baseline, report):
    if baseline.exists():
        compare(json.loads(baseline.read_text()), report)
        return
    if report["assertions"]:
        pending = baseline.with_suffix(".pending.json")
        if not pending.exists():
            with pending.open("x") as out:
                json.dump(report, out)
            raise ValueError("Repeat the reference to confirm failing assertions")
        earlier = json.loads(pending.read_text())
        compare(earlier, report)
        compare(report, earlier)
    with baseline.open("x") as out:
        json.dump(report, out)


def build(work, app, compiler, held_out=False):
    final = app in ("ha", "streetcomplete") and compiler != "reference"
    if held_out != final or (final and compiler != "blood"):
        raise ValueError("Held-out candidates require Blood and --held-out at the end of Gate 2")
    isolate(work)
    repo, revision, project, variant = APPS[app]
    root = (work / "apps" / app / project).resolve()
    if work not in root.parents or git(root, "rev-parse", "HEAD") != revision:
        raise ValueError("Wrong app checkout")
    checkout = work / "apps" / app
    if checkout.resolve() != checkout or git(checkout, "remote", "get-url", "origin") != f"https://github.com/{repo}.git":
        raise ValueError("Expected an independent app checkout")
    prepare(app, checkout)
    clean_outputs(root, linked=app == "blixt")
    run = Path(tempfile.mkdtemp(prefix=f"{app}-{compiler}-", dir=work / "results"))
    print(f"Recording {app} in {run.name}", flush=True)
    evidence = run / "events.jsonl"
    env = os.environ.copy()
    env.update(BK_APP=app, BK_VARIANT=variant, BK_EVIDENCE=str(evidence), TZ="America/New_York",
               GRADLE_USER_HOME=str(work / "cache/gradle"),
               ANDROID_HOME=str(work / "tools/sdk"), ANDROID_SDK_ROOT=str(work / "tools/sdk"),
               ANDROID_USER_HOME=str(work / "home/.android"))
    env["JAVA_TOOL_OPTIONS"] = (f"-Djava.io.tmpdir={work}/tmp -Duser.home={work}/home "
                                "-Duser.timezone=America/New_York -XX:-UsePerfData -XX:ActiveProcessorCount=4")
    if app == "blixt":
        env.update(BUN_INSTALL_CACHE_DIR=str(work / "cache/bun"), CI="1",
                   BUN_RUNTIME_TRANSPILER_CACHE_PATH=str(work / "cache/bun-transpiler"),
                   npm_config_cache=str(work / "cache/npm"), CMAKE_BUILD_PARALLEL_LEVEL="3")
    reference = compiler == "reference"
    if reference:
        script = HERE / "reference.init.gradle"
        env["BK_JARS"] = str(HERE / "reference.sha256")
        digest = REFERENCE
    else:
        folder = source(work)
        script = folder / HOOK
        binary = work / "bin" / ("kc" if compiler == "go" else "bloody-kotlin")
        digest = hashlib.sha256(binary.read_bytes()).hexdigest()
        origin = verified_origin(work, folder, compiler, digest)
        version = subprocess.check_output([binary, "-kotlin-version"], env=env, text=True)
        if version.strip() != "2.5.0":
            raise ValueError("Wrong Kotlin compiler version")
        env.update(KC=str(HERE / "kc.py"), BK_COMPILER=str(binary), KC_STRICT="1", KC_IGNORE_PLUGINS="",
                   KC_ANY_KOTLIN="1", KC_SERVE="0", KC_JOBS="4")
    module = "androidApp" if app == "streetcomplete" else "app"
    assemble = f":{module}:assemble{variant[0].upper()}{variant[1:]}"
    command = ["bash", "gradlew", "--no-daemon", "--max-workers=3", "--no-parallel",
               "--no-build-cache", "--no-configuration-cache", "--no-configure-on-demand",
               "-Dorg.gradle.isolated-projects=false", "-Dorg.gradle.unsafe.isolated-projects=false", "--console=plain", "--continue",
               "-Pandroid.builder.sdkDownload=false", "-Pkotlin.compiler.execution.strategy=in-process",
               "-PnoahTestForks=2", "-Dorg.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8 -XX:+UseParallelGC "
               + env["JAVA_TOOL_OPTIONS"], "--init-script", script,
               "--init-script", HERE / "audit.init.gradle", assemble, ":bkTest"]
    with (run / "build.log").open("w") as log:
        result = subprocess.run(command, env=env, cwd=root, stdout=log, stderr=subprocess.STDOUT)
    report = audit(evidence, root, app, digest, reference, result.returncode)
    if not reference:
        report["provenance"] = origin
    report.update(app=app, revision=revision, variant=variant, compiler=compiler, sha256=digest,
                  apks=apks(root / module, variant))
    (run / "report.json").write_text(json.dumps(report, indent=2) + "\n")
    print(f"{len(report['modules'])} Kotlin tasks, {sum(map(len, report['modules'].values()))} files,"
          f" tests {dict(Counter(t[-1] for t in report['tests']))}")
    baseline = work / "results" / f"{app}-reference.json"
    if reference:
        record_reference(baseline, report)
    else:
        expected = json.loads(baseline.read_text())
        compare(expected, report)


if __name__ == "__main__":
    os.umask(0o077)
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("app", choices=APPS)
    parser.add_argument("compiler", choices=("reference", "go", "blood"))
    parser.add_argument("--held-out", action="store_true", help="final Gate 2 Blood check only")
    args = parser.parse_args()
    try:
        build(workspace(), args.app, args.compiler, args.held_out)
    except (ValueError, OSError) as exc:
        sys.exit(str(exc))
