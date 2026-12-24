"""Build the pinned Go compiler with local patches."""
import hashlib
import json
import os
from pathlib import Path
import subprocess
import tempfile

from checkout import checkout
from patches import KC, source
from run import isolate, provenance, workspace


def main():
    work = workspace()
    isolate(work)
    env = dict(os.environ, GOENV="off", GOTOOLCHAIN="local", GOTELEMETRY="off",
               GOWORK="off", GOFLAGS="", GOMAXPROCS="4", HOME=str(work / "home"),
               TMPDIR=str(work / "tmp"), TEMP=str(work / "tmp"), TMP=str(work / "tmp"),
               GOCACHE=str(work / "cache/go"), GOPATH=str(work / "cache/gopath"),
               GOMODCACHE=str(work / "cache/mod"))
    checkout(work / "src/kc", "barteo/kotlin-compiler-go", KC)
    folder = source(work, create=True)
    print(f"Compiler sources in {folder.name}")

    def go(*args):
        return subprocess.check_output(["go", *args], cwd=folder, env=env, text=True).strip()

    if go("env", "GOVERSION") != "go1.27.2":
        raise SystemExit("Use Go 1.27.2")
    with tempfile.TemporaryDirectory(dir=work / "tmp") as temp:
        binary = Path(temp) / "kc"
        go("build", "-buildvcs=true", "-o", binary, "./cmd/kc")
        info = go("version", "-m", binary).splitlines()
        modified = "false" if folder.name == "kc" else "true"
        if f"\tbuild\tvcs.revision={KC}" not in info or f"\tbuild\tvcs.modified={modified}" not in info:
            raise SystemExit("Unexpected kc build provenance")
        version = subprocess.check_output([binary, "-kotlin-version"], env=env, text=True).strip()
        if version != "2.5.0":
            raise SystemExit("Unexpected Kotlin version")
        digest = hashlib.sha256(binary.read_bytes()).hexdigest()
        data = provenance(folder, digest)
        binary.replace(work / "bin/kc")
        (work / "bin/kc.json").write_text(json.dumps(data) + "\n")
        print(f"kc {KC}, Kotlin {version}, SHA-256 {digest}")


if __name__ == "__main__":
    os.umask(0o077)
    main()
