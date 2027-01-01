# Type inference

[compiler/infer](../compiler/infer) solves types the way JetBrains' K2 does.
The compiler uses it for literals, for branches whose parts have finished
types and for calls of one generic function. The old code in
[compiler/check](../compiler/check) decides the rest.

## Design

- **One call form.** `if`, `when`, `try`, `?:` and `!!` are calls of three
  made-up functions, such as `fun <K> select(vararg branches: K): K`. They
  have no rules of their own beyond what K2 gives these functions.
  One is that the branches say the type if a type variable got one that has no
  values, such as `Int & String`.
- **Generic calls.** `Solver.invoke` solves a call of a declared function in the
  same system. `Solver.choose` picks one of several functions first: it tries
  each in a trial and compares those that fit.
- **Lambdas.** Solving a call stops at a lambda once its parameter types are
  known. `Solver.next_body` names it, the caller checks its body and gives the
  values it can return to `Solver.answer`, and solving goes on. The calls in the
  body share the system but not the errors of the call around them. A lambda
  passed for a type variable, as in `id { 1 }`, waits until the constraints or
  the other lambdas of the variable say what function type it has, or until it
  has to say that itself.
- **Receivers.** A function type says how many of its first parameters are
  context parameters and whether the next one is a receiver, as K2's type
  attributes do. Such types are distinct, but every check of the constraints
  treats `Int.() -> Int` and `(Int) -> Int` as equal.
- **Functional interfaces.** A lambda or a function value for a `Runnable` or
  another interface with one method is checked against the function type of the
  method. `Solver.conversion` then names the interface that code generation has
  to make.
- **Callable references.** What `::f` means is looked for when it is passed,
  scope by scope from the inside. The search ends at the first scope where
  something fits, also if that would have to be adapted for a `KFunction`,
  which is an error. It goes on if a type variable of the call then has bounds
  without a common subtype, and takes the innermost function if that is so for
  all of them. If several functions fit equally well, it waits like a lambda
  until its parameters are known. Where no call takes it, one that doesn't fit
  is looked up again without the expected type. `Solver.target` says which function it is,
  and `Solver.adaptation` how to call it if it leaves out a default value,
  takes a vararg one by one or drops its result.
- **Open literals.** `1` has a type that stands for every integer class it
  fits. It takes a class when the outermost call is solved.
- **One system.** An expression and everything nested in it share one list of
  type variables and constraints, and one loop that solves them.
- **Real trials.** `System.begin` returns a `Trial` that has to be kept or
  rolled back, or the code doesn't compile. Rolling back also removes the
  errors.
- **Once each.** A call is solved once and is an operand of one other call at
  most. A variable is solved once, outside any trial. Assertions check this.

Types live in one arena and equal types have equal IDs. Nothing is on the
heap of `rt`.

## Which K2 file each part follows

