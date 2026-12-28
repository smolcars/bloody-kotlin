// REJECT: inferred type is String but Unit was expected
fun main() {
    val u: Unit = try { "a" } finally { return }
}
