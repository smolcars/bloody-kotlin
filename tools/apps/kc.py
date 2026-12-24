#!/usr/bin/env python3
"""Record what the selected compiler actually received, after it succeeds."""
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile


def main(args):
    compiler = Path(os.environ["BK_COMPILER"])
    if args == ["-kotlin-version"]:
        os.execv(compiler, [str(compiler), *args])
    if args.count("-d") != 1 or "-serve" in args:
        raise SystemExit("Expected one direct kc compilation")
    destination = Path(args[args.index("-d") + 1])
    # The upstream hook deletes the destination. Verify that succeeded
    # before an old class can hide a missing compiler output.
    if destination.is_symlink() or (destination.exists() and
                                    (not destination.is_dir() or any(destination.iterdir()))):
        raise SystemExit("Expected an empty Kotlin class output directory")
    result = subprocess.run([compiler, *args])
    if result.returncode:
        # Preserve failed modules for local reproduction. Never print the
        # arguments or mix them into the portable test inventory.
        directory = Path(os.environ["BK_EVIDENCE"]).parent
        with tempfile.NamedTemporaryFile("w", dir=directory, prefix="failed-",
                                         suffix=".json", delete=False) as stream:
            json.dump(dict(cwd=os.getcwd(), args=args), stream)
        return result.returncode
    row = dict(kind="compiled", output=str(destination), fresh=True,
               files=sorted(arg for arg in args if arg.endswith(".kt")),
               sha256=hashlib.sha256(compiler.read_bytes()).hexdigest())
    with open(os.environ["BK_EVIDENCE"], "a", encoding="utf-8") as stream:
        stream.write(json.dumps(row) + "\n")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
