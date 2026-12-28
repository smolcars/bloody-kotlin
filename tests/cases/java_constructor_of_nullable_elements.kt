// A constructor of a Java class takes a list of nullable elements where a list of others is
// expected, as Java doesn't say whether they may be null.

import java.util.ArrayList

fun first(l: List<String>) = l.size
fun ofNullable(s: String?): Int = first(ArrayList(listOf(s)))

fun main() {
    println(ofNullable("a"))
    println(ofNullable(null))
    println(first(java.util.LinkedList(listOf("b", null, "c"))))
}
