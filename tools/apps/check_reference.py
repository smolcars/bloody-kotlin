"""Integration regression for repeated compiler flags and older Gradle plugins."""
from pathlib import Path
import json
import os
import subprocess
import tempfile

from run import HERE, REFERENCE, inspect, workspace


def main():
    work = workspace()
    env = dict(os.environ, HOME=str(work / "home"), GRADLE_USER_HOME=str(work / "cache/gradle"),
               TMPDIR=str(work / "tmp"), BK_APP="fixture", BK_VARIANT="debug",
               JAVA_TOOL_OPTIONS=f"-Duser.home={work}/home -Djava.io.tmpdir={work}/tmp -XX:-UsePerfData")
    with tempfile.TemporaryDirectory(dir=work / "tmp") as temp:
        root = Path(temp)
        events = root / "events.jsonl"
        env["BK_EVIDENCE"] = str(events)
        (root / "settings.gradle").write_text("rootProject.name = 'verifier'\n")
        gradle = ["bash", work / "apps/mihon/gradlew", "--no-daemon", "--no-build-cache",
                  "--max-workers=1", "-Dorg.gradle.jvmargs=-Xmx1200m"]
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
        subprocess.run([*gradle, "-I", HERE / "reference.init.gradle",
                        "-I", HERE / "audit.init.gradle", ":bkTest"], check=True, cwd=root, env=env)
        report = inspect([json.loads(line) for line in events.read_text().splitlines()],
                         root, REFERENCE, True)
        if len(report["modules"]) != 2 or report["tests"] != [[":test", "AnswerTest", "answerIs42", "SUCCESS"]]:
            raise ValueError("Expected both Kotlin compilations and one passing test")


if __name__ == "__main__":
    main()
