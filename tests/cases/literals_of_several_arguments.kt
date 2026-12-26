// Each argument of an overloaded call takes the literals of its branches by the overload
// that is called, also with a lambda or a return in another argument and on the left of
// an elvis or a !!.

inline fun <reified T> log(x: T): T {
    print("${T::class.simpleName} ")
    return x
}
fun <T> id(x: T): T = x
fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"
object Store {
    fun put(key: String, x: Long) = println("Long $x")
    fun put(key: String, x: Any?) = println("Any ${name(x)}")
}
fun two(x: Long, y: Long) = println("Long $x $y")
fun two(x: Any?, y: Any?) = println("Any ${name(x)} ${name(y)}")
fun show(x: Long) = println("Long $x")
fun show(x: Any?) = println("Any ${name(x)}")
fun then(x: Long, y: String, block: () -> Unit) = println("Long $x $y")
fun then(x: Any?, y: Int, block: (Int) -> Unit) = println("Any ${name(x)} $y")
class Item(val size: Long?, val count: Int)

fun several(c: Boolean, size: Long, maybe: Long?, item: Item?) {
    two(if (c) size else log(1), maybe ?: log(2))
    two(if (c) size else log(1), item?.let { it.size ?: log(2) } ?: 0)
    two(maybe?.let { if (c) it else log(1) } ?: 0, run { if (c) size else log(2) })
    two(if (c) size else log(1), if (c) "s" else log(2))
    two(maybe?.let { if (c) it else log(1) } ?: 0, if (c) "s" else log(2))
    two(if (c) size else log(1), maybe ?: return)
}

fun left(c: Boolean, size: Long, maybe: Long?, item: Item?) {
    Store.put("a", item?.let { it.size ?: log(1) } ?: log(2))
    Store.put("a", item?.let { it.count } ?: log(2))
    Store.put("a", item?.let { log(1) } ?: 0)
    Store.put(if (c) "a" else id("b"), item?.let { if (c) log(1) else 2 } ?: 3)
    show(maybe?.let { 1 } ?: 0)
    show((if (c) size else log(1))!!)
    show((maybe ?: log(60 * 2))!!)
    show(if (c) maybe else log(60 * 2))
    val any: Any? = (maybe ?: 1)!!
    println(name(any))
}

fun lambdas(c: Boolean, size: Long, maybe: Long?) {
    then(maybe ?: log(1), if (c) "a" else id("b")) { }
    then(maybe?.let { if (c) it else log(1) } ?: log(2), if (c) 1 else id(2)) { n -> }
    then(maybe?.let { if (c) it else log(1) } ?: log(2), if (c) "a" else id("b")) { println(c) }
}

fun main() {
    for (c in listOf(true, false)) {
        val maybe = if (c) 8L else null
        for (item in listOf(null, Item(maybe, 3))) {
            several(c, 7L, maybe, item)
            left(c, 7L, maybe, item)
        }
        lambdas(c, 7L, maybe)
    }
}
