// REJECT: inferred type is UInt but Int was expected
fun f(c: Boolean): () -> Unit = { if (c) { throw Exception() } else { try { if (c) 1u else 300 } finally { } } }
fun main() = f(false)()
