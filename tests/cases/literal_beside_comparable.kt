import a.byte
import a.short
import a.number
import a.small

// A number that doesn't fit gives way from an imported function to the package's own. One with a sign can fit.
fun String.byte(x: Int) = "own"
fun String.short(x: Int) = "own"
fun String.number(x: Int) = "own"
fun String.small(x: Int) = "own"

fun main() {
    println("".byte(1000) + " " + "".byte(1 + 2) + " " + "".byte(-200) + " " + "".byte(+128))
    println("".short(100000) + " " + "".short(1 + 2) + " " + "".short(-(-32768)))
    println("".number(+1) + " " + "".number(-(-1)) + " " + "".number(-(128)) + " " + "".number(-(-128)) + " " + "".number(-(1 + 2)))
    println("".small(+1) + " " + "".small(+32767) + " " + "".small(+32768))
}
// FILE: a/A.kt
package a
fun String.byte(x: Comparable<Byte>) = "imported"
fun String.short(x: Comparable<Short>) = "imported"
fun String.number(x: Byte) = "imported"
fun String.small(x: Short?) = "imported"
