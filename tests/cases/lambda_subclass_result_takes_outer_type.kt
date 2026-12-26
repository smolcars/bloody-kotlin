// What a lambda gives is inferred from the type that its call is expected to have,
// also of a subclass, and also where an if or a when gives it: null is a String? in
// val a: Net<String?> = name.then { if (short) reply(it) else Net.Ok(null) }.
import kotlin.reflect.typeOf

sealed class Net<T> {
    data class Ok<T>(val value: T, val type: String) : Net<T>()
    data class Failed<T>(val code: Int) : Net<T>()

    fun <R> then(next: (T) -> Net<R>): Net<R> = when (this) {
        is Ok -> next(value)
        is Failed -> Failed(code)
    }
}

inline fun <reified T> ok(value: T): Net<T> = Net.Ok(value, typeOf<T>().toString())
inline fun <reified T> okOnly(value: T): Net.Ok<T> = Net.Ok(value, typeOf<T>().toString())
fun reply(s: String): Net<String?> = okOnly(s)
fun <T> run1(block: () -> Net<T>): Net<T> = block()

fun plain(name: Net<String>): Net<String?> = name.then { okOnly(null) }
fun wider(name: Net<String>): Net<CharSequence> = name.then { okOnly("w") }
fun ifs(name: Net<String>, short: Boolean): Net<String?> =
    name.then { s -> if (short) { reply(s) } else { okOnly(null) } }
fun first(name: Net<String>, short: Boolean): Net<String?> =
    name.then { s -> if (short) okOnly(null) else reply(s) }
fun both(name: Net<String>, short: Boolean): Net<Any?> =
    name.then { s -> if (short) okOnly(s) else okOnly(1) }
fun nested(name: Net<String>, short: Boolean): Net<String?> =
    name.then { s -> if (short) reply(s) else if (s == "x") okOnly(null) else Net.Failed(2) }
fun whens(name: Net<String>, n: Int): Net<String?> = name.then {
    when (n) {
        0 -> okOnly(it)
        1 -> { val again = it + it; reply(again) }
        2 -> ok(null)
        else -> Net.Failed(n)
    }
}

fun <T> run2(block: () -> T): T = block()
fun <T> same(x: T): T = x
fun <T> listOrNull(block: () -> List<T>?): List<T>? = block()

// So is what an if gives that is an argument. Its branches needn't have a type in common.
fun arguments(c: Boolean) {
    val a: Net<Any?> = same(if (c) okOnly(1) else Net.Failed(2))
    val b: Map<String, Net<Long>> = mapOf("a" to if (c) Net.Failed(3) else okOnly(1), "b" to okOnly(2))
    val d: Collection<Long> = same(if (c) listOf(1) else setOf(2))
    val e: MutableList<CharSequence> = same(if (c) mutableListOf("s") else mutableListOf())
    println(listOf(a, b, d, e))
    val f = same(if (c) "s" else listOf(1))
    val g = run2 { when { c -> okOnly("s"); f is String -> 5; else -> listOf(1) } }
    println(listOf(f, g))
    val h: List<Long>? = listOrNull { if (c) listOf(1) else null }
    val i = run2 { if (c) null else listOf("i") }
    println(listOf(h?.first(), i?.first()?.length))
}

fun main() {
    arguments(true)
    arguments(false)
    val x: Net<String> = ok("x")
    val y: Net<String> = ok("y")
    println(plain(x))
    println(wider(x))
    println(listOf(ifs(x, true), ifs(x, false), first(x, true), first(x, false)))
    println(listOf(both(x, true), both(x, false)))
    println(listOf(nested(x, true), nested(x, false), nested(y, false)))
    println((0..3).map { whens(x, it) })
    val top: Net<CharSequence?> = run1 { if (x == y) okOnly("t") else okOnly(null) }
    println(top)
}
