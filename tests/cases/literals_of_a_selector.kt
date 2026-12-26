// The literals that a selector or a lambda ends with are what the function that is chosen
// for it takes. A T? of a T : Comparable<T> only takes a literal that comes before the
// value that gives it its type. Number and Comparable<*> leave literals an Int, as Any.

inline fun <reified T> log(x: T): T {
    print("${T::class.simpleName} ")
    return x
}
fun <T> id(x: T): T = x
fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"
class Item(val size: Long?)

fun selectors(c: Boolean, items: List<Item>, sizes: List<Long>) {
    println(items.sumOf { it.size ?: log(1) })
    println(sizes.sumOf { if (c) it else log(1) })
    println(items.maxOf { it.size ?: log(1) })
    println(items.minOfOrNull { it.size ?: log(1) })
    println(sizes.maxByOrNull { if (c) it else log(1) })
    println(sizes.sortedBy { if (c) log(0) else it })
    println(sizes.sortedByDescending { if (c) log(0) else it + 1 })
}

fun numbers(c: Boolean, size: Long, maybe: Long?) {
    val a: Number = if (c) 1 else if (maybe != null) size else log(2)
    val b: Comparable<*> = if (c) 1 else 2
    val d: Number = if (c) 1.5 else 2
    val e: Any = if (c) if (maybe == null) 1 else 2 else size
    println(listOf(a, b, d, e).map { name(it) })
}

fun unsigned(c: Boolean, size: ULong, maybe: ULong?) {
    val a: Any = maybe ?: 1u
    val b: Any = if (c) if (maybe == null) 1u else 2u else size
    val d: ULong = maybe ?: id(1u)
    println(listOf(a, b, d).map { name(it) })
}

fun main() {
    for (c in listOf(true, false)) {
        selectors(c, listOf(Item(5), Item(null)), listOf(5L, 3L))
        numbers(c, 7L, if (c) 8L else null)
        unsigned(c, 7u, if (c) 8u else null)
    }
}
