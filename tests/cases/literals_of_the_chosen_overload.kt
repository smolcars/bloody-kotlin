// A literal in a branch is a Long only if the overload that is called takes one: beside
// a String, an Int variable or a nullable Long it is an Int, as without the Long one.

fun <T> id(x: T): T = x
inline fun <reified T> log(x: T): T {
    print("${T::class.simpleName} ")
    return x
}
fun <T> second(a: T, b: T): T = b

fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"
fun show(x: Long) = println("Long $x")
fun show(x: Any?) = println("Any? ${name(x)}")
fun equal(x: Long, y: Long) = println("Long ${x == y}")
fun equal(x: Any?, y: Any?) = println("Any? ${x == y}")
fun send(x: Short) = println("Short $x")
fun send(x: Int) = println("Int $x")
fun send(x: Long) = println("Long $x")
fun shortFirst(x: Short) = println("Short $x")
fun shortFirst(x: Long) = println("Long $x")
fun shortFirst(x: Any) = println("Any ${name(x)}")
fun unsignedFirst(x: ULong) = println("ULong $x")
fun unsignedFirst(x: Long) = println("Long $x")
fun unsignedFirst(x: Any) = println("Any ${name(x)}")

fun nested(a: Boolean, b: Boolean, n: Int) {
    show(if (a) "s" else if (b) id(1) else 2)
    show(if (a) (if (b) id(1) else 2) else "s")
    show(if (a) n else if (b) id(1) else 2)
    show(if (a) 1.5 else when { b -> id(1); else -> 2 })
    show(if (a) id("s") else if (b) id(1) else 2)
    show(try { if (b) id(1) else 2 } catch (e: Exception) { "s" })
    equal(1, if (a) n else if (b) id(1) else 2)
    show(second("s", if (a) 1 else id(2)))
    equal(if (a) 1 else id(2), if (b) 1 else id(2))
}

fun beside(a: Boolean, total: Long, maybe: Long?, few: Short) {
    show(if (a) log(2) else maybe)
    show(if (a) log(2) else few)
    show(if (a) log(2) else total)
    send(if (a) 0 else second(total, log(0)))
    send(if (a) 0 else second(few, log(0)))
    shortFirst(if (a) 0 else second(total, log(0)))
    unsignedFirst(if (a) id(1) else 2)
}

fun elvis(total: Long, maybe: Long?, sizes: List<Long>?) {
    println(total + (maybe ?: log(1)))
    println(total - (sizes?.firstOrNull() ?: log(-1)))
    println(total > (maybe ?: second(0, log(1))))
    show(maybe ?: second(total, log(0)))
    val first: Any = log(sizes ?: id(listOf(2)))
    println(name((first as List<Any>)[0]))
}

fun main() {
    for (a in listOf(true, false)) {
        for (b in listOf(true, false)) nested(a, b, 1)
        beside(a, 7, null, 3)
        beside(a, 7, 8, 3)
    }
    elvis(7, null, null)
    elvis(7, 8, listOf(9))
}
