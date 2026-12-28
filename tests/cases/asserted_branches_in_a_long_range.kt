// The contains of a Long range takes a Long, also of branches before a !!.
fun <T> id(x: T): T = x
fun <T> nothing(): T? = null

fun main() {
    val l = 5L
    for (c in listOf(true, false)) {
        println((if (c) id(1) else id(2))!! in 1..l)
        println((if (c) id(1) else id(9))!! !in 1..l)
        println((nothing() ?: 1)!! in 1..l)
        println((if (c) run { 1 } else 2)!! in 1L..9L)
        println(when { (if (c) id(1) else id(2))!! in 1..l -> "in"; else -> "out" })
        println((if (c) 1 else 7)!! in l downTo 0)
        println((nothing() ?: 1)!! in l downTo 0)
    }
}
