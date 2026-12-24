#!/usr/bin/env python3
"""Exercise the older JVM Gradle plugin with separate and active KSP inputs."""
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
rootProject.name = "ksp-check"
""")
        (root / "build.gradle").write_text("""
import org.jetbrains.kotlin.gradle.plugin.CompilerPluginConfig
import org.jetbrains.kotlin.gradle.plugin.SubpluginOption

plugins { id 'org.jetbrains.kotlin.jvm' version '2.1.20' }
repositories { mavenCentral() }
dependencies {
    kotlinCompilerPluginClasspath "com.google.devtools.ksp:symbol-processing:2.1.20-1.0.31"
}
if (mode != 'missing') {
    kotlin.sourceSets.main.kotlin.srcDir('build/generated/ksp/main/kotlin')
}
if (mode == 'active') {
    def config = new CompilerPluginConfig()
    config.addPluginArgument("com.google.devtools.ksp.symbol-processing",
                             new SubpluginOption("apoption", "sample=true"))
    tasks.named('compileKotlin') { pluginOptions.add(config) }
}
tasks.register('probe', JavaExec) {
    classpath = sourceSets.main.runtimeClasspath
    mainClass = 'ExampleKt'
    jvmArgs '-Xverify:all'
}
""")
        src = root / "src/main/kotlin/Example.kt"
        generated = root / "build/generated/ksp/main/kotlin/Generated.kt"
        for path in (src, generated):
            path.parent.mkdir(parents=True)
        src.write_text('fun main() = println(generated())')
        generated.write_text('fun generated() = "generated result"')
        env = dict(os.environ, GRADLE_USER_HOME=str(work / "cache/gradle"),
                   JAVA_TOOL_OPTIONS=f"-Duser.home={work}/home -Djava.io.tmpdir={work}/tmp -XX:-UsePerfData",
                   KC=str(HERE / "kc.py"), KC_STRICT="1", KC_ANY_KOTLIN="1", KC_IGNORE_PLUGINS="",
                   KC_SERVE="0", BK_COMPILER=str(binary), BK_EVIDENCE=str(root / "events.jsonl"))
        command = ["bash", work / "apps/blixt/android/gradlew", "--no-daemon", "--no-configuration-cache",
                   "--no-build-cache", "--max-workers=1", "--console=plain", "-Dorg.gradle.jvmargs=-Xmx1200m",
                   "--init-script", kc / HOOK, "--rerun-tasks", ":probe"]
        args = dict(cwd=root, env=env, text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
        run = subprocess.run([*command, "-Pmode=separate"], **args)
        if run.returncode or "generated result" not in run.stdout.splitlines():
            raise ValueError("Expected the verified program to call the generated function")
        record, = root.glob("compiled-*.json")
        info = json.loads(record.read_text())
        if info["sha256"] != digest or info["files"] != sorted([str(src), str(generated)]):
            raise ValueError("Expected both sources on the candidate command line")
        record.unlink()
        for mode in ("active", "missing"):
            run = subprocess.run([*command, f"-Pmode={mode}"], **args)
            if (not run.returncode or "com.google.devtools.ksp:symbol-processing" not in run.stdout
                    or "uses compiler plugins kc does not apply" not in run.stdout
                    or any(root.glob("compiled-*.json"))):
                raise ValueError(f"Expected strict rejection for {mode} KSP")
        print("Verified separate KSP inputs and strict rejection of active and missing generation")


if __name__ == "__main__":
    os.umask(0o077)
    main()
