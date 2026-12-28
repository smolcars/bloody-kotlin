// REJECT: Char
// Nor is a value in a range from a Long to a Char.

fun f(i: Long) = 5 in i..'c'

fun main() = println(f(1L))
