import kotlin.reflect.typeOf

fun <T, R> T.pass(f: (T) -> R): R = f(this)
fun <R> plain(f: () -> R): R = f()
inline fun <reified R> shown(f: () -> R): R {
    println(typeOf<R>().toString().substringBefore(" ("))
    return f()
}
fun unit(text: String) = println("unit $text")

// The value of x?.f(), where f returns a Unit, is null for a null x, also where it is
// the value of a lambda whose result type is inferred.
fun main() {
    val none: String? = null
    val some: String? = "s"
    val print: (String) -> Unit = { println(it) }
    println(plain { none?.let(print) })
    println(run { none?.let { unit(it) } } ?: "none")
    println(run { some?.let { unit(it) } } ?: "none")
    println("".pass { none?.let(print) })
    println(plain { none?.pass(print) })
    println(plain { none?.let(::unit) })
    println(plain { plain { none?.run(print) } })
    println(plain { if (none == null) none?.let(print) else some?.let(print) })
    println(listOf(none, some).map { it?.let(print) })
    println(none.let { it?.let(print) } == null)
    println(with(none) { this?.let(print) })
    println(shown { none?.let(print) })
    println(shown { some?.let(print) })
    println(shown { some?.let { it.length } })
    val result = plain { none?.let(print) }
    println(result)
}
