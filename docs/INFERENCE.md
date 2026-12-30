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
call. Those before the end that a `return@label` takes are typed alone. If the inference gives up, the old rules take the body as it was checked. Otherwise
nested lambdas would double the work at each level. If they want another type of it, they check it again.
A lambda that another one gives, or a branch, waits too: `later { { it + 1 } }`. It is checked with
what was known where it is written. A call that ends a branch or a lambda has the lambdas checked at
once whose parameters it knows, so that the code after it knows what they assign.
As a check rewrites the tree and notes what variables are, the second one starts from how the body was
written and from what was known before the first
([repeated_bodies.blood](../compiler/check/repeated_bodies.blood)).

If the inference finds something wrong or meets a part that it can't read, the old rules
finish the call and report the error. They solve each branch of a tree alone, as before:
`open_join` puts off what the branches have in common until each has its type. These calls
are left to them:

- comparisons such as `x == RED` with a generic call around them, where only the type of `x` explains the name
- calls in a builder's lambda with an `if` or `when` whose branches end in generic calls or collection literals, as in
  `buildList { add(if (c) [1] else setOf(2)) }`. The older rules make a list of that literal and kotlinc a set
- calls in a builder's lambda whose function a lambda or a reference decides, and all others in that
  lambda then, see "Builder inference"
- calls with a lambda that gives a collection literal with `return@label` or in a branch, or a lambda with
  `return@label`, is for a
  `@NoInfer` type or a functional interface with a composable method, and calls with an
  anonymous function that has a name or is a `suspend fun`
- calls whose lambda ends in branches and chooses an overload for a `Long`, as in
  `n * (a?.let { if (c) it else id(1) } ?: 0)`, because the old rules check the lambda with that `Long` as a hint
- calls with a callable reference whose name the checker can't list everything for, as a static
  method of a Java class with type arguments on its left ([refshape.blood](../compiler/check/refshape.blood))
- calls that are an argument of an overloaded function, where
  [inferred_overloads.blood](../compiler/check/inferred_overloads.blood) can't choose the function,
  because one is an extension of another type, one needs a context or none is clearly the best.
  The old rules resolve the call again then, and report the errors. The right side of a number's
  operator is solved with the choice of its overload, in [operands.blood](../compiler/check/operands.blood)
- calls with a value that turns into a functional interface or a suspend function, or may for one
  of several overloads
- a reified parameter that would be an intersection, which can be an error, and one of a Java
  function with a class as its bound
- calls of a function whose type parameter has a captured type as its bound: the `bar` of a
  `Foo<*>` with a `fun <T : B> bar(t: T)`
- an elvis whose right side is a name that only the left side's type explains, as `RED` in
  `color() ?: RED`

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
makes two sets.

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
  a `() -> Unit?`. The engine refuses it, see the list below.

## Known bugs by step

Calls move to the new inference in this order: 1 generic calls without lambdas or
references, with operators on literals, 2 overloads, 3 callable references, 4 lambdas,
5 overloads that a lambda decides, 6 builder inference, 7 the rest of the old inference goes.
Each bug belongs to the last step it needs. A step's pull request says what became of its bugs.

**`tests/generated/known.tsv`**, 50 programs. They were 69 when the engine was first compared
with them. Of the 68 that could be, 41 stayed wrong until calls are solved in the same
system. The switch for branches changed the list a little since. The table counts them as they
were then.

| Step | Programs | Which |
| --- | --- | --- |
| 1 | 5 | Only calls of functions with one candidate: `listOf`, `log`, `id`, `larger`. Two are fixed with this step |
| 2 | 15 | An overload, `in`, an index or `+=` takes the call, as in `a(id(idn(-3) ?: 0))` or `it += id(-3)`. Also the slow one, "extension with a branch" |
| 4 | 46 | A lambda is in the argument: `run`, `both`, `keyed`, `either`, `getOrElse` and the like |
| 6 | 3 | `buildList` |

In a few of them kotlinc's program throws a `ClassCastException`, as in
`val x = larger(1, 1u)`. The new inference gives it the same types, so that ours throws it too.

kotlinc keeps a smart cast that it shouldn't: after `val z = if (c) run { x = null; 1 } else 2`
for a `var x: String?` that was compared with `null` before, `val y: String = x` compiles and `y`
is null. The new inference checks such a lambda where the branch is and does the same
(`null_assigned_in_a_branch_lambda`). The checker refused it before.

