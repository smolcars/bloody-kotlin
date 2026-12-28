// MESSAGES:
// A local variable is used where the code names it, and an operator's result where the operator is.
package p

@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
annotation class Fresh

@Fresh class New
class Box<T> { operator fun component1() = 1; operator fun inc(): Box<T> = this }

fun f(b: Box<New>) { val (x) = b }
fun g(c: Box<New>): Box<New> { var x = c; return x++ }
fun h(c: Box<New>) { var x = c; x++; ++x }
