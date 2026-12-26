// REJECT: none of the 2 candidates for 'send' takes (Int)
// Integer literals in every branch fit a Short as well as a Long.

fun <T> id(x: T): T = x
fun send(x: Short) = println("Short $x")
fun send(x: Long) = println("Long $x")

fun main() {
    send(if (System.nanoTime() > 0) 1 else id(2))
}
