#!/usr/bin/env python3
"""Exercise standard library boundaries in a small translated program."""
import os
from pathlib import Path
import shutil
import subprocess
import tempfile

from compare_packages import MODULE, blood_results, compare, go_results, merge_shards
from translate import TOOLS, setup


def main():
    work, _ = setup()
    translator = TOOLS / "go2blood"
    with tempfile.TemporaryDirectory(dir=work / "tmp") as temp:
        root = Path(temp)
        src = root / "source"
        shutil.copytree(translator / "testdata", src / "interop")
        (src / "go.mod").write_text(f"module {MODULE.rstrip('/')}\n\ngo 1.27.2\n")
        cases = subprocess.check_output(["go", "test", "-json", "-count=1", "./interop"], cwd=src)
        expected = go_results(cases.splitlines())["interop"]
        ws = root / "blood"
        shutil.copytree(TOOLS / "blood", ws)
        shutil.copytree(TOOLS.parent / "rt", ws / "rt")
        subprocess.run(["go", "run", ".", "-src", src, "-overlay", translator / "overlay",
                        "-skip", translator / "skip.txt", "-tests", "interop", "-out", ws / "app/gen"],
                       cwd=translator, check=True)
        binary = root / "interop"
        subprocess.run(["blood", "build", "app.main", "--opt", "0", "-o", binary], cwd=ws, check=True)
        # A helper with no root slots cannot safely suspend for a callback that collects.
        nested = subprocess.run([binary, "TestGCThroughCallback"], cwd=src / "interop",
                                env=dict(os.environ, BK_NESTED_GC="1"), capture_output=True, text=True)
        if not nested.returncode or "unrooted caller" not in nested.stderr + nested.stdout:
            raise SystemExit("Expected rejection of a collection across an unrooted caller")
        parts = []
        for shard in ("0/2", "1/2"):
            result = subprocess.check_output([binary, "TestShardNames"], cwd=src / "interop",
                                              env=dict(os.environ, TEST_SHARD=shard), text=True)
            parts.append(blood_results(result.splitlines()))
        subset = {k: v for k, v in expected.items() if k.split("/")[0] == "TestShardNames"}
        compare("sharded", subset, merge_shards("TestShardNames", parts))
        run = subprocess.run([binary], cwd=src / "interop", text=True, stdout=subprocess.PIPE)
        if run.returncode:
            raise SystemExit(run.stdout or f"Test process exited with {run.returncode}")
        compare("interop", expected, blood_results(run.stdout.splitlines()))


if __name__ == "__main__":
    os.umask(0o077)
    main()
