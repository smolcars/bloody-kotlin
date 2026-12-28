// REJECT: inside a critical section
// The member comes before the variable, although it can't be called here.
class Susp { suspend fun block() = "member" }
suspend fun test(a: Susp, block: Susp.() -> String) = synchronized(a) { a.block() }
fun main() {}
