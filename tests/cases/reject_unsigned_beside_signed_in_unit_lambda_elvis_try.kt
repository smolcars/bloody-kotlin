// REJECT: inferred type is UInt but Int was expected
fun f(s: String?): () -> Unit = { s ?: try { 1u } catch (e: Exception) { 300 } }
fun main() = f(null)()
