// An imported extension that can't take the receiver leaves the call to the standard library's.
import u.first
import u.flatten
import u.toList
import u.toMap

fun main() {
    println(listOf(listOf(1), listOf(2)).flatten())
    println(listOf(mapOf(1 to 2)).flatten())
    println(listOf("ab", "c").map { it.toList() }.flatten().toSet())
    println((1 to 2).toList())
    println((1 to listOf(2)).toList())
    println(listOf(1 to 2).toMap())
    println(listOf(1 to "2").toMap())
    println(listOf(setOf(1)).first())
    println(listOf(setOf("a")).first())
}
// FILE: U.kt
package u
fun <K, V> List<Map<K, V>>.flatten(): Map<K, V> = fold(emptyMap()) { a, b -> a + b }
fun <T> Pair<T, List<T>>.toList(): List<T> = second + first
fun <A> List<Pair<A, Int>>.toMap(): Map<A, String> = associate { it.first to "x" + it.second }
fun <T : Number> List<Set<T>>.first(): Set<T> = emptySet()
