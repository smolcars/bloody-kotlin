// The literal is an Int inside `?: return`, even where the value beside it is a Long.
fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"

fun all(c: Boolean, e: Boolean, l: Long) {
    val b = if (c) { (if (e) 1 else null) ?: return } else l
    val d = (null as Long?) ?: ((if (e) 1 else null) ?: return)
    val f = if (c) { if (c) { (if (e) 1 else null) ?: return } else 2 } else l
    val g = if (c) { if (c) { (if (e) 1 else null) ?: return } else l } else 3
    val h = when { !e -> l; !c -> 5L; else -> try { (if (e) 1 else null) ?: return } finally { print("") } }
    println(listOf<Any>(b, d, f, g, h).joinToString { name(it) })
    println(name(if (c) { (if (e) 1 else null) ?: return } else l))
    println(name(if (!c) { (if (e) 1 else null) ?: return } else if (e) 7 else l))
}

fun main() {
    for (c in listOf(true, false)) for (e in listOf(true, false)) all(c, e, 9L)
}
