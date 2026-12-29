// What is null or an A may be null, and is no `T` if it is declared as a `T?`. A `T` is no more than what A and B share.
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
// CASE: a type parameter that may be null, and an A
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver of type
interface S
class A(val a: Int) : S
fun <T : S?> f(x: T): Int = when (x) { null, is A -> x.a; else -> 1 }
fun <T : S?> g(x: T): Int = if (x == null || x is A) x.a else 1
fun main() { println(f(A(1))) }
// CASE: null of another type than the parameter
// REJECT: type mismatch: inferred type is
interface I { fun i(): Int }
fun <T> r1(x: T?): T { if (x == null || x is I) { val y = x; return y }; return x }
fun <T> r2(x: T?): T { if (x is I?) { val y = x; return y }; return x!! }
fun <T : Any> r3(x: T?): T { if (x is I?) { val y = x; return y }; return x!! }
fun <T> r4(x: T): T & Any { if (x is I?) { val y = x; return y }; return x!! }
fun <T> r5(x: T): Any { if (x is I?) { val y = x; return y }; return x!! }
fun <T> r6(x: T?): T { if (x is I?) return x; return x!! }
fun <T> r7(x: T, l: List<T & Any>): List<T & Any> { if (x is I?) { val y = x; return l + y }; return l }
fun <T> r8(x: T): MutableList<T> { if (x is I?) { val l = mutableListOf(x); l.add(null); return l }; return mutableListOf() }
fun <T, U : T?> r9(x: U): T { if (x is I?) { val y = x; return y }; return x!! }
fun <U> opt(x: U): U? = x
fun <T> r10(x: T): T { if (x is I?) { val y = opt(x); return y }; return x }
fun main() {}
