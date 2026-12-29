// Getters of type Unit with a block body, which end without a value
// FILE: Main.kt
fun pr(s: String) = println(s)
val a: Unit get() { pr("a") }
val b: Unit get() { pr("b"); return }
val c: Unit get() { pr("c"); return Unit }
val d: Unit get() = pr("d")
val e: Unit get() { if (System.nanoTime() > 0) return; pr("e") }
val f: Unit get() { if (System.nanoTime() > 0) { pr("f"); return pr("f2") } }
val String.g: Unit get() { pr("g$this") }
class C { val h: Unit get() { pr("h") }; private val i: Unit get() { pr("i") }; fun i() = i; companion object { val j: Unit get() { pr("j") } } }
interface I { val k: Unit get() { pr("k") }; val l: Unit }
class D : I { override val l: Unit get() { pr("l") } }
inline val m: Unit get() { pr("m") }
inline val n: Unit get() { pr("n"); return }
val o: Unit? get() { pr("o"); return null }
val q: Any get() { pr("q"); return Unit }
interface G<T> { val v: T }
object H : G<Unit> { override val v: Unit get() { pr("v") } }
@JvmInline value class V(val x: Int) { val w: Unit get() { pr("w$x") } }
var r: Unit get() { pr("r") } set(value) { pr("set$value") }
val s: Unit get() { try { return } finally { pr("s") } }
val t: Unit get() { try { pr("t") } finally { return } }
val u: Unit get() { listOf(1).forEach { if (it == 1) return }; pr("u") }
fun main() {
    println(s); println(t); println(u)
    println(a); println(b); println(c); println(d); println(e); println(f); println("x".g); println(C().h); println(C().i()); println(C.j)
    println(D().k); println(D().l); println(m); println(n); println(o); println(q); println(H.v); println((H as G<*>).v); println(V(3).w); println(r); r = Unit
    val z = a; println(z); a; C().h; println(::a.get()); println(C::h.get(C()))
    println(object { val t: Unit get() { pr("t") } }.t)
}
