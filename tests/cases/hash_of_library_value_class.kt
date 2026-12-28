// FILE: lib/Lib.kt
package l

interface I

@JvmInline
value class OfInterface(val i: I)

@JvmInline
value class OfText(val s: String)

@JvmInline
value class OfNullable(val n: Int?)

@JvmInline
value class Declares(val n: Int) {
    override fun toString() = "declared $n"
}

@JvmInline
value class Nested(val of: OfText)

@JvmInline
value class Generic<T>(val t: T)

class Holder(val i: OfInterface, val s: OfText, val n: OfNullable, val d: Declares, val nested: Nested, val g: Generic<Long>)
// FILE: Main.kt
import l.*

class O : I {
    override fun hashCode() = 5
    override fun toString() = "o"
}

fun hashes(h: Holder) = listOf(h.i.hashCode(), h.s.hashCode(), h.n.hashCode(), h.d.hashCode(), h.nested.hashCode(), h.g.hashCode())
fun texts(h: Holder) = listOf(h.i.toString(), h.s.toString(), h.n.toString(), h.d.toString(), h.nested.toString(), h.g.toString(), "${h.s} ${h.g}")
fun equal(h: Holder, o: Any?) = listOf(h.i.equals(o), h.s.equals(o), h.n.equals(o), h.d.equals(o), h.nested.equals(o), h.g.equals(o), h.s == o)
fun nullable(s: OfText?, d: Declares?) = listOf(s.hashCode(), s?.hashCode(), s.toString(), d.hashCode(), d?.toString(), d.toString(), s?.equals(d))
fun <T : OfText> bounded(t: T) = "${t.hashCode()} ${t.toString()} ${t.equals(t)}"
fun references(h: Holder) = listOf((h.s::hashCode)(), (h.d::toString)(), (OfText::hashCode)(h.s), (h.s::equals)(h.s), (h.s::hashCode).name)
fun with(h: Holder) = with(h.s) { "${hashCode()} ${toString()} ${equals(this)}" }

fun main() {
    val h = Holder(OfInterface(O()), OfText("x"), OfNullable(null), Declares(3), Nested(OfText("y")), Generic(7L))
    println(hashes(h))
    println(texts(h))
    for (o in listOf(h.i, h.s, h.n, h.d, h.nested, h.g, "x", null)) println(equal(h, o))
    println(nullable(h.s, h.d))
    println(nullable(null, null))
    println(bounded(h.s))
    println(references(h))
    println(with(h))
    println(listOf(3u.hashCode(), 3u.toString(), 3u.equals(3u), Result.success(1).hashCode()))
}
