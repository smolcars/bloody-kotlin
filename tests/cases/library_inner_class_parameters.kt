// The JVM constructor of a library's inner class takes the outer instance
// before its parameters.
// FILE: lib/Lib.kt
package l
@JvmInline value class V(val v: Int)
open class Out<T>(val j: T) {
    inner class I(val k: Int) { inline fun with(b: (T) -> Int) = b(j) + k }
    inner class Two(val a: Long, val s: String, val c: Char? = null) { constructor(b: Boolean) : this(if (b) 1L else 0L, "b") }
    inner class Boxed(val n: Int?, val t: T, val u: UInt, val v: V, val w: V?)
    open inner class Many(vararg val ks: Int) { inner class Deep(val d: Double, val j2: T) { fun all() = "$j $d $j2 ${ks.sum()}" } }
}
// FILE: Main.kt
import l.*
class Sub : Out<Int>(8) { inner class M(n: Int) : Out<Int>.Many(n, 2); fun k() = I(j).k + M(3).Deep(1.0, 4).all().length }
fun main() {
    val o = Out(5)
    println(o.I(2).k + o.I(3).with { it * 10 })
    println(with(o) { I(4).k } + listOf(1, 2).map(o::I).sumOf { it.k })
    val t = o.Two(3L, "x"); println("${t.a} ${t.s} ${t.c} ${o.Two(s = "y", a = 4, c = 'c').c} ${o.Two(true).a}")
    val b = Out("t").Boxed(1, "u", 7u, V(3), null); println("${b.n} ${b.t} ${b.u} ${b.v} ${b.w}")
    println(o.Many(1, 2, 3).Deep(2.5, 6).all()); println(Sub().k())
}
