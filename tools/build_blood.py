#!/usr/bin/env python3
"""Build and identify a fresh translation of the pinned compiler."""
import hashlib
import json
import os
import shutil
import subprocess

from translate import setup, translate
from run import blood_inputs, provenance


def generated(folder):
    files = [folder / "stays.txt", *sorted((folder / "app/gen").rglob("*.blood"))]
    if len(files) < 2:
        raise ValueError("No generated sources")
    digest = hashlib.sha256()
    for file in files:
        digest.update(file.relative_to(folder).as_posix().encode() + b"\0")
        digest.update(hashlib.sha256(file.read_bytes()).digest())
    return digest.hexdigest()


def main():
    work, kc = setup()
    tools = blood_inputs()
    original = translate(work, kc, [])
    try:
        inputs = generated(original)
        repeat = translate(work, kc, [])
        try:
            if generated(repeat) != inputs:
                raise ValueError("Regenerating changed the compiler source")
        finally:
            shutil.rmtree(repeat)
        binary = original / "bloody-kotlin"
        subprocess.run(["blood", "build", "app.main", "--release", "--lto", "thin",
                        "-o", binary], cwd=original, check=True)
        if generated(original) != inputs or blood_inputs() != tools:
            raise ValueError("Inputs changed during the build")
        if subprocess.check_output([binary, "-kotlin-version"], text=True).strip() != "2.5.0":
            raise ValueError("Unexpected Kotlin version")
        data = provenance(kc, hashlib.sha256(binary.read_bytes()).hexdigest())
        data.update(blood=tools, generated=inputs)
        out = work / "bin"
        out.mkdir(exist_ok=True)
        binary.replace(out / binary.name)
        (out / "bloody-kotlin.json").write_text(json.dumps(data) + "\n")
        print(f"Blood compiler {data['sha256']}, generated sources {inputs}")
    finally:
        shutil.rmtree(original)


if __name__ == "__main__":
    os.umask(0o077)
    main()
