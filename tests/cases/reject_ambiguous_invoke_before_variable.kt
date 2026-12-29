// REJECT: ambig
// Both `invoke` functions of the property take the arguments, so kotlinc doesn't look on for the variable.
class Invoked {
    operator fun invoke(a: Int, b: Any) = "one"
    operator fun invoke(a: Any, b: Int) = "two"
}
class A(val block: Invoked)
fun test(a: A, block: A.(Int, Int) -> String) = a.block(1, 2)
fun main() { println(test(A(Invoked())) { _, _ -> "variable" }) }