| Part | K2 source |
| --- | --- |
| [types](../compiler/infer/types.blood), [nullability](../compiler/infer/nullability.blood) | `ConeTypes.kt`, `TypeUtils.kt` |
| [literals](../compiler/infer/literals.blood) | `ConeIntegerLiteralTypeImpl.kt`, `ConeIntegerLiteralIntersector.kt` |
| [subtypes](../compiler/infer/subtypes.blood), [supertypes](../compiler/infer/supertypes.blood) | `AbstractTypeChecker.kt` |
| [joins](../compiler/infer/joins.blood), [meet](../compiler/infer/meet.blood) | `NewCommonSuperTypeCalculator.kt`, `ConeTypeIntersector.kt` |
| [approximate](../compiler/infer/approximate.blood) | `AbstractTypeApproximator.kt`, `ConeTypeApproximator.kt` |
| [constrain](../compiler/infer/constrain.blood) | `TypeCheckerStateForConstraintSystem.kt` |
| [system](../compiler/infer/system.blood) | `ConstraintInjector.kt`, `ConstraintIncorporator.kt`, `MutableConstraintStorage.kt` |
| [trials](../compiler/infer/trials.blood), [forks](../compiler/infer/forks.blood) | `NewConstraintSystemImpl.kt` |
| [readiness](../compiler/infer/readiness.blood) | `VariableReadinessCalculator.kt` |
| [results](../compiler/infer/results.blood) | `ResultTypeResolver.kt` |
| [completion](../compiler/infer/completion.blood) | `ConstraintSystemCompleter.kt`, `CompletionModeCalculator.kt` |
| [modes](../compiler/infer/modes.blood) | `ResolutionMode.kt`, `FirControlFlowStatementsResolveTransformer.kt` |
| [calls](../compiler/infer/calls.blood) | `FirSyntheticCallGenerator.kt`, `FirCallCompleter.kt`, `FirCallCompletionResultsWriterTransformer.kt` |
| [functions](../compiler/infer/functions.blood) | `CreateFreshTypeVariableSubstitutorStage.kt`, `CollectTypeVariableUsagesInfo.kt` |
| [lambdas](../compiler/infer/lambdas.blood) | `PostponedArgumentsAnalyzer.kt`, `ArgumentCheckingProcessor.kt`, `InferenceUtils.kt` |
| [openlambdas](../compiler/infer/openlambdas.blood) | `PostponedArgumentInputTypesResolver.kt`, `CheckLambdaAgainstTypeVariableContradiction` in `ResolutionStages.kt` |
| [interfaces](../compiler/infer/interfaces.blood) | `FirSamResolver.kt`, `ArgumentCheckingProcessor.kt`, `CheckArguments.kt` |
| [references](../compiler/infer/references.blood) | `CheckCallableReferenceExpectedType.kt`, `CallableReferenceAdaptation.kt`, `FirCallResolver.kt` |
| [overloads](../compiler/infer/overloads.blood) | `ConeOverloadConflictResolver.kt`, `FlatSignature.kt` |
| [byresult](../compiler/infer/byresult.blood) | `FirOverloadByLambdaReturnTypeResolver.kt` |
| [emptiness](../compiler/infer/emptiness.blood) | `EmptyIntersectionTypeChecker.kt`, `CheckIncompatibleTypeVariableUpperBounds` in `ResolutionStages.kt` |

## Boundary with the old checker

The old checker still walks the code and checks each branch once. When it
finishes the outermost branching expression,
[branchtypes.blood](../compiler/check/branchtypes.blood) solves the whole tree
again from the types of its leaves. The answer replaces the types of the tree
and of its literals. A mismatch that only the new inference sees is an error.
The value of a statement is dropped, so its tree is only checked for errors.
A lambda that returns `Unit` passes the `Unit` on to an `if` or `when` that ends it and
to those that end their branches. One that returns `Any` passes that on, so nothing at
its end can be wrong.
An integer literal that is the value of such a branch is an `Int` or a `UInt` already.

| Needed from the old checker | How |
| --- | --- |
| Supertypes, variance and bounds | Declared before anything is inferred, as `Types.next_missing` asks for them. Inference never calls the checker back. |
| Types | Converted on the way in and out in [infertypes.blood](../compiler/check/infertypes.blood). A type that didn't change stays the old checker's own. |
| Lambdas | A lambda that is an argument goes to `Solver.invoke` or `Solver.choose`. Anywhere else it goes to `Solver.lambda_alone`, which gives the call that solves it. In a branch it is then passed on as an operand, and `Solver.uses_unlisted` has to be called before if its body uses `it`, `this` or a context parameter. The same goes for a lambda whose body decides, before `Solver.decide`. What a lambda inside that body uses can be told later, before the body of the inner one is handed over. The body isn't checked again. Before checking a body, `Solver.receivers` says which of its parameters are `this`. If `Solver.choose` finds several functions, `Solver.contest` can ask for the body first, and `Solver.decide` chooses by its values. |
| Callable references | It lists everything that the name can mean, inner scopes first, as `Target`s, and gives them to `Solver.reference`. That is an operand like a lambda. Where no call takes it, `Solver.reference_alone` solves it. |
| Smart casts, `when` that isn't exhaustive, `if` without `else`, conditions, `return` | The old checker decides them, as K2 does outside its solver. |

