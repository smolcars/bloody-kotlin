// The right side of == is an Any?, also where a generic call isn't all of it.

@Suppress("UNCHECKED_CAST")
fun <T> cast(x: Any?): T = x as T

class Row(val value: Any?) {
    @Suppress("UNCHECKED_CAST")
    operator fun <T> get(i: Int): T = value as T
}

fun main() {
    val long = 3L
    println(long == cast(3L)!!)
    println(long == cast(3)!!)
    println(long == Row(3L)[0])
    println(3 == Row(null)[0])
}
