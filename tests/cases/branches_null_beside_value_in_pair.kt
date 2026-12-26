// null to emptyMap() takes what it doesn't say itself from the other branches' Pair.
fun main() {
    for (z in 0..3) {
        val (n, p) = when (z) { 0 -> "a" to mapOf("a" to 1); 1 -> "b" to emptyMap(); 2 -> null to emptyMap(); else -> null to mapOf("b" to 2) }
        println(n?.length)
        println(p.values.sum())
        val q = if (z == 0) null to emptyList() else 1 to listOf("a")
        println(q.first?.plus(1))
        println(q.second.firstOrNull()?.length)
    }
}
