// A `T?` that is null or an A may be null, and a `T` is no more than what A and B share.
// CASE: it may be null
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver of type
interface S
class A(val a: Int) : S
fun <T : S> f(x: T?): Int = when (x) { null, is A -> x.a; else -> 1 }
fun main() { println(f(A(1))) }
// CASE: it may be null after an or
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver of type
interface S
class A(val a: Int) : S
fun <T : S> f(x: T?): Int = if (x == null || x is A) x.a else 1
fun main() { println(f(A(1))) }
// CASE: another class on one way
// REJECT: unresolved reference: a
interface S
class A(val a: Int) : S
class B(val a: Int) : S
fun <T : S?> f(x: T): Int = if (x is B || x is A) x.a else 1
fun main() { println(f(A(1))) }
