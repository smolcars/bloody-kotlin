// A literal before a `!!` and a generic call are typed together with what is beside them.

fun <T> id(x: T): T = x
fun name(x: Any?) = "$x ${x?.let { it::class.simpleName }}"

fun main() {
    val c = "".isEmpty()
    val long = 7L
    val first = id((if (c) null else 1!!) ?: long)
    println(name(first))
    val second = id((if (!c) null else 1!!) ?: long)
    println(name(second))
    val any: Any? = id((if (!c) null else 1!!) ?: long)
    println(name(any))
    println(2L < (id(4) ?: -(-2147483648))!!)
}
