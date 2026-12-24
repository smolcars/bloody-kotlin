#!/usr/bin/env python3
"""Check that the candidate only accepts the explicitly disabled Redacted plugin."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import subprocess
import tempfile

from patches import HOOK, source
from run import HERE, isolate, verified_origin, workspace


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("compiler", choices=("go", "blood"))
    compiler = parser.parse_args().compiler
    work = workspace()
    isolate(work)
    kc = source(work)
    binary = work / "bin" / ("kc" if compiler == "go" else "bloody-kotlin")
    digest = hashlib.sha256(binary.read_bytes()).hexdigest()
    verified_origin(work, kc, compiler, digest)
    with tempfile.TemporaryDirectory(dir=work / "tmp") as tmp:
        root = Path(tmp)
        (root / "settings.gradle").write_text("""
pluginManagement {
    repositories { mavenCentral(); gradlePluginPortal() }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "org.jetbrains.kotlin.jvm")
                useModule("org.jetbrains.kotlin:kotlin-gradle-plugin:" + requested.version)
        }
    }
}
rootProject.name = "redaction-check"
""")
        (root / "build.gradle").write_text("""
plugins {
    id 'org.jetbrains.kotlin.jvm' version '2.4.10'
    id 'dev.zacsweers.redacted' version '1.18.0'
}
repositories { mavenCentral() }
redacted {
    redactedAnnotation = "sample/Sensitive"
    enabled = providers.gradleProperty("mask").get() == "true"
}
tasks.register('probe', JavaExec) {
    classpath = sourceSets.main.runtimeClasspath
    mainClass = 'sample.ExampleKt'
    jvmArgs '-Xverify:all'
}
""")
        src = root / "src/main/kotlin/Example.kt"
        src.parent.mkdir(parents=True)
        src.write_text("""
package sample
@Retention(AnnotationRetention.SOURCE)
@Target(AnnotationTarget.PROPERTY)
annotation class Sensitive

data class Example(val id: Int, @Sensitive val note: String)
fun main() = println(Example(3, "test"))
""")
        env = dict(os.environ, GRADLE_USER_HOME=str(work / "cache/gradle"),
                   JAVA_TOOL_OPTIONS=f"-Duser.home={work}/home -Djava.io.tmpdir={work}/tmp -XX:-UsePerfData",
                   KC=str(HERE / "kc.py"), KC_STRICT="1", KC_ANY_KOTLIN="1", KC_IGNORE_PLUGINS="",
                   KC_SERVE="0", BK_COMPILER=str(binary), BK_EVIDENCE=str(root / "events.jsonl"))
        command = ["bash", work / "apps/tasks/gradlew", "--no-daemon", "--no-configuration-cache",
                   "--no-build-cache", "--max-workers=1", "--console=plain", "-Dorg.gradle.jvmargs=-Xmx1200m",
                   "--init-script", kc / HOOK, ":clean", ":probe"]
        args = dict(cwd=root, env=env, text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
        run = subprocess.run([*command, "-Pmask=false"], **args)
        if run.returncode or "Example(id=3, note=test)" not in run.stdout.splitlines():
            raise ValueError("Disabled plugin changed the data class or failed to compile")
        record, = root.glob("compiled-*.json")
        info = json.loads(record.read_text())
        if info["sha256"] != digest or info["files"] != [str(src)]:
            raise ValueError("Expected the selected compiler to build Example.kt")
        record.unlink()
        run = subprocess.run([*command, "-Pmask=true"], **args)
        if (not run.returncode or "dev.zacsweers.redacted:redacted-compiler-plugin" not in run.stdout
                or "uses compiler plugins kc does not apply" not in run.stdout
                or any(root.glob("compiled-*.json"))):
            raise ValueError("Expected strict rejection with masking enabled")
        print("Verified unmasked output when disabled and strict rejection when enabled")


if __name__ == "__main__":
    os.umask(0o077)
    main()
