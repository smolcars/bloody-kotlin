// x::class.java and x.javaClass are int.class for an Int that is a value, and
// java.lang.Integer for one that is still in its box: an element of a list, a
// smart cast or !! of an Int?, a generic function's parameter.
// FILE: lib/lib.kt
package lib
fun <T : Any> javaClassOf(x: T) = x.javaClass
fun <T : Any> classOf(x: T) = x::class.java
inline fun <T : Any> inlined(x: T) = x.javaClass
inline fun <reified T : Any> reified(x: T) = x::class.java
inline fun <reified T : Any> reifiedJavaClass(x: T) = x.javaClass
inline fun <reified T : Any> first(l: List<T>) = l[0]::class.java
fun <T : Int> bounded(x: T) = x.javaClass
fun Int.own() = this::class.java
fun Int.implicit() = javaClass
fun Any.ofAny() = this::class.java
class Num(val a: Int?, var b: Int)
@JvmInline value class Val(val i: Int)
// FILE: Main.kt
@file:Suppress("UNNECESSARY_NOT_NULL_ASSERTION", "USELESS_CAST", "SENSELESS_COMPARISON", "UNNECESSARY_SAFE_CALL", "USELESS_ELVIS")
import lib.*

fun nullable(a: Int?, c: Any, b: Boolean) {
    println("${a!!::class.java} ${a!!.javaClass} ${a?.javaClass} ${(c as Int)::class.java} ${(c as Int).javaClass}")
    if (a != null && c is Int) { val x = a; val y: Int = a; println("${a::class.java} ${a.javaClass} ${x::class.java} ${y::class.java} ${y.javaClass} ${c::class.java} ${c.javaClass}") }
    println("${(a ?: 5)::class.java} ${(a ?: 5).javaClass} ${(if (b) a!! else 5)::class.java} ${(if (b) a!! else 5).javaClass}")
}
fun main() {
    val l = listOf(5); val m = l[0]; val v = Val(1); val n = Num(1, 2)
    println("${m::class.java} ${m.javaClass} ${5.javaClass} ${(m + 1).javaClass} ${m.javaClass.name} ${m.javaClass == Int::class.java} ${m::class == l[0]::class}")
    println("${l[0]::class.java} ${l[0].javaClass} ${l.first()::class.java} ${l.first().javaClass} ${(1 to 2).first::class.java} ${arrayOf(1)[0].javaClass} ${intArrayOf(1)[0].javaClass}")
    println("${'a'.javaClass} ${true.javaClass} ${1.5.javaClass} ${1L.javaClass} ${1u.javaClass} ${"s".javaClass} ${v.javaClass} ${v::class.java} ${Unit.javaClass}")
    for (x in l) println("${x::class.java} ${x.javaClass}"); l.forEach { println("${it::class.java} ${it.javaClass}") }
    println("${m.let { it.javaClass }} ${m.run { javaClass }} ${with(m) { this::class.java }} ${l.map { it.javaClass }} ${n.a!!.javaClass} ${n.b.javaClass}")
    println("${javaClassOf(5)} ${classOf(5)} ${inlined(5)} ${reified(5)} ${reifiedJavaClass(5)} ${first(l)} ${bounded(5)} ${reified(v)} ${5.own()} ${5.implicit()} ${5.ofAny()}")
    nullable(5, 6, true); nullable(5, 6, false)
    // A box from Java has its own class.
    val i = java.lang.Integer.valueOf(5); val k: Int = i; val u = java.util.Collections.max(l)
    println("${i::class.java} ${i.javaClass} ${java.lang.Long.valueOf(5L)::class.java} ${k::class.java} ${u::class.java} ${Math.abs(5)::class.java} ${java.lang.Boolean.valueOf(true)::class.java}")
}