**Calls of one generic function** move over the same way, in
[calltypes.blood](../compiler/check/calltypes.blood). The old checker checks the arguments
once and finds the function. The calls that are arguments, or that end a branch of one,
stay open until then, and `Solver` infers them together with the outer call. What it finds
goes into the old checker's type variables, so that what comes after a call needs no change.
An index such as `h[k]` and the operators `-`, `+`, `!`, `*`, `/`, `%`, `..` and `..<` call functions
too, and end branches as calls do: `h["a"] ?: text()` for an `operator fun <T> get(k: String): T?`.
They become calls while they are checked, so `operators_in` finds them before that.

An expression with branches that nothing expects a type of is the root of such a tree as well.

A lambda that is an argument waits in the old checker's system until the call is solved.
`Solver` then says when its body is due and what its parameters are, and the old checker checks the
body once ([inferred_lambdas.blood](../compiler/check/inferred_lambdas.blood)). The generic calls that
the body ends in, also those in the branches of its last expression, stay open and are solved with the
call. A call that `return@label` takes stays open too, also in an inline lambda inside: the `Cell("ok")`
beside a `Cell<Any>(2)` is a `Cell<Any>`. Each one keeps its constraints for itself until the body that it
returns from ends, as the code around it may be checked again. Only what its last check found counts.
These are still typed alone: calls that pass lambdas, those in builders, those beside a `return@label` without a
value, those in lambdas that only the old rules check, as in `make { id(later { return@later Cell("q") }) }`,
and all that may have to do with a `@kotlin.internal.Exact`, as `infer` only reads it on a whole parameter type. It comes in with a
source file that names it, which counts for the whole program, or with the metadata that a library's function, constructor or alias is read from.

If the inference can't solve a call with the returned ones open, it takes that back and solves the call once more
with those typed alone. What it finds wrong then is what is reported. The faults of open calls are often of a kind that is
left to the old rules, and these would take a `Cell(null)` beside a `Cell<String>`. Such a lambda stays like that,
so its body isn't checked twice each time the code around it is checked again.

A call at the end of a lambda waits for the call around that if its own lambda returns one by label: the `later` of
`make { later { return@later Cell("q") } }`. The body of its lambda is checked with what `make` expects then. If the inference
can't solve `make` like that, it first has `later` no longer wait and tries again, and only then has what is returned typed
alone. The old rules get a call that is wrong as if it never had waited, because they miss other things in lambdas that wait.

If the inference gives up, the old rules take the body as it was checked. Otherwise
nested lambdas would double the work at each level. They check it again if they want another type of it or if
a returned call was still open, as they need its type before they join the results.
A lambda that another one gives, or a branch, waits too: `later { { it + 1 } }`. It is checked with
what was known where it is written. A call that ends a branch or a lambda has the lambdas checked at
once whose parameters it knows, so that the code after it knows what they assign.
As a check rewrites the tree and notes what variables are, the second one starts from how the body was
written and from what was known before the first
([repeated_bodies.blood](../compiler/check/repeated_bodies.blood)).

If the inference finds something wrong or meets a part that it can't read, the old rules
finish the call and report the error. They solve each branch of a tree alone, as before:
`open_join` puts off what the branches have in common until each has its type. `KC_INFER_STATS=<file>`
logs the calls and trees left to them, with the reason each gave up. On valid programs, these calls
are left to them:

- overloaded calls that [inferred_overloads.blood](../compiler/check/inferred_overloads.blood) skips or
  cannot decide: calls with a lambda argument, with an argument that cannot be checked twice cleanly
  (such as one containing a nested lambda), inside a builder's lambda, with collection literals or
  explicit type arguments, with a function-typed argument, with a candidate that needs a context or
  carries `@LowPriorityInOverloadResolution`, or where several candidates remain equally specific.
  The right side of a number's operator is solved with the choice of its overload in
  [operands.blood](../compiler/check/operands.blood), except inside a builder when it ends in an
  open call, lambda or reference, or when its inferred type cannot be converted back or matched to
  an operator overload
