// REJECT: none of the following candidates is applicable
// The operand of the first `rem` fits no overload. The functions after it are right.

fun <T> id(x: T): T = x
fun <T> maybe(x: T): T? = x

fun wrong(n: Int, short: Short) {
    println(n % when (n) { 5 -> maybe(1.5)!!; else -> id(id(short)) })
}

fun right(byte: Byte) {
    println(byte >= (maybe(-3) ?: 1!!))
    println(1.5 + (maybe(id(1)) ?: maybe(1)!!))
    println((try { id(3L) } catch (e: Exception) { id(1) }) in 0..9)
}

fun main() {
    wrong(4, 2)
    right(1)
}
