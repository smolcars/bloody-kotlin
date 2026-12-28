// x += v with both plus and plusAssign: the result of plus has to fit x's smart cast, not its
// declared type, or plusAssign is called. A loop keeps the smart cast when plus widens it.
fun local(): List<Int> { var l: List<Int>? = null; l = mutableListOf(1); l += 2; return l }
fun loop(): List<Int> { var l: List<Int>? = null; l = mutableListOf(1); for (i in 0..1) { l += i }; return l }
fun fill(xs: List<Int>): List<Int> { var out: List<Int>; out = ArrayList(); for (x in xs) out += x; return out }
fun java(): List<Int> { var l = mutableListOf(1); l = java.util.Collections.checkedList(l, Int::class.javaObjectType); l += 2; return l }
fun shared(m: MutableList<Int>, xs: List<Int>): List<Int> { var out: List<Int>; out = m; for (x in xs) out += x; return out }
fun checked(c: Collection<Int>) { var a: Collection<Int> = c; if (a is MutableList<Int>) { a += 1; println(a.size) }; println(a) }
class Tree(var leaves: Set<Int>) { fun add(s: MutableSet<Int>) { var l = leaves; if (l is MutableSet<Int>) l += 5; l = s; l += 6; println("$l $leaves") } }
sealed class Shape { operator fun plus(s: Shape): Shape = Both(this, s) }
object Empty : Shape()
class Both(val a: Shape, val b: Shape) : Shape() { override fun toString() = "($a, $b)" }
class Dot : Shape() { override fun toString() = "." }
fun widened() {
    var l: List<Any> = emptyList(); l = listOf("a"); for (i in 0..1) l += i; println(l)
    var s: Iterable<Int> = listOf(1); s = 1..3; for (i in 0..0) s += i; println(s)
    var t: Map<String, Any> = emptyMap(); t = mapOf("a" to 1); for (i in 0..1) t += "k$i" to "v"; println(t)
    var shape: Shape; shape = Dot(); for (d in listOf(Dot())) shape += d; println(shape)
}
fun main() {
    println(local()); println(java()); println(loop()); println(fill(listOf(1, 2)))
    val m = mutableListOf(0); println(shared(m, listOf(1, 2)) === m); println(m)
    checked(arrayListOf(3)); checked(emptyList()); Tree(mutableSetOf(1)).add(mutableSetOf(2)); widened()
}
