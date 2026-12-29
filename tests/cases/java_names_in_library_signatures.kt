// CASE: java.lang.String and java.lang.Object in a library's signatures
// FILE: lib/Lib.kt
package lib

import kotlin.reflect.KClass

fun string(x: java.lang.String): java.lang.String = x
fun some(x: java.lang.String?): java.lang.Object? = null
fun any(x: java.lang.Object): java.lang.Object = x
fun list(x: List<java.lang.String>): List<java.lang.String> = x
fun java.lang.String.twice(): String = "$this$this"
fun lambda(f: (java.lang.String) -> java.lang.Object): java.lang.Object = f("l" as java.lang.String)
fun chars(x: java.lang.CharSequence): java.lang.Number = x.length() as java.lang.Number
fun juList(x: java.util.List<String>): java.util.List<String> = x
fun entry(x: java.util.Map<String, Int>): java.util.Map.Entry<String, Int> = x.entrySet().iterator().next() as java.util.Map.Entry<String, Int>
fun iterable(x: java.lang.Iterable<String>): java.util.Iterator<String> = x.iterator() as java.util.Iterator<String>
fun thrown(x: java.lang.Throwable): java.lang.Comparable<String> = x.getMessage() as java.lang.Comparable<String>
fun enum(x: java.lang.Enum<*>): Int = x.ordinal()
val juSet: java.util.Set<Int> = java.util.HashSet<Int>() as java.util.Set<Int>
fun flexible() = java.util.Collections.singletonList("flexible")
inline fun <reified T : java.lang.Object> name(): String = T::class.java.name
val held: java.lang.String = "held" as java.lang.String
open class Base<T>(val value: T) { override fun toString() = "$value" }
class Sub(x: java.lang.String) : Base<java.lang.String>(x)
class Root : java.lang.Object()
typealias Js = java.lang.String
fun aliased(x: Js): Js = x
fun kotlins(x: String, y: Any, z: Array<String>): Array<Any> = arrayOf(x, y, z.size)
annotation class Of(val c: KClass<*>, val d: KClass<*>)
@Of(java.lang.String::class, String::class) class Annotated
@Of(java.lang.Object::class, Any::class) class Annotated2

// FILE: Main.kt
import lib.*

fun main() {
    val s = "a" as java.lang.String
    val o: java.lang.Object? = some(s)
    println(o)
    println(string(s).length)
    println(any(s as java.lang.Object).hashCode())
    println(list(listOf(s))[0].isEmpty())
    println(s.twice())
    println(lambda { it as java.lang.Object })
    println(chars("abc" as java.lang.CharSequence))
    println(juList(java.util.ArrayList(listOf("ju")) as java.util.List<String>).get(0))
    println(entry(mapOf("k" to 1) as java.util.Map<String, Int>).getKey())
    println(iterable(listOf("it") as java.lang.Iterable<String>).next())
    println(thrown(Exception("thrown") as java.lang.Throwable).compareTo("thrown"))
    println(enum(LazyThreadSafetyMode.NONE as java.lang.Enum<*>))
    println(juSet.size)
    println(flexible().first())
    println(name<java.lang.Object>())
    println(held.length)
    println(Sub(s).value.length)
    println(Root() is java.lang.Object)
    println(aliased(s).length)
    println(kotlins("x", 1, arrayOf("y")).toList())
    println(Annotated::class.java.getAnnotation(Of::class.java))
    println(Annotated2::class.java.getAnnotation(Of::class.java))
}

// CASE: Java's own classes of a library as inferred type arguments
// FILE: lib/Lib.kt
package lib
fun s() = "s" as java.lang.String
fun l(): List<java.lang.String> = listOf(s())
fun ln(): List<java.lang.Number> = listOf(1 as java.lang.Number)
fun lo(): List<java.lang.Object> = listOf("o" as java.lang.Object)
fun lc(): List<java.lang.Comparable<String>> = listOf("c" as java.lang.Comparable<String>)
fun mk(): Map<java.lang.String, java.lang.Object> = mapOf(s() to ("v" as java.lang.Object))

// FILE: Main.kt
import lib.*
fun main() {
    println(l().joinToString())
    println(l().toList())
    println(l().toSet())
    println(l().reversed())
    println(l().withIndex().map { (i, x) -> "$i$x" })
    println(l().map { it.length })
    println(l().first().length)
    println(ln().toList())
    println(ln().joinToString())
    println(ln().map { it.intValue() })
    println(lo().toSet())
    println(lc().toList())
    println(mk().toList())
    for ((k, v) in mk()) println("$k $v")
    mk().forEach { (k, v) -> println("$k $v") }
    println(s() to 1)
    println(mapOf(s() to 1))
    println(sequenceOf(s()).toList())
    println(l().toTypedArray().size)
    println(listOf(s(), s()).size)
    println(listOf(s(), "k").size)
    println(l() + s())
    println(l() + "k")
    println(l().filter { it.length == 1 }.size)
    println(l().associateBy { it.hashCode() }.size)
    println(run { s() })
    println(l().maxByOrNull { it.length })
    println(if (l().isEmpty()) "x" else s())
}
