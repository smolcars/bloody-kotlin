// The types of if, when, try, ?: and !! that end in finished types, as K2 infers them.
import kotlin.reflect.typeOf

inline fun <reified T> type(@Suppress("UNUSED_PARAMETER") x: T) = println(typeOf<T>().toString().replace("java.lang.", "").replace("kotlin.", ""))

fun joined(c: Boolean, date: java.util.Date, file: java.io.File) = if (c) date else file
fun shared(c: Boolean, list: ArrayList<Int>, set: HashSet<Int>) = if (c) list else set
fun number(c: Boolean, i: Int, d: Double) = if (c) i else d
class Holder(val c: Boolean, val ints: IntArray, val list: ArrayList<String>) {
    val either = if (c) ints else list
}
fun returns(name: String) = Class.forName("MainKt").methods.first { it.name == name }.returnType.name

fun main() {
    val c = System.nanoTime() != 0L
    val u: UInt = 3u; val i = 4; val s = "s"; val array = arrayOf("a"); val color = Thread.State.NEW; val ns: String? = null
    val a = if (c) u else i; type(a)
    val b = if (c) array else s; type(b)
    val d = try { array } catch (e: Exception) { color }; type(d)
    val e = when { c -> i; i > 3 -> s; else -> null }
    val f = ns ?: array; type(f)
    val g = (if (c) color else ns)!!; println(g)
    val h = if (c) 1 else if (i > 3) 2L else 3; type(h)
    val j = if (c) (if (i > 3) 1 else null) else 2L; type(j)
    val k = ns ?: if (c) 1 else 2
    println(listOf(a, b === array, d === array, e, f === array, h, j, k))
    println(listOf(returns("joined"), returns("shared"), returns("number")))
    println(Holder::class.java.getMethod("getEither").returnType.name)
    // an assigned variable is known to be what the branches are
    var v: Any? = 1; v = if (c) "abc" else "d"; println(v.length)
    v = when { c -> listOf<Int>(); else -> throw Exception() }; println(v.size)
    v = (if (c) "xyz" else null)!!; println(v.length)
    var w: String? = null; w = try { "q" } catch (e: Exception) { "r" }; println(w.length)
    val o = object { init { v = if (c) "in" else "it" } }; println(v.length)
    // where a wider type is expected, the branches have that one
    val any: Any = if (c) "abc" else "de"; println(any)
    val number: Number = 200!!; println(number)
    val list: Collection<Any> = if (c) listOf<String>("q") else listOf<String>(); println(list)
}
