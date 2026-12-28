// `p?.f(3)` for a property `f` has the type that the function gives, whatever is around it.
fun interface Handler { fun handle() }

class Source {
    val handler: (Int) -> (() -> Unit) = { { println("handled $it") } }
    val number: (Int) -> Long = { it.toLong() }
    val text: (Int) -> String? = { "t$it" }
    val maker = Maker()
    fun plain(): () -> Unit = { println("plain") }
}

class Maker {
    operator fun <T> invoke(): List<T> = emptyList()
    operator fun <T> invoke(x: T): T = x
}

class Box<T>(val value: T) { val same: (T) -> T = { it } }

val Source.twice: (Long) -> Long get() = { it * 2 }

fun <T> id(x: T): T = x

fun take(h: Handler?): String { h?.handle(); return "handler" }
fun take(a: Any?) = "any"
fun size(n: Long?) = "long $n"
fun size(a: Any?) = "any $a"
fun only(h: Handler?) = h?.handle()
fun longs(l: List<Long>?) = "longs $l"

fun use(s: Source?, box: Box<Long>?, c: Boolean, f: () -> Unit) {
    println(take(s?.handler(1)))
    println(take(s?.handler(2) ?: f))
    println(take(s?.handler(3) ?: id(f)))
    println(take(if (c) s?.handler(4) else f))
    println(take(s?.plain()))
    println(take(s?.number(1)))
    only(s?.handler(5))
    only(s?.handler(6) ?: f)

    println(size(s?.number(1)))
    println(size(s?.number(1) ?: 2))
    println(size(s?.text(1)))
    println(size(box?.same(3) ?: 4))
    println(size(if (c) box?.same(id(3)) else 5))
    println(size(s?.twice(3)))

    val n = s?.number(1) ?: 2
    println(n + 1)
    val m = s?.twice(3) ?: 0
    println(m + 1)
    val l: Long = s?.number(3) ?: 4
    println(l)

    println(longs(s?.maker()))
    println(longs(s?.maker() ?: listOf(1)))
    val made: Long? = s?.maker(3)
    println(made)
}

fun main() {
    use(Source(), Box(7L), true) { println("f") }
    use(null, null, false) { println("f") }
}
