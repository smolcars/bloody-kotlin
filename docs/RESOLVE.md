# Call resolution

[compiler/resolve](../compiler/resolve) finds what a call means the way JetBrains' K2 does.
Nothing in the compiler calls it yet. [Issue 1374](https://github.com/smolcars/bloody-kotlin/issues/1374)
has the steps.

## Design

The package has the order of K2's search and nothing else: which levels are asked for a
name, in which order, which candidates are kept and where the search stops. It knows no
types and no declarations, and depends on no other package.

It never calls back. The caller describes the place of the call and the call itself, and
starts a `TowerResolver`. Then it takes the resolver's question, answers it and takes the
next one, until there is none:

| Question | Answer |
| --- | --- |
| What does this scope have under the name? | `found`, with a list of `Found` |
| What do the members of this receiver's type have under the name? | `found` |
| How applicable is this candidate? | `judged`, with a `CandidateApplicability` |

At the end `best_candidates` has the result. K2 runs each search as coroutines that wait
in a queue for their group. Here a task is a list of the functions it is in, each with the
step it stands at, and the queue is the same heap.

Values that are called aren't searched yet. K2 starts a second search beside each of these,
for a property of the name that has an `invoke`, so with a local `val f = { … }` and a
top-level `fun f()` the call `f()` means the variable, and this package alone answers the
function. That step changes the interface: a question and `may_contain_name` are tied to
the one name of the call, and that search also looks for `invoke`.

## Which K2 file each part follows

The K2 files are under `compiler/fir/resolve/src/org/jetbrains/kotlin/fir/resolve/calls`.

| Part | K2 source |
| --- | --- |
| [groups](../compiler/resolve/groups.blood) | `tower/TowerGroup.kt` |
| [levels](../compiler/resolve/levels.blood) | `tower/TowerLevels.kt`, `tower/TowerLevelHandler.kt` |
| [collector](../compiler/resolve/collector.blood) | `candidate/CandidateCollector.kt`, `CandidateApplicability.kt` in `compiler/resolution.common` |
| [manager](../compiler/resolve/manager.blood) | `tower/TowerResolveManager.kt`, with the heap of `java.util.PriorityQueue` |
| [tasks](../compiler/resolve/tasks.blood) | `tower/FirTowerResolveTask.kt` |
| [resolver](../compiler/resolve/resolver.blood) | `tower/FirTowerResolver.kt` |
| [place](../compiler/resolve/place.blood) | What the caller describes: `FirTowerDataContext` and `FirTowerDataElement` in `ImplicitReceiverUtils.kt`, and what the order reads of `candidate/CallInfo.kt`, `candidate/CallKind.kt` and `QualifierReceiver.kt` |

## Tests

`blood test compiler/resolve` runs the package's tests. Where a test has a Kotlin program in
its comment, kotlinc 2.5.0 printed what the comment says. An expectation that comes only
from K2's code is marked `from K2's code, not run`.

## The visibility rule

K2's `CheckVisibility` asks its visibility checker whether the place of a call sees a
declaration. The checker is ported as a part of its own. Nothing calls it yet.

The caller describes the declaration, the place of the use and the dispatch receiver as
plain values. It starts `VisibilityChecker.is_visible`, answers each `question()` with
`answered` and reads `visible()`. Where K2 reads a declaration, a supertype or a type, the
rule asks:

| Question | What K2 reads |
| --- | --- |
| `Declaration` | The facts of a class, or of the original of a declaration |
| `IsSubclassOf` | `isSubclassOf` |
| `ClassRepresentation` | `findClassRepresentation` for the type of the dispatch receiver |
| `IsSubtypeOf` | The subtype check for the receiver of a protected member |

| Part | K2 source |
| --- | --- |
| [visibility](../compiler/resolve/visibility.blood) | `FirVisibilityChecker.kt` in `compiler/fir/providers`, with the helpers that it calls in `ClassMembers.kt` of `compiler/fir/tree` |
| [visibility_java](../compiler/resolve/visibility_java.blood) | `FirJavaVisibilityChecker.kt` in `compiler/fir/fir-jvm` |
| [visibility_facts](../compiler/resolve/visibility_facts.blood) | What the caller describes: `Visibilities.kt` in `core/compiler.common`, `JavaVisibilities.kt` in `core/compiler.common.jvm`, `canSeeInternalsOf` in `FirModuleData.kt`, and what the two checkers read of a declaration, of the place of a use and of its dispatch receiver |
