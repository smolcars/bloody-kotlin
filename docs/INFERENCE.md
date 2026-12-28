# Type inference

[compiler/infer](../compiler/infer) solves types the way JetBrains' K2 does.
The compiler uses it for literals and branches whose parts have finished
types. The old code in [compiler/check](../compiler/check) decides the rest.

## Design

- **One call form.** `if`, `when`, `try`, `?:` and `!!` are calls of three
  made-up functions, such as `fun <K> select(vararg branches: K): K`. They
  have no rules of their own beyond what K2 gives these functions.
  One is that the branches say the type if a type variable got one that has no
  values, such as `Int & String`.
- **Generic calls.** `Solver.invoke` solves a call of a declared function in the
  same system. `Solver.choose` picks one of several functions first: it tries
  each in a trial and compares those that fit. Only the tests use both so far.
- **Lambdas.** Solving a call stops at a lambda once its parameter types are
  known. `Solver.next_body` names it, the caller checks its body and gives the
  values it can return to `Solver.answer`, and solving goes on. The calls in the
  body share the system but not the errors of the call around them. A lambda
  passed for a type variable, as in `id { 1 }`, waits until the constraints or
  the other lambdas of the variable say what function type it has, or until it
  has to say that itself. Only the tests use this so far.
- **Builders.** In `buildList { add(1) }` only the lambda's body says what its own
  parameters are, which K2 calls PCLA. If nothing else is left to solve, the bodies of
  all such lambdas of a call are checked one after the other, with unsolved variables in
  their types. A call in one of them that has to do with such a variable is solved
  together with the call of the builder, and so is every call there with a lambda or a
  callable reference. A lambda is a builder only if a variable is *in* the type of a
  parameter, as in `MutableList<T>`. One whose parameter is a `T` waits for the others,
  unless it is in the body of a builder itself.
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
`rt.Go` heap.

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
| [builders](../compiler/infer/builders.blood) | `FirPCLAInferenceSession.kt`, `tryToCompleteWithPCLA` in `ConstraintSystemCompleter.kt`, `approximateLambdaInputType` in `FirCallCompleter.kt` |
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

A tree stays with the old checker when a leaf isn't finished: a generic call, a
lambda, a callable reference or a collection literal. It also does if a class in it has
a supertype that the inference has no word for, such as a raw one, and if `s` is a value to
the right of `s ?:`, where K2 knows that it is `null`. So does an argument that
a call still infers its type variables from or chooses an overload by, the
end of a lambda that gives such a variable its type, the
right operand of an operator that can be overloaded and the left one of `in`. If every
leaf of such a tree is a number, the inference still says which one it is. The old checker keeps such a call
half solved in its own system. Its variables and constraints would have to be
copied in and the solutions copied back, and a lambda is checked while its call
is being solved.

These trees keep the old rules alive, such as `ownLits` and `unhintLits` in
`literals.blood`. `tests/cases/literals_beside_a_generic_call.kt` fails without
them. They can go when calls and lambdas move over.

## Left out for now

`@NoInfer`, raw and dynamic types, builders whose own result decides which function
is called, the rules for delegated properties in a builder,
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

**`tests/generated/known.tsv`**, 70 programs. They were 69 when the engine was first compared
with them. Of the 68 that could be, 41 stayed wrong until calls are solved in the same
system. The switch for branches changed the list a little since. Reduced to the smallest
statements that are still wrong, with the functions of `tests/generated/Prelude.kt`:

| Step | Program | kotlinc | Here |
| --- | --- | --- | --- |
| 1 | `larger(1, 1u)` | an `Int`, and a `ClassCastException` | refused |
| 1 | `longs.getOrNull(9) ?: log(null)` | `log<Nothing?>` | `log<Any?>` |
| 2 | `a(idn(-3) ?: 0)`, also `n(..)`, `Index()[..]` and `Index() + (..)` | a `Long` | an `Int` |
| 2 | `d(idn(1) ?: 2)` for a `d(Long)` and a `d(String)` | a `Long` | refused |
| 2 | `c(log2(0, 1u))` for an `Int`, a `Long` or an `Any` | an `Any` | refused |
| 2 | `h(longN ?: larger(1, -3))` for an `Any` | an `Int` | a `Long` |
| 2 | `longs += id(-3)` for a `MutableList<Long>` | adds a `Long` | ambiguous |
| 4 | `a(both(1, 0) { x, _ -> x })` | a `Long` | an `Int` |
| 4 | `g(longN ?: later { -3 })` for an `Any` | an `Int` | a `Long` |
| 4 | `longs.getOrElse(9) { id(1) }` | a `Long` | an `Int` in a `List<Long>` |
| 4 | `long == (intN ?: run { 3 })` | compares | refused |
| 4 | `runCatching { if (yes) 1u else 0 }.getOrDefault(2)` | refuses it | accepted |
| 6 | `buildList { add(1); add(long) }` | two `Long`s | an `Int` and a `Long` |

