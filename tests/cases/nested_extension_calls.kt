// Calls of a program's extensions beside the standard library's of their names, nested so deep
// that checking an argument twice for each would take hours.
import java.math.BigInteger
operator fun BigInteger.plus(o: BigInteger): BigInteger = add(o).add(BigInteger.ONE)
fun String.prependIndent(x: String, y: Int = 0) = "[$x$y$this]"
fun String.removePrefix(n: Double) = "double"
infix fun <A, B> A.to(b: B) = listOf(this, b)
fun main() {
    val b = BigInteger.TEN
    println(b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b + (b)))))))))))))))))))))))))
    val s = "s"
    println(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s.prependIndent(s)))))))))))))))))))))))))
    println(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s.removePrefix(s)))))))))))))))))))))))))
    println(s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s to (s)))))))))))))))))))))))))
}
