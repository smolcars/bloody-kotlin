// REJECT: can only be called from a coroutine
// The variable comes before the member of an implicit receiver, although it can't be called here.
class Named { fun block(a: Named) = "member" }
fun test(block: suspend Named.() -> String) = with(Named()) { block(this) }
fun main() { println(test { "value" }) }
