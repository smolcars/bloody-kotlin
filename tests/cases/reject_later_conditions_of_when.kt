// The body of a `when` branch runs where any of its conditions holds, so it knows nothing that only one of them says. An assignment in a later condition ends what the earlier ones say.
// CASE: the body after a check for another class
// REJECT: unresolved reference: length
fun f(x: Any): Int = when (x) { !is String, "" -> x.length; else -> 1 }
fun main() { println(f(1)) }
// CASE: the body after null
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver of type String?
fun f(x: String?): Int = when (x) { null, "" -> x.length; else -> 1 }
fun main() { println(f(null)) }
// CASE: the body of a check that failed before
// REJECT: unresolved reference: p
interface P { fun p(): Int }
interface Q
fun f(x: Any): Int = when (x) { !is P, !is Q -> x.p(); else -> 1 }
fun main() { println(f(1)) }
// CASE: the branches after a nullable class
// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver of type String?
fun f(x: Any?): Int = when (x) { !is String?, "" -> 0; else -> x.length }
fun main() { println(f(null)) }
// CASE: the condition before the check
// REJECT: unresolved reference: length
fun f(x: Any): Int = when (x) { x.length, !is String -> 0; else -> 1 }
fun main() { println(f(1)) }
// CASE: an assignment in a later condition
// REJECT: unresolved reference: length
fun f(start: Any): Int { var x = start; return when (x) { !is String, run { x = 1; "" } -> 0; else -> x.length } }
fun main() { println(f("text")) }
// CASE: the code after a branch that goes on
// REJECT: unresolved reference: length
fun f(x: Any): Int { when (x) { !is String, "" -> println("no text") }; return x.length }
fun main() { println(f(1)) }
