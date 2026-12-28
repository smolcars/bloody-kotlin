// REJECT: 6:13: unresolved reference: T
// The type parameters of a property end with it, also after a getter.
context(x: T)
val <T> first: T get() = x

val second: T? = null

fun main() = println(second)
