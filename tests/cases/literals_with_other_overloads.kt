// Which type the literals of an argument have beside an overload that takes a Long: a
// Short or a Long? if another one takes that, and a Long also where one that can't be
// called takes the lambda as it is, or the expected type is that of the result.

inline fun <reified T> log(x: T): T {
    print("${T::class.simpleName} ")
    return x
}
fun <T> id(x: T): T = x
fun <T> last(a: T, b: T): T = b
fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"

fun show(x: Long) = println("Long $x")
fun show(x: Any?) = println("Any ${name(x)}")
fun small(x: Short) = println("Short $x")
fun small(x: Long) = println("Long $x")
fun small(x: Any) = println("Any ${name(x)}")
fun <T> pair(x: Short, y: T) = println("Short $x")
fun <T> pair(x: Long, y: T) = println("Long $x")
fun <T> pair(x: Any, y: T) = println("Any ${name(x)}")
fun maybe(x: Long) = println("Long $x")
fun maybe(x: Long?) = println("Long? $x")
fun maybe(x: Any?) = println("Any? ${name(x)}")
fun post(delay: Long, run: Runnable) = println("Long $delay")
fun post(tag: String, run: () -> Unit) = println("String $tag")
fun <T> step(x: Int, y: String, f: () -> T) = println("Int $x")
fun <T> step(x: Long, y: Int, f: () -> T) = println("Long $x")
fun <T> step(x: Any, y: Int, f: () -> T) = println("Any ${name(x)}")
fun mixed(x: Long, y: Any) = println("Long $x ${name(y)}")
fun mixed(x: Any, y: Long) = println("Any ${name(x)} $y")
fun mixed(x: Any, y: Any) = println("Any ${name(x)} ${name(y)}")
fun <V> MutableList<V>.replace(x: V): Boolean {
    this[0] = x
    return true
}
fun word() = "a"

fun overloads(c: Boolean, size: Long, none: Long?, few: Short) {
    small(if (c) 0 else last(few, log(1)))
    small(run { if (c) few else log(1) })
    pair(if (c) 0 else last(few, log(1)), "a")
    maybe(if (c) 0 else last(none, log(1)))
    maybe(run { if (c) none else log(1) })
    maybe(if (c) size else log(1))
    show(run { id(if (c) id(1) else 2) })
    show(run { if (c) "a" else if (size > 9) size else log(1) })
    show(run { if (c) "a" else last(size, log(1)) })
    mixed(if (c) size else log(1), if (c) word() else "b")
}

fun lambdas(c: Boolean, size: Long) {
    post(if (c) size else log(1)) { }
    post(if (c) id(1) else 2) { }
    step(if (c) id(1) else 2, 5) { }
    step(if (c) size else log(1), 5) { }
}

fun results(c: Boolean) {
    val sizes = mutableListOf(5L)
    val done: Boolean = sizes.replace(if (c) 0 else log(1))
    println("$done $sizes")
}

fun main() {
    for (c in listOf(true, false)) {
        overloads(c, 7L, null, 3)
        lambdas(c, 7L)
        results(c)
    }
}
