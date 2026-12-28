// REJECT: 3:35: type mismatch: inferred type is Int? but Int was expected
// `plus(Int)` is the one that takes the number, but for null.

fun sum(n: Int, m: Int?) = n.plus(m)

fun main() {
    println(sum(1, 2))
}
