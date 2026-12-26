// REJECT: nullable type
class Ref<T>(val ref: T)
fun f(r: Ref<*>): Any { val value = r.ref; return value::class }

fun main() {}
