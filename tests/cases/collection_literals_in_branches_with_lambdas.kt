// CASE: collection literals that a lambda of the same call takes, in a branch and where an overload is chosen
// OPTIONS: -XXLanguage:+CollectionLiterals -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
fun <T> id(t: T): T = t
fun <T> last(a: T, b: T): T = b
fun <T> same(a: T, f: (T) -> T): T = f(a)
fun <T, R> conv(a: T, f: (T) -> R): R = f(a)
fun <A> pq(a: A, g: () -> A, f: (A) -> Unit): A { f(a); f(g()); return a }
fun <A, B> chain(a: A, f: (A) -> B, g: (B) -> A): B = f(g(f(a)))
fun show(x: Any?) = println(x)
fun show(x: String) = println("s$x")
fun whole(c: Boolean) = if (c) "s" else listOf(1).fold([1, 2]) { a, b -> a + b }
fun declared(c: Boolean): Any = when { c -> "s"; else -> same([1, 2]) { it } }
fun caught(): Any = try { listOf(1).fold([1, 2]) { a, b -> a + b } } catch (e: Exception) { "s" }
fun text(c: Boolean) = "${if (c) "s" else same([1, 2]) { it }}" + if (c) "s" else same([1, 2]) { it }
fun branches(c: Boolean) {
    val r = last(mutableListOf(3), if (c) same([1, 1]) { it } else [2, 2])
    println(r)
    val sizes = listOf(if (c) with([1, 2]) { size } else null)
    println(sizes)
    val first = id(if (c) with(["x"]) { get(0) } else null)
    println(first?.length)
    val mixed = listOf(id(if (c) "s" else with([1, 2]) { size }), "a")
    println(mixed[0])
    println(listOf<Any>("a", if (c) "s" else same([1, 2]) { it }))
    println(run<Any?> { if (c) "s" else listOf(1).fold([1, 2]) { a, b -> a + b } })
    val all = mutableListOf<Any>()
    all.add(if (c) "s" else same([1, 2]) { it })
    println(all)
}
fun main() {
    println(whole(false))
    println(declared(false))
    println(caught())
    println(text(false))
    branches(true)
    branches(false)
    println(last(setOf(9), conv([1, 2]) { [it, it] }))
    println(last(1, pq([1], { listOf(3) }) { println(it.get(0)) }))
    println(last(setOf("a"), chain(["a"], { x -> setOf(x.get(0)) }) { it.toList() }))
    show(last(setOf(9), conv([1, 2]) { [it, it] }))
}
