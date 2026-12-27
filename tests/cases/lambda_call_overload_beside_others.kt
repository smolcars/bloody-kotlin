// What a call that ends a lambda returns is inferred before the next lambda only if each of its
// variables has its value by itself: that decides which d the next one calls.
import kotlin.reflect.typeOf
class Acc(val a: Long, val b: String?, val c: List<Int>)
class G<T>(val get: (Acc) -> T, val set: (T) -> String) { fun r(a: Acc) = set(get(a)) }
fun <T> g(get: (Acc) -> T, set: (T) -> String): G<T> = G(get, set)
class Box<T>(val v: T)
fun <T> box(v: T) = Box(v)
fun d(x: Any?) = "any"
fun d(x: List<*>) = "list"
fun d(x: Box<*>) = "box"
inline fun <reified T> T.ty() = typeOf<T>().toString().replace("java.util.","").replace("java.lang.","").replace(" (Kotlin reflection is not available)","").replace("kotlin.collections.", "").replace("kotlin.", "")
val acc = Acc(1, "b", listOf(3, 4))
fun main() {
    println("1 " + listOf(g({ it.a as Any }) { d(it) }, g({ listOf(it.a to 1) }) { d(it) + it.ty() }).map { it.r(acc) })
    println("2 " + listOf(G<Any?>({ it.a }) { d(it) }, G({ listOf(it.a to 1) }) { d(it) + it.ty() }).map { it.r(acc) })
    println("3 " + listOf(g({ listOf(it.a to 1) }) { d(it) + it.ty() }, G<Any?>({ it.a }) { d(it) }).map { it.r(acc) })
    println("4 " + listOf(G<Any?>({ it.a }) { d(it) }, G({ box(box(it.a)) }) { d(it) + it.ty() }).map { it.r(acc) })
    println("5 " + mapOf("x" to G<Any?>({ it.a }) { d(it) }, "y" to G({ listOf(it.a to 1) }) { d(it) + it.ty() }).map { it.value.r(acc) })
    println("6 " + listOf(G<Any?>({ it.a }) { d(it) }, G({ listOf(it.a to it.b) }) { d(it) + it.ty() }).map { it.r(acc) })
    println("7 " + listOf(G<Any?>({ it.a }) { d(it) }, G({ it.a to 1 }) { d(it) + it.ty() }).map { it.r(acc) })
    println("8 " + listOf(G<Any?>({ it.a }) { d(it) }, G({ listOf(listOf(1)) }) { d(it) + it.ty() }).map { it.r(acc) })
    println("9 " + listOf(G<Any?>({ it.a }) { d(it) }, G({ listOf(1) }) { d(it) + it.ty() }).map { it.r(acc) })
    println("10 " + listOf(G<Any?>({ it.a }) { d(it) }, G({ mapOf(1 to listOf(2)) }) { d(it) + it.ty() }).map { it.r(acc) })
    println("11 " + listOf(G<Collection<Any?>>({ it.c }) { d(it) }, G({ listOf(it.b to 1) }) { d(it) + it.ty() }).map { it.r(acc) })
    println("12 " + listOf(G<Any?>({ it.a }) { d(it) }, G({ listOf(setOf(it.a)) }) { d(it) + it.ty() }).map { it.r(acc) })
    println("13 " + listOf(G<Any?>({ it.a }) { d(it) }, G({ mutableListOf(mutableListOf(it.a)) }) { d(it) + it.ty() }).map { it.r(acc) })
    println("14 " + listOf<G<*>>(G({ it.a }) { d(it) }, G({ listOf(it.a to 1) }) { d(it) + it.ty() }).map { it.r(acc) })
}
