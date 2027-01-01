# Review rounds and handoffs

How many reviews a change gets, when to stop patching it and what to leave for
the next agent. These rules add to the review skill you use. Where they
differ, the stricter one applies.

## Four rounds for each task

A task is one compiler rule or one goal, usually with an issue. A round is one
pass of review, also if only one reviewer looks again. A finding is open if it
blocks approval, so nits don't count. Missing evidence does.

| Round | What it checks | If a finding is still open |
| --- | --- | --- |
| 1 | Is the change correct, and is it where the decision belongs? | Fix it where the wrong decision is made. |
| 2 | The fixes and the features they touch | Fix it and add the combination that failed to the tests. |
| 3 | The same | Stop patching and [reassess the design](#reassess-after-round-3). |
| 4 | The reassessed change, or what changed after approval | Stop and [hand the task off](#the-review-record). Don't merge. |

An approved change can merge after any round. If its behavior changes after
that, because of CI or a rebase, it needs another round. Ask the user if none
is left. A rebase that changes no behavior needs no new round.

The rounds belong to the task. They stay used in a new thread, branch or pull
request, for another agent or model, and when the same approach gets a new
name. Before you start, read the review record in the issue and look for
closed pull requests on the same rule. Continue their count and finding IDs.
If nobody wrote down how many rounds an unmerged attempt had, count three.

Tell the reviewers in every brief which issue and round this is, and give them
the review record and the earlier pull requests.

## Reassess after round 3

You can add failing programs to the tests, but don't edit the fix until this
is in the review record:

1. List the findings of all rounds together. Name the decision that they have
   in common. If there is none, the change does too much at once.
2. Say which fact that decision lacks, or which other place decides the same.
3. Choose one:
   - Make the decision where the fact is known, and remove the patches.
   - Split off the part without open findings and give it round 4. The rest
     is handed off with no rounds left.
   - Stop now and hand the task off.

One more exception for the newest failing program isn't a reassessment. Give
the reviewers of round 4 the reassessment with the change.

## A second attempt

After a handoff, only the user can allow four new rounds. Ask for them only for
a different design, which makes the decision in another place or from facts
that the first attempt didn't use. The same decision in cleaner code isn't
different. Add to the record what differs and how it answers each open
finding, and note there that the user agreed before you write code.

## The review record

Keep one comment in the issue of the task and edit it. Without an issue, use
the description of the pull request. Before there is one, keep the record in
the work folder. The writer updates it after every round that leaves a finding
open, before a fix or the next round, because a session can end at any time.
Update it also when the work stops for another reason or the change merges. A
change that is approved in round 1 needs no record.

```md
## Review record: <the rule>

Rounds used: <n> of 4, attempt <number, and where the user allowed it if not 1>
State: <in review, reassessed, blocked or merged>
Code: <pull request or branch>, last reviewed commit <sha>, base <sha>

| Program | Kotlin 2.5.0 | main | This change |
| --- | --- | --- | --- |
| <each failing program and control> | | | |

Open findings: <ID, severity, what is wrong, command that shows it>
Tried: <each approach and the program that it broke>
Next: <the change of design that is needed, and why>
```

- Put the whole programs in the comment or in `tests/cases` on the branch.
- Push the branch when you hand the task off, as a draft pull request, also if
  your review skill says not to push. Otherwise nobody else has the commit.
- This repository is public. Leave out private paths, logs and app code.
- The next agent first runs the open findings again on the current `main`. Then it
  continues at the next step, not at round 1.
