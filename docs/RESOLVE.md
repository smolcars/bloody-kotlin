# Call resolution

[compiler/resolve](../compiler/resolve) finds what a call means the way JetBrains' K2 does.
Nothing in the compiler calls it yet. [Issue 1374](https://github.com/smolcars/bloody-kotlin/issues/1374)
has the steps.

## Design

The package has the order of K2's search: which levels are asked for a name, in which
order, which candidates are kept and where the search stops. It also has K2's list of
checks for a candidate of each kind of call, and runs it. It knows no types, and depends
on no other package.

It never calls back. The caller describes the place of the call and the call itself, and
starts a `TowerResolver`. Then it takes the resolver's question, answers it and takes the
next one, until there is none:

| Question | Answer |
| --- | --- |
| What does this scope have under the name? | `found`, with a list of `Found` |
| What do the members of this receiver's type have under the name? | `found` |
| What are the constructors of this class? A level that looks for functions first asks its scope or type for the classes of the name, chooses one as K2 does, and asks this before it asks for the functions. It asks the scope or the type that gave the class, so the caller takes the class as that one has it. | `found`, with the declared constructors and then the SAM constructor |
| What do the checks read of the declaration of this candidate? | `declared`, with a `Declaration`: its kind, its parameters and so on |
| Which functions does this candidate override? Only asked for a function from the scope of a type, if an argument is named and the function takes its parameter names from there or can differ from them: it is a substitution or intersection override, or from Java. | `overridden`, with their parameter names |
| Does K2's visibility checker let the place of the call see this candidate, the type alias of its constructor or the explicit backing field of its property, with this dispatch receiver? | `visible` |
| What does this check of K2 give for this candidate? | `checked`, with the diagnostics under K2's names, whether the check came to a place where K2 yields, and whether the constraint system has a contradiction |

The package runs the checks that read no type: whether the declaration is hidden or
visible, the mapping of the arguments and of the type arguments, the modifiers of the
call and the priorities. A check that needs types is such a question until the step that connects the inference.
At the end `best_candidates` has the result, each candidate with its diagnostics and with
what each parameter gets: an argument, the arguments of a vararg, or its default.
`best_group` is the group that they were found in, and `TowerGroup.text` names its
kinds for a log. K2 runs each search as coroutines that wait
in a queue for their group. Here a task is a list of the functions it is in, each with the
step it stands at, and the queue is the same heap.

Values that are called aren't searched yet. K2 starts a second search beside each of these,
for a property of the name that has an `invoke`, so with a local `val f = { … }` and a
top-level `fun f()` the call `f()` means the variable, and this package alone answers the
function. That step changes the interface: a question and `may_contain_name` are tied to
the one name of the call, and that search also looks for `invoke`.

## Open

K2 also runs the checks where it doesn't search by name. The package has the list of
each of these kinds of call, and no way to run it from outside:

- A delegating constructor call: K2 takes the constructors of the constructed class
  itself. A search of this kind finds nothing here.
- The calls that K2 makes up for `if`, `when`, `try`, `?:` and `!!`, and for a callable
  reference that is an argument: K2 makes the one candidate itself.
- An annotation call, where K2 runs the checks of a function call on one given symbol.
- The additional checks of a collection literal, which are listed and never run.
- A run that doesn't end at the first error. K2 uses it to report the errors of a
  candidate that lost, and for a collection literal.

They come with the constructors, in step 5 of the issue.

## Which K2 file each part follows

The K2 files are under `compiler/fir/resolve/src/org/jetbrains/kotlin/fir/resolve/calls`.

| Part | K2 source |
| --- | --- |
| [groups](../compiler/resolve/groups.blood) | `tower/TowerGroup.kt` |
| [levels](../compiler/resolve/levels.blood) | `tower/TowerLevels.kt`, `tower/TowerLevelHandler.kt` |
| [constructors](../compiler/resolve/constructors.blood) | `ConstructorProcessing.kt`, and what it uses of `FirTypeCandidateCollector.kt` in `../providers/impl` |
| [collector](../compiler/resolve/collector.blood) | `candidate/CandidateCollector.kt`, `CandidateApplicability.kt` in `compiler/resolution.common` |
| [manager](../compiler/resolve/manager.blood) | `tower/TowerResolveManager.kt`, with the heap of `java.util.PriorityQueue` |
| [tasks](../compiler/resolve/tasks.blood) | `tower/FirTowerResolveTask.kt` |
| [resolver](../compiler/resolve/resolver.blood) | `tower/FirTowerResolver.kt` |
| [candidate](../compiler/resolve/candidate.blood) | `candidate/Candidate.kt`, `candidate/CandidateFactory.kt`, `ResolutionDiagnostic.kt` in `compiler/fir/semantics`, and what the checks use of `ArgumentUtils.kt` and of `declarations/deprecationUtils.kt` in `compiler/fir/providers` |
| [stages](../compiler/resolve/stages.blood) | `candidate/CallKind.kt`, `stages/ResolutionStageRunner.kt`, `candidate/CheckerSink.kt`, the checks without types of `stages/ResolutionStages.kt`, `stages/TypeArgumentMapping.kt`, and what `VisibilityUtils.kt` decides around the visibility checker |
| [mapper](../compiler/resolve/mapper.blood) | `stages/FirArgumentsToParametersMapper.kt` |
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

## The choice between overloads

When K2 has the best candidates of a call, `reduceCandidates` chooses among them. For a call,
the step for `@OverloadResolutionByLambdaReturnType` follows. Both are ported as a part of
their own. Nothing calls it yet.

The caller gives the best candidates as plain values. It starts `Choice.collect_candidates`
for a call, or `Choice.reduce_candidates` for a callable reference or a delegating
constructor call. It answers each `question()` with `answered` and reads `result()`. Where
K2 compares types or walks its scopes, the choice asks:

| Question | What K2 does |
| --- | --- |
| `OverrideEachOther` | The comparison of two signatures in `areEquivalentTopLevelCallables` |
| `StrictlyDerivedFrom` | `strictlyDerivedFrom` of `JvmPlatformOverloadsConflictResolver.kt` |
| `Overridden` | `processOverriddenFunctions` or `processOverriddenProperties` of the scope that a candidate comes from |
| `MaximallySpecificCall` | `findMaximallySpecificCall` for two candidates or more |
| `AnalyzeLambda` | The analysis of the lambda of a call for `@OverloadResolutionByLambdaReturnType` |

| Part | K2 source |
| --- | --- |
| [choice](../compiler/resolve/choice.blood) | `reduceCandidates` and the end of `collectCandidates` in `FirCallResolver.kt`, `ConeCallConflictResolver.kt`, `ConeCompositeConflictResolver.kt` and `FirOverloadByLambdaReturnTypeResolver.kt` in `overloads`, and `JvmCallConflictResolverFactory.kt` in `compiler/fir/fir-jvm` |
| [choice_resolvers](../compiler/resolve/choice_resolvers.blood) | `ConeEquivalentCallConflictResolver.kt` and `ConeIntegerOperatorConflictResolver.kt` in `overloads`, and `JvmPlatformOverloadsConflictResolver.kt` in `compiler/fir/fir-jvm` |
| [choice_overload](../compiler/resolve/choice_overload.blood) | `ConeOverloadConflictResolver.kt` in `overloads` up to `findMaximallySpecificCall`, with `shouldHaveLowPriorityDueToSAM` of `stages/ResolutionStages.kt` and `overrides` of `FirOverrideUtils.kt` in `compiler/fir/providers` |
| [choice_facts](../compiler/resolve/choice_facts.blood) | What the caller describes: what those files read of a `Candidate` |
