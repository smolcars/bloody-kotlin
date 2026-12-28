// REJECT: type mismatch: inferred type is
// An operator of unsigned literals has no type of its own yet, but it is no signed one.

fun main() {
    val c = "".isEmpty()
    val x = if (c) 1u + 2u else 1
    println(x)
}
