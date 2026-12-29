// A value of a `T` that is known to be null or of a class keeps being a `T` when it is checked again, as a property and as a variable too.
interface I
class N(val n: Int) : I
interface S; interface R { fun r() = 1 }
class A : S, R
class B : S, R
fun <U> id(x: U): U = x
class H<T>(val v: T)
fun <T> f1(x: T): Int { if (x is I?) { if (x == null || x is N) return x?.n ?: 0 }; return 1 }
fun <T> f2(x: T): Int { if (x is I?) { if (x != null && x !is N) return 1; return x?.n ?: 0 }; return 1 }
fun <T> f3(x: T): Int { if (x is I?) { when (x) { null -> print(1); is N -> print(2); else -> return 1 }; return x?.n ?: 0 }; return 1 }
fun <T> f4(x: T): Int { if (x is S?) { when (x) { null, is A, is B -> return x?.r() ?: 0; else -> return 1 } }; return 1 }
fun <T> f5(x: T): T { if (x is I?) { if (x == null || x is N) { val y = x; return y } }; return x }
fun <T> f6(x: T): T { if (x is I?) { if (x != null && x !is N) return x; val y = x; return y }; return x }
fun <T> f7(x: T): T { if (x is S?) { when (x) { null, is A, is B -> { val y = x; return y }; else -> return x } }; return x }
fun <T> g(h: H<T>): T { if (h.v == null || h.v is I) { val y = h.v; return y }; return h.v }
fun <T> g2(h: H<T>): Int { if (h.v == null || h.v is N) return h.v?.n ?: 0; return 1 }
fun <T> g3(h: H<T>): T { when (h.v) { null, is N -> { val y = h.v; return y }; else -> return h.v } }
fun <T> g4(h: H<T?>): T? { if (h.v == null || h.v is I) { val y = h.v; return y }; return h.v }
fun <T> v(x: T): Int {
    var y = id(x)
    when (y) { null -> print(1); is N -> print(2); else -> return 1 }
    return y?.n ?: 0
}
fun <T> v2(x: T): T {
    var y = id(x)
    when (y) { null -> print(1); is N -> print(2); else -> return x }
    val z = y
    return z
}
fun <T> v3(x: T): Int { var y = x; if (y != null && y !is N) return 1; return y?.n ?: 0 }
fun main() {
    println(listOf(f1(N(3)), f2(N(3)), f3(N(3)), f4(A())))
    println(listOf(f1(null), f2(null), f3(null), f4(null), f5(4), f6(5), f7(null), g(H("a")), g2(H(N(6))), g3(H(null)), g4(H(null)), v(N(3)), v2(null), v3(N(8))))
}
