import a.*

// A number that doesn't fit gives way from an imported function to the package's own.
fun String.byte(x: Int) = "own"
fun String.short(x: Int) = "own"

fun main() {
    println("".byte(1000) + " " + "".byte(1 + 2) + " " + "".byte(-200))
    println("".short(100000) + " " + "".short(1 + 2))
}
// FILE: a/A.kt
package a
fun String.byte(x: Comparable<Byte>) = "imported"
fun String.short(x: Comparable<Short>) = "imported"
