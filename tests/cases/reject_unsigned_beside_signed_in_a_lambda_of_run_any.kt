// REJECT: inferred type is UInt but Int was expected
fun f(c: Boolean, d: Boolean): Any = run<Any> { if (c) { if (d) 1u else 300 } }
fun main() { println(f(true, true)) }
