// REJECT: 2:37: projections are not allowed on type arguments
// requireNotNull is a function like others: its type argument is no projection.
fun main() { println(requireNotNull<out String>("a")) }
