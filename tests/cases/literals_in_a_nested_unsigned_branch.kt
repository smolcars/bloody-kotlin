// The nested `if` and its literals have the type of the unsigned value beside them.
fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"

fun long(c: Boolean, d: Boolean, e: Boolean): Any {
    val x = (if (d) { if (c) 1u else 2u } else if (e) null else 5uL) ?: "s"
    return x
}

fun byte(c: Boolean, d: Boolean, e: Boolean): Any {
    val x = (if (d) { if (c) 1u else 2u } else if (e) null else 5.toUByte()) ?: "s"
    return x
}

fun short(d: Boolean, e: Boolean): Any {
    val x = (when { d -> try { 1u } finally { print("") }; e -> null; else -> 5.toUShort() }) ?: "s"
    return x
}

fun main() {
    for (d in listOf(true, false)) for (e in listOf(true, false)) {
        println(name(long(e, d, e)) + ", " + name(byte(e, d, e)) + ", " + name(short(d, e)))
    }
}
