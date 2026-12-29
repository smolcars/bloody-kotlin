// REJECT: can only be called from a coroutine
// The member comes before the variable, although it can't be called here.
class Susp { suspend fun block() = "member" }
fun test(a: Susp, block: Susp.() -> String) = a.block()
fun main() { println(test(Susp()) { "value" }) }
