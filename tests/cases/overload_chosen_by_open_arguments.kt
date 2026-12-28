// A number, a branch or a generic call that is passed to an overloaded function gets its type
// from the overload, which is chosen first.

fun <T> id(x: T): T = x
fun <T> orNull(x: T): T? = x
fun <T> last(a: T, b: T): T = b
fun <T : Comparable<T>> larger(a: T, b: T): T = if (a > b) a else b

fun show(x: Any?): String = if (x is List<*>) x.map { show(it) }.toString() else "${x?.let { it::class.simpleName }} $x"
fun a(x: Long) = println("Long $x")
fun a(x: Any) = println("Any ${show(x)}")
fun b(x: Long?) = println("Long? $x")
fun b(x: Any?) = println("Any? ${show(x)}")
fun d(x: Long) = println("Long $x")
fun d(x: String) = println("String $x")
fun l(x: List<Long>) = println("List<Long> ${show(x)}")
fun l(x: Any) = println("Any ${show(x)}")
fun n(x: Long, vararg y: Any) = println("Long $x ${show(y.toList())}")
fun n(x: Any, vararg y: Any) = println("Any ${show(x)} ${show(y.toList())}")
fun String.ext(x: Long) = println("ext Long $x")
fun String.ext(x: Any) = println("ext Any ${show(x)}")

class Index {
    operator fun get(x: Long) = "Long $x"
    operator fun get(x: Any) = "Any ${show(x)}"
}

fun main() {
    val c = "".isEmpty()
    val long = 7L
    val longs = listOf(5L)
    a(1!!)
    b(1!!)
    d(1!!)
    a(id(orNull(-3) ?: 0))
    b(larger(1, if (c) last(0, 1) else if (c) 1 + 2 else 1))
    d(orNull(1 + 2) ?: 2)
    d(if (c) last(orNull(-3) ?: 1, long) else (1))
    d(try { id(1) } catch (e: Exception) { 2 })
    d(when { c -> id("a"); else -> "b" })
    a(longs.getOrNull(9) ?: larger(1, -3))
    l(if (c) listOf(1) else emptyList())
    l(listOf(id(longs.getOrNull(9) ?: if (c) 2.5 else id(-3))))
    n(orNull(1) ?: if (c) 0 else 2, longs.getOrNull(9) ?: 1 + 2)
    "s".ext(orNull(3) ?: 1)
    println(Index()[last(0, orNull(2) ?: 1 + 2)])
    println(maxOf(long, 1!!))
}
