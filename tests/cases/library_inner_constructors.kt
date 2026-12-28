// FILE: lib/Lib.kt
package l

class Out(val j: Int) {
    inner class Own<E>(val l: List<E>)
    inner class Unsigned(val i: Int, vararg val u: UInt)
    inner class Elements<E>(val i: Int, val l: List<E>, vararg val es: E)
    inner class Texts(vararg val s: String)
}
class Generic<T>(val t: T) { inner class Both<E>(val e: List<E>, val t: List<T>, vararg val u: ULong) }
// FILE: Main.kt
import l.*

fun main() {
    val o = Out(1)
    println(o.Own<Int>(listOf()).l + o.Own<Int>(l = listOf(1)).l + with(o) { Own<Int>(listOf()).l })
    val own: Out.Own<List<Int>> = o.Own(listOf(listOf()))
    println(own.l)
    println(o.Unsigned(5, 1u, 2u).u.toList() + o.Unsigned(5).u.toList() + o.Unsigned(u = uintArrayOf(4u), i = 2).u.toList())
    println(o.Elements<Int>(1, listOf(), 5).es.toList() + o.Texts("a", "b").s.toList())
    val both = Generic("t").Both<Int>(listOf(), listOf(), 3uL)
    println("${both.e}${both.t}${both.u.toList()}")
}
