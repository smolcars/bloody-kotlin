// A lambda that returns an Any may end in branches of any types, with or without a value.
// One that returns a Unit? gives them the Unit, as one that returns a Unit does.
fun any(f: () -> Any): Any = f()
fun unit(f: () -> Unit?): Any? = f()
fun interface Go { fun go(): Any }
class Box<T> { fun take(f: () -> T): T = f() }

fun show(c: Boolean, d: Boolean, n: Int?) {
    println(any { if (c) { if (d) 1u else 300 } })
    println(any { when { c -> if (d) 1u else 300 } })
    println(any { if (c) { if (d) { if (n == null) 1u else 300 } } })
    println(any { if (c) { try { if (d) 1u else 300 } finally { } } })
    println(any { if (c) { (if (d) 1u else 300)!! } })
    println(any { if (c) { n ?: (if (d) 1u else 300) } })
    println(Go { if (c) { when (d) { true -> 1u; false -> 300 } } }.go())
    println(Box<Any?>().take { if (c) { if (d) 1u else 300 } })
    println(unit { if (c) { if (d) 1u else 300 } })
    println(unit { when { c -> if (d) 1u else 300 } })
}

fun main() {
    for (c in listOf(true, false)) for (d in listOf(true, false)) show(c, d, null)
}
