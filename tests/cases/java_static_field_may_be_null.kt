// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver
class Holder(val s: Suit?)
fun same(h: Holder?): String = if (h?.s == Suit.DEFAULT) h.s.name else "other"

fun main() = println(same(null))
// FILE: Suit.java
public enum Suit { RED, BLACK; public static final Suit DEFAULT = null; }
