// A program's own rangeTo ends the range of an Int with a Char, beside the ranges of the library.

operator fun Int.rangeTo(c: Char) = "$this to $c"

fun main() {
    println(1..'c')
    println('a'..'c')
    println(1..3L)
    println('a'..<'c')
    println(5 in 1..9)
}
