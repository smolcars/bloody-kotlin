// REJECT: 5:13: unresolved or unsupported type: T
// The type parameters of a property end with it, also after a getter.
context(x: T)
val <T> first: T get() = x

val second: T? = null

fun main() = println(second)
