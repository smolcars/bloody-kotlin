// An operator of a number takes each type of number, so a literal in its operand is an
// Int, unless another value there is a Long or a bound takes no Int. The contains of a
// Long range takes only a Long. An assignment such as += is the operator.

inline fun <reified T> log(x: T): T {
    print("${T::class.simpleName} ")
    return x
}
fun <T> id(x: T): T = x
fun <T> last(a: T, b: T): T = b
fun <T : Comparable<Long>> bound(x: T): T = x
fun <T> List<T>.at(i: Int, orElse: T): T = getOrNull(i) ?: orElse
inline fun <reified T> setting(key: String, orElse: T): T {
    print("$key ${T::class.simpleName} ")
    return orElse
}
class Item(val size: Long?, val count: Int)

fun calls(c: Boolean, size: Long, maybe: Long?, sizes: List<Long>) {
    println(size + log(1))
    println(size + setting("a", if (c) log(1) else 2))
    println(size + last(size, log(1)))
    println(size * last(log(1), size))
    println(size + last(size, if (c) log(1) else 2))
    println(size - sizes.at(9, log(1)))
    println(size + bound(1))
    println(size > last(size, log(1)))
    println(1.5 * last(size, if (c) log(1) else 2))
    println(size + run { if (c) log(1) else 2 })
    println(size + run { if (c) log(1) else log(2) })
    println(size + run { maybe ?: log(4) })
    println(size + sizes.fold(log(0)) { a, _ -> a + 1 })
}

fun branches(c: Boolean, size: Long, maybe: Long?, item: Item?) {
    println(size + (maybe ?: log(1)))
    println(size + (if (c) size else log(1)))
    println(size + (if (c) 1 else log(1)))
    println(size * (item?.let { it.size ?: log(1) } ?: 0))
    println(size.plus(maybe ?: log(2)))
    println(size.compareTo(maybe ?: log(2)))
    println(size.minus(maybe?.let { if (c) it else log(1) } ?: 0))
    println(size < (maybe ?: log(2)))
}

fun ranges(c: Boolean, size: Long, maybe: Long?) {
    println((maybe ?: log(2)) in 0L..9L)
    println((if (c) log(1) else 12) in 0L..9L)
    println((if (c) size else log(2)) in 1..9)
    println((maybe ?: log(2)) in 1 until 9)
    println((if (c) 1 else log(2)) in 1..9)
    println(log(1) in 0L..9L)
    println(last(size, log(1)) in 0L..9L)
    println(size in 0L..(maybe ?: log(9)))
    println(size..(maybe ?: log(9)))
    println((size..log(9)).count())
    println(size.rangeTo(maybe ?: log(9)))
}

fun assignments(c: Boolean, maybe: Long?, sizes: List<Long>) {
    var total = 1L
    total += log(1)
    total += maybe ?: log(1)
    total += if (c) total else log(2)
    total += sizes.at(9, log(1))
    total -= run { if (c) 1 else log(1) }
    var share = 1.5
    share += maybe ?: log(1)
    val counts = longArrayOf(1, 2)
    counts[0] += maybe ?: log(1)
    counts[1] += if (c) counts[0] else log(1)
    println("$total $share ${counts.toList()}")
}

fun main() {
    for (c in listOf(true, false)) {
        val maybe = if (c) 8L else null
        calls(c, 7L, maybe, listOf(5L))
        branches(c, 7L, maybe, Item(maybe, 3))
        branches(c, 7L, maybe, null)
        ranges(c, 7L, maybe)
        assignments(c, maybe, listOf(5L))
    }
}
