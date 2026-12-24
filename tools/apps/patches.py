"""Materialize kc plus the ordered local patches. Keep the pinned checkout clean."""
import os
from pathlib import Path
import subprocess
import tempfile

KC = "a7c399348f5bd04eb8757572908e6fdac9b75885"
HOOK = Path("tools/gradle/use-kc.init.gradle.kts")
PATCHES = Path(__file__).resolve().parents[2] / "patches"


def git(path, *args):
    return subprocess.check_output(["git", *args], cwd=path, text=True).strip()


def source(work, create=False):
    base = work / "src/kc"
    if git(base, "rev-parse", "HEAD") != KC or git(base, "status", "--porcelain"):
        raise ValueError("Expected a clean pinned kc checkout")
    patches = sorted(PATCHES.glob("*.patch"))
    if not patches:
        return base

    # Derive the expected Git tree independently of the files to be built.
    # A temporary index leaves the original checkout and its index intact.
    with tempfile.TemporaryDirectory(dir=work / "tmp") as temp:
        env = dict(os.environ, GIT_INDEX_FILE=str(Path(temp) / "index"))

        def index(*args):
            return subprocess.check_output(["git", *args], cwd=base, env=env, text=True).strip()

        index("read-tree", KC)
        for patch in patches:
            index("apply", "--cached", "--whitespace=error", patch)
        tree = index("write-tree")
        folder = work / "src" / ("kc-" + tree)
        if create and not folder.exists():
            clone = Path(temp) / "kc"
            git(base, "clone", "-q", "--no-hardlinks", "--no-checkout", base, clone)
            git(clone, "remote", "remove", "origin")
            git(clone, "checkout", "-q", "--detach", KC)
            for patch in patches:
                git(clone, "apply", "--index", "--whitespace=error", patch)
            clone.rename(folder)

    if folder.resolve() != folder or git(folder, "rev-parse", "HEAD") != KC or git(folder, "write-tree") != tree:
        raise ValueError("Unexpected patched kc source tree")
    if git(folder, "diff", "--name-only") or git(folder, "ls-files", "--others"):
        raise ValueError("Patched kc checkout has local changes")
    return folder