In a few of them kotlinc's program throws a `ClassCastException`, as in
`val x = larger(1, 1u)`. Decide in the step whether to follow it.

**"Still wrong with the old checker's part"** below has the causes from the random trees and
what was found since. Its last column names the step.

**From programs written without knowing the compiler.** Both this compiler and the one before
the new inference refuse them, and kotlinc accepts them.

| Step | Program |
| --- | --- |
| 1 | `e.wrap(t)` for a `fun <T, S : T?> Expr<in S>.wrap(v: T)`, an `e: Expr<Id<T>>` and a `T` of the caller. With `Int` for it, it works |
| 1 | `c.with(other)` in a `fun Over<*>.f(c: C)`, for an `interface Over<T> { val other: T; fun C.with(t: T): C }`. The `T` of one implicit receiver is the same type each time it is used |
| 2 | `put(Col<Int>(), 5)` for a `<T> put(Col<T>, T)` and a `<T, E : Ex<T>> put(Col<T>, E)`: the bound has to rule the second one out |
| 2 | `r.tag(t.kotlin)` for a `t: Class<out T>`, a `<T : Any> tag(KClass<T>)` and a `<T> tag(Class<out T>)`. With only the first one it works |
| 3 | `Color::red` alone, for a `red(int)` and a `red(long)` of Java: the narrowest one |
| 3 | `z.thenComparing(Ep::b)`, which could also take a `Comparator` |
| 4 | `a.then(cmp(names(), { it.a }))`: the lambda's `it` comes from what `then` takes |
| 5 | `w { s -> if (s.isEmpty()) 0 else 300 }` for a `(String) -> Long` and a `(String) -> U`, with `@OverloadResolutionByLambdaReturnType`. `w { 0 }` works |

[known_tests.blood](../compiler/infer/known_tests.blood) has those that the engine can answer
alone.

Three that looked like inference are lookups in `compiler/check`, so no step solves them:

- `go(n)` in a `fun <V> V.a(n: Int) = if (this is String) go(n) else this`, for a
  `fun String.go(n: Int)`. `this.go(n)` works.
- `f(a.toString())` in a `class A<T : Any> { fun f(a: T) }` whose companion object has an
  `f(String)`: the search has to go on to the companion.
- `with(item) { session.onClick() }` for a `val onClick: Session.() -> Unit` of a class from a
  library. `item.onClick(session)` works.

Step 6 has to do this for builders, whose bodies have types with unsolved variables:

- Ask `Solver.is_builder` before a body, and `Solver.receiver_type` before the lookup of a
  member or an extension. It has to say what a variable is by then, or the code is wrong.
- Pass a value whose type is open with `Solver.pass_to` where a type is expected.
- Look at the types in the body, and whether they fit what was expected, when the builder's
  call is done: `Solver.replaced` says what they became. The checker's own builder inference
  (`stubInference` in `compiler/check`) can go then.

## Has to work before calls are connected

These valid programs are refused. The old checker accepts those marked "main".

- [ ] main: `return@f first(empty())`, `return@f id(first(empty()))` and
      `return@f (u ?: first(empty()))` for a `Unit?`, beside a `return@f` without a value
      in a lambda that decides between a `() -> Int` and a `() -> Unit?`. kotlinc refuses
      `return@f (null ?: first(empty()))`, which the old checker accepts. Which of them
      kotlinc takes depends on the order in which it solves the variables.
- [ ] The same with `if (c) first(empty()) else first(empty())`, which the old checker
      doesn't compile either.
