// REJECT: argument type mismatch
// Neither the member nor the function value takes the argument. kotlinc says NONE_APPLICABLE, ours names the member's.
class Neither { fun block(a: String) = "member" }
fun neither(xs: List<Neither>, block: Neither.(Int) -> String) = xs[0].block(1.5)

fun main() = println(neither(listOf(Neither())) { "value" })
