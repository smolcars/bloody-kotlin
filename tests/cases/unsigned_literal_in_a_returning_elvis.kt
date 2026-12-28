// The left side of the elvis is a ULong & UInt for K2, and its values are ULongs. With the
// literal, kotlinc 2.5.0's own code throws a ClassCastException, so main only runs the
// other ways through the unsigned functions. The JVM still verifies all of them.
fun show(x: Any?) = println("$x ${x?.javaClass}")

fun long(a: Boolean, c: Boolean, e: Boolean): Any? {
    val x: ULong? = if (a) { if (c) ((if (e) 300u else null) ?: return 42uL) else null } else 41uL
    return x
}

fun byte(a: Boolean, c: Boolean, e: Boolean): Any? {
    val x: UByte? = if (a) { if (c) ((when { e -> 30u; else -> null }) ?: return 42uL) else null } else 41u
    return x
}

fun short(a: Boolean, c: Boolean, e: Boolean): Any? {
    val x: UShort? = if (a) { if (c) ((try { if (e) 3u else null } finally { }) ?: return 42uL) else null } else 41u
    return x
}

fun signed(a: Boolean, c: Boolean, e: Boolean): Any? {
    val x: Long? = if (a) { if (c) ((if (e) 300 else null) ?: return 42uL) else null } else 41
    return x
}

fun signedByte(a: Boolean, c: Boolean, e: Boolean): Any? {
    val x: Byte? = if (a) { if (c) ((if (e) 30 else null) ?: return 42uL) else null } else 41
    return x
}

fun main() {
    for (i in 0..7) {
        val a = i and 1 > 0
        val c = i and 2 > 0
        val e = i and 4 > 0
        show(long(a, c, false))
        show(byte(a, c, false))
        show(short(a, c, false))
        show(signed(a, c, e))
        show(signedByte(a, c, e))
    }
}
