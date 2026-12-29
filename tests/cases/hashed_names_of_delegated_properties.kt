// A class that delegates to an interface of a library has the accessors with the interface's names: a hash of value classes comes once.
// FILE: lib/Lib.kt
package lib
@JvmInline value class V(val s: String)
@JvmInline value class Q(val i: Int)
interface P {
    var q: V get() = V("q"); set(v) { println("set $v") }
    var V.e: Any get() = "e$this"; set(v) { println("set $v of $this") }
    val Q.f: V get() = V("f$this")
    fun made(): V = V("made")
    val `a-bcdefgh`: V get() = V("ab")
    val `o-bcdefgh`: Any get() = "ob"
}
interface G<T> { val T.g: V get() = V("g$this"); val h: T? get() = null }
class AP : P
class AG<T> : G<T>
// FILE: Main.kt
import lib.*
@JvmInline value class D(val p: P) : P by p
class E(p: P) : P by p
@JvmInline value class DG(val g: G<Q>) : G<Q> by g
class EG(g: G<Q>) : G<Q> by g
@JvmInline value class W(val i: Int) : P
fun all(p: P) {
    p.q = V("1")
    with(p) { V("2").e = 3; println(listOf(q, V("4").e, Q(5).f, made(), `a-bcdefgh`, `o-bcdefgh`)) }
}
fun main() {
    val (d, e, w) = Triple(D(AP()), E(AP()), W(1))
    all(d); all(e); all(w)
    d.q = V("6"); e.q = V("7"); w.q = V("8")
    with(d) { V("2").e = 3; println(listOf(d.q, V("4").e, Q(5).f, d.made(), d.`a-bcdefgh`, d.`o-bcdefgh`)) }
    with(e) { V("2").e = 3; println(listOf(e.q, V("4").e, Q(5).f, e.made(), e.`a-bcdefgh`, e.`o-bcdefgh`)) }
    with(w) { V("2").e = 3; println(listOf(w.q, V("4").e, Q(5).f, w.made(), w.`a-bcdefgh`, w.`o-bcdefgh`)) }
    with(DG(AG())) { println(listOf(Q(9).g, h)) }
    with(EG(AG())) { println(listOf(Q(9).g, h)) }
    for (c in listOf(D::class.java, E::class.java, DG::class.java, EG::class.java)) {
        println(c.simpleName + c.declaredMethods.map { m -> m.name + m.parameterTypes.map { it.simpleName } + m.returnType.simpleName }.sorted())
    }
}
