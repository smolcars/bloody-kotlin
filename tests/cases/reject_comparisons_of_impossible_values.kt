// A value that is null and can't be is still compared as what it's declared as.
// CASE: a String and a number in a when
// REJECT: incompatible types String and Int
fun f(x: String): Int = when (x) { null -> when (x) { 1 -> 1; else -> 2 }; else -> 7 }
fun main() { println(f("")) }
// CASE: a String and a number
// REJECT: operator '==' cannot be applied to String and Int
fun f(x: String): Int { if (x == null) { if (x == 1) return 1 }; return 0 }
fun main() { println(f("")) }
// CASE: an Int and a Long
// REJECT: operator '==' cannot be applied to Int and Long
fun f(x: Int): Int { if (x == null) { if (x == 1L) return 1 }; return 0 }
fun main() { println(f(1)) }
// CASE: an enum entry and an object
// REJECT: incompatible types E and C
enum class E { X }
object C
fun f(x: E): Int = when (x) { null -> when (x) { C -> 1; else -> 2 }; else -> 3 }
fun main() { println(f(E.X)) }
// CASE: a property
// REJECT: operator '==' cannot be applied to String and Int
class P(val s: String)
fun f(p: P): Int { if (p.s == null) { if (p.s == 1) return 1 }; return 0 }
fun main() { println(f(P(""))) }