- branching expressions (`if`, `when`, `try` and `?:`) with an expected type when a branch ends in a
  generic call, lambda, callable reference or collection literal, such as
  `fun g(m: Map<String, List<Int>>, k: String): List<Int> = m[k] ?: emptyList()`. Generic calls that
  end a branch or a lambda checked by the old rules, or that are arguments of a skipped overloaded
  call, stay with the old rules too
- generic calls that a property without a written type is delegated to, such as `var n by remember { state(0) }`
- reads of generic extension properties, such as `list.lastIndex`
- calls whose open result carries a hint for an integer literal or a `Long` from the code around them,
  and calls whose lambda ends in branches and chooses an overload for a `Long`, as in
  `two(if (x > 4) x else continue, maybe?.let { if (c) it else log(1) } ?: 0)`. The old rules check
  that lambda with the `Long` as a hint
- an elvis inside a generic call when its right side is a name that only the left side's type
  explains, as in `println(id(color() ?: RED))` with `-Xcontext-sensitive-resolution`
- calls with a callable reference whose name the checker can't list everything for, as a static
  method of a Java class with type arguments on its left ([refshape.blood](../compiler/check/refshape.blood)),
  or whose inferred target cannot be checked as an object of the expected type
- calls with a lambda for a `@NoInfer` type, a subtype of a function type or a functional interface
  with a composable method. The same holds for a lambda that gives a collection literal with
  `return@label` or in a branch, or returns another lambda with `return@label`. A lambda also stays
  with the old rules if its body was already checked with different parameter types or closed labeled
  returns, if its parameter or expected type cannot be read back, if its first body check reported an
  error, or if its parameter has no type variables of its own
- calls with a value that turns into a functional interface or a suspend function, or may for one
  of several overloads
- calls with a non-generic parameter whose already-checked argument does not yet fit it before the
  call is inferred, or whose type variable is already fixed or has a captured type as its bound:
  the `bar` of a `Foo<*>` with a `fun <T : B> bar(t: T)`
- calls with types the inference cannot read or write back yet: raw Java types or classes with
  missing type arguments (also in supertypes), type variables belonging to an outer call or builder,
  empty smart-cast intersections (such as `Int & Long`), `s ?: s` with the same value on both sides
  of an elvis, inferred types that do not round-trip back to the checker (such as captured or flexible
  types), and a reified parameter or a Java function with a class bound that would get an intersection
- valid calls where the inference finds a fault (for example during a non-fitting scope trial, an
  unmatched callable reference, or an unknown type variable bounded through a nullable parameter) or
  a result that does not fit the expected type (such as Java platform nullability)
- calls in a builder's lambda whose shared solver is lost — an inner call or branch the solver cannot
  finish, an unsolved call beside a builder's variables, a constraint type the inference cannot read,
  a nested builder or a call checked while another is being solved, or a builder variable that stays
  unsolved or remains in the tree at the end — and all calls in that lambda after the older builder
  rules take over, see "Builder inference"

The old rules can only go when the last of these has moved.

A value of a type with a projection has captured types. `Types.capture_of_host` and `captures_of_host` pair them
with type parameters of the checker, so that the body of a lambda, a call in it and an error can name them. What
a lambda takes from the receiver of its call, the `it` of `box.map { it }` for a `Box<*>`, is one of them too, and
reads of one value share theirs ([inferred_captures.blood](../compiler/check/inferred_captures.blood)).

A tree stays with the old checker when a leaf isn't finished: a generic call that is left to
the old rules, a call with a lambda or a callable reference. It also does if a class in it has
a supertype that the inference has no word for, such as a raw one, and if `s` is a value to
the right of `s ?:`, where K2 knows that it is `null`. So does an argument that
a call still infers its type variables from or chooses an overload by, the
end of a lambda that gives such a variable its type, the
right operand of an operator of something else than a number and the left one of `in`. If every
leaf of such a tree is a number, the inference still says which one it is. The old checker keeps such a call
half solved in its own system. Its variables and constraints would have to be
copied in and the solutions copied back.

