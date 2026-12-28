// The nested `if` is a Byte or a Short, and so are its literals, though the chain around it
// is typed with the other side of the elvis.
fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"

fun byte(c: Boolean, d: Boolean, e: Boolean, b: Byte): Any {
    val x = (if (d) { if (c) 1 else 2 } else if (e) null else b) ?: "s"
    return x
}

fun short(d: Boolean, e: Boolean, s: Short): Any {
    val x = (if (d) try { 1 } finally { print("") } else if (e) null else s) ?: "s"
    return x
}

fun notNull(d: Boolean, e: Boolean, b: Byte): Any {
    val x = (if (d) 1!! else if (e) null else b) ?: "s"
    return x
}

fun chain(d: Boolean, e: Boolean, b: Byte): Any {
    val x = (when { d -> { if (e) 1 else 2 }; e -> null; else -> b }) ?: "s"
    return x
}

fun main() {
    for (d in listOf(true, false)) for (e in listOf(true, false)) {
        println(name(byte(e, d, e, 5)) + ", " + name(short(d, e, 6)) + ", " + name(notNull(d, e, 7)) + ", " + name(chain(d, e, 8)))
    }
}