**"Still wrong with the old checker's part"** below has 9 causes from the random trees and
what was found since. Its last column names the step.

**From programs written without knowing the compiler.** Both this compiler and the one before
the new inference refuse them, and kotlinc accepts them. The steps are guesses until a small
program shows the cause.

| Step | Program |
| --- | --- |
| 1 or 4 | `with(o) { c.with(other) }` for an `o: Over<*>` |
| 2 | `return (when (d) { true -> 1u!!; false -> null.orSo(ub) })!!` for an `Any?`, and `typed(same(1u, -(-(127))))` in such a tree: a branch ends in a generic call where a type is expected |
| 2 | `l == (maybe(1) ?: 2)` for a `Long` and a `fun <T> maybe(x: T): T?`: refused here, as the right side is an `Int` |
| 2 | `on(id(p), "s")` for a function `p`, a `fun <T> on(p: Predicate<T>, x: T)` and one of an `Any?`: the `Any?` one is called here, and the other in kotlinc |
| 2 | `on(f, maybe(3) ?: 0)` for a function `f` with an `on(Any, Long?)`, an `on(Any, Any?)` and an `on(Handler, String)`: the `Any?` one is called here. kotlinc calls the `Long?` one |
| 2 | `on(p?.v("a"))` and `on(p?.v<Any>("a"))` for a value `v` with a `fun <T> invoke(x: T): Cell<T>`, an `on(Cell<Any>?)` and an `on(Any?)`: the `Any?` one is called here, and the other in kotlinc |
| 2 | `s < id(3)` for a `String`, a `Char` or a `Boolean` with extensions `compareTo` of a `Long` and an `Any`: the `Any` one is called here. kotlinc calls the `Long` one, as both do for `s < 3` |
| 2 | `append(null)` on a `StringBuilder`, and `m.xy(3)` for a `Base.xy(Long)` and a `Derived.xy(Any)`: accepted here, ambiguous in kotlinc |
| 2 | `pick(mapOf(1L to "s"), if (c) listOf(1) else emptyList())` with a `pick(Map<K, String>, K)` and one of a `List<K>`: ambiguous in kotlinc. The code generation refuses it here, without that error |
| 2 | `two(1u + 1u, 3)` for a `two(a: T, b: T)`: accepted here |
| 7 | A warning about `val m: Map<Int, Any> = WeakHashMap()` calls the key an `Int`, and kotlinc an `Int?` |
| 7 | `fun f() = anyOf(firstOf(One, Two))` for a `<T : Near> firstOf(vararg all: T): T` and objects that are a `Near` and a `Far`: the method returns an `Object` here and a `Near` in kotlinc. It is a `Near` here too if a variable holds the inner result |
| 2 | `langID ?: deviceLanguageCode` with a right side from Java: right, but checked for null in the branch, as kotlinc does, and again after both |
| 2 | `row[column] = 5` with a `set(Column<S>, S)` and a `set(Column<T>, E)` for an `E : Expression<S>`: ambiguous here |
| 2 | `tag(type.kotlin)` for a `type: Class<out T>` and a `tag(KClass<T>)` |
| 2 | `compare(a, b)` with a `compare(String, String)` in the companion and a member that takes a `T` |
| 2 | `if (this is String) run(n) as V` with extensions `run` of `String`, `List` and `Map` |
| 3 | `listOf(Color::red, Color::green)` where Java overloads `red` |
| 5 | `debounce { if (it.isEmpty()) 0 else 300 }`, which has `@OverloadResolutionByLambdaReturnType` |

## Has to work before calls are connected

These valid programs are refused. The old checker accepts those marked "main".

- [ ] main: `return@f first(empty())`, `return@f id(first(empty()))` and
      `return@f (u ?: first(empty()))` for a `Unit?`, beside a `return@f` without a value
      in a lambda that decides between a `() -> Int` and a `() -> Unit?`. kotlinc refuses
      `return@f (null ?: first(empty()))`, which the old checker accepts. Which of them
      kotlinc takes depends on the order in which it solves the variables.
- [ ] The same with `if (c) first(empty()) else first(empty())`, which the old checker
      doesn't compile either.
