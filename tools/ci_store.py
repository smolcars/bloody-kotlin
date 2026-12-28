#!/usr/bin/env python3
"""Share results between CI runs as artifacts, which any run can read, unlike the caches of a pull request.

  key TARGET FOLDER  print the name of everything that this checkout's bloody-kotlin or verify-kotlin is built from
  get NAME FOLDER    unpack the newest artifact with this name there, or fail if there is none
  passed NAME        print the number of a run with this artifact in which every job passed, if there is one
"""
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import zipfile


def key(target, checkout):
    """The checkout's own tools say what its build depends on."""
    code = f"import json; from apps.artifacts import inputs; print(json.dumps(inputs({target!r}), sort_keys=True))"
    record = subprocess.check_output([sys.executable, "-c", code], cwd=checkout, text=True,
                                     env=dict(os.environ, PYTHONPATH=str(Path(checkout).resolve() / "tools")))
    return f"{os.environ['RUNNER_ARCH']}-{hashlib.sha256(record.strip().encode()).hexdigest()}"


def api(path):
    return json.loads(subprocess.check_output(["gh", "api", f"repos/{os.environ['GITHUB_REPOSITORY']}/actions/{path}"]))


def usable(artifacts, run):
    """Those that this repository made, newest first. A fork's could claim anything, except to its own run."""
    found = [a for a in artifacts if not a["expired"] and a["workflow_run"]
              and (a["workflow_run"]["id"] == run or a["workflow_run"]["head_repository_id"] == a["workflow_run"]["repository_id"])]
    return sorted(found, key=lambda a: a["created_at"], reverse=True)


def find(name):
    return usable(api(f"artifacts?name={name}&per_page=100")["artifacts"], int(os.environ["GITHUB_RUN_ID"]))


def passed(name):
    for artifact in find(name):
        run = api(f"runs/{artifact['workflow_run']['id']}")
        if run["conclusion"] == "success" and run["path"].startswith(".github/workflows/ci.yml"):
            return run["id"]
    return ""


def get(name, folder):
    base = f"repos/{os.environ['GITHUB_REPOSITORY']}/actions/artifacts"
    artifact = next(iter(find(name)), None)
    if artifact is None:
        return False
    with tempfile.TemporaryFile() as file:
        subprocess.run(["gh", "api", f"{base}/{artifact['id']}/zip"], stdout=file, check=True)
        with zipfile.ZipFile(file) as archive:
            archive.extractall(folder)
    print(f"{name} from run {artifact['workflow_run']['id']}, {artifact['size_in_bytes'] / 1e6:.1f} MB")
    return True


if __name__ == "__main__":
    command, *args = sys.argv[1:] or [""]
    if command == "key" and len(args) == 2:
        print(key(*args))
    elif command == "get" and len(args) == 2:
        sys.exit(0 if get(args[0], Path(args[1])) else f"No artifact {args[0]}")
    elif command == "passed" and len(args) == 1:
        print(passed(*args))
    else:
        sys.exit(__doc__)
