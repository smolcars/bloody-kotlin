// A `when` without `else` needs all values that the branches of the `when` around it, or before it, left over.
// CASE: an entry in the else branch
// REJECT: 'when' expression must be exhaustive
enum class E { X, Y, Z }
fun f(x: E): Int = when (x) { E.X -> 0; else -> when (x) { E.Y -> 1 } }
fun main() { println(f(E.X)) }
// CASE: a subclass in the else branch
// REJECT: 'when' expression must be exhaustive
sealed interface S; class A : S; class B : S; object C : S
fun f(x: S): Int = when (x) { is A -> 0; else -> when (x) { is B -> 1 } }
fun main() { println(f(C)) }
// CASE: a branch for the one that is ruled out
// REJECT: 'when' expression must be exhaustive
sealed interface S; class A : S; class B : S; object C : S
fun f(x: S): Int = when (x) { is A -> 0; else -> when (x) { is A -> 1 } }
fun main() { println(f(C)) }
// CASE: a branch with a guard
// REJECT: 'when' expression must be exhaustive
enum class E { X, Y, Z }
fun f(x: E): Int = when (x) { E.X if x.name == "" -> 0; else -> when (x) { E.Y -> 1; E.Z -> 2 } }
fun main() { println(f(E.X)) }
// CASE: after a branch that returns
// REJECT: 'when' expression must be exhaustive
sealed interface S; class A : S; class B : S; object C : S
fun f(x: S): Int { when (x) { is A -> return 0; else -> {} }; return when (x) { is B -> 1 } }
fun main() { println(f(C)) }
// CASE: after two of three classes
// REJECT: 'when' expression must be exhaustive
sealed interface S; class A : S; class B : S; object C : S
fun f(x: S): Int { when (x) { is A, is B -> return 0; else -> {} }; return when (x) { is A -> 1 } }
fun main() { println(f(C)) }
// CASE: after a branch that goes on
// REJECT: 'when' expression must be exhaustive
sealed interface S; class A : S; class B : S; object C : S
fun f(x: S): Int { when (x) { is A -> return 0; is B -> println(1); else -> {} }; return when (x) { C -> 1 } }
fun main() { println(f(C)) }
// CASE: a variable that was assigned
// REJECT: 'when' expression must be exhaustive
enum class E { X, Y, Z }
fun f(start: E): Int { var x = start; when (x) { E.X -> return 0; else -> {} }; x = E.valueOf("X"); return when (x) { E.Y -> 1; E.Z -> 2 } }
fun main() { println(f(E.X)) }
// CASE: the branch of several entries
// REJECT: 'when' expression must be exhaustive
enum class E { X, Y, Z }
fun f(x: E): Int = when (x) { E.X, E.Y -> when (x) { E.X -> 1 }; else -> 2 }
fun main() { println(f(E.X)) }
// CASE: an entry of another enum with the same name
// REJECT: 'when' expression must be exhaustive
interface I
enum class E : I { X, Y }
enum class F : I { X, Y }
fun f(x: I): Int = when (x) { E.X -> 0; is F -> when (x) { F.Y -> 1 }; else -> 2 }
fun f2(x: I): Int { if (x == E.X) return 0; if (x is F) return when (x) { F.Y -> 1 }; return 2 }
fun f3(x: Any): Int { if (x == E.X) return 0; if (x is F) return when (x) { F.Y -> 1 }; return 2 }
fun main() {}
