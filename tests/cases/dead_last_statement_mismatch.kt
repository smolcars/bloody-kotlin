// REJECT: was expected
// A String is expected of the last statement of a branch that throws before it too.
fun f(c: Boolean): String = if (c) "a" else { throw Exception("x"); 5 }

fun main() = println(f(true))
