// REJECT: inferred type is UInt but Int was expected
fun f(c: Boolean, d: Boolean) {
    if (c) { when { d -> 1u; !d -> 300 } } else 300
}
fun main() = f(true, true)
