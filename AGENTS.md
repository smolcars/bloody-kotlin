# Working on bloody-kotlin

Build a Kotlin/JVM 2.5.0 compiler in Blood by translating the pinned Go compiler
kc. First prove the Go compiler on four Android apps. Start the port only
after Gate 1. Stop after Gate 2 and report. Speed work comes later.

## Before a change

- State assumptions and the observable result that will prove the change.
  Pair each step with its check. Ask when the choice changes the goal.
- Read the plan and current task in `docs/`. Keep changes small. Follow nearby
  conventions, remove what the change makes unused and leave unrelated work
  alone. Avoid speculative features and options.
- Mark a deliberate limit with `shortcut: <the limit>, <when to upgrade>`.
- Read the diff before committing. Update the task list and the evidence for
  completed work in the same commit.

## Correct first, then fast

Accepting invalid code or silently emitting a class that behaves differently
is worse than failing to compile. Check behavior against JetBrains Kotlin
2.5.0, including interoperability with its libraries. Class files may differ.
Reject unsupported work explicitly. Never substitute another compiler.

| Problem | Change here |
| --- | --- |
| Kotlin semantics, diagnostics or JVM output | A focused patch against pinned kc, with its reason and Go regression test |
| How a Go construct translates | The go2blood translator |
| A library operation that needs a different implementation | An overlay for that package |
| Memory, strings, maps, slices, threads or host operations | The Blood runtime |

Never edit generated Blood by hand. Regenerate it with the change that caused
it and check for drift. The translator must stop with a diagnostic on anything
it cannot represent. Keep the Go source and translator until a separate
decision to retire them. Record patches worth offering upstream. Open
upstream issues or pull requests only when the user approves each one.

## Prove it

- Reproduce a bug with a failing test first. Run that test again after the
  fix and run the suites the change can affect. Never alter expectations,
  skip a test or loosen a comparison to get a passing result.
- Verify tools are present and inspect skips. Compare individual test
  outcomes, including subtests. For Blood changes run `blood test`, then
  `blood check`, `blood lint` and a build of affected binaries.
- On fresh app outputs, account for every production, generated and unit-test
  Kotlin source in every selected module. Reject fallback, missing tasks and
  reused classes. Compare with the same sources and options on kotlinc 2.5.0.
- State what passed, failed and remains unchecked. Measure before claiming
  speedups. Alternate comparable runs, compare warm with warm and report
  medians of several runs with wall time, CPU time and peak memory.

## Storage and privacy

- Use an absolute `BLOODY_KOTLIN_WORK` on the designated external drive.
  Verify the mount first. Stop if it is absent. Keep clones, app copies,
  worktrees, tools, logs, builds, caches and temporary files there. Set
  `TMPDIR`, JVM temp and home, `GOCACHE`, `GOMODCACHE`, `KC_KOTLINC_CACHE`
  and the translator cache explicitly. Check tools for hard-coded temp paths.
- Work only on pinned, disposable app copies. Leave original repositories,
  shared caches, SDKs and other devices alone. Use only the designated test
  emulator. Follow the plan's concurrency limit.
- Delete only this project's disposable outputs and worktrees, as soon as
  they are no longer needed. Check disk use at each phase boundary.
- This repository is public. Keep secrets, personal paths, hostnames and
  private source out of commits, fixtures and reports. Never print secrets.
  Keep raw compiler arguments, build models and logs private.

## Publish

Commit verified steps directly to `main`. Check the remote tip, rebase onto
new work and recheck before pushing. No pull requests, no force pushes.
Fix a red `main` first. Review the complete phase with both designated
reviewers before its closing push. Do not push during review.

CI time and cost matter. Test locally first. Use GitHub's free Linux runner.
Use Blacksmith only when that is measurably too slow, and macOS or Windows
only for changes needing those checks. Run real apps locally.
Skip docs-only changes, coalesce waiting pushes, cache expensive work and
avoid scheduled runs. Record wall time and runner minutes. Investigate
increases and never silently drop coverage.
