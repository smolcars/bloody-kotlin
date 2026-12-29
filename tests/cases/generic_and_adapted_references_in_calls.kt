fun <T, R> conv(x: T, f: (T) -> R): R = f(x)
fun <T, R> each(xs: List<T>, f: (T) -> R): List<R> = xs.map(f)
fun <A, B, R> both(a: A, b: B, f: (A, B) -> R): R = f(a, b)
fun <R> make(f: () -> R): R = f()
fun <T> same(use: (T) -> Unit, give: () -> T) { use(give()) }
fun <A, B, C> chain(f: (A) -> B, g: (B) -> C): (A) -> C = { g(f(it)) }
fun <T> keep(x: T, f: (T) -> T): T = f(x)

fun <T> wrap(x: T): List<T> = listOf(x)
fun <T> first(xs: List<T>): T = xs[0]
fun <K, V> pairOf(k: K, v: V): Pair<K, V> = k to v
fun <T : Comparable<T>> largest(a: T, b: T): T = if (a > b) a else b
fun <T : CharSequence> sizeOf(x: T): Int = x.length
fun <T> none(): List<T> = emptyList()
fun text(x: Int, prefix: String = "<", suffix: String = ">"): String = prefix + x + suffix
fun sum(vararg xs: Int): Int = xs.sum()
fun joined(first: String, vararg rest: String): String = first + rest.joinToString("|")
fun over(x: Int): String = "int$x"
fun over(x: String): Int = x.length
fun <T> over(xs: List<T>): T = xs[0]
class Box<T>(val v: T) { fun <R> with(r: R): Pair<T, R> = v to r; override fun toString() = "Box($v)" }
class Tool(val n: Int = 7) {
    fun add(x: Int, y: Int = 10): Int = n + x + y
    fun all(vararg xs: Int): Int = n + xs.sum()
    fun <T> twice(x: T): List<T> = listOf(x, x)
    fun inside(): List<List<String>> = each(listOf("a", "b"), ::twice)
    fun insideDefault(): List<Int> = each(listOf(1, 2), ::add)
}
fun <T> List<T>.second(): T = this[1]
fun String.pad(n: Int = 3): String = padStart(n, '.')

fun main() {
    println(conv(1, ::wrap)); println(each(listOf("a"), ::wrap)); println(conv(listOf(1L), ::first))
    println(both(1, "a", ::pairOf)); println(both(1, 2, ::largest)); println(conv("abc", ::sizeOf))
    println(conv(1, ::text)); println(both(1, "[", ::text)); println(each(listOf(1, 2), ::text))
    println(both(1, 2, ::sum)); println(conv(5, ::sum)); println(make(::sum)); println(conv("a", ::joined)); println(both("a", "b", ::joined))
    println(conv(3, ::over)); println(conv("abcd", ::over)); println(conv(listOf(2.5), ::over))
    println(conv(1, ::Box)); println(each(listOf("x"), ::Box)); println(make(::Tool).n); println(conv(3, ::Tool).n)
    val tool = Tool(1)
    println(conv(1, tool::add)); println(both(1, 2, tool::add)); println(both(tool, 2, Tool::add)); println(both(1, 2, tool::all)); println(conv("t", tool::twice))
    println(tool.inside()); println(tool.insideDefault())
    println(conv(Box(1)) { b -> conv("r", b::with) })
    println(chain<Int, List<Int>, Int>(::wrap, ::first)(4)); println(chain<Int, String, Int>(::over, String::length)(12)); println(keep(2, ::sum))
    println(conv("ab", String::pad)); println(both("ab", 4, String::pad)); println(conv(listOf(1, 2), List<Int>::second)); println(make(listOf(3, 4)::second))
    same({ x: List<String> -> println(x) }, ::none); same(::println, { 1 })
    val s: List<List<Int>> = each(listOf(1), ::wrap); println(s)
    val t: (Int) -> List<Int> = conv(1) { _ -> ::wrap }; println(t(8))
    println(listOf(3, 1, 2).map(::text).sortedBy(String::length)); println(listOf(1 to "a").associate(::flip)); println(listOf("b", "a").sortedWith(::compareValues))
    println(listOf(1, 2, 3).fold(0, ::add2)); println(listOf(1, 2).mapIndexed(::pairOf)); println(listOf(1, 5, 2).reduce(::maxOf))
}
fun <A, B> flip(p: Pair<A, B>): Pair<B, A> = p.second to p.first
fun add2(a: Int, b: Int, scale: Int = 2) = a + b * scale
