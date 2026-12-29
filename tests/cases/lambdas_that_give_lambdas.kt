// The lambda at the end of another one takes its parameters from what the other arguments and the place of the call say.
fun kind(x: Any?): String = if (x == null) "null" else x::class.java.simpleName + " " + x

fun <T> later(f: () -> T): T = f()
fun <A, B> steps(first: A, next: (A) -> (A) -> B): B = next(first)(first)
fun <A, B> both(make: () -> (A) -> B, value: A): B = make()(value)
fun <A, B> curried(f: (A) -> (B) -> A, a: A, b: B): A = f(a)(b)
fun <T> chosen(first: T, second: T, second2: () -> T): T = if (first == second) second2() else second2()
fun <A, B, C> three(a: A, f: (A) -> (B) -> C, b: B): C = f(a)(b)
fun <K, V> table(vararg entries: Pair<K, V>): Map<K, V> = entries.toMap()
class Shelf<T>(val item: T) {
    fun <R> with(make: (T) -> (T) -> R): R = make(item)(item)
    fun <R> self(make: Shelf<T>.() -> Shelf<T>.() -> R): R = make()(this)
}

fun wanted(b: Boolean) {
    val adder: (Int) -> Int = later { { it + 1 } }
    println(adder(1))
    val long: (Int) -> Long = later { { 1 } }
    println(kind(long(1)))
    val deep: (Int) -> (String) -> Int = later { { n -> { it.length + n } } }
    println(deep(1)("ab"))
    val receiver: String.() -> Int = later { { length } }
    println("abc".receiver())
    val none: () -> Unit = later { { 5 } }
    println(kind(none()))
    val twice: () -> () -> Long = later { later { { { 3 } } } }
    println(kind(twice()()))
    val maybe: ((Int) -> Int)? = later { { it * 2 } }
    println(maybe?.invoke(4))
    val x: Any = later { { 1 } }
    println((x as () -> Any?)())
    val list: List<(Int) -> Int> = listOf(later { { it + 1 } }, later { { it - 1 } })
    println(list.map { it(10) })
    val map: Map<String, List<(Int) -> Int>> = mapOf("a" to later { listOf({ it + 1 }) })
    println(map["a"]!!.first()(1))
}

fun fromArguments() {
    println(steps(3) { a -> { b -> a * b } })
    println(steps("x") { a -> { a + it } })
    println(steps(3) { { it.toString() + "!" } })
    println(both({ { it + 1 } }, 5))
    println(both({ { x -> x.length } }, "four"))
    println(curried({ a -> { b -> a + b.length } }, 1, "abc"))
    println(kind(curried({ a -> { b -> if (b) a else 7 } }, 1L, false)))
    println(three(2, { a -> { b -> "$a$b" } }, 'c'))
    println(chosen({ x: Int -> x + 1 }, { x -> x + 2 }) { { x -> x + 3 } }(1))
    println(Shelf("abc").with { a -> { b -> a.length + b.length } })
    println(Shelf("abc").self { { item + this@self.item } })
    println(table("a" to { x: Int -> x + 1 }, "b" to later { { x: Int -> x + 2 } }).values.map { it(1) })
}

fun alone() {
    val f = later { { 1 } }
    println(kind(f()))
    val g = later { { x: Int -> { y: Int -> x + y } } }
    println(g(1)(2))
    val h = steps(1) { a -> { b -> { c: Int -> a + b + c } } }
    println(h(3))
}

// Smart casts, captured values, receivers and labels of the outer lambda are there in the inner one.
class Counter(var n: Int) { fun up() = ++n }
fun <T, R> on(x: T, f: T.() -> R): R = x.f()
fun surroundings(o: Any?, b: Boolean): String {
    val a = run { if (o !is String) return "no"; { o.length } }
    val c = on(Counter(1)) { { up(); up() } }
    val d = on(Counter(5)) { val m = up(); { n + m } }
    val e = later { val s = o as String; val f: (Int) -> Char = later { { s[it] } }; f }
    val f = listOf(1, 2).map { x -> listOf(3).map { y -> { z: Int -> x + y + z } } }
    val g: (Int) -> Int = later { later { n@{ x -> if (x > 1) return@n x * 2 as Int; x } } }
    return "${a()} ${c()} ${d()} ${e(1)} ${f.flatten().map { it(1) }} ${g(4)}"
}

fun main() {
    wanted(true)
    fromArguments()
    alone()
    println(surroundings("abc", true))
    println(surroundings(1, true))
}
