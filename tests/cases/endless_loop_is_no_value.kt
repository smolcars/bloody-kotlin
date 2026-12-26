// REJECT: was expected
// A branch that ends in an endless loop is a Unit, not a Nothing, though it never
// ends: a String is expected of it.
fun f(c: Boolean): String = if (c) "a" else { while (true) { println() } }

fun main() = println(f(true))
