// REJECT: cannot infer type for type parameter 'T'
fun <T> make(): T = null as T
fun <T> makeNullable(): T? = null
fun main() = println("${makeNullable() ?: make()}")
