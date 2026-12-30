// Function values that Java methods don't take: the parameter is a functional interface of the type arguments of the receiver.
// CASE: a consumer of an Optional
// REJECT: type mismatch
fun main() { val f: (String) -> Unit = { println(it) }; java.util.Optional.of(1).ifPresent(f) }
// CASE: a consumer of a Stream
// REJECT: type mismatch
fun main() { val f: (String) -> Unit = { println(it) }; listOf(1).stream().forEach(f) }
// CASE: a predicate of a MutableList
// REJECT: type mismatch
fun main() { val g: (String) -> Boolean = { true }; mutableListOf(1).removeIf(g) }
// CASE: a function of a Stream whose result is inferred
// REJECT: cannot infer type
// REJECT: type mismatch
fun main() { val h: (String) -> Int = { 1 }; println(listOf(1).stream().map(h).count()) }
