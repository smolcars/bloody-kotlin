# Type inference

[compiler/infer](../compiler/infer) solves types the way JetBrains' K2 does.
It is a trial on literals and branches. The compiler doesn't use it yet: the
old code in [compiler/check](../compiler/check) still decides every type.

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
| [openlambdas](../compiler/infer/openlambdas.blood) | `PostponedArgumentInputTypesResolver.kt`, `CheckLambdaAgainstTypeVariableContradiction` in `ResolutionStages.kt` |
| [interfaces](../compiler/infer/interfaces.blood) | `FirSamResolver.kt`, `ArgumentCheckingProcessor.kt`, `CheckArguments.kt` |
| [references](../compiler/infer/references.blood) | `CheckCallableReferenceExpectedType.kt`, `CallableReferenceAdaptation.kt`, `FirCallResolver.kt` |
| [overloads](../compiler/infer/overloads.blood) | `ConeOverloadConflictResolver.kt`, `FlatSignature.kt` |
| [byresult](../compiler/infer/byresult.blood) | `FirOverloadByLambdaReturnTypeResolver.kt` |
| [emptiness](../compiler/infer/emptiness.blood) | `EmptyIntersectionTypeChecker.kt`, `CheckIncompatibleTypeVariableUpperBounds` in `ResolutionStages.kt` |

## Boundary with the old checker

The old checker walks the code. For a branching expression it asks
`Types.operand_mode` what to pass down, checks each operand once and gives
the results to `Solver.call`. An operand is either a finished type or a call
that is still open. When the outermost call is done, `declared_type_of` and
`operands` give the final type of every part.

| Needed from the old checker | How |
| --- | --- |
| Supertypes, variance and bounds | Declared before anything is inferred, as `Types.next_missing` asks for them. Inference never calls the checker back. |
| Types | Converted on the way in and out. The old checker's own handle is kept beside each ID, so a type that didn't change comes back as the same one. |
| Lambdas | A lambda that is an argument goes to `Solver.invoke` or `Solver.choose`. Anywhere else it goes to `Solver.lambda_alone`, which gives the call that solves it. In a branch it is then passed on as an operand, and `Solver.uses_unlisted` has to be called before if its body uses `it`, `this` or a context parameter. The same goes for a lambda whose body decides, before `Solver.decide`. What a lambda inside that body uses can be told later, before the body of the inner one is handed over. The body isn't checked again. Before checking a body, `Solver.receivers` says which of its parameters are `this`. If `Solver.choose` finds several functions, `Solver.contest` can ask for the body first, and `Solver.decide` chooses by its values. |
| Callable references | It lists everything that the name can mean, inner scopes first, as `Target`s, and gives them to `Solver.reference`. That is an operand like a lambda. Where no call takes it, `Solver.reference_alone` solves it. |
| Smart casts, `when` that isn't exhaustive, `if` without `else` | The old checker decides them, as K2 does outside its solver. |

The hard part is an operand that is itself a generic call, such as
`if (c) listOf() else x`. The old checker keeps such a call half solved in
its own system and finishes it later. Its variables and constraints would
have to be copied in and the solutions copied back. A lambda inside it can't
be: it is checked while the call is being solved. Until calls move over, such
an operand is solved by the old checker first and joined with the finished
type it gets.

## Left out for now

Lambdas whose parameters only the body determines, as in `buildList { add(1) }`.
They are refused. Also `@NoInfer`, raw and dynamic types,
solving a variable by a bound that names it (`T : Comparable<T>`) and warnings
about empty intersections. Comments marked `shortcut:` name the places in the
code.

## Compared with the old checker and kotlinc

The test runner can stand in for the compiler. With `INFER_COMPARE` set to an
existing file it solves every branching expression again from the types of its
leaves, in [bench/inference](../compiler/bench/inference), and writes both
answers there. In the compiler itself that call is empty. kotlinc's answers
come from a plugin that prints the type of every expression.

The sources are 100 generated programs, the 198 small programs with branches,
68 of the 69 known differences in `tests/generated/known.tsv` and the 7,351
JetBrains box and diagnostics cases with branches or literals. The counts are
for outermost expressions, and types only where kotlinc accepts the code.

When every leaf has a finished type of its own:

| | Accepted by kotlinc: new / old accept | Refused by kotlinc: new / old refuse | Types: new / old right |
| --- | --- | --- | --- |
| literals | - | - | 5,250 / 5,237 of 5,273 |
| `if` | 3,484 / 3,484 of 3,484 | 1,650 / 1,651 of 1,656 | 3,450 / 3,205 of 3,455 |
| `when` | 1,588 / 1,588 of 1,588 | 695 / 708 of 711 | 1,566 / 1,496 of 1,568 |
| `try` | 837 / 837 of 837 | 613 / 614 of 616 | 826 / 717 of 826 |
| `?:` | 2,247 / 2,247 of 2,248 | 1,482 / 1,474 of 1,482 | 2,003 / 1,750 of 2,009 |
| `!!` | 2,681 / 2,681 of 2,681 | 660 / 657 of 660 | 2,645 / 1,806 of 2,665 |

With a generic call, a lambda, a collection literal or an error in a leaf, or
as a generic call's argument:

| | Accepted by kotlinc: new / old accept | Refused by kotlinc: new / old refuse | Types: new / old right |
| --- | --- | --- | --- |
| literals | - | - | 549 / 549 of 707 |
| `if` | 962 / 975 of 978 | 18 / 29 of 32 | 853 / 839 of 978 |
| `when` | 287 / 287 of 288 | 11 / 23 of 23 | 257 / 249 of 288 |
| `try` | 207 / 208 of 208 | 12 / 16 of 16 | 189 / 167 of 208 |
| `?:` | 585 / 598 of 598 | 10 / 23 of 23 | 511 / 487 of 598 |
| `!!` | 979 / 995 of 995 | 9 / 12 of 12 | 974 / 966 of 995 |

Every case in the first table that only the old checker gets right was read:

- **Refused code.** None is about the type of a branch. The old checker
  refuses a `when` condition, a missing `else`, another `return` or the call
  around the expression, and it goes on doing so.
- **`*(args ?: null)`** for a Java vararg is accepted by the caller.
- **Types.** The old checker hands over the wrong type of `p` in `p ?: p`,
  whose right side only runs when `p` is null (3). It says a lambda's result
  has an expected type where the call still infers it (4). In the other 4 the
  declared type is invalid or kotlinc reads `x += null!!` as an operator first.

The old checker accepts 21 generated expressions that mix signed and unsigned
literals, such as `if (c) 1 else 300u`. kotlinc and the new engine refuse them.
For `val x: String = null!!` and others the old checker gives `Nothing`, or
another type than the expected one that kotlinc keeps.

All 68 known differences have a generic call. In 3 of them only the new engine
gets every branch right, in 24 both do and the bug is in the call, and 41 stay
wrong until calls, overloads and lambdas are solved in the same system.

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

## Tests

`blood test` runs the package's tests. Types and expressions are written as
text, so `(if 1 2L)` stands for `if (c) 1 else 2L`. The expected types come
from kotlinc 2.5.0: assign the expression to a variable, use that where
another type is needed and read the type in the error.
