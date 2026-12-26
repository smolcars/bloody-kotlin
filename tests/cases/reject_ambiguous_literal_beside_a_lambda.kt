// REJECT: ambiguous call: 2 candidates for 'put' take
// Neither overload is more specific for a lambda without parameters, whatever the type of
// the literal beside it is.

fun <T> id(x: T): T = x
fun put(x: Long, y: () -> Any?) = println("Long $x ${y()}")
fun put(x: Any?, y: (Int) -> Any?) = println("Any $x ${y(1)}")

fun main() {
    val size: Long? = null
    put(size ?: id(1)) { "a" }
}
