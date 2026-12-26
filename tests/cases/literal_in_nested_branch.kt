// The type of an integer literal in a branch that is itself an if, a when, a try or an elvis.
fun show(x: Any?) = "$x:${x?.javaClass?.simpleName}"
fun number(x: Number?) = show(x)
fun lambda(f: () -> Any) = show(f())
fun yes() = System.nanoTime() > 0
fun early(l: Long): String = show(if (yes()) { if (yes()) 0 else return "early" } else l)
fun result(l: Long): Any = if (yes()) { if (yes()) 0 else l } else l
val getter: Any get() = if (yes()) try { 0 } finally {} else 5L

fun arguments(l: Long, n: Long?, s: Short, a: Any) {
    println(show(try { if (yes()) 0 else l } catch (e: Exception) { l }))
    println(show(if (yes()) { if (yes()) 0 else l } else l) + show(if (yes()) { if (yes()) 0 else 1 } else l))
    println(show(when { yes() -> if (yes()) 0 else l; else -> 1 }))
    println(show(if (yes()) try { 0 } finally {} else l) + show(try { try { 0 } finally {} } catch (e: Exception) { l }))
    println(show(if (yes()) { if (yes()) { if (yes()) 0 else 1 } else l } else 2))
    println(show(if (yes()) { if (yes()) { if (yes()) { if (yes()) 0 else l } else 1 } else 2 } else 3))
    println(show(if (yes()) n ?: 0 else l) + show(if (yes()) { n ?: if (yes()) 1 else l } else 2) + show(n ?: if (yes()) 0 else l))
    println(show(n ?: if (yes()) 0 else 1) + show(n ?: try { 0 } catch (e: Exception) { 1 }))
    println(show(if (a is Long) { if (yes()) 0 else a } else 1) + show(if (a is Long) try { if (yes()) 0 else a } finally {} else l))
    println(show(if (yes()) { if (yes()) 0 else s } else 1) + show(if (yes()) { if (yes()) 0 else 70000 } else s))
    println(show(if (yes()) { if (yes()) 1u else 2UL } else 3UL) + show(if (yes()) { if (yes()) 0 else "a" } else l))
    println(show(if (yes()) { if (yes()) 0 else null } else l) + show(if (yes()) { if (yes()) 0 else error("") } else l) + early(l))
    println(number(if (yes()) try { 0 } finally {} else l) + lambda { try { if (yes()) 0 else l } finally {} })
}

fun expected(l: Long, n: Long?) {
    val a: Any = if (yes()) { if (yes()) 0 else l } else l
    val b: Any = try { if (yes()) 0 else l } catch (e: Exception) { l }
    val c: Any = if (yes()) try { 0 } finally {} else l
    val d: Number = if (yes()) try { 0 } finally {} else l
    val e: Any = when { yes() -> { if (yes()) try { 0 } finally {} else 1 }; else -> l }
    val f: Any = if (yes()) { n ?: if (yes()) 0 else l } else 1
    val g: Byte? = if (yes()) { if (yes()) 0 else null } else 1
    val h: Long = if (yes()) try { if (yes()) 0 else 1 } finally {} else l
    println(listOf(a, b, c, d, e, f, g, h, result(l), getter).map { show(it) })
    val i = if (yes()) { if (yes()) 0 else l } else 1
    val j = if (yes()) try { 0 } finally {} else l
    println(show(i) + show(j) + (i + j + l))
}

fun main() {
    arguments(5, null, 3, 7L)
    expected(5, null)
}
