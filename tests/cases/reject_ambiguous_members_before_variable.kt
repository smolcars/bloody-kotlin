// REJECT: ambig
// Both members take the arguments, so kotlinc doesn't look on for the variable.
class Amb {
    fun block(a: Int, b: Any) = "one"
    fun block(a: Any, b: Int) = "two"
}
fun test(a: Amb, block: Amb.(Int, Int) -> String) = a.block(1, 2)
fun main() { println(test(Amb()) { _, _ -> "value" }) }
