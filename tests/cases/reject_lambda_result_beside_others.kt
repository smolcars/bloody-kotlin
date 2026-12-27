// REJECT: inferred type is G<List<List<Int>>> but G<Long> was expected
// What map's lambda returns doesn't settle listOf's T, though it is an Int.
class G<T>(val get: (Long) -> T, val set: (T) -> String)
fun <T> g(get: (Long) -> T, set: (T) -> String): G<T> = G(get, set)
fun main() {
    println(listOf(g({ it }) { "$it" }, g({ listOf(listOf(1).map { x -> x }) }) { "$it" }).size)
}
