// REJECT: cannot infer type for type parameter 'T'
// What the first list holds says nothing about the emptyList beside a number.

fun main() {
    val c = "".isEmpty()
    val long = 7L
    val a: List<Any>? = if (c) listOf(1) else listOf("a")
    val all = a ?: ((if (c) long else -(-2147483648)) ?: emptyList())
    println(all)
}
