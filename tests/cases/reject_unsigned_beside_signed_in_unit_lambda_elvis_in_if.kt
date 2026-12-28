// REJECT: inferred type is
fun f(c: Boolean, s: String?): () -> Unit = { if (c) { s ?: if (c) 1u else 300 } }
fun main() = f(true, null)()
