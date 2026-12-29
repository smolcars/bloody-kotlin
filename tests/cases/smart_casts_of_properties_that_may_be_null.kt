// A property that is a `T` for its receiver stays one after checks for null: through a path, inherited, of an implicit receiver and of a `var`.
interface I
class N(val n: Int) : I { override fun toString() = "N$n" }
class H<Y>(val v: Y)
class Outer<X>(val h: H<X>)
class Outer2<X>(val o: Outer<X>)
open class P<X>(val v: X) {
    inner class R { fun g5(): X { if (v == null || v is I) { val y = v; return y }; return v }; fun g6(): X { if (this@P.v != null) print(""); val y = this@P.v; return y } }
    fun g7(): X { if (v == null || v is I) { val y = v; return y }; return v }
    fun g8(): X { if (this.v != null) print(""); val y = this.v; return y }
}
fun <T> g1(o: Outer<T>): T { if (o.h.v == null || o.h.v is I) { val y = o.h.v; return y }; return o.h.v }
fun <T> g2(o: Outer<T>): T { if (o.h.v != null) print(""); val y = o.h.v; return y }
class Q<T>(x: T) : P<T>(x) {
    fun g3(): T { if (v == null || v is I) { val y = v; return y }; return v }
    fun g4(): T { if (v != null) print(""); val y = v; return y }
}
fun <T> g9(o: Outer2<T>): T { if (o.o.h.v == null || o.o.h.v is I) { val y = o.o.h.v; return y }; return o.o.h.v }
fun <T> g10(o: Q<T>): T { if (o.v == null || o.v is I) { val y = o.v; return y }; return o.v }
fun <T> g11(o: Q<T>): T { if (o.v != null) print(""); val y = o.v; return y }
fun <T> P<T>.g12(): T { if (v == null || v is I) { val y = v; return y }; return v }
fun <T> P<T>.g13(): T { if (v != null) print(""); val y = v; return y }
fun <T> g14(o: P<T>): T = with(o) { if (v == null || v is I) { val y = v; return y }; return v }
fun <T> g15(o: P<T>): T = with(o) { if (v != null) print(""); val y = v; return y }
fun <T> g16(g: H<T>, c: Boolean): T { var h = g; if (c) { h = H(g.v); if (h.v != null) print("") }; val y = h.v; return y }
fun <T> g17(o: Any?, z: T): Int { if (o is Outer<*>) { if (o.h.v == null || o.h.v is N) return (o.h.v as N?)?.n ?: 0 }; return 1 }
fun <T, B : P<T>> g18(o: B): T { if (o.v == null || o.v is I) { val y = o.v; return y }; return o.v }
fun g19(o: Outer<out String?>): Int { if (o.h.v != null) print(""); return o.h.v?.length ?: 0 }
fun g20(o: Outer<Any?>): Int { if (o.h.v == null || o.h.v is N) return o.h.v?.n ?: 0; return 1 }
interface J
class N1 : J, () -> Int { override fun invoke() = 1 }
class N2 : J, () -> Int { override fun invoke() = 2 }
fun <T> f(x: T): Int { if (x is J) { if (x is N1 || x is N2) return x() }; return 0 }
fun <T> f2(x: T): Int { if (x is N1 || x is N2) return x(); return 0 }
fun <T> f3(x: T): Int { if (x is J?) { if (x == null || x is N1 || x is N2) return x?.invoke() ?: 5 }; return 0 }
fun main() {
    val n = N(1)
    println(listOf(g1(Outer(H(n))), g1(Outer(H(null))), g2(Outer(H("a"))), Q(null).g3(), Q(n).g4(), P("p").R().g5(), P(null).R().g6(), P(n).g7(), P(3).g8()))
    println(listOf(g9(Outer2(Outer(H(n)))), g10(Q(null)), g11(Q(4)), P(n).g12(), P(null).g13(), g14(P("w")), g15(P(n)), g16(H(null), true), g17(Outer(H(n)), 1), g18(P(n)), g19(Outer(H("abc"))), g20(Outer(H(n)))))
    println(listOf(f(N1()), f2(N2()), f3(null), f3(N2())))
}
