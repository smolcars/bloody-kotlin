#!/usr/bin/env python3
"""Make independent, pinned source checkouts on the work volume."""
import os
import subprocess
import sys

from compat import MEDIA, verify_media
from run import APPS, git, workspace

KC = "a7c399348f5bd04eb8757572908e6fdac9b75885"


def checkout(folder, repo, revision):
    url = f"https://github.com/{repo}.git"
    if not folder.exists():
        folder.mkdir()
        subprocess.run(["git", "init", "-q", folder], check=True)
        subprocess.run(["git", "remote", "add", "origin", url], cwd=folder, check=True)
    if folder.resolve() != folder or not (folder / ".git").is_dir():
        raise ValueError(f"Expected an independent checkout for {repo}")
    if git(folder, "remote", "get-url", "origin") != url:
        raise ValueError(f"Wrong origin for {repo}")
    if not subprocess.run(["git", "rev-parse", "--verify", "-q", "HEAD"],
                          cwd=folder, stdout=subprocess.DEVNULL).returncode:
        if git(folder, "rev-parse", "HEAD") != revision:
            raise ValueError(f"Existing {repo} checkout differs from its pin")
        return
    subprocess.run(["git", "fetch", "-q", "--depth=1", "--no-tags", "origin", revision],
                   cwd=folder, check=True)
    subprocess.run(["git", "checkout", "-q", "--detach", revision], cwd=folder,
                   env=dict(os.environ, GIT_LFS_SKIP_SMUDGE="1"), check=True)
    if git(folder, "rev-parse", "HEAD") != revision:
        raise ValueError(f"Failed to check out {repo} at its pin")


def main():
    work = workspace()
    for folder in ("apps", "src", "bin", "tools", "tmp", "home", "cache", "logs", "results"):
        (work / folder).mkdir(exist_ok=True)
    os.environ["TMPDIR"] = str(work / "tmp")
    checkout(work / "src/kc", "barteo/kotlin-compiler-go", KC)
    for name, (repo, revision, project, variant) in APPS.items():
        root = work / "apps" / name
        checkout(root, repo, revision)
        if name == "element":
            # Only fetch assets required by the unit tests. Keep filters local.
            subprocess.run(["git", "lfs", "install", "--local", "--skip-repo", "--skip-smudge"],
                           cwd=root, check=True)
            subprocess.run(["git", "lfs", "pull", "--include", MEDIA + "/*", "--exclude=", "origin"],
                           cwd=root, check=True)
            verify_media(root)
        if not (work / "apps" / name / project / "gradlew").is_file():
            raise ValueError(f"Missing Gradle wrapper for {name}")
        print(f"{name} {revision[:12]} {variant}")


if __name__ == "__main__":
    os.umask(0o077)
    try:
        main()
    except (OSError, ValueError) as exc:
        sys.exit(str(exc))