- [ ] Raw and dynamic types, see "Left out for now".
- [ ] A call with two lambdas, of which one is passed for a type variable and the other
      decides between the overloads.
- [ ] A lambda without a written type for a `F<*>` with a
      `fun interface F<E : Comparable<E>>`, and one for a functional interface that was
      read out of an `in` projection.
- [ ] main: a function value for a suspend function type, `f(g)` for an
      `f: suspend () -> Int` and a `g: () -> Int`, or `f(if (c) ::g else ::h)`.

The old checker refuses these as well, so they don't stop working:

- The lambdas above whose listed parameter becomes the receiver. Of the 2,581 calls in
  the comparison that kotlinc accepts and that don't use an input, the engine refuses 4
  for that reason.
- The 141 calls in it that read an `Int` where a `Long` arrives.

## Still wrong with the old checker's part

Programs where kotlinc disagrees with this compiler, with and without the new
inference for branches. They come from random trees and from small programs
written against the rules.

| Program | kotlinc | Here | What it needs |
| --- | --- | --- | --- |
| `run { try { when { d -> 1 } } finally { } }` | accepts it | refused, the `when` isn't exhaustive | The step for lambdas: a lambda whose last statement has no value returns `Unit` |
| `box.change { box.value }` and `box.change { id(it) }` for a `Box<*>` or a `Box<in String>` and a `change(f: (T) -> T)`, and `out.map { out.put(it) }` for a `val out: Box<out Number>` | accepts them | refused | The step for the errors: these places are checked with the checker's own types, in which only a `Nothing` or a `String` fits |
| `run { if (c) 1u else 300 }` | refuses it | accepted | The step for lambdas: the last expression of a lambda is joined with the call |
| `if (c) 1u * 2u else l` for a `ULong`, also `l ?: (1u + 2u)` | throws a `ClassCastException` | gives a number | The same. Decide then whether to follow kotlinc |
| `g(if (c) 1u + 2u else 3u)` for a `g(ULong)` | throws a `ClassCastException` | refused | The same |
| `if (c) l else (if (d) s else (if (e) 1u else 300))` for a `Long` and a `String` | refuses it | accepted | K2's rule for an intersection that isn't below the upper bound, `specialResultForIntersectionType`. Not certain yet |
| `{ if (c) { (if (d) { f() }) } }` as a `() -> Unit` | wants an `else` | accepted | The step for lambdas: a branch in parentheses is used as a value |
| `{ (if (c) 1u else 1) ?: s }` as a `() -> Unit`, for a `String` | refuses it | accepted | The step for lambdas: the left side of a last `?:` is joined with the right one |
| `() -> Any` as `{ if (c) { if (d) 1 else 2u } else { if (d) 3 } }`, also `{ if (c) 1u else if (d) 300 }` | gives a value or a `Unit` | refused, some while the code is generated | The step for lambdas: a branch without a value gives a `Unit` |
| `Callable<Any> { if (c) { if (d) 1u else 300 } }` | refuses it | accepted | The step for lambdas: the type argument that is written doesn't reach the lambda as an expected type |
| `listOf(h["a"], text())` for that `get`, also with `-h` or `h..1` as the argument | accepts it | refused, no type for `T` | Nothing here: an index or a prefix operator that is itself an argument is typed before the call. In a branch of the argument it isn't |
| `val x: String = if (c) h["a"] else text()` and `h["a"] ?: missing()`, also with `h.get("a")` | reports a `String?` for the `String`, and no type for `T` beside the unresolved `missing` | refused too, but reports no type for `T` in the first and only `missing` in the second | The step that removes the older rules: they report what the engine refuses |
| `if (c) h[0] else listOf(1)` or `if (c) !h else listOf(1)` for an `Any?`, with a `get` and a `not` that give a `List<T>` | accepts it | refused, `h.get(0)` isn't | The step for lambdas: branches for an `Any` are typed by the older rules |
| `if (c) h[{ 1 }] else long()` or `h / { 1 }`, for a `T` that the lambda gives | gives a `Long` | an `Any` with an `Int` | The step for lambdas |
| `fun f(): Nothing = error(null)` | refuses it | accepted | The step for overloads: `null` for an `Any`, in a call that isn't generic |
| `lab { if (c) return@lab id(1); 2L }` for a `lab(f: () -> T)` | gives a `Long` | an `Int` in an `Any` | The step for lambdas: a call given to a `return@label` before the end is typed alone |
| `same({ x: String -> println(x) }, { s })` for a `same(f: (T) -> Unit, g: () -> T)`, where `s` is a `String?` and the call also has a type from Java | refuses it | accepted, fails when it runs | The step that reports the inference's errors. Until then only types that never fit are reported, as for `{ "a" }`, not a function, another number or a null beside a type from Java |
| `over(1, { x: Int -> println(x) }, { "a" })` with a second `over` for a String, or `same({ x: Int -> println(x) }, { "a" })` in the lambda of a `buildList` without type arguments | refuses them | accepted, fails when it runs | The step that reports the inference's errors: the older rules finish these calls alone |
| `same({ x: MutableList<Any> -> x.add("") }, { mutableListOf<Int>(1) })`, also with an `in` instead of an invariant type argument | refuses it | accepted | The step that reports the inference's errors. Some calls are typed before the type that is expected of them is known: those in `return@label f()`, `run { return@run f() }` and `f()!!` and those with a lambda without types. So the type arguments of a call aren't certain |
| `same({ x: Byte? -> println(x) }, { 1 + 2 })`, also for a `Long`, a `Long?` or an unsigned number | refuses it | accepted, fails when it runs | The same step and for the same reason: an `Int` can still be a literal of another type |
| `same({ x: U -> println(x) }, { 1 })` for a `<U : A>` | refuses it | accepted | The step that reports the inference's errors: the older rules give the literal the type `U` |
| `id(name ?: same({ x: Int -> println(x) }, { "a" }))` for a `String?` | refuses it | accepted, fails when it runs | The step that reports the inference's errors: the call around the `?:` is finished by the older rules |
| `buildList { add(1); addAll(list + first()) }` for a `list: List<Int>` | accepts it | refused | The step for overloads: which `plus` takes a builder's variable is chosen by the older rules |
| `on(::a)` with an `on(KFunction<*>)` and an `on(Any?)` | calls the first | calls the second | The step for overloads: a reference that is no `KFunction` yet is given to the choice as a function |
| `id(En::compareTo)` for an enum `En` | accepts it | refused, ambiguous | Nothing here: the checker has no type for what these name |
| `sup(id(::ten))` for a `sup(Supplier<T>)` | converts the function | refused, a type mismatch | The step for overloads: only a value is converted to a fun interface |
| `val t: (Int) -> String = conv(1) { _ -> ::text }` for a function `text(x: Int, p: String = "a")` | refuses it, as only an argument is adapted | accepted | The step that reports the inference's errors |
| `val y: Unit = make(x::ext)` for a `make(f: () -> R): R` and a generic extension `ext` | refuses it | accepted | The step that reports the inference's errors |
| `Comparator.comparing(P::n, Comparator.naturalOrder())` for an `n: String?`, `stream().sorted(Comparator.naturalOrder())` for a `List<Int?>`, and `stream().map(P::n).collect(Collectors.toList())` for a `List<String>` | refuses them | accepted, the first two fail when they run | The step that reports the inference's errors: a null in a call with types from Java isn't certain to be wrong before |
| `k(1, ::va)` for a `k(x: T, f: KFunction1<T, R>)` and a `va(vararg x: Int)`, `id<(Int) -> Int>(::withDefault)`, and `val f: (Int) -> List<Int> = id(::generic)` for a generic function with a default value | refuses them, as only a function type of the parameter itself adapts | accepted | The same step |
| `two(3, 4, ::v)` for a `two(a: A, b: B, f: (A, B) -> D)` and a `v(vararg x: Int, k: Int = 7)` | passes the 4 to `k` | passes both to `x` | The same step: the inference knows it, but the older rules make the call |
| `rr("a") { if (c) 1 else 2 }` for overloads with an `Int` and a `Long` result and `@OverloadResolutionByLambdaReturnType`, also with `{ id(1) }` or `{ 1 + 1 }` | refuses it, ambiguous | takes the first | The step in which the inference chooses overloads |
| `ov(text::length)` for an `ov(() -> Int)` and an `ov(() -> String)`, `oa(::withDefault)`, and a property whose setter is private in another file | chooses by the type | refused, ambiguous | The same step |
| `collect(Collectors.toCollection(::ArrayDeque))` for a `List<Int>` where an `ArrayDeque<String>` is expected | accepts it | refused | The step that reports the inference's errors |
| `feed(box) { x: Any -> … }` for a `Box<in Number>`, and `show(b.f, b.v)` for a `b: S<out Box<out Number>>` | refuses them | accepted, and they're safe | The step that reports the inference's errors |
| `pipe({ s.v }, s::take)` for an `s: S<*>` with a `val v: T` and a `fun take(x: T)` | accepts it | refused | The step for the errors: the reference is checked with the checker's own types |
| `f.convert(f.value)` for an `f: Field<*>` with a `val convert: (T) -> T` | accepts it | refused | The step that removes the older rules: calls without type parameters of their own don't go through the inference |
| `give(s.box, run { s::v })` for an `s: S<*>` | accepts it | refused, `run { s.v }` and `give(s.box, s::v)` work | The step in which the inference chooses overloads: the reference is checked before the call around it is read |
| `show(n.s.f, n.s.v)` for an `n: N<*>` with a `val s: S<T>` | accepts it | refused | The step that removes the older rules |
| `s.ml.addAll(s.l)` for an `s: S<*>` with a `val ml: MutableList<T>` and a `val l: List<T>`, outside a lambda that takes `s.ml` | accepts it | refused | Nothing here: both are read from one value, and a member that isn't generic is checked against the declared type |
| `Outer(1).Alias(3)` for a `typealias Alias = Outer<Int>.Inner<String>` of an `inner class Inner<S>(val s: S)` | refuses it | accepted, and gives an `Inner<Int>` | Nothing here: the type arguments of an alias aren't used for an inner class |
| `run { s = b }; put(s.box, s.v)` in one call or lambda with other reads of the `var s` | refuses it, as a lambda assigns `s` | accepted, and it's safe | Nothing here: the assignment is outside the call that reads both |
| `for (i in 0..1) { later(s.box) { x -> give(x) { s.v } }; s = b }` for a `later` that keeps the lambda | accepts it, though it can fail when it runs | refused | Nothing here: the lambda can run after the assignment |
| `give(f) { { it + 1 } }` for an `f: Box<in (Int) -> Int>` | refuses it | accepted, and it's safe | Nothing here: the inner lambda is told the type that the projection takes |
| `twice { s = next(); pair(s.box, s.v) }` for a `var s: S<*>`, a `twice(f: () -> Box<U>)` and a `pair` that gives the `Box<U>` | accepts it | refused | Nothing here: a call that assigns the variable anywhere shares nothing that is read from it |
| `give(s.box, s::v)` for an `s: S<*>` with a `var v: T` | refuses it, a `val v` works | accepted, and it's safe | Nothing here: the reference is only used to read |
| `with(s) { give(box, this::v) }` for an `s: S<*>` with a `val v: T` and a `val box: Box<T>` | refuses it | accepted, and it's safe | Nothing here: both are read from one value |
| `swap(it, if (c) it else it)` in a lambda that takes a `Box<*>` | refuses it | accepted, and it's safe | Nothing here: both branches have one captured type |
| `feed(null as AtomicReference<out String?>) { it }` for a lambda that gives a `String` | throws for the null | gives it | The step that removes the older rules: a value of Java's `T` isn't checked at the end of a lambda |
| `with("s") { with(file) { ::length } }` | names the method of `File` | names the property of the String | Nothing here: a property of an outer receiver comes before a method of an inner one |
| `StringBuilder::length` | a `KProperty1` | a `KMutableProperty1` | Nothing here, code generation: `setLength` counts as its setter |
| `if (c) id(::a) else if (d) { x -> "$x" } else { x -> "$x" }` | accepts it | refused | The step for lambdas: the inner `if` isn't told the function type of the first branch. A `when` works |
| `b?.f(3, 4)` for an `f: F` with `F : Make, F : One`, where only `One` has an `invoke` of two arguments | accepts it | refused | Nothing here: a called value has the `invoke` of all its bounds, not only of the first |
| `take(ArrayList(nn))` for a `take(List<String>)` and an `nn: List<String?>` | accepts it | refused | The step for overloads: the argument's type argument is a platform type |
| `p?.first?.javaClass` for a `Pair<Long, Byte>?` | gives `long` | gives `java.lang.Long` | Nothing here, code generation: the value of the inner `?.` stays a primitive in a chain |
| `ArrayList(listOf(l, 1))` for a `Long?` where a `List<Long>` is expected, and for a `List<String>` `if (c) ArrayList(listOf("a")) else ArrayList(nn)`, `ArrayList(listOf("a".takeIf { c }))` and `id(Vector(Vector(nn)))` | refuses them | accepted | The type of such a call is lost where Java's type arguments can be null or not |
| `ArrayList(listOf(1, null))` where a `List<Any>` is expected, and `ArrayList(if (c) ArrayList(nn) else nn)` for a `List<String>` | accepts them, but not `ArrayList(listOf(1.0, null))` or `ArrayList(if (c) nn else nn)` | refused | The same |
| `interface A : List<@Composable () -> String>` | refuses the annotation | accepted | Nothing here, a check of annotation targets |
| `val r: List<String> = xs.flatMap { buildList { add(System.getProperty(k)) } }` | throws for a null | adds the null | The step for overloads: the lambda is checked before `flatMap` is chosen |
| `val r = n ?: run { buildList { add(1) } }` for an `n: List<String>?`, and `run { last { add("a"); println(last().length) }!! }` for a `fun <E> last(f: MutableList<E>.() -> Unit): E` where a `String` is expected | refuses them | accepted | The step that reports the inference's errors: it finds them, and the older rules, which check the call again, don't |
| `mk { give(b) { mat() }; yield(1) }` for a `b: Box<out Number>`, a `give(b: Box<T>, f: () -> T)` and a builder with `yield(x: T)` and `mat(): T`, and `m.replaceAll { mk { yield(it) } }` for an `m: MutableList<*>` | refuses them | accepted, the first one is unsafe | The step that reports the inference's errors: the variable is solved after the lambda is checked |
| `buildList { add("a"); give(b, this::first) }` for a `b: Box<*>` and a `give(b: Box<T>, f: () -> T)` | refuses it, also with `it::first` or `first()::length` | accepted, fails when the value is read | The step that reports the inference's errors: the older rules take the reference |
| `b.op { 3 }` for a `b: Box<in Int>` and an `op(o: Op<T>)` with a functional interface `Op<T>` that takes and gives a `T`, and `m.replaceAll { 3 }` for an `m: MutableList<in Int>` | accepts them | refused | The step that removes the older rules: the lambda has to have the types of the inference |
| `buildList { add("a"); println(listOf("b") + first()) }`, and `buildList { add(listOf("a")); println(asSequence().flatten()) }` | accepts them | refused: code generation failed, and an ambiguous call | The step for overloads: which `plus` or `flatten` takes a builder's variable is chosen by the older rules |
| `buildList { add("a"); forEach { println(it) }; add(1) }` | accepts it | refused, the lambda makes the elements Strings | The step for overloads: only a lambda whose result chooses the function, as that of `flatMap`, fixes the variable for its parameter in K2. The older rules do it for each |
| `buildList { add("n"); b.lists { l -> buildList { addAll(l) } } }` for a `b: Box<out Number>` and a `lists(f: (List<T>) -> List<T>)` of `Box`, and `with(anys) { with(strings) { addAll(listOf(3)) } }` | adds to the outer list, as the inner one takes `Nothing` or Strings | refused. The first one was accepted before and added to the inner list | The step for overloads: a receiver none of whose overloads fits has to give way to the next one |
| `buildList { addAll(listOf(2)); add(3L) }` | the 2 is a `Long` | the 2 is an `Int` | The step for overloads: `addAll` is chosen first |
| `buildList { add(some(false) ?: run { "a" }) }` for a `fun <T> some(b: Boolean): T?` | accepts it | refused, no type for `T` | The same step |
| `buildMap { put("a", 1); entries.map { (k, v) -> k } }` | refuses it, as the type of the pair isn't known yet | accepted, with the right types | Nothing here |

## Tests

`blood test` runs the package's tests. Types and expressions are written as
text, so `(if 1 2L)` stands for `if (c) 1 else 2L`. The expected types come
from kotlinc 2.5.0: assign the expression to a variable, use that where
another type is needed and read the type in the error.
