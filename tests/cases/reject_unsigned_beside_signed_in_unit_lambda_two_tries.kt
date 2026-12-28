// REJECT: inferred type is UInt but Int was expected
fun f(c: Boolean): () -> Unit = { if (c) { try { 1u } finally { } } else { try { 300 } finally { } } }
fun main() = f(true)()
