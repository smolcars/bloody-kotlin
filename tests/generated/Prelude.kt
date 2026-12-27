// What the statements of tools/compare_generated.py call. Each overload says which one it is, and
// show() names the class of a value, so that a literal of the wrong type is seen.
fun show(x: Any?): String = when (x) {
    null -> "null"
    is Function<*> -> "function"
    is List<*> -> x.map { show(it) }.toString()
    is Pair<*, *> -> "(${show(x.first)}, ${show(x.second)})"
    else -> "${x.javaClass.simpleName} $x"
}
fun p(x: Any?) = print(show(x) + ";")

fun <T> id(x: T): T = x
fun <T> idn(x: T): T? = x
inline fun <reified T> log(x: T): T { print("<${T::class.simpleName}>"); return x }
inline fun <reified T> log2(a: T, b: T): T { print("<${T::class.simpleName}>"); return b }
fun <T> pick(a: T, b: T): T = b
fun <T : Number> num(x: T): T = x
fun <T : Comparable<T>> larger(a: T, b: T): T = if (a > b) a else b
fun <T, R> both(a: T, b: R, f: (T, R) -> T): T = f(a, b)
fun <T> later(f: () -> T): T = f()
fun <T> keyed(key: Any?, f: () -> T): T = f()
fun <T> either(a: () -> T, b: () -> T): T { a(); return b() }
fun <T, R> chain(a: () -> T, b: (T) -> R): R = b(a())
infix fun <T> T?.or(other: T): T = this ?: other
class Box<T>(var value: T) { fun put(x: T): Box<T> { value = x; return this } }
fun <T> box(x: T): Box<T> = Box(x)

fun a(x: Long) = p("Long $x"); fun a(x: Any) = p("Any ${show(x)}")
fun b(x: Long?) = p("Long? $x"); fun b(x: Any?) = p("Any? ${show(x)}")
fun c(x: Int) = p("Int $x"); fun c(x: Long) = p("Long $x"); fun c(x: Any) = p("Any ${show(x)}")
fun d(x: Long) = p("Long $x"); fun d(x: String) = p("String $x")
fun e(x: Int, y: Int) = p("Int $x $y"); fun e(x: Long, y: Int) = p("Long $x $y"); fun e(x: Any, y: Any) = p("Any ${show(x)} ${show(y)}")
fun f(x: Double) = p("Double $x"); fun f(x: Long) = p("Long $x"); fun f(x: Number) = p("Number ${show(x)}")
fun g(x: UInt) = p("UInt $x"); fun g(x: ULong) = p("ULong $x"); fun g(x: Any) = p("Any ${show(x)}")
fun h(x: () -> Int) = p("() -> Int ${x()}"); fun h(x: Any) = p("Any ${show(x)}")
fun k(x: () -> Long) = p("() -> Long ${x()}")
@JvmName("kString") fun k(x: () -> String) = p("() -> String ${x()}")
fun l(x: List<Long>) = p("List<Long> ${show(x)}"); fun l(x: Any) = p("Any ${show(x)}")
fun m(x: Long, f: () -> Any?) = p("Long $x ${show(f())}"); fun m(x: Any, f: () -> Any?) = p("Any ${show(x)} ${show(f())}")
fun n(x: Long, vararg y: Any) = p("Long $x ${y.size}"); fun n(x: Any, vararg y: Any) = p("Any ${show(x)} ${y.size}")
fun byte(x: Byte?) = p("Byte $x")
fun ulong(x: ULong) = p("ULong $x")
fun String.ext(x: Long) = p("ext Long $x"); fun String.ext(x: Any) = p("ext Any ${show(x)}")
class Index { operator fun get(x: Long) = "Long $x"; operator fun get(x: Any) = "Any ${show(x)}"; operator fun plus(x: Long) = "Long $x"; operator fun plus(x: Any) = "Any ${show(x)}" }

// Always true, though neither compiler knows it.
val on: Boolean get() = System.nanoTime() != 0L
