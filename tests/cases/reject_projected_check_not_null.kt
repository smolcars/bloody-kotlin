// REJECT: 1:35: projections are not allowed on type arguments
fun main() { println(checkNotNull<in String>("a") { "message" }) }
