# Type inference

[compiler/infer](../compiler/infer) solves types the way JetBrains' K2 does.
It is a trial on literals and branches. The compiler doesn't use it yet: the
old code in [compiler/check](../compiler/check) still decides every type.

## Design

- **One call form.** `if`, `when`, `try`, `?:` and `!!` are calls of three
  made-up functions, such as `fun <K> select(vararg branches: K): K`. They
  have no rules of their own beyond what K2 gives these functions.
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
| [approximate](../compiler/infer/approximate.blood) | `AbstractTypeApproximator.kt` |
| [constrain](../compiler/infer/constrain.blood) | `TypeCheckerStateForConstraintSystem.kt` |
| [system](../compiler/infer/system.blood) | `ConstraintInjector.kt`, `ConstraintIncorporator.kt`, `MutableConstraintStorage.kt` |
| [trials](../compiler/infer/trials.blood), [forks](../compiler/infer/forks.blood) | `NewConstraintSystemImpl.kt` |
| [readiness](../compiler/infer/readiness.blood) | `VariableReadinessCalculator.kt` |
| [results](../compiler/infer/results.blood) | `ResultTypeResolver.kt` |
| [completion](../compiler/infer/completion.blood) | `ConstraintSystemCompleter.kt`, `CompletionModeCalculator.kt` |
| [modes](../compiler/infer/modes.blood) | `ResolutionMode.kt`, `FirControlFlowStatementsResolveTransformer.kt` |
| [calls](../compiler/infer/calls.blood) | `FirSyntheticCallGenerator.kt`, `FirCallCompleter.kt`, `FirCallCompletionResultsWriterTransformer.kt` |

## Boundary with the old checker

The old checker walks the code. For a branching expression it asks
`Types.operand_mode` what to pass down, checks each operand once and gives
the results to `Solver.call`. An operand is either a finished type or a call
that is still open. When the outermost call is done, `type_of` and `operands`
give the final type of every part.

| Needed from the old checker | How |
| --- | --- |
| Supertypes, variance and bounds | A `Classes` layer. Each class is read once, when it is first needed. |
| Types | Converted on the way in and out. The old checker's own handle is kept beside each ID, so a type that didn't change comes back as the same one. |
| Smart casts, `when` that isn't exhaustive, `if` without `else` | The old checker decides them, as K2 does outside its solver. |

The hard part is an operand that is itself a generic call, such as
`if (c) listOf() else x`. The old checker keeps such a call half solved in
its own system and finishes it later. Its variables and constraints would
have to be copied in and the solutions copied back. A lambda inside it can't
be: it is checked while the call is being solved. The side-by-side comparison
will count how often that happens before anything is switched.

## Left out for now

Lambdas, overloads, `@NoInfer`, raw and dynamic types, type arguments written
in the code, solving a variable by a bound that names it (`T : Comparable<T>`)
and warnings about empty intersections. Comments marked `shortcut:` name the
places in the code.

## Known differences from K2

Found in review. Each needs types that only real code can give, so they are
checked when the engine runs beside the old one.

- A projection in a platform type that is an intersection isn't captured, nor
  is one inside a type that is already captured.
- `if (c) a else b` with `a: Source<S<out Int>>`, where `S<E>` is a
  `Sink<Cell<E>?>` and `b` a `Source<Sink<Any?>>`, gets K2's type but not
  its error about a captured type.
- When two variables are solved at once, a captured type whose class bounds
  one parameter by another can keep one of them in its bounds.

## Tests

`blood test` runs the package's tests. Types and expressions are written as
text, so `(if 1 2L)` stands for `if (c) 1 else 2L`. The expected types come
from kotlinc 2.5.0: assign the expression to a variable, use that where
another type is needed and read the type in the error.
