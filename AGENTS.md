# Working on bloody-kotlin

Maintain the Kotlin/JVM 2.5.0 compiler directly in Blood 0.0.28. The Go
port is complete. The [independence guide](docs/INDEPENDENCE.md) describes
the source layout, test prerequisites and verification commands.

## Pick the task

| Task | Local skill |
| --- | --- |
| Reproduce and fix one Kotlin rule | [kotlin-compiler-fix](.agents/skills/kotlin-compiler-fix/SKILL.md) |
| Compare Kotlin, the base and the change on identical inputs | [kotlin-differential-test](.agents/skills/kotlin-differential-test/SKILL.md) |
| Review a compiler change or recheck a finding | [kotlin-compiler-review](.agents/skills/kotlin-compiler-review/SKILL.md) |

Give one writer ownership of a shared rule at a time. Record the issue,
base commit, rule, affected packages and controls before parallel work.
Serialize changes to the same decision even when they touch different files.
Other agents can reduce examples, verify or review independently.

## Before a change

- State assumptions and the observable result that will prove the change.
  Pair each step with its check. Ask when the choice changes the goal.
- Read the plan in `docs/`, the issue of the current task and its
  [review record](docs/REVIEWS.md#the-review-record). Keep changes
  small. Follow nearby conventions, remove what the change makes unused and
  leave unrelated work alone. Avoid speculative features and options.
- Mark a deliberate limit with `shortcut: <the limit>, <when to upgrade>`.
- Read the diff before committing. Update the task list and the evidence for
  completed work in the same commit.
- Open work is in the GitHub issues: gaps under #629, speed under #664, the
  inference in #675. Before a merge, add each gap that the change finds but doesn't
  fix to the issue that fits. After it, tick what the change fixed.

## Correct first, then fast

Accepting invalid code or silently emitting a class that behaves differently
is worse than failing to compile. Check behavior against JetBrains Kotlin
2.5.0, including interoperability with its libraries. Class files may differ.
Reject unsupported work explicitly. Never substitute another compiler.

| Problem | Change here |
| --- | --- |
| Kotlin semantics, diagnostics or JVM output | The relevant package under `compiler/` and a regression test |
| Files, paths, standard streams and environment variables | The [disk package](compiler/disk) |
| Text, files, hashing, formatting or other library functions | The owning package in the [source guide](docs/INDEPENDENCE.md) |
| Memory, strings, maps, slices, threads or host operations | The Blood runtime under `rt/` |
| Gradle integration and proof of compilation | The hook and audit under `tools/apps/` |
| Tools that check the compiler | [tools/proof](docs/INDEPENDENCE.md#tools-in-blood) |

Edit Blood directly. There is one implementation for the CLI and tests.
Preserve type tags, data offsets, dispatch tables and runtime rooting
invariants when changing shared layouts. Keep test entry points and test flag registration out of the CLI.
Do not regenerate from Go. Open upstream issues or pull requests only
when the user approves each one.

## Prove it

- Reproduce a bug with a failing test first. After each fix, and between
  review rounds, run only that test and the tests for the code you changed.
- Run the full suites the change can affect once, on the final rebased code
  right before the merge. For Blood changes that run includes `blood test`,
  `blood check`, `blood lint` and a build of affected binaries. Repeat it only
  if it fails or the code changes afterwards.
- Never alter expectations, skip a test or loosen a comparison to get a
  passing result.
- Verify tools are present and inspect skips. Compare individual test
  outcomes, including subtests. Keep the complete reproducer when reducing
  it. A new or changed disagreement on one program blocks the change, even
  if other programs improve. Two cases don't block: Kotlin accepts a program
  and both the base and the change refuse it, or Kotlin refuses it, the
  change refuses it too, and neither the base nor the change reports
  Kotlin's error. The errors they report instead may differ. Add such a
  program to the issue that fits. Preserve interaction cases in the
  [regression suite](docs/INDEPENDENCE.md#compiler-regression-gate).
- Use `proof build`, `proof compare-cases`, `proof compare-kotlin`,
  `proof record-outputs`, `proof compare-records` and `proof check-server`
  directly instead of raw `blood build` or ad-hoc
  wrappers: they already build incrementally, cache JetBrains outputs, run
  in parallel and reuse `-serve` where supported.
- On fresh app outputs, account for every production, generated and unit-test
  Kotlin source in every selected module. Reject fallback, missing tasks and
  reused classes. Compare with the same sources and options on kotlinc 2.5.0.
- State what passed, failed and remains unchecked. Measure before claiming
  speedups. Alternate comparable runs, compare warm with warm and report
  medians of several runs with wall time, CPU time and peak memory.

## Storage and privacy

- Set `BLOODY_KOTLIN_WORK` to an existing, private, absolute directory
  with enough free space on a case-sensitive filesystem. Local storage,
  a container volume and an external drive all work. If using a mount,
  verify it first. Keep disposable clones, app copies, worktrees, tools,
  logs, builds, caches and temporary files there. Set
  `TMPDIR`, JVM temp and home, Blood and Clang caches and
  `KC_KOTLINC_CACHE` explicitly. Check tools for hard-coded temp paths.
- Work only on pinned, disposable app copies. Leave original repositories,
  shared caches, SDKs and other devices alone. Use only the designated test
  emulator. Follow the plan's concurrency limit.
- Delete only this project's disposable outputs and worktrees, as soon as
  they are no longer needed. Check disk use at each phase boundary.
- This repository is public. Keep secrets, personal paths, hostnames and
  private source out of commits, fixtures and reports. Never print secrets.
  Keep raw compiler arguments, build models and logs private.

## Publish

Work in small pull requests and merge them with the full-send skill. Its
review loop has each one reviewed by two models that didn't write it. Never
commit to `main` directly. Do not push during a round. Rebase onto the latest
`main`, recheck what that could affect and merge only when CI is green.
Force-push only your own branch, with `--force-with-lease`. Fix a red `main`
first. Require `compiler-regression-gate` on the current merge candidate.
Never bypass it.

Each task gets [four review rounds](docs/REVIEWS.md) in total, also across
threads, branches, agents and models. If a finding still blocks approval after
round 3, stop patching and reassess the design in writing. After round 4, stop
and hand the task off. Only the user can allow more rounds. Update the review
record in the issue after every round that leaves such a finding open. The next
agent continues with its count, finding IDs and failing programs.

CI time and cost matter. Test locally first. Use GitHub's standard runners
and ask the user before moving to paid ones. Only the last test of many pull
requests together uses a paid one, on a branch named `proof/bundle…`. Run real
apps locally. Skip docs-only changes, coalesce waiting pushes, cache expensive
work and avoid scheduled runs. Record wall time and runner minutes.
Investigate increases and never silently drop coverage.

## Cloud sandboxes (Boat)

Use a Boat sandbox only when the user asks for one.
Docs: https://docs.boat.dev/llms.txt. Prices and limits: run `boat limits`; never quote prices from memory.

- Create: `id=$(boat new --json | jq -r 'select(.event=="ready") | .id')`
- One-shot job: `boat run --push . -- npm test` (new sandbox, run, cost, delete; exits with the test exit code)
- Run: `boat exec "$id" --cwd my-app "npm test"` (30 s timeout; `--timeout 0` = no limit)
- Server: `boat exec "$id" --detach "npm run dev"`, then `boat exec "$id" --status <pid>`
- Copy files: `boat push "$id" ./my-app` (git-tracked files, to /home/user/my-app) or clone the repo inside the sandbox
- Public URL for a port: `boat ssh "$id" "host 3000 --private"`
- Always pass the sandbox id. `current` does not work in a non-interactive shell.
- When done: `boat stop "$id"` (keeps the disk for at least 14 days) or `boat delete "$id" --yes` (erases it)
