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
// CASE: the value of a branch, which may be null
// REJECT: type mismatch: inferred type is
interface S { fun s(): Int = 1 }
class A : S
class B : S
interface I
interface J
fun <T> k1(x: T): T { val y = when (x) { is String, is Int, null -> x; else -> return x }; return y }
fun <T> k2(x: T): T { val y = when (x) { null, is String -> x; else -> return x }; return y }
fun <T> k3(x: T): T { val y = when (x) { null, is A, is B -> x; else -> return x }; return y }
fun <T> k5(x: T): T { val y = when (x) { null, is String, is Int -> { val z = x; z }; else -> return x }; return y }
fun <T> k10(x: T): T { if (x is I? && x is J?) { val z = if (x is A) x else x; return z }; return x }
fun <T> k11(x: T): T { val y = if (x is I? && x is J?) x else return x; return y }
fun <T> k12(x: T): T { val y = if (x == null || x is I && x is J) x else return x; return y }
fun <T> k17(x: T): T { val y = if (x == null || x is String || x is Int) x else return x; return y }
fun <T> k18(x: T): T { val y = if (x is String? || x is Int?) x else return x; return y }
fun main() {}
// CASE: null of another type parameter
// REJECT: type mismatch: inferred type is
interface I
class N(val n: Int) : I
inline fun <reified U : Any, T> bad(x: T): U {
    if (x == null || x is I && x is U) { val y = x; return y }
    throw IllegalStateException()
}
inline fun <reified U : Any, T> bad2(x: T): List<U> {
    if (x == null || x is I && x is U) { val y = x; return listOf(y) }
    throw IllegalStateException()
}
inline fun <reified U, T> bad3(x: T): U {
    if (x == null || x is I && x is U) { val y = x; return y }
    throw IllegalStateException()
}
inline fun <reified U : Any, T> bad4(x: T): U {
    if (x == null || x is U) { val y = x; return y }
    throw IllegalStateException()
}
inline fun <reified U : Any, T> bad5(x: T): U {
    if (x is U?) { val y = x; return y }
    throw IllegalStateException()
}
inline fun <reified U : Any, T> bad6(x: T): U {
    if (x is I?) { if (x is U?) { val y = x; return y } }
    throw IllegalStateException()
}
inline fun <reified U : Any, T> bad7(x: T): U {
    if (x is U?) { if (x is I?) { val y = x; return y } }
    throw IllegalStateException()
}
inline fun <reified U : Any, T> bad8(x: T): U {
    when (x) { null, is U -> { val y = x; return y } }
    throw IllegalStateException()
}
fun main() {}

// CASE: checked twice
// REJECT: type mismatch: inferred type is
interface I
class N(val n: Int) : I
class H<T>(val v: T)
fun <T> w1(h: H<T?>): T { if (h.v == null || h.v is I) { val y = h.v; return y }; throw Error() }
fun <T> w2(x: T?): T { if (x is I?) { if (x == null || x is N) { val y = x; return y } }; throw Error() }
fun <T> w3(x: T): T & Any { if (x is I?) { if (x == null || x is N) { val y = x; return y } }; throw Error() }
fun <T> w4(x: T): T { var y: T? = x; when (y) { null -> print(1); is N -> print(2); else -> return x }; val z = y; return z }
fun <T> w5(x: T): N { if (x is I?) { if (x == null || x is N) { val y = x; return y } }; throw Error() }
fun main() {}
// CASE: properties that aren't a T for this receiver
// REJECT: type mismatch: inferred type is
interface I
class H<Y>(val v: Y)
class Outer<X>(val h: H<X>) {
    fun bad(o: Outer<X?>): X { if (o.h.v == null || o.h.v is I) { val y = o.h.v; return y }; throw Error() }
    fun bad1(o: Outer<X?>): X { when (o.h.v) { null -> print(1); is I -> print(2); else -> throw Error() }; val y = o.h.v; return y }
    fun bad2(o: Outer<X?>): X { if (o.h.v != null) print(1); val y = o.h.v; return y }
}
fun <T> bad3(g: H<T>, k: H<T?>, c: Boolean): T { var h: H<out T?> = k; h = g; if (c) { h = k; if (h.v != null && h.v !is I) throw Error() } else throw Error(); val y = h.v; return y }
fun <T> bad4(g: H<T>, k: H<T?>, c: Boolean): T { var h: H<out T?> = k; h = g; if (h.v is I?) { if (c) { h = k; if (h.v == null) print(1) } else throw Error(); val y = h.v; return y }; throw Error() }
open class P<X>(val v: X) {
    inner class Q : P<X?>(null) {
        fun bad5(): X { if (this.v == null || this.v is I) { val y = this.v; return y }; throw Error() }
        fun bad6(): X { if (v == null || v is I) { val y = v; return y }; throw Error() }
        fun bad7(): X { if (v != null) print(1); val y = v; return y }
    }
    fun bad8(o: P<X?>): X = with(o) { if (v == null || v is I) { val y = v; return y }; throw Error() }
    fun bad9(o: P<X?>): X = with(o) { if (v != null) print(1); val y = v; return y }
}
fun <X> P<X?>.bad10(): X { if (v == null || v is I) { val y = v; return y }; throw Error() }
fun <X> P<X?>.bad11(): X { if (v != null) print(1); val y = v; return y }
abstract class Base<X>
class HB<X>(val v: X) : Base<X>() {
    fun bad12(b: Base<X?>): X { if ((b is HB<X?> && b.v == null) || (b is HB<X?> && b.v is I)) { val y = b.v; return y }; throw Error() }
    fun bad13(b: Base<X?>): X { if (b !is HB<X?>) throw Error(); if (b.v == null || b.v is I) { val y = b.v; return y }; throw Error() }
    fun bad14(b: Base<X?>): X { if (b !is HB<X?>) throw Error(); if (b.v != null) print(1); val y = b.v; return y }
}
class OB<X>(val b: Base<X>, val v: X) {
    fun bad15(o: OB<X?>): X { if (o.b is HB<X?> && (o.b.v == null || o.b.v is I)) { val y = o.b.v; return y }; throw Error() }
}
fun main() {}
