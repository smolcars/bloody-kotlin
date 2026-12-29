class Money(val n: Int) { override fun toString() = "$n$" }
fun <T> over(x: Int, f: (T) -> Unit, g: () -> T): String { f(g()); return "int" }
fun <T> over(x: String, f: (T) -> Unit, g: () -> T): String { f(g()); return "string" }
fun <T> give(x: Int, g: () -> T): T = g()
fun <T> give(x: String, g: () -> T): List<T> = listOf(g())
fun act(f: () -> Unit): String { f(); return "unit" }
fun <T> act(x: T, f: (T) -> Unit): String { f(x); return "value" }
fun <T, R> conv(x: T, f: (T) -> R): R = f(x)
fun <T, R> convAll(x: List<T>, f: (T) -> R): List<R> = x.map(f)
fun <T : Comparable<T>> top(a: T, b: T, f: (T) -> Boolean): T = if (f(a)) a else b
fun <T : Comparable<T>> top(a: T, b: T, c: T, f: (T) -> Boolean): T = if (f(a)) a else if (f(b)) b else c
fun wait(f: Runnable): String { f.run(); return "runnable" }
fun <T> wait(f: java.util.concurrent.Callable<T>): T = f.call()
fun main() {
    println(over(1, { x: Int -> println(x + 1) }, { 2 }))
    println(over("a", { x: String -> println(x.length) }, { "bc" }))
    println(over("a", { x: Money? -> println(x?.n) }, { null }))
    println(give(1) { Money(1) }.n)
    println(give("a") { Money(1) }.first().n)
    val m: Number = give(1) { 2.5 }
    println(m)
    println(act { println("in") })
    println(act("b") { println(it.length) })
    println(conv(1) { it + 1 })
    println(convAll(listOf(1, 2)) { it * 2 })
    println(convAll(listOf("a")) { s -> conv(s) { it + it } })
    println(top(1, 2) { it > 1 })
    println(top(1L, 2, 3) { it > 2 })
    println(listOf(1, 2, 3).flatMap { listOf(it, it) }.size)
    println(listOf(1, 2, 3).flatMap { sequenceOf(it, it) }.size)
    println(listOf("a", "bb").sumOf { it.length })
    println(listOf("a", "bb").sumOf { it.length * 1.5 })
    println(listOf("a", "bb").sumOf { it.length.toLong() })
    println(listOf(1, null, 2).fold(0) { a, b -> a + (b ?: 0) })
    println(listOf(3, 1, 2).maxOf { -it })
    println(listOf("x", "yy").associate { it to it.length })
    println(mapOf("a" to 1).map { (k, v) -> k + v })
    println(mutableListOf(1, 2, 3).apply { removeAll { it > 1 } })
    println(listOf(1, 2).joinToString { "<$it>" })
    println(sequenceOf(1, 2).zip(sequenceOf("a", "b")) { a, b -> b + a }.toList())
    println(wait { println("run") })
    val c = wait { 5 }
    println(c)
    val r = if (m.toInt() > 1) over(1, { x: List<Any> -> println(x) }, { listOf(1, 2.5) }) else act { }
    println(r)
    println(runCatching { give(1) { "ok" } }.getOrElse { it.message })
    println(listOf(listOf(1), listOf()).flatMap { it }.ifEmpty { listOf(9) })
}
