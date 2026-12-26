// REJECT: but Long was expected
// The left side makes the fold's result a Long, which its lambda has to give.
fun main() {
    val stored: Long? = null
    val r = stored ?: listOf(1, 2).fold(0) { a, x -> if (x > a) x else a }
    println(r)
}
