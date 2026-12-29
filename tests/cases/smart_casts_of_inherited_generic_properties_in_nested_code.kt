// The same in lambdas, objects, inner classes and initializers, and for a property that is overridden or inherited twice.
interface I
class N(val n: Int) : I
open class P<X>(val v: X)
open class PQ<A, B>(val a: A, b: B) : P<B>(b)
class R1<T>(x: T) : PQ<Int, T?>(1, x) {
    fun a(d: T): T { if (v != null) return v; return d }
    fun b(d: T & Any): T & Any { if (v == null) return d; return v }
}
class R2(x: String?) : PQ<Int, String?>(1, x) {
    fun a(): Int { val g = { if (v != null) v.length else 0 }; return g() }
    inner class In { fun a(): Int { if (v != null) return v.length; return 0 }; fun b(): Int = if (this@R2.v != null) this@R2.v.length else 0 }
    val s: Int = if (v != null) v.length else 0
    fun c(): Int { val o = object { fun z(): Int { if (v != null) return v.length; return 0 } }; return o.z() }
    fun d(): Int = "abc".run { if (v != null) v.length + length else length }
    fun e(o: P<Int?>): Int = with(o) { if (v != null) v + 1 else 0 }
    fun f(): Int { if (v.isNullOrEmpty()) return 0; return v.length }
    fun g(): Int { val w = v; if (w != null) return v.length; return 0 }
    fun h(): Int { requireNotNull(v); return v.length }
    fun i(): Int { v ?: return 0; return v.length }
    fun j(): Int { v!!; return v.length }
    fun k(): Int { (v as? String)?.let { return v.length }; return 0 }
}
class R3 : P<Any>(1) { fun a(): Int { if (v is Int) return v + 1; return 0 }; fun b(): Int { if (v !is Int && v !is String) return 0; return v.hashCode() }; fun c(): Comparable<*>? { if (v is Int || v is String) return v; return null } }
open class S1<X>(protected open val v: X)
class S2(override val v: String?) : S1<String?>(v) { fun a(): Int { if (v != null) return v.length; return 0 } }
abstract class AV<X> { abstract val v: X; var w: X? = null }
class AW(override val v: List<String>?) : AV<List<String>?>() { fun a(): Int { if (v != null) return v.size; return 0 }; fun b(): Int { val x = w; if (x != null) return x.size; return 0 } }
fun main() {
    val r = R2("four")
    println(listOf(R1("x").a("d"), R1<String>("y").b("d"), r.a(), r.In().a(), r.In().b(), r.s, r.c(), r.d(), r.e(P(4)), r.f(), r.g(), r.h(), r.i(), r.j(), r.k(), R3().a(), R3().b(), R3().c(), S2("ab").a(), AW(listOf("a")).a(), AW(null).b()))
}
