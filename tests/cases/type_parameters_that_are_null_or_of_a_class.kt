// What is known to be null or of a class is still a `T` if it is declared as one: K2's `T & I?`. So is what is null on one path and not on the other.
interface I { fun i(): Int }
class N(val n: Int) : I { override fun i() = n; override fun toString() = "N$n" }
class M(val m: Int) : I { override fun i() = m; override fun toString() = "M$m" }
fun <T> o1(x: T): T { if (x is I?) { val y = x; return y }; return x }
fun <T> o2(x: T): T { if (x == null || x is I) { val y = x; return y }; return x }
fun <T> o3(x: T?): T? { if (x is I?) { val y = x; return y }; return x }
fun <T> o4(x: T): List<T> { if (x is I?) { val y = x; return listOf(y) }; return listOf(x) }
fun <T> o5(x: T): T { if (x is I?) { val y = x; val z = y; return z }; return x }
fun <T> o6(x: T): T { if (x is I?) { val y = x; y?.i(); return y }; return x }
fun <T> o7(x: T): T { if (x is I?) { var y = x; y?.i(); y = x; return y }; return x }
fun <T> o8(x: T): T { val y = if (x is I?) x else x; return y }
fun <T> o9(x: T): T { val y = when (x) { is I? -> x; else -> x }; return y }
fun <T> o10(x: T): T { if (x is I?) return run { x }; return x }
fun <T> o11(x: T): T = x.let { if (it is I?) { val y = it; y } else it }
fun <T> o12(x: T): T { if (x is I?) { val y = x ?: x; return y }; return x }
class H<T>(val v: T) { fun o13(): T { if (v is I?) { val y = v; return y }; return v } }
fun <T> o14(h: H<T>): T { if (h.v is I?) { val y = h.v; return y }; return h.v }
fun <T : Any> o15(x: T): T { if (x is I?) { val y = x; return y }; return x }
fun <T : CharSequence?> o16(x: T): T { if (x is String?) { val y = x; return y }; return x }
fun <T> q1(x: T): T { if (x != null) { print(1) }; val y = x; return y }
fun <T> q2(x: T): T { if (x == null) { print(1) }; val y = x; return y }
fun <T> q3(x: T): List<T> { if (x != null) { print(1) }; return listOf(x) }
fun <T> q4(x: T): T { if (x is I) { print(1) }; val y = x; return y }
fun <T> q5(x: T, c: Boolean): T { if (x == null || c) { val y = x; return y }; return x }
fun <T> q6(x: T): T { when (x) { null -> print(1); else -> print(2) }; val y = x; return y }
fun <T> q7(x: T): T { val z = x ?: print(1); val y = x; return y }
fun <T> q8(x: T): T { x?.hashCode(); val y = x; return y }
fun <T> q9(x: T): T { try { x!! } catch (e: Exception) { }; val y = x; return y }
fun <T> q10(x: T): T { var y = x; if (y != null) print(1); val z = y; return z }
fun <T> q11(x: T): T { var y = x; for (i in 0..1) { if (y != null) print(1) }; val z = y; return z }
class K<T>(val v: T) { fun q12(): T { if (v != null) print(1); val y = v; return y } }
fun <T> q13(h: K<T>): T { if (h.v != null) print(1); val y = h.v; return y }
fun <T> s1(x: T): T { when (x) { null -> print(1); is N -> print(2); else -> return x }; print(x?.n); val y = x; return y }
fun <T> s2(x: T): T { if (x != null && x !is N) return x; print(x?.n); val y = x; return y }
fun <T> s3(x: T): List<T> { val l = if (x is I?) listOf(x) else listOf(x); return l }
fun <T, U : T?> s4(x: U): T? { if (x is I?) { val y = x; return y }; return x }
fun <T> s5(x: T): T { if (x is N? || x is M?) { val y = x; print(y?.i()); return y }; return x }
fun <T> s6(x: T, c: Boolean): T { val y = if (x is I?) { if (c) x else x } else x; return y }
fun <T> s7(x: T): T { if (x is I?) { val l = mutableListOf(x); l.add(x); return l[1] }; return x }
fun <T> s8(h: H<T>, c: Boolean): T { if (h.v == null || c) print(h.v == null); val y = h.v; return y }
fun main() {
    val n: Any? = N(3)
    for (x in listOf(null, n, M(4), "a")) {
        println(listOf(o1(x), o2(x), o3(x), o4(x), o5(x), o6(x), o7(x), o8(x), o9(x), o10(x), o11(x), o12(x), H(x).o13(), o14(H(x))))
        println(listOf(q1(x), q2(x), q3(x), q4(x), q5(x, true), q6(x), q7(x), q8(x), q9(x), q10(x), q11(x), K(x).q12(), q13(K(x))))
        println(listOf(s1(x), s2(x), s3(x), s4<Any?, Any?>(x), s5(x), s6(x, true), s6(x, false), s7(x), s8(H(x), true)))
    }
    println(listOf(o15<Any>("b"), o15<Any>(N(5)), o16<String?>(null), o16<CharSequence>("c"), o16<CharSequence>(StringBuilder("d"))))
}
