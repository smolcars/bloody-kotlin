// REJECT: Int but Char was expected
// After the error, the range is one of what it starts with.

fun <T> name(x: T) = x.toString()

fun main() {
    val ints = 1..'c'
    println(name(ints))
    val chars = 'a'..<3
    println(name(chars))
    val text: String = chars
    for (c in 'a'..3) println(name(c))
}
