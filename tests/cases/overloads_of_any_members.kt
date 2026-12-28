data class P(val n: Int) { fun equals(o: String) = o == "$n"; fun toString(x: Int) = "x$x"; fun Int.hashCode() = 5 }
interface Q { fun equals(o: String): Boolean; fun hashCode(x: Int): Int }
class Qi : Q { override fun equals(o: String) = true; override fun hashCode(x: Int) = 3 }
data class R(val q: Q, val n: Int) : Q by q
@JvmInline value class V(val q: Q) : Q by q
@JvmInline value class W(val n: Int)
open class B { fun equals(o: String) = true }
data class S(val n: Int) : B()
data object T : B() { fun equals(n: Int) = true }
data class U(val n: Int) { override fun equals(other: Any?) = false }
typealias A = Any
data class X(val n: Int) { override fun equals(other: A?) = false }
fun main() {
    val q = Qi()
    println(listOf(P(1) == P(1), P(1).equals("1"), P(1).equals(2), P(1).hashCode(), P(1)))
    println(listOf(R(q, 1) == R(q, 1), R(q, 1).equals(""), R(q, 1).hashCode(1), V(q) == V(q), V(q).equals(""), W(1) == W(1), W(1) == W(2)))
    println(listOf(S(1) == S(1), S(1).equals("a"), T == T, T.equals(1), U(1) == U(1), X(1) == X(1), T, S(2)))
}
