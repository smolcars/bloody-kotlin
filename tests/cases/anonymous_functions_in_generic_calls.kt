// The result that an anonymous function declares says what the call's type parameters are, before its body does.
fun interface Make<T> { fun make(): T }
inline fun <reified T> log(x: T): T { print("<${T::class.simpleName}>"); return x }
inline fun <reified T> give(f: () -> T): T { print("<${T::class.simpleName}>"); return f() }
fun <T> id(x: T): T = x
fun <T> make(m: Make<T>): T = m.make()
fun <T> both(a: () -> T, b: () -> T): List<T> = listOf(a(), b())
fun <A, B> change(a: A, f: (A) -> B): B = f(a)
fun <A, B, C> twice(a: A, f: (A) -> B, g: (B) -> C): C = g(f(a))
fun <T> later(f: () -> T): T = f()
fun <T> keep(x: T, f: (T) -> Boolean): T? = if (f(x)) x else null
fun show(x: Any?) = println("${x?.javaClass?.simpleName} $x")

fun main() {
    val c = true
    show(give(fun(): Long = 1))
    show(give(fun(): Any = 1))
    show(give(fun(): Number { if (c) return 1; return 2.0 }))
    show(give(fun() = log(1)))
    show(give(fun() { log(1) }))
    show(give(fun(): List<Long> = listOf(1)))
    show(both(fun(): Long = 1, { 2 }))
    show(both({ 2 }, fun(): Long = 1))
    show(both(fun() = 1, fun() = "a"))
    show(change("abc", fun(s): Int = s.length))
    show(change("abc", fun(s) = s.length))
    show(change("abc", fun(s: CharSequence) = s.length))
    show(change(1, fun(x: Any): Any? = null))
    show(twice("abc", fun(s): Long = s.length.toLong(), { it + 1 }))
    show(twice("abc", { it.length }, fun(n): String { return "$n" }))
    show(make(fun(): Long = 1))
    show(make(fun() = if (c) null else 1))
    show(keep(listOf(1), fun(x) = x.isNotEmpty()))
    show(if (c) id(later(fun(): Long = 3)) else later { 1 })
    show(later { later(fun(): List<Long> { return listOf(1) }) }.first())
    show(listOf(3, 1).map(fun(x): Long = x.toLong()).sortedBy(fun(x): Long = x))
    show(listOf(3, 1).sortedWith(fun(a: Int, b: Int): Int = a - b))
    show(listOf(3, 1).filter(fun(x: Int) = x > 1))
    show(listOf(1, 2).fold(0L, fun(a, b): Long = a + b))
    val f: (Int) -> Long = later { fun(x: Int): Long = x + 1L }
    show(f(1))
}
