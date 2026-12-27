// A literal, and one that calls pass on, is enough for a call that ends a lambda to be inferred
// before the lambda after it.
class Acc(val a: Long, val b: String?, val c: List<Int>)
class G<T>(val get: (Acc) -> T, val set: (T) -> String) { fun r(a: Acc) = set(get(a)) }
fun <T> g(get: (Acc) -> T, set: (T) -> String): G<T> = G(get, set)
fun <T> one(get: (Acc) -> T, set: (T) -> String): T { val t = get(acc); println(set(t)); return t }
fun <T> id(x: T): T = x
fun d(x: Any?) = "any"
fun d(x: List<*>) = "list"
fun d(x: Map<*, *>) = "map"
val acc = Acc(1, "b", listOf(3, 4))
fun main() {
    println(listOf(g({ it.a }) { d(it) }, g({ mapOf(1 to 2) }) { d(it) }).map { it.r(acc) })
    println(listOf(g({ it.a }) { d(it) }, g({ mapOf(1 to 2, it.a to 4) }) { d(it) }).map { it.r(acc) })
    println(listOf(g({ mapOf("k" to 1) }) { d(it) + it["k"] }, g({ listOf(id(1)) }) { d(it) + it[0] }).map { it.r(acc) })
    println(listOf(g({ if (it.a > 0) mapOf(id(1) to 2) else null }) { d(it) }, g({ it.b }) { d(it) }).map { it.r(acc) })
    println(listOf(g({ it.c.map { x -> listOf(x) } }) { d(it) + it[0][0] }, g({ it.a }) { d(it) }).map { it.r(acc) })
    // T of the second one is an Any here, as listOf's.
    println(listOf(one({ it.a }) { d(it) }, one({ listOf(1 to 2) }) { d(it) + (it is List<*>) }))
    println(listOf(one({ it.b }) { d(it) }, one({ listOf(it.a to 1) }) { d(it) + (it is List<*>) }))
    println(listOf(one({ setOf(it.b to it.a) }) { d(it) + it.first().first }, one({ listOf(it.b to it.a) }) { d(it) + it[0].second }))
    println(listOf(one({ it.a }) { d(it) }, one({ mapOf("k" to 1) }) { d(it) + it["k"] }))
}
