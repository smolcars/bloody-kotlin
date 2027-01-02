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
| What is this value, which the search found for a call, as the receiver of its `invoke`? | `described`, with an `InvokeReceiver`. [Values that are called](#values-that-are-called) says what it has. |
| Does the type of this context parameter of the place fit the type of the dispatch receiver, or of the receiver parameter, of this candidate? | `compatible` |

The package runs the checks that read no type: whether the declaration is hidden or
visible, the mapping of the arguments and of the type arguments, the modifiers of the
call and the priorities. Of a check that needs types it decides what reads none, and asks
the caller for the rest. The type work stays with the caller.
At the end `best_candidates` has the result, each candidate with its diagnostics and with
what each parameter gets: an argument, the arguments of a vararg, or its default.
`best_group` is the group that they were found in, and `TowerGroup.text` names its
kinds for a log. `best_candidate(index)` is one of them, `call_info(0)` the call of the
caller, and `met_inapplicable_candidate` K2's flag of that name. K2 runs each search as coroutines that wait
in a queue for their group. Here a task is a list of the functions it is in, each with the
step it stands at, and the queue is the same heap.

## Values that are called

With a local `val f = { … }` and a top-level `fun f()` the call `f()` means the variable.
Beside the search for a function, K2 searches for a value of the name, and for each one
that it finds for an `invoke` on it. A search therefore has several calls, K2's
`CallInfo`s. `TowerResolver.call_info(n)` gives one: 0 is the call of the caller, another
one is the name read as a value, or the call of `invoke` on a value that was found. Each
candidate, and each question for a scope or for the members of a type, has its `call_info`.
The caller answers it for the name and the kind of that call. A local scope says with
`may_contain_invoke` whether it can have an `invoke`.

After a level that found values, the search asks `Question.InvokeReceiver` for each best
one that passed its checks. `TowerResolver.invoke_receiver(value)` is its candidate. The
caller answers with an `InvokeReceiver`. It has two parts, as K2 reads them in
`enqueueResolverTasksForInvokeReceiverCandidates`
(`tower/FirInvokeResolveTowerExtension.kt:169-197`).

The first part is what K2 reads of the declaration:

| Fact | What K2 reads | When |
| --- | --- | --- |
| `is_extension_function_type` | `isExtensionFunctionType` of the return type of the declaration (`:171-175`). Such a value is also called with a receiver as the first argument: `x.f()` and, with an implicit receiver, `f()`. | For every callable. Not for a class (`:176-178`): leave it false. |
| `has_implicit_type_in_loop` | What `checkImplicitPropertyTypeMakesBehaviorOrderDependant` reads of a property (`:227-257`). It gives a diagnostic of the call, in `forwarded_diagnostics`. | Only if the caller's call, `call_info(0)`, has an explicit receiver (`:245`), and not for a class. Leave it false otherwise. |

The second part, `expression`, is what K2 reads of the expression that it builds from the
candidate (`:193-198`): the access to the value, completed, with its smart cast, or the
qualifier of a class.

| Fact | What K2 reads |
| --- | --- |
| `is_error_type` | The type of the expression is an error type. K2 then looks for no `invoke`. |
| `explicit_receiver` | The expression as the receiver of `invoke`: an expression with its stable smart cast, or the qualifier of a class or an object. |
| `explicit_receiver_can_be_null`, `unstable_smart_cast`, `explicit_receiver_is_type_variable` | What a `Call` says of its explicit receiver under these names. |

K2 doesn't always build that expression. Where the question has
`invoke_builtin_extension_mode`, the call is `x.f()` and the value `f` was found without
`x`. Only a value of an extension function type is called then. For another one K2 goes
on to the next value before it builds anything (`:184-186`): it completes no access and
reads no smart cast, so it reports nothing from there. The caller gives no `expression`
exactly then, and doesn't build it. The search stops with a failed assertion on an answer
that has an expression where K2 builds none, or none where K2 builds one. A class that
was found in that mode isn't asked about at all.

A call of `invoke` has an `implicit_invoke_mode`. With `ReceiverAsArgument` its first
argument is a receiver: the explicit receiver of the caller's call, or the implicit
receiver that the argument names with `implicit_receiver`. `invoke_receiver` is its value,
and `candidate_for_common_invoke_receiver` the same for the choice, which compares the
values of two candidates. K2 has none there for a receiver that is an argument.

A caller that has the value already, as in `(f)()` and `x.(f)()`, gives a call named
`invoke` with the value as its explicit receiver and the `implicit_invoke_mode` `Regular`,
and for the second form `x` as the first argument and `is_call_with_explicit_receiver`.

What the checks read of a call of `invoke`:

- `Declaration.dispatch_receiver_is_extension_function_type`: the first argument is then
  the receiver of the `invoke`. Without it a call with `is_call_with_explicit_receiver`
  gets `NoReceiverAllowed`.
- `Declaration.dispatch_receiver_context_parameters`: the `invoke` of a function type with
  context parameters takes them as its first parameters. With an argument for every
  parameter they are all taken as written. Else `Kept.expected_context_parameter_count_for_invoke`
  says how many are found as context arguments, and the mapping counts the arguments of
  the call behind them. Behind a receiver they can't be written:
  `UnsupportedContextualDeclarationCall`.
- For `CheckArguments` the caller skips those first parameters. An argument is the
  receiver, for K2's `isReceiver`, if it is the first argument of the call, the dispatch
  receiver has an extension function type and no context argument stands before it.
- The `invoke` must be an operator, and an implicit receiver that is an argument is
  checked for its DSL markers.

## The checks with types

The caller asks no step of K2's constraint system. It gets a question that a type checker
can answer, and K2's names for the diagnostics. While a question is open,
`TowerResolver.candidate` gives the candidate as the checks before left it: the mapping of
its arguments, whether its dispatch receiver lost its smart cast, the extension receiver
and the context arguments that are chosen, and whether an answer has reported a
contradiction of its system.

The constraint system of a candidate is the caller's, and so is this rule: each answer
about whether types fit is K2's on that system, and once the system has a contradiction,
whatever caused it, nothing fits. K2's `addSubtypeConstraintIfCompatible` and
`isSubtypeConstraintCompatible` are false then (`ConstraintSystemBuilder.kt:109-122`,
`:139-151`). That holds for the extension receiver, for every plain argument and every
lambda whose type K2 checks against a parameter, for the expected type of a callable
reference (`CheckCallableReferenceExpectedType.kt:91-99` reports `InapplicableCandidate`
also where the type fits), for the context arguments and for a context parameter that
would shadow a receiver, and the answer to a `Question.Stage` says `has_contradiction`. A
lambda for a parameter whose type is a type variable is postponed
(`ArgumentCheckingProcessor.kt:471-512`), and an argument without a parameter isn't
checked (`:213-219`): K2 reports no mismatch for them. A system can have
a contradiction before any answer: K2 puts the systems of the call's arguments into the
system of each candidate (`candidate/CandidateFactory.kt:46-52`), a callable reference
starts from the system of the call around it, and an inference session gives each
candidate a system to start from (`Candidate.kt:74-84`, `FirPCLAInferenceSession.kt:54-58`).
That last way is how a call without arguments starts with one. The package knows only what an answer has
reported, as `Kept.has_contradiction`. Once one has, it doesn't ask a question whose
answer the rule has fixed. Before that it asks, and the answer follows the rule.

An answer of yes or no can't report a contradiction. A candidate gets such a question
before any `Question.Stage` about its system only in a call without arguments, and K2
yields nowhere between `CheckContextArguments` and the next `Question.Stage`, whose answer
reports it. So the package ends the checks where K2 does, with the same diagnostics.

| Check | The package decides | The caller is asked |
| --- | --- | --- |
| `CheckDispatchReceiver` | Everything, from facts: whether the receiver can be null, a smart cast that isn't stable, an abstract member behind `super`. "Can be null" is K2's `!isSubtypeOfAny` here, which is false for a platform type. A stable `SmartCast` says it for the type before the cast as `original_is_nullable`, beside K2's `canBeNull()` of the types before and after the cast, which the levels and `CheckVisibility` read and which is true for a platform type. | Nothing. |
| `CheckExtensionReceiver` | Which candidate has a receiver to check, the class of a companion extension, that the receiver is chosen, and the yield after it. Once an answer has reported a contradiction, it reports `InapplicableWrongReceiver` for a given receiver and doesn't ask: by the rule above a receiver whose type fits is a wrong one too. K2 adds the constraint of the receiver to that system all the same. Before that it asks, and the answer follows the rule. | `Question.Stage`: does the type of the given extension receiver fit the type of the receiver parameter? K2 passes both to `resolvePlainArgumentType` with `isReceiver`. The answer has its diagnostics, as `InapplicableWrongReceiver`, whether the system has a contradiction, and whether a numeric class conversion was used. |
| `CheckArguments` | The walk over the arguments in the order of the call, a `this` that can't be used, and what follows all arguments: a contradiction gives `InapplicableCandidate` and a yield, a Kotlin function with a Java SAM parameter is lowered, a numeric class conversion gives its diagnostic. A call without arguments asks nothing. | `Question.Stage`, once: what does K2's `resolveArgument` report for each argument against the parameter that the mapping gives it? The answer has one list of diagnostics for each argument, the contradiction, and the facts for the choice below. An argument whose type doesn't fit leaves no contradiction: K2 takes the constraint back and reports `ArgumentTypeMismatch`, so the checks go on. For a system that has a contradiction before, whatever caused it, no plain argument and no lambda fits: by the rule above K2 reports the mismatch of every plain argument and every lambda whose type K2 checks against a parameter, also where the type fits. A lambda for a type variable is postponed. |
| `CheckContextArguments` | The search: the implicit values of the place by the declaration that has them, the nearest first, and for each context parameter the closest declaration with a value that fits. One value is chosen, several are ambiguous, none is an error. Once an answer has reported a contradiction, nothing is asked: by the rule above no value fits, so each context parameter has none. Before that it asks, and the answer follows the rule. | `Question.ContextArgument`, for one value and one context parameter: K2's `isSubtypeConstraintCompatible` of the type of the value and the type of the parameter. Before its next answer the caller adds K2's subtype constraint for each value in `Kept.context_arguments`. That list has one entry for each context parameter that the search has passed: the value that it chose, or none. K2 adds the constraint where it finds the value, so the caller adds it also after an error for another parameter. After such an error K2 keeps no context argument, and `CheckShadowedImplicits` checks none. |
| `TypeVariablesInExplicitReceivers` | Everything, from a fact. | Nothing. |
| `InferThrowableTypeParameterToUpperBound` | Kotlin 2.5.0 has its language feature off. | Nothing. |
| `ConstraintSystemForks` | Kotlin 2.5.0 has ConsiderForkPointsWhenCheckingContradictions on: K2 tries the forks of the system at each `hasContradiction`, so this check has nothing left to report. | Nothing. A fork that can't be resolved is a contradiction in the answer of the first check that looks at the system: `StageAnswer.has_contradiction` includes the forks. |
| `CheckLambdaAgainstTypeVariableContradiction` | It isn't asked once an answer has reported a contradiction, nor for a call without arguments, which has no lambda. | `Question.Stage`: the whole check of K2. It reports an `ArgumentTypeMismatch` for a lambda whose type variable no function type fits, and nothing for a system with a contradiction, where K2's check returns at once. |
| `CreateFreshTypeVariableSubstitutorStage` | It isn't asked for a declaration without type parameters: the candidate then has the empty substitutor and no fresh variable. | `Question.Stage`: K2 makes the type variables of the candidate with their bounds and the type arguments of the call. It gives `InapplicableCandidate` or an `InferenceError` for each error of the system, and yields. |
| `CollectTypeVariableUsagesInfo` | It isn't asked for a declaration without type parameters, which has no fresh variable. | `Question.Stage`: K2 notes where each type variable is used. It reports nothing. |
| `CheckShadowedImplicits` | For an implicit dispatch receiver, the chosen extension receiver if it is implicit, and each context argument: the implicit values of the place that can be used, from the first one of the declaration that has the checked value. `DslScopeViolation` if another one of them has a DSL marker of the checked value. For the two receivers also `ReceiverShadowedByContextParameter` if a context parameter among them fits. Once an answer has reported a contradiction, nothing is asked, and none fits. Before that it asks, and the answer follows the rule above. It reports and never yields. | The DSL markers of each implicit value, as the fact `ImplicitValue.dsl_markers`: K2's `getDslMarkersOfImplicitValue`. For a receiver with a stable smart cast also those of its type before the cast, as `ImplicitValue.dsl_markers_of_original_type`: K2 reads the markers of a checked dispatch receiver from the type that the candidate takes it with. `Question.ReceiverShadowedByContextParameter`, for one receiver and one context parameter: K2's `isSubtypeConstraintCompatible` of the type of the context parameter and K2's `starProjectedReceiverType` of the candidate. |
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
the first five, and each stays. So does `used_outer_cs`, K2's `usedOuterCs`: the system
of the candidate started from an outer one. K2 reads it of a variable that is read, to
decide whether the reference keeps its candidate. The answer to the check of the upper
bounds can always say it, because that check reads the system of every candidate.

The choice also reads the symbol of a candidate and its declaration. `Declaration` has
those facts behind the ones of the checks, from `containing_class_lookup_tag` on. The
search keeps what the caller declared: `TowerResolver.declaration(index)` for the best
candidate at that index, and `invoke_receiver_declaration(value)` for a value that is
called.

After a search without success K2 runs the checks of every best candidate to their end.
The caller starts that with `fully_process_candidates` once the search asks nothing more,
and answers the questions that follow. Each best candidate that has checks left gives a
`Question.Declaration` again, in the order of `best_candidates`: its checks go on after
the last one that ran, from the constraint system as the search left it for that
candidate. Two equal candidates give the same question twice. No check yields then, so
the caller gives all diagnostics of a check: `stops_on_first_error` is false.
`best_candidates` then has each candidate with its worst `applicability`. K2 goes on
with those of the least bad one.

K2 runs the same for one candidate where it makes an error reference with it
(`createErrorReferenceWithExistingCandidate`), also after a search with success and for
a given symbol. `fully_process_candidate(index)` is that run for the best candidate at
that index. It asks nothing if all checks of the candidate ran.

## Calls without a search

K2 also runs the checks where it doesn't search by name. The caller starts such a call
with a function of its own, and answers its questions like those of a search.

`TowerResolver.run_resolution_for_given_symbol` is K2's `runResolutionForGivenSymbol`:
the checks of one given symbol for a call. K2 runs it for an annotation call, with the
primary constructor of the annotation class. The candidate has no scope and no
receivers. It asks for the declaration and then what the checks ask. At the end the
candidate is the one best candidate, and `current_applicability` is its applicability.

`TowerResolver.run_resolver_for_delegating_constructor` is K2's
`runResolverForDelegatingConstructor`: the `this(..)` or `super(..)` of a constructor.
The caller gives a `ConstructedType`: whether the constructed type has an outer type,
which an inner class has, and whether it has a regular class.

1. `Question.DelegatingConstructors` asks for the declared constructors of the
   constructed type. Each one is a candidate in the group of a member. An interface has
   none, so `class A : I()` has no candidate. A superclass that is written with a type
   alias is asked as the alias: its constructors say `is_type_alias_constructor`, and
   `has_receiver_parameter` for an alias of an inner class. The two facts of the
   `ConstructedType` are those of the class behind the alias.
2. For a type with an outer type, `Question.OuterTypeReceiver` asks whether the type of
   an implicit receiver is a subtype of that outer type. It is asked for the receivers of
   the place from the innermost, without the innermost, which is the class whose
   constructor makes the call. For a `super(..)` that isn't the class that is
   constructed. The first one that is becomes the dispatch receiver of every candidate.
   It may be one that can't be used there: the check of the receiver says so. Without
   one, each candidate gets `MissingInnerClassConstructorReceiver`, or
   `InapplicableCandidate` where the type has no regular class.
3. The checks of each candidate run, and the collector gets it.

K2 looks for the receiver before it goes over the constructors. Here the constructors
are asked first, so a type without one asks nothing more. At the end the caller reads
what it reads of a search.

## Open

The package has the list of checks of each of these kinds of call, and no way to run
it from outside:

- The calls that K2 makes up for `if`, `when`, `try`, `?:` and `!!`, and for a callable
  reference that is an argument: K2 makes the one candidate itself.
- The additional checks of a collection literal, which are listed and never run.

They belong to step 5 of the issue.

## Which K2 file each part follows

The K2 files are under `compiler/fir/resolve/src/org/jetbrains/kotlin/fir/resolve/calls`.

| Part | K2 source |
| --- | --- |
| [groups](../compiler/resolve/groups.blood) | `tower/TowerGroup.kt` |
| [levels](../compiler/resolve/levels.blood) | `tower/TowerLevels.kt`, `tower/TowerLevelHandler.kt` |
| [constructors](../compiler/resolve/constructors.blood) | `ConstructorProcessing.kt`, and what it uses of `FirTypeCandidateCollector.kt` in `../providers/impl` |
| [collector](../compiler/resolve/collector.blood) | `candidate/CandidateCollector.kt`, `CandidateApplicability.kt` in `compiler/resolution.common` |
| [manager](../compiler/resolve/manager.blood) | `tower/TowerResolveManager.kt`, with the heap of `java.util.PriorityQueue` |
| [tasks](../compiler/resolve/tasks.blood) | `tower/FirTowerResolveTask.kt`, and the runs of `InvokeFunctionResolveTask` in `tower/FirInvokeResolveTowerExtension.kt` |
| [invoke](../compiler/resolve/invoke.blood) | `tower/FirInvokeResolveTowerExtension.kt`: the entries that `FirTowerResolver` calls, and the tasks for each value that was found |
| [resolver](../compiler/resolve/resolver.blood) | `tower/FirTowerResolver.kt`, and `runResolutionForGivenSymbol` of `FirCallResolver.kt` |
| [candidate](../compiler/resolve/candidate.blood) | `candidate/Candidate.kt`, `candidate/CandidateFactory.kt`, `ResolutionDiagnostic.kt` in `compiler/fir/semantics`, and what the checks use of `ArgumentUtils.kt` and of `declarations/deprecationUtils.kt` in `compiler/fir/providers` |
| [stages](../compiler/resolve/stages.blood) | `candidate/CallKind.kt`, `stages/ResolutionStageRunner.kt`, `candidate/CheckerSink.kt`, the checks of `stages/ResolutionStages.kt` and `stages/CheckArguments.kt` without their type work, `stages/TypeArgumentMapping.kt`, what `VisibilityUtils.kt` decides around the visibility checker, and `fullyProcessCandidate` of `candidate/errorCandidateUtils.kt` with its use in `FirCallResolver.kt` |
| [mapper](../compiler/resolve/mapper.blood) | `stages/FirArgumentsToParametersMapper.kt` |
| [place](../compiler/resolve/place.blood) | What the caller describes: `FirTowerDataContext` and `FirTowerDataElement` in `ImplicitReceiverUtils.kt`, and what the order reads of `candidate/CallInfo.kt`, `candidate/CallKind.kt` and `QualifierReceiver.kt`. For a delegating constructor call also `receiversAsReversed` of `ImplicitValueStorage.kt` in `compiler/fir/semantics` and what `outerType` of `types/TypeUtils.kt` in `compiler/fir/providers` gives |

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
their own. [A whole call](#a-whole-call) starts it for a call and hands on its questions.

The choice gets the best candidates as plain values. `Choice.collect_candidates` is for a
call, `Choice.reduce_candidates` for a callable reference or a delegating constructor
call. Each `question()` is answered with `answered`, and `result()` has the outcome. Where
K2 compares types or walks its scopes, the choice asks:

| Question | What K2 does |
| --- | --- |
| `OverrideEachOther` | The comparison of two signatures in `areEquivalentTopLevelCallables` |
| `StrictlyDerivedFrom` | `strictlyDerivedFrom` of `JvmPlatformOverloadsConflictResolver.kt` |
| `Overridden` | `processOverriddenFunctions` or `processOverriddenProperties` of the scope that a candidate comes from |
| `MaximallySpecificCall` | `findMaximallySpecificCall` for two candidates or more |
| `AnalyzeLambda` | The analysis of the lambda of a call for `@OverloadResolutionByLambdaReturnType`. It changes the candidates, so the answer has for each one what K2 reported for it and whether its system has a contradiction afterwards. An answer of none, where K2 gives up before the analysis, can't say that the completion up to the lambda left a contradiction in a candidate. Only the error of that candidate in the ambiguity would show it, so this limit is marked `shortcut:` |

| Part | K2 source |
| --- | --- |
| [choice](../compiler/resolve/choice.blood) | `reduceCandidates` and the end of `collectCandidates` in `FirCallResolver.kt`, `ConeCallConflictResolver.kt`, `ConeCompositeConflictResolver.kt` and `FirOverloadByLambdaReturnTypeResolver.kt` in `overloads`, and `JvmCallConflictResolverFactory.kt` in `compiler/fir/fir-jvm` |
| [choice_resolvers](../compiler/resolve/choice_resolvers.blood) | `ConeEquivalentCallConflictResolver.kt` and `ConeIntegerOperatorConflictResolver.kt` in `overloads`, and `JvmPlatformOverloadsConflictResolver.kt` in `compiler/fir/fir-jvm` |
| [choice_overload](../compiler/resolve/choice_overload.blood) | `ConeOverloadConflictResolver.kt` in `overloads` up to `findMaximallySpecificCall`, with `overrides` of `FirOverrideUtils.kt` in `compiler/fir/providers`. What K2's `shouldHaveLowPriorityDueToSAM` gives is kept by the search |
| [choice_facts](../compiler/resolve/choice_facts.blood) | What the caller describes: what those files read of a `Candidate` |

## A whole call

K2's `collectCandidates` joins the search and the choice. The tower runs. Then
`reduceCandidates` runs the checks of the best candidates to their end if none of them
fits, and chooses among them. For a call, the step for
`@OverloadResolutionByLambdaReturnType` follows. The result is K2's `ResolutionResult`: the
call, the applicability, the candidates that stay and `met_inapplicable_candidate`. A
candidate of the result is as the search kept it, with what the answer to `AnalyzeLambda`
said about it. It is ported as one entry. Nothing outside the package calls it yet.

The caller starts `CallResolver.collect_candidates` with the place and the call, answers
each `question()` with `answered` and reads `result()`. The kind of the call is a
`Function`, a `VariableAccess` or a `CollectionLiteral`. K2 resolves the other kinds
elsewhere, and the entry refuses them. The entries hand on these questions:

| Question | What it is | Its answer |
| --- | --- | --- |
| `Search` | A `Question` of the search, or of the checks that go on after it | `Found` to a `Scope`, `Members` or `DelegatingConstructors`, `Declared` to a `Declaration`, `Overridden` to an `OverriddenFunctions`, `Visible` to a `Visible`, `Checked` to a `Stage`, `Compatible` to a `ContextArgument`, `ReceiverShadowedByContextParameter` or `OuterTypeReceiver`, `Described` to an `InvokeReceiver` |
| `Choice` | A `ChoiceQuestion`. It names a candidate by its index in `best_candidates()` | `Choice` |
| `Outcome` | An `OutcomeQuestion`. A `FunctionCall`, a `VariableAccess`, a `CallableReference` and a `ConstructorCall` ask it | `Outcome` |
| `Qualifier` | A step of K2 for a part of a qualified name: `ContinueQualifier` or `RootPartOfQualifier`. Only a `VariableAccess` asks it | `Qualifier` with the applicability of what the caller found, or none |

An answer of another kind than its question is refused. For a `Stage` the caller reads
`candidate()`: the candidate whose checks run, with what they wrote down so far.
`stops_on_first_error()` is false while the checks of the best candidates go on after a
search without success or for an error reference. The caller then gives all diagnostics
of a check.

The choice reads the `Kept` and `Declaration` that the search kept together. The outcome
reads the same declaration by the candidate's index before the choice.

### A value that is called

Every function call also looks for a value of its name and for an `invoke` on it, as
[Values that are called](#values-that-are-called) says. So does the search for a name
that is read as a function. The entries for those searches hand on what the caller needs:

- A question of a level and a candidate name their call by a number. `call_info(index)` is
  that call: 0 is the call of the caller, and another one is the name read as a value or
  the call of `invoke` on a value. The caller answers for the name and the arguments of
  that call, and not for those of its own. The receiver `Explicit` of a candidate is the
  explicit receiver of that call too: for an `invoke` it is the value.
- `Question.InvokeReceiver` and a call of `invoke` name a value by its number.
  `invoke_receiver(value)` is the candidate of that value. The caller builds the
  expression of the value from it and answers with `Described`.
- `forwarded_diagnostics` of the result are the diagnostics of the call that belong to no
  candidate. K2 has one: `ImplicitPropertyTypeMakesBehaviorOrderDependant`. The caller of
  a function call reports them only if the function search kept at least one
  candidate and `implicit_invoke_call` is none. Use
  `ResolvedFunctionCall.forwarded_diagnostics_to_report()`. K2 reads these
  diagnostics nowhere else. In particular, a name that is read can have them
  in its result after a search for a function, but reports none. The raw list is a
  snapshot. K2's second search for the name as a value clears the shared list.
  Collection literals skip that search and never forward a warning.
  During `@OverloadResolutionByLambdaReturnType` analysis, nested calls and names
  that are read can clear or refill the list. This affects standard library calls
  such as `listOf(1).sumOf { it }`. A delegating constructor call also resets the
  collector if it uses the shared resolver during this analysis (`FirCallResolver.kt:727`).
  `AnalyzeLambda` cannot yet say whether a reset occurred. After a reset the caller
  would need to return the raw list left by the last search on the shared resolver,
  even when the nested expression reports none of those diagnostics.
- If several `invoke` on several values fit, the choice compares the values first, and
  keeps the `invoke` on the best one. A `ChoiceQuestion` then names a value by a number
  that follows the best candidates: the number of `best_candidates()` plus the number
  that `invoke_receiver` takes. The choice reads the declaration kept with that value.
- The outcome reads the smart cast of an explicit dispatch receiver from the call of the
  candidate. For an `invoke` that is the value, and not the receiver of the caller's call.

A `FunctionCall` and a `VariableAccess` answer both for the search that runs, and then for
the last one that ran. The candidates of their result are of that search, unless it found
nothing.

The result keeps the call of the caller as its `info`, and the reference keeps its name.
If the reference has a candidate whose call differs from the caller's, K2 returns a
copy as an implicit `invoke` call. This includes `with("abc") { (f)() }` when the
implicit receiver becomes the first argument. `resolved()` then has the call
of that candidate as `implicit_invoke_call`, and the caller builds the copy from it:

| Part of the copy | Where it is from |
| --- | --- |
| Explicit receiver | The expression described for `invoke_receiver` if present. Otherwise keep the caller's own explicit receiver, including its smart cast |
| Arguments | Those of that call. With the `implicit_invoke_mode` `ReceiverAsArgument` the first one is the receiver of the caller's call, or the implicit receiver that it names |
| Dispatch receiver, extension receiver, context arguments | Those of the candidate |
| Callee, type arguments | Those of the caller's call: the reference with the name that is written |
| Forwarded diagnostics | None. K2 attaches them to the original call before copying it. `copyAsImplicitInvokeCall` leaves out `nonFatalDiagnostics` |

A reference with an error has its candidate too, as for `f("s")` on a `val f: (Int) ->
Int`, and the call is copied. An ambiguity, an unresolved name and a hidden candidate
have none of the result, and K2 returns the call itself.

K2's condition for `ConeResolvedToCompanionObjectWasRecentlyFixed` is then about the
receiver of the copy. Without an `invoke_receiver`, apply the diagnostic and marks of
use to the caller's receiver as for an unmodified call, also behind a smart cast.
With an `invoke_receiver`, the value is a qualifier only for a class or an object that is called,
as `I()` for an interface with a companion: the caller appends the diagnostic to the
qualifier that it built for that value. For every other value the condition is false.
The receiver of the caller's own call gets nothing, as the `X` of `X.f()`. K2's marks of
use are still the caller's, and are about the same receiver: the class or the object that
is called, and as its parent the qualifier of the caller's call.

A name that is read and found as a function is an error, and K2 copies nothing there.

### A function call

`FunctionCall.resolve_call_and_select_candidate` is K2's entry for a function call. It runs
`collect_candidates`. If that finds nothing and the call is no collection literal, it runs
it again for the name as a value: the same call with the kind `VariableAccess`, for which
`call_kind()` says so. What that finds are K2's expected candidates. Then the outcome
follows. The caller reads `resolved()`: the `ResolutionResult` of the first search, the
reference, the expected candidates, the call that K2 copies the call as for
[a value that is called](#a-value-that-is-called), and K2's condition for
`ConeResolvedToCompanionObjectWasRecentlyFixed`: the reference has a candidate that isn't
from the type of the companion of the qualifier that is the receiver. An error reference
without the candidate of the result counts as one. The caller appends that diagnostic to
a receiver that is a qualifier. Such a receiver can stand behind a smart cast, where the
search takes it as an expression. The caller then says with `CompanionBehindSmartCast`
that it is a class with a companion, and whether its type after the cast is still that of
the companion, as after `A !is I`. After `A is I` it isn't, and only a member that the
type before the cast has is from the companion: K2 gives that candidate the qualifier
before the cast. While a question is open it reads `candidate()`,
`stops_on_first_error()` and `best_candidates()` of the search that runs, as of a
`CallResolver`. An answer of another kind than the open question is refused here too,
also while the outcome asks. What K2 does there with sources and types is the caller's:
the sources of the receivers of the candidate, and the type of a call whose callee gives
an error type.

### A name that is read

`VariableAccess.resolve_variable_access_and_select_candidate` is K2's entry for a name
that is read, as `x`, `a.x` or the `kotlin` of `kotlin.collections`. Its call has the kind
`VariableAccess`. What K2 reads of the access beside the call goes in as an `AccessSite`:
the access is the explicit receiver of the next name or stands before `::class` (K2's
`isUsedAsReceiver`, "before a dot" below), the explicit receiver is a qualifier behind a
smart cast, the access is made for a destructuring by name, and the `CallSite` of the
outcome. The caller reads `resolved()`: which expression
K2 returns, and with an access or a class the `ResolutionResult` and the reference.

A name can be a value or a part of a qualified name. K2 decides in this order, and the
entry asks in the same:

1. A name before a dot whose receiver is a qualifier asks `ContinueQualifier` first: the
   package or the nested class of the name in that qualifier. If the caller finds one that
   is `Resolved`, it is the expression, and nothing is searched.
2. Else the name is searched as a value, without the type arguments of the access. K2
   searches first if no dot follows, and then asks `ContinueQualifier` only if the search
   didn't succeed. A qualifier that isn't `Resolved` is taken only then too.
3. A name without a receiver asks `RootPartOfQualifier` if the search didn't succeed, or
   if a dot follows and every candidate is a class: the class of the name at the place,
   and else the package. It is taken under the same condition as in step 2.
4. If the search found nothing, the name is searched as a function, with the type
   arguments, and `call_kind()` says so. If that finds something, it is the result, and the
   outcome gets `Function` as the expected kind. A destructuring by name skips this step.
5. The outcome follows. Its reference decides the expression.

| Expression | When |
| --- | --- |
| `ContinuedQualifier`, `RootPartOfQualifier` | The qualifier that the caller made for its answer. K2 returns it before it makes a reference |
| `ResolvedQualifierForClass` | The reference is to a class or a type alias: an object, a class with a companion, or a class with its error. It says if K2 adds `ConeResolutionResultOverridesOtherToPreserveCompatibility`. The caller marks a receiver that is a qualifier first, as the text after this table says |
| `ResolvedReifiedParameterReference` | The reference is to a reified type parameter and has no error |
| `QualifiedAccess` | Everything else: the access with the reference as its callee |

What K2 does there with sources and types is the caller's: the diagnostics of the
qualifiers that it makes, the receivers of the single candidate, and the type of the
access. So is K2's `markNotUsedAsExpression` of a receiver that it continued as a
qualifier.

So is K2's mark on an explicit receiver that is a qualifier, also behind a smart cast,
that it isn't used as an expression. K2 sets it for the last three expressions of the
table, so for a class as a value too: no candidate of the result stays, or one of them
doesn't use the qualifier as a value. A candidate uses it if the qualifier is
its chosen extension receiver, or its dispatch receiver and the callable isn't static.
The caller reads both receivers of each `Kept` of the result, and knows K2's `isStatic` of
the symbol, which it said as `Found.is_static`. Without the mark a qualifier stays
resolved to its companion:

```kotlin
class Outer {
    @Deprecated("nc", level = DeprecationLevel.ERROR)
    companion object {
        val x = 1
    }

    object Obj
}

val a = Outer.Obj

val control = Outer
```

kotlinc 2.5.0 refuses only `control`: `[DEPRECATION_ERROR] 'companion object Companion :
Any' is deprecated. nc.`

### A callable reference

`CallableReference.resolve_callable_reference` is K2's entry for `::f`, `A::f` or `a::f`.
Its call has the kind `CallableReference`, no arguments and no type arguments. The search
runs, and then `reduceCandidates` without the step for a lambda. The choice doesn't
prefer a function without type parameters there, since a reference can't write type
arguments. The caller reads `resolved()`:

| Candidates that stay | Reference | Can succeed |
| --- | --- | --- |
| None, or one of them failed | An error reference, see [the outcome](#the-outcome) | No |
| Several, and all fit | None the first time: K2 postpones the reference and resolves it again when it knows more of the expected type. The caller then starts the entry again and says so, and the reference is a `ConeAmbiguityError` without an error for any candidate | The first time |
| One that fits | `NamedReferenceWithCandidate`, also for a property | Yes |

`resolved()` also has the `ResolutionResult` and K2's condition for
`ConeResolvedToCompanionObjectWasRecentlyFixed`: no candidate stays, or one of them isn't
from the type of the companion of the qualifier on the left. The caller appends that
diagnostic to a receiver that is a qualifier, and says `CompanionBehindSmartCast` for one
behind a smart cast, as for [a function call](#a-function-call). K2 can resolve one
reference several times, once for each candidate of the call that it is an argument of,
and a diagnostic that it has appended stays. K2's checkers of deprecations and of opt-ins
read it.

What K2 does there with types and constraint systems is the caller's: the expected type
of the reference, which the caller's check of it reads, the tower data context of the
reference, the system of the containing call that each candidate starts from, and for the
one candidate that fits its sources, its context arguments, its system as that of the
containing call and its type as that of the reference.

### A delegating constructor call

Start `ConstructorCall.resolve_delegating_constructor_call` for `this(...)`, `super(...)`
or a superclass with arguments, including an enum entry and an object literal. Give the
arguments in order, a `DelegatedType`, the `CallSite` and features. Resolve the
arguments in the constructor header, where the instance being constructed is
unavailable. For the call itself give the regular place with that class as its
innermost receiver.

For `this` use the class's default type. In a secondary constructor, resolve an
omitted delegation as an implicit `super()`. For `super` with an implicit target,
take the first resolved supertype whose declaration has kind `class`, or `Any`
if there is none. Skip external classes for the implicit delegation.

For `super` give no constructed type if the supertype is an error type or isn't
class-like. The entry then returns `UnresolvedSupertype` before constructor lookup.
Otherwise fully expand the type and use its abbreviation if present.

- Give the number of type arguments and the number of the immediate symbol's own
  type parameters. Count only declarations of type parameters, zero for a missing
  symbol. The entry takes that many arguments at most. Keep those projections for
  the checks. The call is `<init>` of kind `DelegatingConstructorCall` without an
  explicit receiver. Set the two supertype flags of `CallSite` only for a super
  reference to an interface or an expect class. For an alias read both flags
  from the class it expands to.
- Give the expanded class's `ConstructedType` facts. Answer `DelegatingConstructors`
  with the constructors in declared order for the type as written. For an alias give
  its constructors, with `is_type_alias_constructor`, no dispatch receiver type and
  a receiver parameter for an alias of an inner class. Answer `OuterTypeReceiver`
  with the subtype test against the outer type, as in
  [Calls without a search](#calls-without-a-search).
- Answer the declarations, checks and visibility questions as for a function.
  The choice asks about indices in `best_candidates()`. It discriminates against
  generics and skips the step for lambda results. Answer the outcome as below.

Both constructor entries use `question()`, `answered()`, `candidate()` and
`stops_on_first_error()`. Their only call is `call_info()`. Read `resolved()` once
there is no question. Replace the callee with `name_reference`. An early error has
no `result`. For a single reduced candidate of a delegating call, even on error,
update receiver sources and context arguments and, for an inner constructor,
the dispatch receiver from that candidate.

### An annotation call

Start `ConstructorCall.resolve_annotation_call` with the place, the written name,
the transformed arguments, the written type argument count, `AnnotationType` and
features. It makes a `Function` call without an explicit receiver or an implicit
invoke. The type and scope lookups belong to the caller.

1. Find the regular class of the fully expanded type. For an annotation class give
   `AnnotationClass` with its expect flag and the primary constructor of the immediate
   symbol, including a type alias. Fall back to the regular class if the immediate
   symbol is absent or isn't class-like. Use the first constructor whose original
   is primary and resolve it to TYPES. Kotlin 2.5.0 uses the constructor's parameter
   mapping to transform array literals before this call. Without a constructor the
   entry returns `ConeNoImplicitDefaultConstructorOnExpectClass` or `ConeNoConstructorError`.
2. Otherwise transform arguments in context-dependent mode. Give `OtherClass` for
   another regular class, or `NoClass` with the class-like and error type flags
   and the symbol of any type error that carries one. The error is
   `ConeIllegalAnnotationError`, except that an error or non-class-like type without
   a class gives `ConeUnreportedDuplicateDiagnostic`. Keep the original diagnostic
   with the symbol, or the unresolved name without one. Report it only on the type.
3. With a constructor, answer its declaration and checks, then the outcome. There
   are no levels or choice. The first applicability decides the reference. A hidden
   constructor gets no further checks. For a private one the visibility error stays
   even when the remaining checks find an argument mismatch. The caller reports
   deprecation of the annotation class separately and completes the call.

### The outcome

`Outcome.create_resolved_named_reference` is K2's `createResolvedNamedReference`, which
every entry ends with for a call that can have a reference without an error. It takes
K2's parameters as an `OutcomeOf` and gives a `NamedReference`:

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

`Outcome.error_of_callable_reference` is the error reference of a callable reference
whose candidates don't all fit. It never has a candidate: K2 makes one without a symbol
for it.

| Diagnostic | When |
| --- | --- |
| `ConeUnsupported` | The applicability is `K2Unsupported`: the reference is to a variable or to an enum entry. It has the candidate that says which |
| `ConeAmbiguityError` | Several candidates, with an error for every one, also for one that fits |
| What K2's `createConeDiagnosticForCandidateWithError` gives | One candidate |
| `ConeUnresolvedReferenceError` | No candidate |

A candidate failed if it isn't successful as K2's `isSuccessful` says: one of its
diagnostics is an error, or an answer has reported a contradiction of its system. That
includes the answer to `AnalyzeLambda`: a single candidate that the lambda doesn't fit is
an error with the applicability of the call, which is still a success.

A diagnostic names candidates and symbols. The name of the call, the types and the text of
a message are the caller's. So is K2's `operatorToken`: it is the token of the name of a
call whose origin is an operator. For `ConeInapplicableWrongReceiver` K2 reads it of the
call of the candidate, so an `invoke` on a value that is called has none.

What K2 reads of the call site goes in as a `CallSite`: the receiver is a literal, its type
is `Unit` or the type of an integer literal, and the reference is a `super` reference to an
interface or to an `expect` class. What needs a symbol or a type is asked where K2 reads it:

| Question | What it is | Its answer |
| --- | --- | --- |
| `Visible` | K2's visibility checker for a candidate with a visibility error, as the search asks it. If the declaration is only visible by itself with the type before a smart cast, K2 takes the cast from the dispatch receiver of the candidate: the candidate of the result then has `dispatch_receiver_lost_smart_cast` | `Holds` |
| `NearestInvisibleContainingDeclaration` | The first class around a declaration that the place doesn't see | `Symbol` |
| `FullyExpandedClass` | The class that a type alias expands to | `Symbol` |
| `IsSomeFunctionType` | The return type of a callable is a function type | `Holds` |

These limits are marked `shortcut:` in the code:

- K2's marks that a qualifier isn't used as an expression are the caller's: on the
  receiver of a function call and on its parent, and on the receiver of a name that is
  read, whichever expression K2 returns for it after its two steps for a qualifier.
- For `ConeResolvedToCompanionObjectWasRecentlyFixed` a qualifier without a smart cast
  that is a class written with type arguments never counts as its companion. K2 still
  gives it the type of the companion unless it is named through a type alias. Without a
  smart cast only a companion extension has such a class as its receiver, and Kotlin
  2.5.0 has those off. It goes when `Qualifier` says K2's `resolvedToCompanionObject`.
  Behind a smart cast such a class is an expression with the type of the companion for
  every candidate, as in `X as I; X<Int>.foo()`, and the caller says so with
  `CompanionBehindSmartCast`.
- K2's alternatives of a context-sensitive resolution run in its IDE mode only.

When an error reference keeps its candidate, the entry runs that candidate's remaining
checks with `stops_on_first_error()` false. Answer for the index among the best candidates
before the choice. The result has the updated candidate. The diagnostic and the call's
applicability stay as they were before those checks.

An access to an explicit backing field reads `Declaration.has_explicit_backing_field`,
which looks behind the substitution overrides, where K2 reads the symbol itself. That is
no limit: a substitution override has the explicit field of its base as a copy, and an
intersection override is read itself in both.

| Part | K2 source |
| --- | --- |
| [call_resolver](../compiler/resolve/call_resolver.blood) | `collectCandidates` with its `ResolutionResult`, the start of `reduceCandidates`, `resolveCallAndSelectCandidate`, `resolveVariableAccessAndSelectCandidate`, `resolveCallableReference`, `callInfoForDelegatingConstructorCall`, `resolveDelegatingConstructorCall`, `selectDelegatingConstructorCall`, `resolveAnnotationCall` and `runResolutionForGivenSymbol` in `FirCallResolver.kt`, with `isFromCompanionObjectTypeScope` of `candidate/CandidateFactory.kt` and `createErrorReferenceWithExistingCandidate` of `candidate/errorCandidateUtils.kt` |
| [outcome](../compiler/resolve/outcome.blood) | `createResolvedNamedReference`, `createErrorReferenceForSingleCandidate` and the error reference of `resolveCallableReference` in `FirCallResolver.kt`, `createConeDiagnosticForCandidateWithError` in `../ResolveUtils.kt`, `isVisible` for a candidate in `VisibilityUtils.kt`, and the diagnostics of `ConeDiagnostics.kt` in `compiler/fir/semantics` and of `ConeSimpleDiagnostic.kt` in `compiler/fir/tree` |

## The log and the two scores

Nothing in the compiler calls the package. Four parts of `compiler/check` compare it with
the compiler of today instead. Each runs only when `KC_RESOLVE_LOG` names a file, and each
only reads: with the log on and off, all 6,251 compiles of `tests/cases` give the same
class files, messages and exit codes.

| Part | Its file | A line says |
| --- | --- | --- |
| The hook: [resolve_log](../compiler/check/resolve_log.blood), [resolve_log_drive](../compiler/check/resolve_log_drive.blood) | `$KC_RESOLVE_LOG` | `call`: where a call is, the levels of K2's tower at that place with the functions that the old rules list at each, and the declaration that the old rules chose |
| The adapter: [resolve_log_port](../compiler/check/resolve_log_port.blood) | the name with `.port` | `port`: what the entry for a function call gives when every candidate counts as fitting by its types |
| The measurement: [resolve_log_fit](../compiler/check/resolve_log_fit.blood) | the name with `.fit` | `fit`: whether the listed functions fit the arguments for `compiler/infer`, and which fitting one is the most specific by the types alone |
| The typed drive: [resolve_log_typed](../compiler/check/resolve_log_typed.blood) | the name with `.typed` | `typed`: what the entry gives when the measurement answers its questions about types |

The adapter answers the questions of the package from the model of the old rules. It
has no rule of its own. A question that the model doesn't answer ends the drive, and the
line says `unknown` and why.

A `port` or a `typed` line has one result:

- `same`: the entry resolves the call to the declaration that the old rules chose.
- `other`: it resolves the call to another declaration, which the line names.
- `error`: it gives one of K2's errors, which the line names. `no-fit` stands for an error
  after a candidate that doesn't fit by its types: which of K2's diagnostics that is wasn't
  measured.
- `unknown`: the model lacks a fact, which the line names.

A mark at the end of a line says that its answer rests on less:

| Mark | Meaning |
| --- | --- |
| `untyped` | Every `port` line: no question about types was answered |
| `approx` | The call is in a lambda whose input K2 may still have open, so the measurement's answer can be wrong. The rule that sets this mark was reviewed in three rounds, and each found one more rare form that it missed. None of those forms is in `tests/cases`. It is used with that limit, and no reviewer approved it as complete |
| `hidden-mark` | A candidate is a member of a Java class that Kotlin may hide behind its own built-in class. K2's scopes mark such a member, and the model doesn't |
| `cast-both` | A level lists one declaration on both types of a smart cast |
| `suppressed` | The error is a visibility error that the source suppresses at that place. K2's resolution has the error all the same |

### What was measured

At fae157230, for the 66,673 distinct function calls of the 2,343 folders of `tests/cases`
in which every compile succeeds. Constructor calls, property reads, operators, infix
calls and callable references have no `port` or `typed` line yet.

| Result | `typed`, no mark | `typed`, all | `port`, all |
| --- | ---: | ---: | ---: |
| `same` | 43,910 | 56,160 | 42,334 |
| `other` | 0 | 18 | 450 |
| `error` | 2 | 8 | 3 |
| `unknown` | 7,154 | 10,487 | 23,886 |
| Total | 51,066 | 66,673 | 66,673 |

- All 18 `other` lines of the typed drive have `hidden-mark`: kotlinc calls an extension
  where the old rules chose the member of the Java class.
- The two `error` lines without a mark come from a fault of `compiler/infer` with Java's
  `Nothing!` (#654). Three more have `approx` and three `suppressed`.
- Most of the 450 `other` lines without types become `same` once the types are asked.

Why a typed line without a mark is `unknown`:

| Reason | Lines | What the model lacks |
| --- | ---: | --- |
| `type-without-class` | 1,610 | A class for the type of a receiver |
| `equivalent` | 1,299 | Whether two candidates are one call for K2, which it asks before it compares them |
| `reference` | 1,114 | The targets of a callable reference that is an argument |
| `value-of-name` | 730 | Whether a value of the name can be called there |
| `list-unsure`, `list-partial` | 830 | The whole list of a level: the list of the old rules may lack a function |
| `qualifier` | 535 | The scopes of a receiver that names a class |
| `contexts` | 527 | Context parameters |
| 13 others | 509 | |

So the two scores say how far the entry agrees with the old rules where the model can
answer it. They don't say that the entry is right where the old rules are wrong: the
candidates of each level still come from the lists of the old rules. The review records
are in #1374.