- [ ] Lambdas whose parameters only the body determines, as in `buildList { add(1) }`.
- [ ] Raw and dynamic types and `@NoInfer`, see "Left out for now".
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
| `run { if (c) 1u else 300 }` | refuses it | accepted | The step for lambdas: the last expression of a lambda is joined with the call |
| `if (c) 1u + 2u else 1`, also `1u.plus(2u)` and `1u shl 2` | refuses it | accepted | The step for calls: an operator on unsigned literals keeps an open type |
| `if (c) 1u * 2u else l` for a `ULong`, also `l ?: (1u + 2u)` | throws a `ClassCastException` | gives a number | The same. Decide then whether to follow kotlinc |
| `g(if (c) 1u + 2u else 3u)` for a `g(ULong)` | throws a `ClassCastException` | refused | The same |
| `if (c) l else (if (d) s else (if (e) 1u else 300))` for a `Long` and a `String` | refuses it | accepted | K2's rule for an intersection that isn't below the upper bound, `specialResultForIntersectionType`. Not certain yet |
| `{ if (c) { (if (d) { f() }) } }` as a `() -> Unit` | wants an `else` | accepted | The step for lambdas: a branch in parentheses is used as a value |
| `{ (if (c) 1u else 1) ?: s }` as a `() -> Unit`, for a `String` | refuses it | accepted | The step for lambdas: the left side of a last `?:` is joined with the right one |
| `pick(1!!)` for a `pick(Long?)` and a `pick(String?)`, also `maxOf(l, 1!!)` | takes a `Long` | refused, no candidate takes an `Int` | The step for overloads: an argument stays an open literal until the function is chosen |
| `sum + (if (c) 1!! else l)` for a `plus(Long)` and a `plus(Double)` | takes the `Long` | refused | The same |
| `i * (try { l!! } catch (e: Exception) { 1!! })` for a `Long?` | gives a `Long` | refused | The step for calls: the operand is inferred with the operator |
| `val v = id((if (c) null else 1!!) ?: l)` for a `Long` | gives a `Long` | gives an `Int` | The step for calls. With an `Any?` expected it is an `Int`, and the place that types the argument doesn't know |
| `ul + (if (c) 1u!! else ul)` for a `ULong`, also `<`, `+=` and `1u!! ?: ul` | gives a `ULong` | refused | The step for calls: an unsigned literal before a `!!` stays open too |
| `(n ?: 1)!! in l downTo 0` for an `Int?` and a `Long`, also `i in l downTo 0` | refuses it | accepted | The step for calls: the `contains` of any `Iterable` takes only its elements |
| `a ?: ((if (c) l else -(-2147483648)) ?: emptyList())` where the branches of `a` are lists of two types | refuses it | accepted. The old checker refused it for another reason, as its literal was an `Int` | The step for calls: `emptyList` is inferred with both `?:` |
| `i < (id(4) ?: -(-2147483648))!!`, a generic call beside this literal before a `!!` | compares with a `Long` | refused. The old checker read the literal as the `Int` -2147483648 | The step for calls: the call is inferred with the literal |
| `() -> Any` as `{ if (c) { if (d) 1 else 2u } else { if (d) 3 } }`, also `{ if (c) 1u else if (d) 300 }` | gives a value or a `Unit` | refused | The step for lambdas: a branch without a value gives a `Unit` |
| `Callable<Any> { if (c) { if (d) 1u else 300 } }` | refuses it | accepted | The step for lambdas: the type argument that is written doesn't reach the lambda as an expected type |
| `fun <T> made(v: T): List<() -> String> = listOf(object : () -> String { override fun invoke() = "$v" }, { "b" })` | accepts it | refused, a type mismatch | The step for lambdas |
| `fun f(): Nothing = error(null)` | refuses it | accepted | The step for calls: `null` for an `Any`. May be fixed in the old checker before |
| `interface A : List<@Composable () -> String>` | refuses the annotation | accepted | Nothing here, a check of annotation targets |

## Tests

`blood test` runs the package's tests. Types and expressions are written as
text, so `(if 1 2L)` stands for `if (c) 1 else 2L`. The expected types come
from kotlinc 2.5.0: assign the expression to a variable, use that where
another type is needed and read the type in the error.
