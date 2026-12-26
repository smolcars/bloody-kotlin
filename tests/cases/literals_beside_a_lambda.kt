// A call whose arguments have lambdas is tried with the overload that takes a Long before
// it is checked: what the lambdas declare, assign and jump to is there once.

inline fun <reified T> log(x: T): T {
    print("${T::class.simpleName} ")
    return x
}
fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"
fun put(x: Long, y: () -> Any?) = println("Long $x ${y()}")
fun put(x: Any?, y: (Int) -> Any?) = println("Any ${name(x)} ${y(1)}")
fun set(x: Long, y: () -> Any?) = println("Long $x ${y()}")
fun set(x: String, y: () -> Any?) = println("String $x ${y()}")
fun two(x: Long, y: Long) = println("Long $x $y")
fun two(x: Any?, y: Any?) = println("Any ${name(x)} ${name(y)}")
suspend fun later(x: Long) = x + 1
fun work(x: Long, y: suspend () -> Any?) = println("Long $x")
fun work(x: String, y: suspend () -> Any?) = println("String $x")
interface Shape { val area: Long; fun grow(): Long }

fun declarations(c: Boolean, size: Long, maybe: Long?) {
    two(maybe ?: log(1), run {
        val shape = object : Shape {
            override val area get() = size * 2
            override fun grow() = area + (maybe ?: log(3))
        }
        if (c) shape.grow() else log(2)
    })
    two(maybe ?: log(1), run {
        class Square(val side: Long) { fun area() = side * side }
        fun twice(x: Long): Long = if (x > 99) x else twice(x * 2)
        if (c) Square(size).area() + twice(size) else log(2)
    })
    set(if (c) size else log(1)) {
        val (a, b) = size to "b"
        class Named(val it: String)
        listOf(a, b, Named(b).it).map { x -> object { val y = x }.y }
    }
}

fun jumps(c: Boolean, size: Long, maybe: Long?, sizes: List<Long>): Long {
    var last = 0L
    var text: String? = "a"
    for (x in sizes) {
        two(if (c) x else log(1), sizes.map each@{ y ->
            if (y == x) return@each maybe ?: log(5)
            last += y
            log(y)
        }.last())
        two(maybe ?: log(1), run { if (x > 5) { last++; x } else log(7) })
        two(if (x > 4) x else continue, maybe?.let { if (c) it else log(1) } ?: 0)
        two(maybe ?: log(1), try { text = null; if (c) size else log(3) } finally { last-- })
    }
    println("$last ${text?.length}")
    two(maybe ?: log(1), sizes.firstOrNull { it > 5 }?.let { if (c) it else log(1) } ?: return last)
    return -1
}

fun nested(c: Boolean, size: Long, maybe: Long?) {
    set(maybe ?: log(1)) {
        two(maybe ?: log(2), run {
            set(if (c) size else log(3)) { two(if (c) size else log(4), run { maybe ?: log(5) }) }
            if (c) size else log(6)
        })
    }
    put(maybe ?: log(1)) { n -> two(if (c) size else log(2), run { n + (maybe ?: log(3)) }) }
    work(if (c) size else log(1)) { later(maybe ?: log(2)) }
}

fun main() {
    for (c in listOf(true, false)) {
        val maybe = if (c) 8L else null
        declarations(c, 7L, maybe)
        println(jumps(c, 7L, maybe, listOf(5L, 3L, 6L)))
        println(jumps(c, 7L, maybe, listOf(5L)))
        nested(c, 7L, maybe)
    }
}
