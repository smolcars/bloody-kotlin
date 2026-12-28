// A call on the left of a nested ?: takes its type argument from the branches before it.
interface P
interface Q
class A : P, Q { override fun toString() = "A" }
class B : P, Q { override fun toString() = "B" }

fun main() {
    for (c in listOf(true, false)) for (d in listOf(true, false)) {
        val x = (if (c) null else if (d) listOf(1) else listOf("b")) ?: ((if (d) emptyList() else null) ?: listOf("a"))
        println(x)
        val y = (if (c) null else if (d) listOf(A()) else listOf(B())) ?: ((when { d -> mutableListOf() else -> null }) ?: listOf(A()))
        println(y)
        val z = (try { 300 } catch (_: Exception) { 1u!! }) ?: ((if (c) 300 else -(-2147483648)) ?: "t")
        println(z)
    }
}
