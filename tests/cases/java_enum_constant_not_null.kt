// A Java enum's constants are never null, though its fields are.
class Holder(val s: Suit?)
fun name(h: Holder) = when (h.s) { Suit.RED -> h.s.name; Suit.FREE -> h.s.name + "!"; else -> "none" }
fun same(h: Holder?): String = if (h?.s == Suit.RED) h.s.name else "other"

fun main() {
    println(listOf(Suit.RED, Suit.FREE, Suit.BLACK, null).map { name(Holder(it)) + same(Holder(it)) })
    println(same(null))
}
// FILE: Suit.java
public enum Suit { RED, BLACK, FREE; public static final Suit DEFAULT = null; }
