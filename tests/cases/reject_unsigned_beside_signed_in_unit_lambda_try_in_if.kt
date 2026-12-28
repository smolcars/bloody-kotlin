// REJECT: inferred type is UInt but Int was expected
// Alone in its branch, the try is a statement.
fun f(c: Boolean): () -> Unit = { if (c) { try { if (c) 1u else 300 } finally { } } }
fun main() = f(true)()
