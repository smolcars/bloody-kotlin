// The overload is chosen without the type that is expected of the call. A String only suggests one
// for what is added to it.

fun <T> id(x: T): T = x
fun <T> orNull(x: T): T? = x
fun size(x: Long): Int = 1
fun size(x: Any): String = "any"

fun main() {
    println("s" + size(id(orNull(-3) ?: 0)))
    println("s" + size(if ("".isEmpty()) id(3) else 4))
    println("s" + size(id("z")))
}