These trees keep the old rules alive, such as `own_lits` and `unhint_lits` in
`literal_retyping.blood`. `tests/cases/literals_beside_a_generic_call.kt` fails without
them. They can go when calls and lambdas move over.

## Collection literals and expected names

What `[1]` calls and what `RED` means depends on the class that is expected there. Only the checker can
look that up, so such an argument is a *question* to it (`Solver.question`,
[questions.blood](../compiler/infer/questions.blood)). As in K2, a question for a known type is asked right
after the lambdas whose parameters are known. For a variable it waits until nothing else can go on, builders'
lambdas included, and neither its variable nor one that is related to it is fixed before.
`Solver.next_questions` lists what waits then and `Solver.bounds_of` what is known of the type. The checker
([inferred_questions.blood](../compiler/check/inferred_questions.blood)) answers first the question whose bounds
name one class, then one with no such class, which makes a literal a `List`, and only then one with several.
The answer is an open call or a value, and `Solver.answer_question` passes it as the argument. A call that has an
unanswered question and a result with variables is solved with the call around it, so that
`either(id([1]), setOf(2))` makes a set.

A literal in a builder's lambda takes the class from what the lambda said before: `add(setOf(1)); add([2])`
makes two sets. One that a lambda of the same call takes waits for the calls around it too:
`last(setOf(1), same([1]) { it })` makes a set of it. It doesn't where the older rules need the type of
the call at once: in a branch that isn't solved with the others, and in an argument whose type chooses an overload.

## Builder inference

A lambda such as the one of `buildList { add(1) }` is checked while a type variable in its
parameters or receiver isn't solved yet. K2 calls this PCLA (`ConstraintSystemCompleter.kt`,
`FirPCLAInferenceSession.kt`).

**In `compiler/infer`:** `System.complete` hands out such a lambda when nothing else can go on, and
`Solver.in_builder` says that its types are open. The call waits then. The calls in the body are
opened in the same solver. One that mentions an outer variable stays unsolved and is finished with
the waiting call, and any other is solved on its own. A member of a value whose type is a variable
needs a type at once: `Solver.receiver_type` ([early.blood](../compiler/infer/early.blood)) takes what
is known so far and makes the variable equal to it.

**In `compiler/check`:** [shared_solver.blood](../compiler/check/shared_solver.blood) keeps the solver
while the body is checked, in a `StubRun`. The checker sees the variables as type parameters,
*stubs*. What it says of a stub (`T <: String` for an argument) goes to the solver as a constraint. An integer
literal goes there with its open type, so that the 2 of `buildList { add(3L); add(2) }` is a Long.
Branches with a stub are joined by a variable of their own. At the end the stubs in the tree are
replaced by their types.

If the solver has no answer or finds something wrong, the run is *lost*: all of the builder's
call is undone, and the older rules check it from the start and report the errors. They are
`pcla*.blood` and the other `builder_*.blood`. They miss some errors with captured types, so those that
the inference found for sure are kept and reported if the older rules find nothing. `KC_PCLA_DEBUG=1` prints why. Of JetBrains' 620 files with
builders 70 lose the run. The valid ones do in these places:

- a call in the body whose function a lambda or a reference decides, `flatMap { x }` or `implement(Name, ::name)`
- a lambda in a builder's body whose value is an intersection, or that a smart cast gives several types

## Left out for now

Raw and dynamic types,
solving a variable by a bound that names it (`T : Comparable<T>`) and warnings
about empty intersections. Comments marked `shortcut:` name the places in the
code.

## Known differences from K2

- A projection inside a type that is already captured isn't captured. The old
  checker never hands such a type over. `if (c) s.x else s.x` with a
  `Self<*>` is a `Comparable<Nothing>` here and a `Comparable<*>` in kotlinc.
