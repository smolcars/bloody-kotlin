// REJECT: type mismatch: inferred type is
// A call of such an operator is typed with the other branch.

fun <T> id(x: T): T = x

fun main() {
    val c = "".isEmpty()
    val x = if (c) id(1u shl 2) else 1
    println(x)
}
