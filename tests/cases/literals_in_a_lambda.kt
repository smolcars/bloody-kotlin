// A literal that a lambda ends with, in a call that is an argument, is a Long only if the
// overload that is called takes the lambda's result as one. It is an Int behind another
// call, beside a Short and where another argument rules the Long overload out.

inline fun <reified T> log(x: T): T {
    print("${T::class.simpleName} ")
    return x
}
fun <T> id(x: T): T = x
fun <T> either(a: () -> T, b: () -> T): T = if (System.nanoTime() > 0) b() else a()
class Settings(val values: Map<String, Any>) {
    inline fun <reified T> get(key: String, orElse: T): T = values[key] as? T ?: orElse
}

fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"
fun show(x: Long) = println("Long $x")
fun show(x: Any) = println("Any ${name(x)}")
fun text(x: String) = println("String $x")
fun text(x: Any) = println("Any ${name(x)}")
fun only(x: Long) = println("only $x")
fun later(x: Long, then: () -> Unit) = println("Long $x")
fun later(x: Any, then: (Int) -> Unit) = println("Any ${name(x)}")
fun task(x: Long, run: Runnable) = println("Long $x")
fun task(x: Any, run: () -> Unit) = println("Any ${name(x)}")
fun all(x: Long, y: List<String>) = println("Long $x")
fun all(x: Any, y: Collection<Int>) = println("Any ${name(x)}")

fun behindACall(c: Boolean, sizes: List<Long>, settings: Settings) {
    show(sizes.map { if (c) it else log(0) }.last())
    show(sizes.map { if (c) it else settings.get("size", 0) }[0])
    show(sizes.getOrElse(9) { if (c) 7L else log(1) })
    text(sizes.map { if (c) it else log(0) }.last())
    println(sizes.map { if (c) it else log(0) }.map { name(it) })
}

fun result(c: Boolean, size: Long, maybe: Long?, few: Short) {
    show(run { if (c) size else log(1) })
    show(run { maybe ?: log(1) })
    show(run { if (c) 0 else log(1) })
    show(size.let { if (c) it else log(1) })
    show(id(run { if (c) size else log(1) }))
    show(run { run { if (c) size else log(1) } })
    show(maybe ?: run { if (c) size else log(1) })
    show(either({ size }, { if (c) size else log(1) }))
    show(run { if (c) few else log(1) })
    only(id(run { if (c) size else log(1) }))
    text(run { if (c) size else log(1) })
    text(maybe ?: run { if (c) size else log(1) })
}

fun ruledOut(c: Boolean, size: Long) {
    later(if (c) size else log(1)) { n -> }
    later(run { if (c) size else log(1) }) { n -> }
    later(if (c) size else log(1)) { -> }
    task(if (c) size else log(1)) { }
    all(if (c) size else log(1), listOf(1))
    all(if (c) size else log(1), listOf("a"))
}

fun main() {
    for (c in listOf(true, false)) {
        behindACall(c, listOf(5L), Settings(mapOf()))
        result(c, 7L, if (c) 8L else null, 9)
        ruledOut(c, 7L)
    }
}
