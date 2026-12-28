// REJECT: inferred type is UInt but Int was expected
// The value is dropped, but its type is still inferred.
fun f(c: Boolean) { try { 1u } catch (_: Throwable) { 300 } }
fun main() { f(true) }
