---
name: kotlin-compiler-fix
description: Fix a Kotlin/JVM behavior difference in bloody-kotlin. Use for compiler diagnostics, type inference, name resolution or emitted JVM behavior when the expected result comes from Kotlin 2.5.0.
---

# Fix one compiler rule

Read the repository's AGENTS.md, docs/PLAN.md, the issue and its review record. If an earlier attempt exists, continue its round count and findings as docs/REVIEWS.md says. Follow the storage, toolchain and concurrency rules before running anything. Use docs/INDEPENDENCE.md to locate the owning package.

## Prove the problem first

1. Write one sentence naming the observable that must change and one that must stay the same. Record the base commit.
2. Keep the complete failing input and reduce a copy. Add a case under `tests/cases` before the fix. Include a valid neighbor and an invalid neighbor that differ in one relevant fact.
3. Run `proof build` and `proof compare-cases NAME` on the unfixed compiler. Check the actual failure against Kotlin 2.5.0. A crash, absent dependency or unrelated error does not establish the bug. If main already agrees, identify the missing variant before editing.

## Find who owns the decision

Trace one working input and one failing input to the first place their treatment diverges. State which fact that phase knows and what the next phase may assume.

- Inference — read docs/INFERENCE.md. Trace the expected type, candidate trial, rollback and fallback in `compiler/check` and `compiler/infer`. Can a provisional operator hint make a diagnostic survive a failed trial?
- Property access — compare reads, plain writes and updates. Check visibility, aliases and candidate priority before changing the selected accessor. Include a library declaration competing with a source declaration.
- JVM output — inspect the chosen symbol and substituted type before emission. If the checker lost a fact, fix its representation there. Check behavior with libraries produced by both compilers.

Change the smallest rule that explains the difference. If the fix needs another search, a second inference pass or source inspection in code generation, first demonstrate why the existing decision cannot be reused.

## Finish

Rebuild and rerun the failing case, its controls and affected tests. Use kotlin-differential-test for interactions. Preserve any new counterexample in executable form. If a correction breaks a previously working control, revisit the decision that produced both answers before adding an exception.

After each review round that leaves a blocker or a bug that users will hit open, update the review record in the issue before fixing anything. After round 3, write the reassessment from docs/REVIEWS.md before the next edit. After round 4, or when you stop for another reason, hand the task off with that record. Keep checks focused between reviews. Run the full affected suites once on the final rebased code before merge, repeating only on failure or further changes. Follow AGENTS.md for authorized publication.
