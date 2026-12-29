import kotlin.reflect.*
fun <T, R> conv(x: T, f: (T) -> R): R = f(x)
fun <T> id(x: T): T = x
fun <R> make(f: () -> R): R = f()
fun <T> show(p: KProperty1<T, *>, x: T) = p.name + "=" + p.get(x)
fun <T, V> put(p: KMutableProperty1<T, V>, x: T, v: V) { p.set(x, v) }
class Box<T>(var v: T) { fun getIt(): T = v; fun inner() = make(::getIt); val <X> List<X>.third: X get() = this[2]; fun third() = conv(listOf(1, 2, 3), { it.third }) }
class P<K, T>(val x: K, val y: T)
val Box<Int>.bar: Box<Int> get() = this
fun <T> Box<T>.bar(x: String): Box<Int> = Box(x.length)
val <T> List<T>.second: T get() = this[1]
var <T> Box<T>.own: T
    get() = v
    set(x) { v = x }
val String.twice: String get() = this + this
val String?.size0: Int get() = this?.length ?: 0
fun <R> local(fn: () -> R): R {
    fun again(): R = fn()
    val x = make(::again)
    println(listOf(x, id(::again)()))
    return conv(1) { make(::again) }
}
class Opt<out T>(val x: T?) { fun <R> fold(ifEmpty: () -> R, ifSome: (T) -> R): R = if (x == null) ifEmpty() else ifSome(x) }
fun <T> List<Opt<T>>.flat(): List<T> = flatMap { it.fold(::emptyList, ::listOf) }
val <K> K.key: String get() = "extension"
fun <K> keys(xs: List<Map.Entry<K, *>>): List<Any?> = listOf(xs.map(Map.Entry<K, *>::key), show(Map.Entry<K, *>::key, xs[0]), "a".let(String::key))
fun main() {
    println(keys(mapOf(1 to "b").entries.toList()))
    println(conv(listOf(1, 2), List<Int>::second))
    println(conv("ab", String::twice).length)
    println(conv(null as String?, String?::size0))
    println(listOf("a", "bcd").map(String::lastIndex))
    println(show(String::twice, "x"))
    val b = Box(3)
    put(Box<Int>::own, b, 7); println(b.v)
    println(make(b::own) + 1)
    println(make("q"::twice))
    println(make(listOf(5, 6)::second) + 1)
    val x: P<String, Box<Int>.() -> Box<Int>> = P("", Box<Int>::bar)
    println(x.y(b).v)
    println(b.inner() + b.third())
    println(local { "r" })
    println(id(String::twice).name)
    println(listOf(Opt(1), Opt(null), Opt(2)).flat())
    println(java.io.File("a/b.txt").let(java.io.File::nameWithoutExtension))
}
