// A lambda takes the types of its parameters from a reference beside it
fun fa(x: Int) = "a$x"
fun fb(x: Int, y: String) = y + x

fun <T> id(x: T): T = x
fun <T> two(a: T, b: T) = listOf(a, b)

fun choose(c: Boolean) = if (c) id(::fa) else { x -> (x + 1).toString() }
fun chooseLast(c: Boolean) = if (c) { x -> (x + 1).toString() } else id(::fa)
fun pick(n: Int) = when (n) {
    0 -> id(::fa)
    1 -> { x -> "one" + x.inc() }
    else -> { x -> "other" + x.dec() }
}

fun box(): String {
    val results = listOf(
        two(id(::fa), { it.inc().toString() }).map { it(1) },
        two({ it.inc().toString() }, id(::fa)).map { it(1) },
        two(id(::fa), id { it.inc().toString() }).map { it(1) },
        listOf(id(::fa), { it.inc().toString() }, { x: Int -> "$x" }).map { it(1) },
        listOf(id(::fb), { x, y -> y.length.toString() + x.inc() }).map { it(1, "b") },
        listOf(::fa).plus { it.inc().toString() }.map { it(1) },
        listOf((listOf(::fa).firstOrNull() ?: { it.inc().toString() })(1)),
        listOf((listOf(::fa).drop(1).firstOrNull() ?: { it.inc().toString() })(1)),
        listOf(choose(true)(1), choose(false)(1)),
        listOf(pick(0)(1), pick(1)(1), pick(2)(1)),
        listOf(null, id(::fa), { it.inc().toString() }).map { it?.invoke(1) },
        two<Any?>(id(::fa), { 5 }).map { it is Function<*> },
    )
    val anything: List<Any?> = listOf(id(::fa), { x: Int -> x }, { 5 })
    if (anything.size != 3) return "anything"
    val expected = "[[a1, 2], [2, a1], [a1, 2], [a1, 2, 1], [b1, 12], [a1, 2], [a1], [2], [a1, 2], [a1, one2, other0], [null, a1, 2], [true, true]]"
    return if (results.toString() == expected) "OK" else results.toString()
}

fun main() = println(box())
