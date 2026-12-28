#!/bin/bash
# What earlier runs of CI left as artifacts. Any run can read them, unlike the caches of a pull request.
#   key FOLDER       print the name of everything that the compiler of a clean checkout is built from
#   get NAME FOLDER  unpack the newest artifact with this name there, or fail if there is none
#   passed NAME      print the number of a run of CI with this artifact in which every job passed, if there is one
set -euo pipefail

# The artifacts with a name that this repository made, newest first, and their runs. A fork's could claim anything, except to its own run.
find_stored() {
  gh api "repos/$GITHUB_REPOSITORY/actions/artifacts?name=$1&per_page=100" --jq ".artifacts
    | map(select((.expired | not) and .workflow_run and (.workflow_run.id == $GITHUB_RUN_ID or .workflow_run.head_repository_id == .workflow_run.repository_id)))
    | sort_by(.created_at) | reverse | .[] | \"\(.id) \(.workflow_run.id)\""
}

case ${1:-} in
  key)
    # A commit from before the builder in Blood has the Python one.
    { blood --version; echo "${BLOODY_KOTLIN_LTO:-thin}"
      git -C "$2" ls-files -s workspace.blood compiler rt tools/proof/build.blood tools/build_blood.py tools/apps/artifacts.py tools/apps/use-kc.init.gradle.kts
    } | sha256sum | sed "s/^/$RUNNER_ARCH-/; s/ .*//" ;;
  get)
    found=$(find_stored "$2")
    [ -n "$found" ] || { echo "No artifact $2" >&2; exit 1; }
    read -r id run <<< "$found"
    zip=$(mktemp)
    trap 'rm "$zip"' EXIT
    gh api "repos/$GITHUB_REPOSITORY/actions/artifacts/$id/zip" > "$zip"
    unzip -qo "$zip" -d "$3"
    echo "$2 from run $run" ;;
  passed)
    find_stored "$2" | while read -r _ run; do
      is_good=$(gh api "repos/$GITHUB_REPOSITORY/actions/runs/$run" --jq '.conclusion == "success" and (.path | startswith(".github/workflows/ci.yml"))')
      if [ "$is_good" = true ]; then echo "$run"; break; fi
    done ;;
  *) sed -n '2,5s/^# //p' "$0" >&2; exit 2 ;;
esac
