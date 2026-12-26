// An argument whose value is one of several integer literals joins the other
// arguments' type as each literal by itself does: 0 is a Long beside a Long.
class Box<T>(val v: T)
fun <T> two(a: T, b: T): List<Any?> = listOf(a, b)
fun <T> three(a: T, b: T, c: T): List<Any?> = listOf(a, b, c)
fun <T> boxed(a: T, b: Box<T>): List<Any?> = listOf(a, b.v)
fun <T : Any> nullable(a: T?, b: T?): List<Any?> = listOf(a, b)
fun <T : Comparable<T>> ordered(a: T, b: T): List<Any?> = listOf(a, b)
fun <T> id(a: T): T = a
fun <T : Comparable<T>> ownBound(a: T): T = a
fun <T : Number> number(a: T): T = a
fun show(l: List<Any?>) = println(l.map { it?.javaClass?.simpleName + " " + it })

fun main() {
    val c = true; val l = 5L; val b: Byte = 1; val nl: Long? = 4
    // an if, a when or a try
    show(listOf(if (c) 0 else 1, l)); show(listOf(l, if (c) -1 else 1 + 2)); show(two(when { c -> 0; else -> 1 + 1 }, nl))
    show(two(try { 0 } catch (e: Exception) { 1 }, l)); show(two(try { 0 } catch (e: Exception) { throw e }, b)); show(two(try { 0 } finally { }, if (c) 0 else l))
    show(listOf(if (c) (if (c) 1 else 2) else 3, l)); show(two(if (c) { println("x"); 0 } else 1, l)); show(two(if (c) 0 else null, l))
    show(three(if (c) 0 else 1, null, l)); show(three(if (c) 0 else 1, if (c) 0 else 1, l)); show(boxed(if (c) 0 else 1, Box(l)))
    show(nullable(if (c) 0 else null, l)); show(ordered(if (c) 0 else 1, l)); show(listOf(l) + if (c) 0 else 1); println(maxOf(l, if (c) 9 else 1))
    show(two(if (c) 0 else 3000000000, 1)); show(two(if (c) 0 else 1, 3000000000)); show(arrayOf(if (c) 0 else 1, l).toList()); show(setOf(if (c) 0 else 1, nl).toList())
    // of a Byte if all fit, and never arithmetic
    show(two(if (c) 0 else 1, b)); show(two(if (c) 0 else 300, b)); show(two(1 + 2, b)); show(two(if (c) 1 + 2 else 1, b)); show(two(-1, b)); show(two(if (c) 1u else 2u, 3.toUByte()))
    // still an Int by itself or beside others
    show(two(if (c) 0 else 1, 2)); show(two(if (c) 0 else 1, 2.5)); show(two(if (c) 0 else 1, "a")); show(two(if (c) 0 else "a", l)); show(two(if (c) 0 else 1, null))
    show(listOf(if (c) 0 else b, l)); show(listOf(if (c) 0 else l, b))
    val any: List<Any> = listOf(l, if (c) 0 else 1); show(any); val longs: List<Long> = listOf(if (c) 0 else 1); show(longs)
    val m: Map<String, Any> = mapOf("a" to l, "b" to if (c) 0 else 1); show(m.values.toList())
    // a call with only literals, beside a Long in the other branch
    show(listOf(if (c) id(1) else l)); show(listOf(if (c) id(1) else "a")); show(listOf(if (c) ownBound(1) else l)); show(listOf(if (c) number(1) else l)); show(listOf(if (c) number(1) else 2.0))
    val x = if (c) id(1) else l; show(listOf(x)); val y: Any = if (c) run { 1 } else l; show(listOf(y)); val z = if (c) id(1) else "a"; show(listOf(z))
}
