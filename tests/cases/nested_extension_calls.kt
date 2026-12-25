// Calls of a program's extensions beside the standard library's of their names, nested so deep
// that checking an argument twice for each would take hours.
import java.math.BigInteger
operator fun BigInteger.plus(o: BigInteger): BigInteger = add(o).add(BigInteger.ONE)
fun String.prependIndent(x: String, y: Int = 0) = "[$x$y$this]"
fun String.removePrefix(n: Double) = "double"
infix fun <A, B> A.to(b: B) = listOf(this, b)
operator fun <K, V> Map<K, V>.plus(o: Map<K, V>): Map<K, V> = LinkedHashMap(this).also { it.putAll(o) }
operator fun <T> Set<T>.plus(o: Collection<T>): Set<T> = LinkedHashSet(o).also { it.addAll(this) }
fun main() {
    val m = mapOf(Pair(1, "a"))
    println(m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (m + (mapOf(Pair(2, "b")))))))))))))))))))))))))))
    println(m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (m.keys + (setOf(2))))))))))))))))))))))))))
    val b = BigInteger.TEN
    println(b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b)))))))))))))))))))))))))
    val s = "s"
    println(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s)))))))))))))))))))))))))
    println(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s)))))))))))))))))))))))))
    println(s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s)))))))))))))))))))))))))
}
