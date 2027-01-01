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
| What does the type work of this check of K2 give for this candidate? | `checked`, with a `StageAnswer`. [The checks with types](#the-checks-with-types) says what each check asks. |
| Can this implicit value of the place be the argument of this context parameter of this candidate? | `compatible` |
| Does the type of this context parameter of the place fit the type of the dispatch receiver, or of the receiver parameter, of this candidate? | `compatible` |

The package runs the checks that read no type: whether the declaration is hidden or
visible, the mapping of the arguments and of the type arguments, the modifiers of the
call and the priorities. Of a check that needs types it decides what reads none, and asks
the caller for the rest. The type work stays with the caller.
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

## The checks with types

The caller asks no step of K2's constraint system. It gets a question that a type checker
can answer, and K2's names for the diagnostics. While a question is open,
`TowerResolver.candidate` gives the candidate as the checks before left it: the mapping of
its arguments, whether its dispatch receiver lost its smart cast, the extension receiver
and the context arguments that are chosen, and whether its system has a contradiction.

| Check | The package decides | The caller is asked |
| --- | --- | --- |
| `CheckDispatchReceiver` | Everything, from facts: whether the receiver can be null, a smart cast that isn't stable, an abstract member behind `super`. "Can be null" is K2's `!isSubtypeOfAny` here, which is false for a platform type. A stable `SmartCast` says it for the type before the cast as `original_is_nullable`, beside K2's `canBeNull()` of the types before and after the cast, which the levels and `CheckVisibility` read and which is true for a platform type. | Nothing. |
| `CheckExtensionReceiver` | Which candidate has a receiver to check, the class of a companion extension, that the receiver is chosen, and the yield after it. | `Question.Stage`: does the type of the given extension receiver fit the type of the receiver parameter? K2 passes both to `resolvePlainArgumentType` with `isReceiver`. The answer has its diagnostics, as `InapplicableWrongReceiver`, whether the system has a contradiction, and whether a numeric class conversion was used. |
| `CheckArguments` | The walk over the arguments in the order of the call, a `this` that can't be used, and what follows all arguments: a contradiction gives `InapplicableCandidate` and a yield, a Kotlin function with a Java SAM parameter is lowered, a numeric class conversion gives its diagnostic. A call without arguments asks nothing. | `Question.Stage`, once: what does K2's `resolveArgument` report for each argument against the parameter that the mapping gives it? The answer has one list of diagnostics for each argument, the contradiction, and the facts for the choice below. An argument whose type doesn't fit leaves no contradiction: K2 takes the constraint back and reports `ArgumentTypeMismatch`, so the checks go on. |
| `CheckContextArguments` | The search: the implicit values of the place by the declaration that has them, the nearest first, and for each context parameter the closest declaration with a value that fits. One value is chosen, several are ambiguous, none is an error. For a system with a contradiction nothing is asked: K2 takes no value for one that fits then, so each context parameter has none. | `Question.ContextArgument`, for one value and one context parameter: K2's `isSubtypeConstraintCompatible` of the type of the value and the type of the parameter. Before its next answer the caller adds K2's subtype constraint for each value in `Kept.context_arguments`. That list has one entry for each context parameter that the search has passed: the value that it chose, or none. K2 adds the constraint where it finds the value, so the caller adds it also after an error for another parameter. After such an error K2 keeps no context argument, and `CheckShadowedImplicits` checks none. |
| `TypeVariablesInExplicitReceivers` | Everything, from a fact. | Nothing. |
| `InferThrowableTypeParameterToUpperBound` | Kotlin 2.5.0 has its language feature off. | Nothing. |
| `ConstraintSystemForks` | Kotlin 2.5.0 has ConsiderForkPointsWhenCheckingContradictions on: K2 tries the forks of the system at each `hasContradiction`, so this check has nothing left to report. | Nothing. A fork that can't be resolved is a contradiction in the answer of the first check that looks at the system: `StageAnswer.has_contradiction` includes the forks. |
| `CheckLambdaAgainstTypeVariableContradiction` | It isn't asked for a system with a contradiction, nor for a call without arguments, which has no lambda. | `Question.Stage`: the whole check of K2. It reports an `ArgumentTypeMismatch` for a lambda whose type variable no function type fits. |
| `CreateFreshTypeVariableSubstitutorStage` | It isn't asked for a declaration without type parameters: the candidate then has the empty substitutor and no fresh variable. | `Question.Stage`: K2 makes the type variables of the candidate with their bounds and the type arguments of the call. It gives `InapplicableCandidate` or an `InferenceError` for each error of the system, and yields. |
| `CollectTypeVariableUsagesInfo` | It isn't asked for a declaration without type parameters, which has no fresh variable. | `Question.Stage`: K2 notes where each type variable is used. It reports nothing. |
| `CheckShadowedImplicits` | For an implicit dispatch receiver, the chosen extension receiver if it is implicit, and each context argument: the implicit values of the place that can be used, from the first one of the declaration that has the checked value. `DslScopeViolation` if another one of them has a DSL marker of the checked value. For the two receivers also `ReceiverShadowedByContextParameter` if a context parameter among them fits. For a system with a contradiction nothing is asked, and none fits. It reports and never yields. | The DSL markers of each implicit value, as the fact `ImplicitValue.dsl_markers`: K2's `getDslMarkersOfImplicitValue`. For a receiver with a stable smart cast also those of its type before the cast, as `ImplicitValue.dsl_markers_of_original_type`: K2 reads the markers of a checked dispatch receiver from the type that the candidate takes it with. `Question.ReceiverShadowedByContextParameter`, for one receiver and one context parameter: K2's `isSubtypeConstraintCompatible` of the type of the context parameter and K2's `starProjectedReceiverType` of the candidate. |
| `EagerResolveOfCallableReferences` | It isn't asked for a call without arguments: K2 only makes a postponed atom from an argument. | `Question.Stage`: K2 resolves the callable references among the arguments. A reference that can't be resolved gives `UnsuccessfulCallableReferenceArgument` and a yield. |
| `EagerResolveOfCollectionLiteral`, `EagerResolveOfContextSensitiveSimpleName` | Kotlin 2.5.0 has their language features off: CollectionLiterals and CollectionLiteralsBasedAnnotationResolution for the first, ContextSensitiveResolutionUsingExpectedType for the second. K2 then postpones no such argument. | Nothing. |
| `CheckIncompatibleTypeVariableUpperBounds` | Nothing. | `Question.Stage`: K2 gives `InferredEmptyIntersectionDiagnostic` and a yield for a type variable whose upper bounds have nothing in common. |
| `CheckCallableReferenceExpectedType` | It isn't asked for a candidate that isn't a callable. `map_arguments` maps the fake arguments of an adapted reference. | `Question.Stage`: K2 checks the type of the reference against the expected type, and gives the number of defaults of its adaptation. |

For a `Question.Stage` that the table doesn't mark otherwise, the answer is as in step 2:
the diagnostics up to the first place where K2 yields and the candidate isn't successful,
and `yielded`.

K2's choice among the best candidates reads facts of a candidate. `Kept` has them:
`uses_sam_conversion` and `is_sam_constructor`, `uses_function_kind_conversion`,
`uses_coercion_to_unit_in_lambda`, `has_postponed_atom_with_adaptation`,
`should_have_low_priority_due_to_sam`, `num_defaults`, `argument_mapping_initialized`, and
`is_from_original_type_in_presence_of_smart_cast` on its `candidate`. Any answer can set
the first five, and each stays.

After a search without success K2 runs the checks of every best candidate to their end.
The caller starts that with `fully_process_candidates` once the search asks nothing more,
and answers the questions that follow. No check yields then, so the caller gives all
diagnostics of a check: `stops_on_first_error` is false. `best_candidates` then has each
candidate with its worst `applicability`. K2 goes on with those of the least bad one.

## Open

K2 also runs the checks where it doesn't search by name. The package has the list of
each of these kinds of call, and no way to run it from outside:

- A delegating constructor call: K2 takes the constructors of the constructed class
  itself. A search of this kind finds nothing here.
- The calls that K2 makes up for `if`, `when`, `try`, `?:` and `!!`, and for a callable
  reference that is an argument: K2 makes the one candidate itself.
- An annotation call, where K2 runs the checks of a function call on one given symbol.
- The additional checks of a collection literal, which are listed and never run.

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
| [stages](../compiler/resolve/stages.blood) | `candidate/CallKind.kt`, `stages/ResolutionStageRunner.kt`, `candidate/CheckerSink.kt`, the checks of `stages/ResolutionStages.kt` and `stages/CheckArguments.kt` without their type work, `stages/TypeArgumentMapping.kt`, what `VisibilityUtils.kt` decides around the visibility checker, and `fullyProcessCandidate` of `candidate/errorCandidateUtils.kt` with its use in `FirCallResolver.kt` |
| [mapper](../compiler/resolve/mapper.blood) | `stages/FirArgumentsToParametersMapper.kt` |
| [place](../compiler/resolve/place.blood) | What the caller describes: `FirTowerDataContext` and `FirTowerDataElement` in `ImplicitReceiverUtils.kt`, and what the order reads of `candidate/CallInfo.kt`, `candidate/CallKind.kt` and `QualifierReceiver.kt` |

## Tests

`blood test compiler/resolve` runs the package's tests. Where a test has a Kotlin program in
its comment, kotlinc 2.5.0 printed what the comment says. An expectation that comes only
from K2's code is marked `from K2's code, not run`.

## A whole call

K2's `collectCandidates` joins the search and the choice. The tower runs. Then
`reduceCandidates` runs the checks of the best candidates to their end if none of them
fits, and chooses among them. For a call, the step for
`@OverloadResolutionByLambdaReturnType` follows. The result is K2's `ResolutionResult`: the
call, the applicability, the candidates that stay and `met_inapplicable_candidate`. It is
ported as one entry. Nothing outside the package calls it yet.

The caller starts `CallResolver.collect_candidates` with the place and the call, answers
each `question()` with `answered` and reads `result()`. The kind of the call is a
`Function`, a `VariableAccess` or a `CollectionLiteral`. K2 resolves the other kinds
elsewhere, and the entry refuses them. The entry hands on the questions of its parts and
asks one of its own:

| Question | What it is | Its answer |
| --- | --- | --- |
| `Search` | A `Question` of the search, or of the checks that go on after it | `Found` to a `Scope` or a `Members`, `Declared` to a `Declaration`, `Overridden` to an `OverriddenFunctions`, `Visible` to a `Visible`, `Checked` to a `Stage`, `Compatible` to a `ContextArgument` or a `ReceiverShadowedByContextParameter` |
| `ChoiceFacts` | What the choice reads of a best candidate and the search doesn't know. Asked after the search and the second run of the checks, for every best candidate as soon as there are two. K2 reads these of fewer candidates: only of those that stay after it has grouped them and taken the candidates of one symbol as one | `ChoiceFacts` |
| `Choice` | A `ChoiceQuestion`. It names a candidate by its index in `best_candidates()` | `Choice` |
| `Outcome` | An `OutcomeQuestion`. Only a `FunctionCall` asks it | `Outcome` |

An answer of another kind than its question is refused. For a `Stage` the caller reads
`candidate()`: the candidate whose checks run, with what they wrote down so far.
`stops_on_first_error()` is false while the checks of the best candidates go on after a
search without success. The caller then gives all diagnostics of a check.

The choice reads a candidate as the `Kept` of the search, the `Declaration` that the caller
gave for its checks and those `ChoiceFacts`. So the entry keeps the answer to each
`Question.Declaration`.

### A function call

`FunctionCall.resolve_call_and_select_candidate` is K2's entry for a function call. It runs
`collect_candidates`. If that finds nothing and the call is no collection literal, it runs
it again for the name as a value: the same call with the kind `VariableAccess`, for which
`call_kind()` says so. What that finds are K2's expected candidates. Then the outcome
follows. The caller reads `resolved()`: the `ResolutionResult` of the first search, the
reference, and the expected candidates.

### The outcome

`Outcome.create_resolved_named_reference` is K2's `createResolvedNamedReference`, which
every entry ends with. It takes K2's parameters as an `OutcomeOf` and gives a
`NamedReference`:

| Reference | When |
| --- | --- |
| `ErrorReferenceWithCandidate` | The call has a `ConeDiagnostic`. It has the single candidate, and none where K2 makes a candidate without a symbol: without a single candidate, and for a name that is unresolved or hidden |
| `BackingFieldReference` | The candidate is the backing field `field` |
| `PropertyWithExplicitBackingFieldResolvedNamedReference` | A name that is read is a property with an explicit backing field |
| `ResolvedNamedReference` | The candidate is a variable without type parameters that needs no completion |
| `NamedReferenceWithCandidate` | Every other success |

| Diagnostic | When |
| --- | --- |
| `ConeUnresolvedNameError` | No candidate. It has K2's `receiverInfo` for a receiver that is no qualifier. Also for an expected value without a receiver that has a type |
| `ConeFunctionExpectedError` | `invoke` on a literal finds nothing, or the name is a value of a receiver that has a type |
| `ConeNoConstructorError`, `ConeNoImplicitDefaultConstructorOnExpectClass` | No candidate for a `super` reference to an interface or to an `expect` class |
| `ConeAmbiguityError` | Several candidates, with the error of each one that failed |
| `ConeFunctionCallExpectedError` | A function is expected: the name was read as a value. It has the diagnostic that the call has without that |
| `ConeResolutionToClassifierError` | The single expected candidate is a class, also behind a type alias |
| What K2's `createConeDiagnosticForCandidateWithError` gives | One candidate that failed: `ConeHiddenCandidateError`, `ConeVisibilityError`, `ConeInapplicableWrongReceiver`, `ConeNoCompanionObject`, `ConeTypeParameterInQualifiedAccess`, and else `ConeInapplicableCandidateError` with its applicability |

A diagnostic names candidates and symbols. The name of the call, the types and the text of
a message are the caller's. So is K2's `operatorToken`: it is the token of the name of a
call whose origin is an operator.

What K2 reads of the call site goes in as a `CallSite`: the receiver is a literal, its type
is `Unit` or the type of an integer literal, and the reference is a `super` reference to an
interface or to an `expect` class. What needs a symbol or a type is asked where K2 reads it:

| Question | What it is | Its answer |
| --- | --- | --- |
| `Visible` | K2's visibility checker for a candidate with a visibility error, as the search asks it | `Holds` |
| `NearestInvisibleContainingDeclaration` | The first class around a declaration that the place doesn't see | `Symbol` |
| `FullyExpandedClass` | The class that a type alias expands to | `Symbol` |
| `IsSomeFunctionType` | The return type of a callable is a function type | `Holds` |
| `UsedOuterCs` | The constraint system of a variable started from an outer one | `Holds` |

These limits are marked `shortcut:` in the code:

- `forwarded_diagnostics` is always empty. K2 forwards a diagnostic only from its search
  for `invoke`, which is step 5 of the issue.
- The choice gets no candidates for the receivers of `invoke`, for the same reason.
- `ChoiceFacts` is a question of the entry for every best candidate. It goes when
  `Declaration` has those facts.
- A function call is never copied as an implicit `invoke` call. That comes with the search
  for `invoke`.
- The marks on a qualifier that is the receiver are the caller's.
- K2's alternatives of a context-sensitive resolution run in its IDE mode only.
- A single candidate of a search with success that isn't successful keeps the checks that
  it has. K2 runs them to their end for the error reference.
- An access to an explicit backing field reads `Declaration.has_explicit_backing_field`,
  which looks behind a fake override. K2 reads the symbol itself there.

| Part | K2 source |
| --- | --- |
| [call_resolver](../compiler/resolve/call_resolver.blood) | `collectCandidates` with its `ResolutionResult`, the start of `reduceCandidates` and `resolveCallAndSelectCandidate`, in `FirCallResolver.kt` |
| [outcome](../compiler/resolve/outcome.blood) | `createResolvedNamedReference` and `createErrorReferenceForSingleCandidate` in `FirCallResolver.kt`, `createConeDiagnosticForCandidateWithError` in `../ResolveUtils.kt`, `isVisible` for a candidate in `VisibilityUtils.kt`, and the diagnostics of `ConeDiagnostics.kt` in `compiler/fir/semantics` and of `ConeSimpleDiagnostic.kt` in `compiler/fir/tree` |
