// Nothing here has to be a UInt and an Int: a lambda that returns Unit drops its last if, when or ?:,
// and the last statement of a branch is typed with the branches beside it.
fun runUnit(f: () -> Unit) = f()
fun f(c: Boolean, d: Boolean, l: Long) {
    runUnit { if (c) 1u else 300 }
    runUnit { when (c) { true -> 1u; false -> 300 } }
    runUnit { 1u ?: 300 }
    runUnit { l ?: (if (c) 1u else 300) }
    runUnit { if (d) { if (c) 1u else 300 } }
    runUnit { if (d) { try { 1u } catch (_: Exception) { 300 } } else 4 }
    val g: () -> Unit = { if (c) 1u else 300 }
    g()
    if (d) { if (c) 1u else 300 } else l
    if (d) (if (c) 1u else 300)!! else l
    if (d) { if (c) 1u else 300 } else { val q = 1 }
    if (d) { if (c) 1u } else 300
    if (d) 1u else { when (l) { 1L -> 300; 2L -> 5 } }
    try { if (c) l else 300 } catch (_: Exception) { if (c) 1u else 300 }
}
fun main() { f(true, false, 7); println("done") }
