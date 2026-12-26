// REJECT: type argument is not within its bounds
// The first value of the lambda gives sortedBy its type, a Long that log(0) isn't one of.

inline fun <reified T> log(x: T): T = x

fun main() {
    println(listOf(5L).sortedBy { if (it > 9) it else log(0) })
}
