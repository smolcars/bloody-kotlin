"""Exercise the real Gradle hooks on two compilations and one test."""
from pathlib import Path
import argparse
import os
import subprocess
import tempfile

from artifacts import COMPILER, HOOK, verified_origin
from run import HERE, REFERENCE, audit, compare, isolate, workspace


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--candidate", choices=("blood",))
    args = parser.parse_args()
    work = workspace()
    isolate(work)
    env = os.environ.copy()
    env.update(HOME=str(work / "home"), GRADLE_USER_HOME=str(work / "cache/gradle"), TZ="America/New_York",
               BK_JARS=str(HERE / "reference.sha256"), BK_APP="fixture", BK_VARIANT="debug",
               JAVA_TOOL_OPTIONS=f"-Duser.home={work}/home -Djava.io.tmpdir={work}/tmp -XX:-UsePerfData")
    with tempfile.TemporaryDirectory(dir=work / "tmp") as temp:
        root = Path(temp)
        events = root / "events.jsonl"
        env["BK_EVIDENCE"] = str(events)
        (root / "settings.gradle").write_text("rootProject.name = 'verifier'\n")
        gradle = ["bash", work / "apps/mihon/gradlew", "--no-daemon", "--no-build-cache",
                  "--max-workers=1", "-Dorg.gradle.jvmargs=-Xmx1200m",
                  "-Pkotlin.compiler.execution.strategy=in-process"]
        (root / "build.gradle").write_bytes((HERE / "reference-jars.gradle").read_bytes())
        subprocess.run([*gradle, ":resolveReference"], check=True, cwd=root, env=env)
        # Losing the second -opt-in turns its value into a bogus source path.
        (root / "build.gradle").write_text("""
plugins { id 'org.jetbrains.kotlin.jvm' version '2.3.0' }
repositories { mavenCentral() }
dependencies { testImplementation 'junit:junit:4.13.2' }
tasks.withType(org.jetbrains.kotlin.gradle.tasks.KotlinCompile).configureEach {
    compilerOptions.freeCompilerArgs.addAll('-opt-in', 'kotlin.ExperimentalStdlibApi',
                                            '-opt-in', 'kotlin.ExperimentalUnsignedTypes')
}
""")
        for source, code in {
            "main/kotlin/Answer.kt": "internal fun answer(n: Int) = n + 1",
            "test/kotlin/AnswerTest.kt": """
class AnswerTest {
    @org.junit.Test fun answerIs42() = org.junit.Assert.assertEquals(42, answer(41))
}
""",
        }.items():
            path = root / "src" / source
            path.parent.mkdir(parents=True)
            path.write_text(code)
        def run(script, digest, reference):
            events.unlink(missing_ok=True)
            for file in root.glob("compiled-*.json"):
                file.unlink()
            subprocess.run([*gradle, "-I", script, "-I", HERE / "audit.init.gradle", ":bkTest"],
                           check=True, cwd=root, env=env)
            return audit(events, root, "fixture", digest, reference, 0)

        report = run(HERE / "reference.init.gradle", REFERENCE, True)
        if len(report["modules"]) != 2 or report["tests"] != [[":test", "AnswerTest", "answerIs42", "SUCCESS"]]:
            raise ValueError("Expected both Kotlin compilations and one passing test")
        if not args.candidate:
            return
        script = HOOK
        binary = work / "bin" / COMPILER
        digest = verified_origin(work)["sha256"]
        env.update(KC=str(HERE / "kc.py"), BK_COMPILER=str(binary), KC_STRICT="1",
                   KC_ANY_KOTLIN="1", KC_SERVE="0", KC_IGNORE_PLUGINS="")
        stale = root / "stale"
        stale.mkdir()
        (stale / "Old.class").touch()
        check = subprocess.run([env["KC"], "-d", stale, root / "src/main/kotlin/Answer.kt"],
                               cwd=root, env=env, capture_output=True, text=True)
        if not check.returncode or "empty Kotlin class output" not in check.stderr:
            raise ValueError("Expected a stale destination rejection")
        compare(report, run(script, digest, False))

        # Only in this fixture, make kc fail and let Gradle fall back to kotlinc.
        broken = root / "broken"
        broken.write_text('#!/bin/sh\nif [ "$1" = -kotlin-version ]; then echo 2.5.0; else exit 1; fi\n')
        broken.chmod(0o700)
        env.update(BK_COMPILER=str(broken), KC_STRICT="0")
        try:
            run(script, digest, False)
        except ValueError as error:
            if "fallback" not in str(error) or len(list(root.glob("failed-*.json"))) != 2:
                raise
            print("Rejected a successful Gradle run with two fallbacks")
        else:
            raise ValueError("Fallback accepted")

        # A server that dies without an answer must not hide why, nor keep the build waiting.
        broken.write_text('#!/bin/sh\nif [ "$1" = -kotlin-version ]; then echo 2.5.0; exit; fi\n'
                          'if [ "$1" = -serve ]; then read -r line; fi\n'
                          'echo "kc: internal compiler error: on purpose" >&2\nexit 2\n')
        env.update(KC=str(broken), KC_SERVE="1", KC_STRICT="1")
        died = subprocess.run([*gradle, "-I", script, ":compileKotlin"], cwd=root, env=env, timeout=600,
                              stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, errors="replace")
        for text in ("the server gave no answer", "kc failed on :compileKotlin:",
                     "  kc: internal compiler error: on purpose"):
            if not died.returncode or text not in died.stdout:
                raise ValueError(f"Expected a failed build that says {text!r}:\n{died.stdout[-4000:]}")
        print("Rejected a build whose compile server died")


if __name__ == "__main__":
    main()
