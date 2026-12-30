// What a call infers for an @OnlyInputTypes parameter, as that of contains, has to be the type of something it gets.
// CASE: types of what the calls get
import java.util.Optional
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun <@kotlin.internal.OnlyInputTypes T> same(a: T, b: T): Boolean = a == b
class Inv<T>(val v: T)
fun f3(o: Optional<*>) = o.map { listOf(it) }
fun f4(o: Optional<out CharSequence>) = o.map { listOf(it) }
fun f5(o: Optional<in String>) = o.map { listOf(it) }
fun f6(o: Inv<*>) = listOf(o.v).map { listOf(it) }
fun a(x: Any?) = when (x) { is String -> 1; null -> 2; in listOf(1, 2) -> 3; else -> 4 }
fun b(x: Any?): Boolean { if (x == null) return false; return x in listOf(1, 2) }
fun c(x: Any?): Boolean { if (x == null) return false; return listOf(1, 2).contains(x) }
fun d(x: Any?): Boolean { return x in listOf(1, 2) }
fun e(x: Any): Boolean { return x in listOf(1, 2) }
fun main() {
    val l: List<Any> = f3(Optional.of("f3")).get(); println(l)
    val m: List<CharSequence> = f4(Optional.of("f3")).get(); println(m)
    val n: List<Any?> = f5(Optional.of("f3")).get(); println(n)
    val i = Inv<Number>(1)
    val x: Inv<out Number> = i
    println(same(i, x)); println(same(x, x))
    println(listOf(i).contains(x)); println(x in listOf(i))
    val c = true; val a = 5L
    println((if (c) 1u else 1!!) in 1..a)
    println((if (c) 1 else a) in 1..a)
    println("a" in listOf("a", null))
    println(listOf<Any>(1).contains(if (c) 1 else "a"))
    println(mapOf(1 to 2)[if (c) 1 else 2])
    println(setOf(1L).contains(1))
    println(listOf("a").indexOf(if (c) "a" else "b"))
    println(a(1)); println(b(1)); println(c(2)); println(d(null)); println(e(3))
}
// CASE: types that nothing has
// NAMES:
import java.util.Optional
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun <@kotlin.internal.OnlyInputTypes T> same(a: T, b: T): Boolean = a == b
class Inv<T>(val v: T)
fun f3(o: Inv<*>) = listOf(o.v).map { listOf(it) }
fun <T> nul(): T? = null
fun f(x: String): Boolean = x in (nul() ?: listOf(null))
fun g(x: String): Boolean = x in listOf(null)
fun h(x: String): Boolean = (nul() ?: listOf(null)).contains(x)
fun i(x: String?): Boolean { if (x == null) return false; return x in listOf(null) }
fun j(x: CharSequence): Boolean { if (x !is String) return false; return x in listOf(1) }
fun k(x: CharSequence): Boolean { if (x !is String) return false; return x in listOf(StringBuilder()) }
fun main() {
    val i = Inv<Number>(1)
    val x: Inv<in Number> = i
    val c = true; val a = 5L
    println(same(i, x))
    println(same(1, "a"))
    println(same(i, Inv(1)))
    println(same(if (c) 1 else "a", 2L))
    println(listOf(i).contains(x))
    println((if (c) 1u else "a") in 1..a)
    println("a" in listOf(1))
    println(null in listOf("a"))
    println(listOf(1).contains(run { "a" }))
    println(listOf(1).contains(if (c) null else 1L))
    println(mapOf(1 to 2)["a"])
    println(mapOf(1 to 2).get(1L))
    println(setOf(1).contains(a.let { it }))
    println(setOf(1).contains(a.let { null }))
    println(setOf(1).contains(a.let { if (c) 1 else "a" }))
    same(i) { 1 }
    same({ 1 }, { "a" })
    same({ 1 }, "a")
}
