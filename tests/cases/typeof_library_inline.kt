import kotlin.reflect.*
fun main() { println(mk<List<String?>>("x").f()); println(direct<Map<Int, Array<Long>>>()); println(fn { a: Int -> a.toString() }); println(direct<String?>() == typeOf<String?>()) }
// FILE: lib/Lib.kt
import kotlin.reflect.*
class Holder(val a: String, val f: () -> KType)
inline fun <reified T> mk(n: String): Holder = Holder(n) { typeOf<T>() }
inline fun <reified T> direct(): KType = typeOf<T>()
inline fun <reified A, reified R> fn(noinline body: (A) -> R): List<KType> = listOf(typeOf<A>(), typeOf<R>())
