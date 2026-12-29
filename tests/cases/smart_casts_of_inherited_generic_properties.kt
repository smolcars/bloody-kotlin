// A property that a class inherits from a generic one is smart cast from the type that it has in this class: a `String?` in a subclass of `P<String?>`.
interface I
class N(val n: Int) : I
open class P<X>(val v: X, val w: X?, val l: List<X>?)
class Q<T>(x: T) : P<T>(x, x, null) {
    fun a(d: T): T { if (v == null) return d; return v }
    fun b(d: T): T { if (v != null) return v; return d }
    fun c(d: T): T { if (w != null) return w; return d }
    fun e(d: List<T>): List<T> { if (l != null) return l; return d }
    fun f(d: T): T { if (this.v != null) return this.v; return d }
    fun g(d: T & Any): T & Any = v ?: d
    fun h(d: T & Any): T & Any { if (v == null) return d; return v }
    fun i(d: T): T { val y = if (v != null) v else d; return y }
}
class QS : P<String?>("s", null, null) {
    fun a(): Int { if (v != null) return v.length; return 0 }
    fun b(): Int { if (v == null) return 0; return v.length }
    fun c(): Int = if (w != null) w.length else 1
    fun e(): Int = when (v) { null -> 0; else -> v.length }
    fun f(): String { if (v == null) return ""; val y = v; return y }
}
class QA : P<Any?>(N(1), null, null) {
    fun a(): Int { if (v is N) return v.n; return 0 }
    fun b(): Int { if (v == null || v is N) return v?.n ?: 0; return 1 }
    fun c(): Int { if (v !is N) return 0; val y = v; return y.n }
}
fun main() {
    val (q, n) = listOf(Q("q"), Q(null))
    for (x in listOf(q, n)) println(listOf(x.a("d"), x.b("d"), x.c("d"), x.e(listOf("d")), x.f("d"), x.g("d"), x.h("d"), x.i("d")))
    println(listOf(QS().a(), QS().b(), QS().c(), QS().e(), QS().f(), QA().a(), QA().b(), QA().c()))
}
