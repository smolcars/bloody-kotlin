// FILE: lib/Lib.kt
package l

interface J {
    override fun toString(): String
    override fun hashCode(): Int
    override fun equals(other: Any?): Boolean
}
interface Text { override fun toString(): String }

class O(val n: Int) : J, Text {
    override fun toString() = "o$n"
    override fun hashCode() = n
    override fun equals(other: Any?) = other is O
}

@JvmInline value class V(val j: J) : J by j
@JvmInline value class OfText(val t: Text) : Text by t
data class D(val j: J) : J by j
data class Declares(val j: J) : J by j { override fun toString() = "own" }
class C(val j: J) : J by j
// FILE: Main.kt
import l.*

fun v(v: V) = listOf(v.toString(), v.hashCode(), v.equals(v), v == v, v.equals(O(1)))
fun d(d: D) = listOf(d.toString(), d.hashCode(), d.equals(O(1)), d == D(d.j))
fun c(c: C) = listOf(c.toString(), c.hashCode(), c.equals(O(1)))

fun main() {
    val o = O(1)
    println(v(V(o)) + d(D(o)) + c(C(o)))
    println(listOf(OfText(o).toString(), OfText(o) == OfText(o), Declares(o).toString(), Declares(o).hashCode()))
}
