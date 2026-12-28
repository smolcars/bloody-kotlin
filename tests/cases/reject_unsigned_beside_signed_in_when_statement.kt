// REJECT: inferred type is UInt but Int was expected
// The value is dropped, but its type is still inferred.
fun f(c: Boolean) { when (c) { true -> 1u; false -> 300 } }
fun main() { f(true) }
