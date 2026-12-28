// A sign belongs to the literal, also with parentheses between them: -(-2147483648) is the
// literal 2147483648, a Long, and -(2147483648) an Int.
const val POSITIVE = -(-2147483648)

fun kind(x: Int) = "Int"
fun kind(x: Long) = "Long"

fun branches(c: Boolean): Long {
    val x = if (c) -(-2147483648) else 3
    return x
}

fun defaults(x: Int = -(2147483648), y: Long = -(-2147483648)) = "$x $y"

fun main() {
    println("$POSITIVE ${branches(true)} ${branches(false)}")
    println(listOf(kind(-(-2147483648)), kind(-(2147483648)), kind(-(+2147483648)), kind(-(2147483648L)), kind(- -(-2147483648))))
    val byte: Byte = -(-(127))
    val signs: Byte = +(-(+(128)))
    val short: Short = -(0)
    val long: Long = -(-2147483648)
    val any: Any = -(-2147483648)
    println("$byte $signs $short $long $any ${any.javaClass}")
    println("${-(-2147483648) + 1} ${1 + -(-2147483648)} ${1 - (-2147483648)} ${-(2147483647 + 1)}")
    println(-(-0x80000000))
    println(when (2147483648L) { -(-2147483648) -> "a"; else -> "b" })
    println(defaults())
}
