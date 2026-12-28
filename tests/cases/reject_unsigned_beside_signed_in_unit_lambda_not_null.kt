// REJECT: inferred type is Int but UInt was expected
fun runUnit(f: () -> Unit) = f()
fun f(c: Boolean) = runUnit { (if (c) 1 else 1u)!! }
fun main() { f(true) }
