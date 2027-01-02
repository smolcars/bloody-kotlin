# Measuring inference on complete calls

[Issue 1390](https://github.com/smolcars/bloody-kotlin/issues/1390) tracks
a hand port of Kotlin 2.5.0 inference. This is an experiment on top of
[call resolution](RESOLVE.md). The compiler continues to use its
[current inference](INFERENCE.md).

## What counts as an answer

For `id(1)`, an answer needs the type argument of `id` and the type of the
call. For `listOf(1).map { id(it) }`, it also needs the type of `it` and
the answer for the nested call. If the experiment cannot type the body,
the outer call is unknown. It cannot use the result of checking the same
body in the compiler to fill the gap.

The plan is to give `compiler/inference` plain values. They describe source
expressions, declarations, class hierarchies and the names in scope.
Each candidate starts with its own constraint system, seeded from argument
expressions and the enclosing inference session as in K2's
`CandidateFactory.kt` and `Candidate.kt`. A compatibility check can roll
back inside that system. A different candidate never inherits the trial.

During completion, a request for a lambda body includes the types known
for its parameters, receiver and context parameters. The body must be
evaluated in a separate environment from source facts. Nested calls use
the same protocol. The body supplies return expressions with their targets,
including labeled returns. A builder can keep variables open across those
calls. A missing fact at any step needs an explicit reason.

## Controls

Only the [optional log](RESOLVE.md#the-log-and-the-two-scores) may read
the answers. Keep its four existing files unchanged. Compare choices and
types separately, since two runs can pick the same declaration and infer
different type arguments. Record errors with source locations. Keep calls
without a comparable type separate from agreements.

The reference is `839b57832`. On Linux, all 425 resolution tests and 172
log tests passed there. With logging on and off, four compiling programs
and two programs with source errors had identical exit codes, messages and
class files. These are controls for the experiment. They say nothing yet
about how many calls the new package can solve.
