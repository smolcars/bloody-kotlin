// REJECT: inferred type is UInt but Int was expected
fun f(c: Boolean): () -> Unit = { if (c) { (if (c) 1u else 300)!! } }
fun main() = f(true)()
