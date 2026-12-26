// REJECT: nullable type
fun f(r: MutableList<*>) = r.first()::class

fun main() {}
