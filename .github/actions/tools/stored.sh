#!/bin/bash
# What earlier runs of CI left as artifacts. Any run can read them, unlike the caches of a pull request.
#   key FOLDER       print the name of everything that the compiler of a clean checkout is built from
#   get NAME FOLDER [RUN]  unpack the newest artifact with this name there, only from this run if it is given, or fail if there is none
#   wait JOB         wait until this job of the same run has passed, or fail once it didn't or after half an hour
#   passed NAME      print the number of a run of CI with this artifact in which every job passed, if there is one
set -euo pipefail

# The artifacts with a name that this repository made, newest first, and their runs. A fork's could claim anything, except to its own run.
# With a run, GitHub is asked only for that one's, as its first page may have only newer ones.
find_stored() {
  [ -n "$1" ] || { echo "No name" >&2; return 1; } # GitHub would answer with all artifacts.
  gh api "repos/$GITHUB_REPOSITORY/actions/${2:+runs/$2/}artifacts?name=$1&per_page=100" --jq ".artifacts
    | map(select((.expired | not) and .workflow_run and (.workflow_run.id == $GITHUB_RUN_ID or .workflow_run.head_repository_id == .workflow_run.repository_id)))
    | sort_by(.created_at, .id) | reverse | .[] | \"\(.id) \(.workflow_run.id)\""
}

case ${1:-} in
  key)
    # The folder says which Blood it needs.
    { cd "$2"; blood --version; echo "${BLOODY_KOTLIN_LTO:-thin}"
      git ls-files -s workspace.blood compiler rt tools/proof/build.blood tools/apps/use-kc.init.gradle.kts
    } | sha256sum | sed "s/^/$RUNNER_ARCH-/; s/ .*//" ;;
  get)
    found=$(find_stored "$2" "${4:-}")
    [ -n "$found" ] || { echo "No artifact $2" >&2; exit 1; }
    read -r id run <<< "$found"
    zip=$(mktemp "${TMPDIR:-/tmp}/stored.XXXXXX")
    trap 'rm "$zip"' EXIT
    gh api "repos/$GITHUB_REPOSITORY/actions/artifacts/$id/zip" > "$zip"
    unzip -qo "$zip" -d "$3"
    echo "$2 from run $run" ;;
  wait)
    # Few questions, as GitHub answers only 1,000 an hour for all runs together. If it doesn't, the next one may work.
    # A job that waits keeps a runner from the others, so not forever.
    for ((asked = 0; asked < 180; asked++)); do
      result=$(gh api "repos/$GITHUB_REPOSITORY/actions/runs/$GITHUB_RUN_ID/jobs?per_page=100" --jq ".jobs[] | select(.name == \"$2\") | .conclusion // empty") && [ -n "$result" ] && break
      result="no result yet"
      sleep "${WAIT:-10}"
    done
    [ "$result" = success ] || { echo "$2: $result" >&2; exit 1; } ;;
  passed)
    find_stored "$2" | while read -r _ run; do
      is_good=$(gh api "repos/$GITHUB_REPOSITORY/actions/runs/$run" --jq '.conclusion == "success" and (.path | startswith(".github/workflows/ci.yml"))')
      if [ "$is_good" = true ]; then echo "$run"; break; fi
    done ;;
  *) sed -n '2,6s/^# //p' "$0" >&2; exit 2 ;;
esac
