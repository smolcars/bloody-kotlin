import java.util.concurrent.Callable
fun <T> same(f: (T) -> Unit, g: () -> T) { f(g()) }
fun <T> two(a: T, f: (T) -> Unit) { f(a) }
fun <T> pair(a: T, b: T): List<T> = listOf(a, b)
fun <K, V> put(m: MutableMap<K, V>, k: K, v: V) { m[k] = v }
fun <T : Comparable<T>> top(a: T, f: (T) -> Boolean): Boolean = f(a)
fun interface Get<T> { fun get(): T }
fun <T> got(g: Get<T>, f: (T) -> Unit) { f(g.get()) }
fun <T> run2(c: Callable<T>, f: (T) -> Unit) { f(c.call()) }
fun main() {
    more()
    same({ x: Any -> println(x) }, { "a" })
    same({ x: Any? -> println(x) }, { null })
    same({ x: Number -> println(x) }, { 1 })
    same({ x: Long -> println(x) }, { 1 })
    same({ x: CharSequence -> println(x) }, { "b" })
    same({ x: List<Any> -> println(x) }, { listOf(1) })
    same({ x: List<Long> -> println(x) }, { listOf(1) })
    same({ x: Collection<*> -> println(x) }, { listOf("c") })
    same({ x: Comparable<*> -> println(x) }, { if (System.nanoTime() > 0) 1 else "a" })
    same({ f: () -> Any -> println(f()) }, { { "d" } })
    same({ f: suspend () -> Unit -> println(f is Any) }, { { } })
    same({ m: Map<String, List<Number>> -> println(m) }, { mapOf("a" to listOf(1, 2.0)) })
    same({ m: MutableList<in Int> -> m.add(1); println(m) }, { mutableListOf<Any>("e") })
    two(1) { x: Long -> println(x) }
    two(listOf(1)) { x: List<Number> -> println(x) }
    println(pair(1, "a")); println(pair<Any>(listOf(1), "b"))
    put(HashMap<String, Any>(), "a", 1)
    println(top(1) { x: Int -> x > 0 }); println(top(1L) { x -> x > 0 })
    got({ "f" }) { x: CharSequence -> println(x) }
    run2({ "g" }) { x: Any -> println(x) }
    run2(Callable { 3 }) { x: Int -> println(x) }
    val u: List<UInt> = pair(1u, 2u); println(u)
    two({ 1 }) { x: Function<Any> -> println(x is Any) }
    same({ x: Array<out Any> -> println(x.size) }, { arrayOf("h") })
    same({ x: Nothing? -> println(x) }, { null })
}
fun more() {
    same({ x: MutableList<Any> -> println(x) }, { mutableListOf(1) })
    same({ x: MutableList<out Any> -> println(x) }, { mutableListOf<Int>(1) })
    same({ x: MutableMap<String, Long> -> println(x) }, { mutableMapOf("a" to 1) })
    same({ x: java.util.ArrayList<String?> -> println(x) }, { java.util.ArrayList(listOf("a")) })
    same({ x: Array<Any> -> println(x.size) }, { arrayOf("a") })
    two({ x: Int -> x }) { x: Function<Int> -> println(x is Any) }
    same({ x: Class<*> -> println(x) }, { "a".javaClass })
    same({ x: Class<out Any> -> println(x) }, { String::class.java })
    same({ x: MutableList<String> -> println(x) }, { java.util.Collections.emptyList() })
    same({ x: Any -> println(x) }, { })
    same({ x: Unit -> println(x) }, { 1 })
}
