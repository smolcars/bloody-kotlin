"""Build the unmodified Go compiler for the initial app survey."""
import hashlib
import json
import os
from pathlib import Path
import subprocess
import tempfile

from checkout import checkout
from run import KC, git, isolate, provenance, workspace


def main():
    work = workspace()
    isolate(work)
    source = work / "src/kc"
    env = dict(os.environ, GOENV="off", GOTOOLCHAIN="local", GOTELEMETRY="off",
               GOWORK="off", GOFLAGS="", GOMAXPROCS="4", HOME=str(work / "home"),
               TMPDIR=str(work / "tmp"), TEMP=str(work / "tmp"), TMP=str(work / "tmp"),
               GOCACHE=str(work / "cache/go"), GOPATH=str(work / "cache/gopath"),
               GOMODCACHE=str(work / "cache/mod"))
    checkout(source, "barteo/kotlin-compiler-go", KC)
    if git(source, "status", "--porcelain"):
        raise SystemExit("The initial survey requires unmodified kc sources")

    def go(*args):
        return subprocess.check_output(["go", *args], cwd=source, env=env, text=True).strip()

    if go("env", "GOVERSION") != "go1.27.2":
        raise SystemExit("Use Go 1.27.2")
    with tempfile.TemporaryDirectory(dir=work / "tmp") as temp:
        binary = Path(temp) / "kc"
        go("build", "-buildvcs=true", "-o", binary, "./cmd/kc")
        info = go("version", "-m", binary).splitlines()
        if f"\tbuild\tvcs.revision={KC}" not in info or "\tbuild\tvcs.modified=false" not in info:
            raise SystemExit("Unexpected kc build provenance")
        version = subprocess.check_output([binary, "-kotlin-version"], env=env, text=True).strip()
        if version != "2.5.0":
            raise SystemExit("Unexpected Kotlin version")
        digest = hashlib.sha256(binary.read_bytes()).hexdigest()
        data = provenance(source, digest)
        binary.replace(work / "bin/kc")
        (work / "bin/kc.json").write_text(json.dumps(data) + "\n")
        print(f"kc {KC}, Kotlin {version}, SHA-256 {digest}")


if __name__ == "__main__":
    os.umask(0o077)
    main()
