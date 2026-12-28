// REJECT: inferred type is UInt but Int was expected
fun runUnit(f: () -> Unit) = f()
fun main() { runUnit { try { 1u } catch (_: Exception) { 300 } } }
