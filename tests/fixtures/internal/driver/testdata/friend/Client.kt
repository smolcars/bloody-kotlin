package sample.tools

import java.util.Arrays.*

fun main() {
    val values = intArrayOf(2, 1)
    sort(values)
    check(values.first() == 1)
    check(sort("abc") == "cba")
    check(sample.tools.transform("abc") { it.length.toString() } == "3")
}