- kotlinc refuses `larger(l, 1!!)` for a `Long` and a `fun <T : Comparable<T>>
  larger(a: T, b: T): T`, but accepts it with the arguments swapped. The engine
  accepts both.
- kotlinc accepts `two(cell({ a, b: Int -> 1 }), cell(f))` for a
  `fun <T> two(a: Cell<T>, b: Cell<T>)` and an `f: (Int, String) -> Int`. The
  program throws a `ClassCastException` when the lambda is called. The engine
  refuses it, as kotlinc does when the parameter type is known.
- kotlinc finds no error in `val f: (Int, String) -> Any? = if (c) g else { { 1 } }`
  for a `g` with a receiver, though the lambda has no parameters, and then crashes
  while it generates code. The engine refuses it.
- A lambda can decide between an overload with an `Int.() -> String` and one with a
  type variable that another argument makes, say, a `(Int) -> Any`. As in K2 the lambda
  then takes the receivers and the `it` of that type. The engine refuses it where the
  body needs what it no longer gets. kotlinc accepts such a call, and then
  - crashes while it generates code, as for `{ this + 1 }` here,
  - makes a function with too many or too few parameters, which throws a
    `ClassCastException`. It never adds a receiver that the body didn't see and never
    drops the last context parameters,
  - or reads a receiver or an `it` of another number type as an `Int` and cuts it off:
    `{ this + 1 }`, passed as a `Long.() -> Any`, gives 8 for 4294967303.

  Of the 50 shapes with at most two inputs that the engine once refused here, kotlinc
  compiles 31 into lambdas that can be called. The engine takes those now. The other 19
  throw the exception.
- A listed parameter can become the receiver, as in `h(Cell<String.() -> Any>(),
  { x: Int -> x + 1 })` for a `fun <Y> h(b: Cell<Y>, c: Y)`. The engine and kotlinc refuse
  that one because `x` gets a `String`. If a third argument also wants a function type for
  `Y`, kotlinc forgets the check. The engine keeps it, so it also refuses the lambda if
  the body doesn't use `x` and could run.
- `f { if (c) return@f; return@f first(empty()) }` can choose between a `() -> Int` and
  a `() -> Unit?`. The engine refuses it, and the old rules then accept it. Similar calls
  to check are in [issue 657](https://github.com/smolcars/bloody-kotlin/issues/657).

## Known bugs

[Issue 675](https://github.com/smolcars/bloody-kotlin/issues/675) has the steps that are left, what was tried for them and their traps.
The known bugs are in its sub-lists: [errors that aren't reported](https://github.com/smolcars/bloody-kotlin/issues/652),
[overloads](https://github.com/smolcars/bloody-kotlin/issues/653), [the older rules](https://github.com/smolcars/bloody-kotlin/issues/654), [lambdas](https://github.com/smolcars/bloody-kotlin/issues/655),
[those without a step](https://github.com/smolcars/bloody-kotlin/issues/656) and [an older list](https://github.com/smolcars/bloody-kotlin/issues/657).

The programs of `tests/generated/known.tsv` that still differ are in [issue 658](https://github.com/smolcars/bloody-kotlin/issues/658).
Where kotlinc's types make a program throw a `ClassCastException`, as in
`val x = larger(1, 1u)`, the new inference gives the same types, so that ours throws it too.

kotlinc keeps a smart cast that it shouldn't: after `val z = if (c) run { x = null; 1 } else 2`
for a `var x: String?` that was compared with `null` before, `val y: String = x` compiles and `y`
is null. The inference checks such a lambda where the branch is and does the same
(`null_assigned_in_a_branch_lambda`).

## Tests

`blood test` runs the package's tests. Types and expressions are written as
text, so `(if 1 2L)` stands for `if (c) 1 else 2L`. The expected types come
from kotlinc 2.5.0: assign the expression to a variable, use that where
another type is needed and read the type in the error.
