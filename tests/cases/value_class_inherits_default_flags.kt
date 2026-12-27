// A value class has static methods for the default members that it inherits,
// also those that are @JvmSynthetic or named like a mangled one, and its
// instance methods are as synthetic as these.
// FILE: lib/lib.kt
package lib
@JvmInline value class S(val s: String)
interface I {
    @JvmSynthetic fun syn(a: Int): Int = a + 1
    fun `a-b`(x: Int): Int = x + 2
    fun s(s: S): Int = 1
    fun `a$b`(s: S): Int = 6
    fun `a$c`(x: Int): Int = x + 7
    @get:JvmSynthetic val p: Int get() = 5
    fun <T> g(t: T): T = t
}
interface J { @JvmSynthetic fun a(x: Int): Int; @get:JvmSynthetic val c: Int }
class C(val i: Int) : J { override fun a(x: Int) = x; override val c = i }
@JvmInline value class V(val x: Int) : I
@JvmInline value class D(val j: J) : J by j
@JvmInline value class E(val i: Int) : J {
    @JvmSynthetic override fun a(x: Int) = x
    @get:JvmSynthetic override val c get() = 1
}
// FILE: Main.kt
import lib.*
@JvmInline value class M(val s: String) : I
fun methods(c: Class<*>) = c.declaredMethods.map { (if (it.isSynthetic) "~" else "") + it }.sorted().forEach(::println)
fun main() {
    val v = V(1)
    val m = M("m")
    println("${v.syn(2)} ${v.`a-b`(3)} ${v.s(S(""))} ${v.`a$b`(S(""))} ${v.`a$c`(1)} ${v.p} ${v.g("s")}")
    println("${m.syn(2)} ${m.`a-b`(3)} ${m.s(S(""))} ${m.`a$b`(S(""))} ${m.`a$c`(1)} ${m.p} ${m.g("s")}")
    println("${D(C(2)).a(1)} ${D(C(2)).c} ${E(3).a(4)} ${E(3).c}")
    for (c in listOf(V::class, M::class, D::class, E::class)) methods(c.java)
}
