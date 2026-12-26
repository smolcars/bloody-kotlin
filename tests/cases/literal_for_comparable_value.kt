// REJECT: inferred type is Int but Comparable<Long> was expected
// Only a call's argument converts so.
val x: Comparable<Long> = 1
fun main() = println(x)
