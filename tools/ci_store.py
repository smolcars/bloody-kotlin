#!/usr/bin/env python3
"""Share results between CI runs as artifacts, which any run can read, unlike the caches of a pull request.

  key FOLDER       print the name of everything that the compiler in this checkout is built from
  get NAME FOLDER  unpack the newest artifact with this name there, or fail if there is none
"""
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import zipfile


def compiler_key(checkout):
    """The checkout's own tools say what its build depends on."""
    code = "import json; from apps.artifacts import COMPILER, inputs; print(json.dumps(inputs(COMPILER), sort_keys=True))"
    record = subprocess.check_output([sys.executable, "-c", code], cwd=checkout, text=True,
                                     env=dict(os.environ, PYTHONPATH=str(Path(checkout).resolve() / "tools")))
    return f"{os.environ['RUNNER_ARCH']}-{hashlib.sha256(record.strip().encode()).hexdigest()}"


def newest(artifacts, run):
    """The newest one that this repository made. A fork's could claim anything, except to its own run."""
    usable = [a for a in artifacts if not a["expired"] and a["workflow_run"]
              and (a["workflow_run"]["id"] == run or a["workflow_run"]["head_repository_id"] == a["workflow_run"]["repository_id"])]
    return max(usable, key=lambda a: a["created_at"], default=None)


def get(name, folder):
    base = f"repos/{os.environ['GITHUB_REPOSITORY']}/actions/artifacts"
    found = json.loads(subprocess.check_output(["gh", "api", f"{base}?name={name}&per_page=100"]))["artifacts"]
    artifact = newest(found, int(os.environ["GITHUB_RUN_ID"]))
    if artifact is None:
        return False
    with tempfile.TemporaryFile() as file:
        subprocess.run(["gh", "api", f"{base}/{artifact['id']}/zip"], stdout=file, check=True)
        with zipfile.ZipFile(file) as archive:
            archive.extractall(folder)
    print(f"{name} from run {artifact['workflow_run']['id']}, {artifact['size_in_bytes'] / 1e6:.1f} MB")
    return True


if __name__ == "__main__":
    match sys.argv[1:]:
        case ["key", checkout]:
            print(compiler_key(checkout))
        case ["get", name, folder]:
            sys.exit(0 if get(name, Path(folder)) else f"No artifact {name}")
        case _:
            sys.exit(__doc__)
