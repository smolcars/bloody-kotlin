"""Source compatibility changes applied equally to every compiler's app copy."""
from pathlib import Path
import subprocess


def prepare(app, checkout):
    def status():
        return subprocess.check_output(["git", "status", "--porcelain"], cwd=checkout, text=True)
    if app != "libretube":
        if status():
            raise ValueError("App copy has local changes")
        return

    # Since Kotlin 2.5 a nonlocal return inside an expression body needs an
    # explicit type. Both functions were inferred as Unit on Kotlin 2.3.
    path = Path("app/src/main/java/com/github/libretube/util/PlayingQueue.kt")
    original = subprocess.check_output(["git", "show", f"HEAD:{path}"], cwd=checkout)
    lines = original.splitlines(keepends=True)
    for number in (75, 155):
        line = lines[number - 1]
        if line.count(b") = synchronized(") != 1:
            raise ValueError("LibreTube pin no longer matches the Kotlin 2.5 adjustment")
        lines[number - 1] = line.replace(b") = synchronized(", b"): Unit = synchronized(")
    revised = b"".join(lines)
    source = checkout / path
    if status() == "" and source.read_bytes() == original:
        source.write_bytes(revised)
    if status() != f" M {path}\n" or source.read_bytes() != revised:
        raise ValueError("Unexpected changes in the LibreTube copy")
