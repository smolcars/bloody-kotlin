// REJECT: nullable type
class Ref<T>(val ref: T) { fun find(): T? = ref }
fun f(r: Ref<*>) = r.find()::class

fun main() {}
