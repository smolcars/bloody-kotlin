// REJECT: inferred type is G<List<Pair<Long, Int>>> but G<Pair<Long, Int>> was expected
// The literal in listOf(it to 1) leaves T of the first g to listOf, which takes
// that of the second g: its it to 1 is inferred by itself.
class G<T>(val get: (Long) -> T, val set: (T) -> String)
fun <T> g(get: (Long) -> T, set: (T) -> String): G<T> = G(get, set)
fun main() {
    println(listOf(g({ listOf(it to 1) }) { "$it" }, g({ it to 1 }) { "$it" }).size)
}
