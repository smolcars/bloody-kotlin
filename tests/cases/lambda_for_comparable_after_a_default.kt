// CASE: value that returns the same
class M { fun take(p: String = "", f: Comparable<Long>) = "member" }
fun go(take: M.(() -> Int) -> String) = M().take { 1 }
fun main() = println(go { "value" })

// CASE: annotation
class M { fun take(p: String = "", f: Annotation) = "member" }
fun go(take: M.(() -> Class<*>) -> String) = M().take { Deprecated::class.java }
fun main() = println(go { "value" })

// CASE: value that returns another type
// REJECT: type mismatch
class M { fun take(p: String = "", f: Comparable<Long>) = "member" }
fun go(take: M.(() -> String) -> String) = M().take { 1 }
fun main() = println(go { "value" })

// CASE: beside a function of a library
fun repeat(times: Long, p: String = "own", f: Comparable<Long>) { println("$p $times") }
fun main() { repeat(run({ 2 })) { 1 } }
