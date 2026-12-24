#!/usr/bin/env python3
"""Run one pinned debug build and its JVM unit tests on a disposable checkout."""
import argparse
import csv
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
from zipfile import ZipFile
from collections import Counter

from compat import prepare
from results import inspect, compare

HERE = Path(__file__).resolve().parent
REFERENCE = "16f389272d6bfd2a02dde9b2f5b99048de8a55ffa03877accb45ec46fba15b81"
with (HERE.parents[1] / "docs/apps.tsv").open() as stream:
    APPS = {name: fields for name, *fields in csv.reader(stream, delimiter="\t")}


def git(path, *args):
    return subprocess.check_output(["git", *args], cwd=path, text=True).strip()


def workspace():
    work = Path(os.environ["BLOODY_KOTLIN_WORK"])
    if not work.is_absolute() or not work.is_dir() or work.resolve() != work:
        raise ValueError("Need an existing absolute work folder")
    if not any(folder.is_mount() and folder.parent != folder for folder in work.parents):
        raise ValueError("Work folder must be on a mounted external volume")
    return work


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


def audit(evidence, root, app, digest, reference, exit_code):
    if not evidence.exists():
        raise ValueError(f"Gradle failed ({exit_code}). See the private build log")
    events = [json.loads(line) for line in evidence.read_text().splitlines()]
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
    report = inspect(events, root, digest, reference, allow_empty=app == "gallery",
                     exit_code=exit_code, empty_suites=empty)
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


def build(work, app, compiler):
    repo, revision, project, variant = APPS[app]
    root = (work / "apps" / app / project).resolve()
    if work not in root.parents or git(root, "rev-parse", "HEAD") != revision:
        raise ValueError("Wrong app checkout")
    checkout = work / "apps" / app
    if checkout.resolve() != checkout or git(checkout, "remote", "get-url", "origin") != f"https://github.com/{repo}.git":
        raise ValueError("Expected an independent app checkout")
    prepare(app, checkout)
    run = Path(tempfile.mkdtemp(prefix=f"{app}-{compiler}-", dir=work / "results"))
    print(f"Recording {app} in {run.name}", flush=True)
    evidence = run / "events.jsonl"
    env = {k: v for k, v in os.environ.items() if not k.startswith(("KC_", "BK_"))}
    env.update(BK_APP=app, BK_VARIANT=variant, BK_EVIDENCE=str(evidence),
               HOME=str(work / "home"), GRADLE_USER_HOME=str(work / "cache/gradle"),
               ANDROID_HOME=str(work / "tools/sdk"), ANDROID_SDK_ROOT=str(work / "tools/sdk"),
               ANDROID_USER_HOME=str(work / "home/.android"),
               TMPDIR=str(work / "tmp"), TEMP=str(work / "tmp"), TMP=str(work / "tmp"))
    env["JAVA_TOOL_OPTIONS"] = (f"-Djava.io.tmpdir={work}/tmp -Duser.home={work}/home "
                                "-XX:-UsePerfData -XX:ActiveProcessorCount=4")
    reference = compiler == "reference"
    if reference:
        script = HERE / "reference.init.gradle"
        digest = REFERENCE
    else:
        script = work / "src/kc/tools/gradle/use-kc.init.gradle.kts"
        binary = work / "bin" / ("kc" if compiler == "go" else "bloody-kotlin")
        digest = hashlib.sha256(binary.read_bytes()).hexdigest()
        version = subprocess.check_output([binary, "-kotlin-version"], env=env, text=True)
        if version.strip() != "2.5.0":
            raise ValueError("Wrong Kotlin compiler version")
        env.update(KC=str(HERE / "kc.py"), BK_COMPILER=str(binary), KC_STRICT="1",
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
        if expected["revision"] != revision or expected["variant"] != variant:
            raise ValueError("Reference revision or variant differs")
        compare(expected, report)


if __name__ == "__main__":
    os.umask(0o077)
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("app", choices=APPS)
    parser.add_argument("compiler", choices=("reference", "go", "blood"))
    args = parser.parse_args()
    try:
        build(workspace(), args.app, args.compiler)
    except (ValueError, OSError) as exc:
        sys.exit(str(exc))
