// REJECT: inferred type is
fun take(u: Unit) = u
fun main() {
    take(try { 1u } catch (_: Exception) { 300 } finally { return })
}
