---
name: kotlin-compiler-review
description: Independently review a bloody-kotlin compiler change for semantic regressions, missing interactions and proof quality. Use for a local diff, a PR or a focused recheck.
---

# Review the behavior of one revision

Read AGENTS.md, the issue, the base and head revisions, prior findings and the review record in the issue. Say which of the task's four rounds this is, counted as in docs/REVIEWS.md. If none is left and the record doesn't say that the user allowed this round, don't review. Report that the task has to be handed off. Follow the storage rules. Stay read-only in the author's checkout. Do not publish or merge from this skill.

## Initial review

1. State the intended change in terms of what Kotlin accepts, reports or runs. Identify a nearby program that must keep working.
2. Trace the decision from its owner to the next phase. Say whether the change is made where that decision belongs. Check whether a failed candidate leaks state, an advisory type becomes mandatory, or code generation guesses a lost type or target.
3. Pick the smallest interaction the patch could affect that the author's tests omit. Run it with kotlin-differential-test. For a hidden setter, try a renamed import beside a star import, then move one candidate into a library. For expect/actual, vary same versus separate fragments and invoke an overload that inherits a default.
4. Compare the original whole program before reducing any failure. A separate explanation for each half cannot excuse a new wrong result in the original.

## Decide

Block a missed task requirement, a newly wrong program or a changed wrong answer. The two cases that AGENTS.md excepts, where the candidate still refuses a program with other errors than Kotlin's, are no changed answer. They and an unchanged issue outside scope go to the existing tracker. Missing evidence is a reason to withhold approval. Distinguish an unverified suspicion from a reproduced regression.

For each finding give a stable ID, severity, changed line, minimal input, complete original if different, Kotlin/base/head observations, and a replay command. Explain which decision first diverged. Return the exact reviewed commit, verdict and limits of verification.

## Recheck

Replay unresolved findings, preserved controls and interactions affected by the correction. Keep finding IDs across revisions and handoffs. Avoid repeating unrelated full suites. If corrections keep exposing the same lost fact, recommend isolating that decision or splitting the change. If round 3 left a finding open, check the written reassessment first. Withhold approval if it is missing or if the change only adds an exception for the newest failing program.

Before recommending merge, verify that required evidence covers the reviewed behavior on the current base. Inspect actual job outcomes. A green summary with required jobs skipped provides no compilation evidence. Review approval cannot replace a failing automated check.
