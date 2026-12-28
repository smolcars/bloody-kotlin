// REJECT: inferred type is UInt but Int was expected
fun f(d: Boolean) {
    try { when { d -> 1u; !d -> 300 } } catch (e: Exception) { }
}
fun main() = f(true)
