// CASE: types with the name of a built-in class that a star import has too
// FILE: model/Model.kt
package model

class List(val size: kotlin.String)
class Map
class Number
class Target(val name: kotlin.String)
class ClosedRange
class Iterator
class Array
class Pair(val only: Int)
class Box { class Set }

// FILE: Main.kt
import model.*
import model.Box.*

// The built-in ones.
fun size(x: List<Int>): Int = x.size
fun keys(x: Map<String, Int>): Set<String> = x.keys
fun sum(x: Array<Int>) = x.sum()
fun end(x: ClosedRange<Int>) = x.endInclusive
fun next(x: Iterator<Int>) = x.next()
@Target(AnnotationTarget.CLASS) annotation class Mark
// The package's.
fun pair(x: Pair) = x.only

fun main() {
    println(size(listOf(1, 2)))
    println(keys(mapOf("a" to 1)))
    println(sum(arrayOf(1, 2)))
    println(end(1..4))
    println(next(listOf(7).iterator()))
    println(pair(Pair(3)))
    val x: Any = 5
    println(x is Number)
    println((x as Number).toInt())
    println(List::class.qualifiedName)
}

// CASE: calls of a name that a star import has beside a built-in class
// FILE: lib/Lib.kt
package lib

class List(val name: kotlin.String)
class Long { override fun toString() = "a Long" }
class Any(val n: kotlin.Int = 0) { override fun toString() = "an Any" }
class IntRange { override fun toString() = "an IntRange" }
class IntArray { override fun toString() = "an IntArray" }
class Array { override fun toString() = "an Array" }
class Comparable(val a: kotlin.Int, val b: kotlin.Int)
class Annotation { override fun toString() = "an Annotation" }

// FILE: Main.kt
import lib.*

fun main() {
    println(List("a").name)
    println(Long())
    println(Any() is kotlin.Any && Any().toString().startsWith("java.lang.Object@"))
    println(Any(3))
    println(IntRange())
    println(IntRange(1, 3))
    println(IntArray())
    println(IntArray(2).size)
    println(IntArray(2) { it }.sum())
    println(Array())
    println(Array(2) { "$it" }.joinToString())
    println(Comparable(1, 2).b)
    println(Annotation())
}

// CASE: a star import's class where the built-in class of its name doesn't fit
// FILE: model/Model.kt
package model

class Target(val s: kotlin.String)
class Retention(val days: kotlin.Int)
class Number(val s: kotlin.String)
class IntProgression(val a: kotlin.Int)
class IntArray(val s: kotlin.String)
class Array(val a: kotlin.Int, val b: kotlin.Int)
class Comparable(val s: kotlin.String?)
object Suppress { val n = 4 }
class Map { companion object { val k = 5 } class Other(val n: kotlin.Int = 6) }
class List { class Inner(val n: kotlin.Int = 7) }
class Long { class Part(val n: kotlin.Int = 8) }
fun other() = Map.Other()
fun inner() = List.Inner()
fun part() = Long.Part()

// FILE: Main.kt
import model.*

fun <T> make(s: String, f: (String) -> T): T = f(s)
fun n(x: Map.Other) = x.n
fun n(x: List.Inner) = x.n
fun n(x: Long.Part) = x.n
fun key(x: Map.Entry<String, Int>) = x.key

fun main() {
    println(Target("t").s)
    println(Retention(30).days)
    println(Number("n").s)
    println(IntProgression(1).a)
    println(IntArray("a").s)
    println(Array(1, 2).b)
    println(Comparable(null).s)
    val x = Suppress
    println(x.n)
    with(Map) { println(k) }
    println(n(other()))
    println(n(inner()))
    println(n(part()))
    println(key(mapOf("key" to 1).entries.first()))
    println(make("m", ::Number).s)
    println(make("r", ::Target).s)
}

// CASE: calls of names that java.lang has too
import kotlin.collections.*

fun text(s: String) = s
fun main() {
    val chars = charArrayOf('a', 'b', 'c')
    println(text(String(chars)))
    println(text(String(chars, 1, 2)))
    println(text(String(byteArrayOf(65, 66), 0, 1)))
    println(text(String(StringBuilder("sb"))))
    println(text(String()))
    println(Throwable("t").message)
}

// CASE: a class without a companion object before an object of the same name further out
class X { companion object { val z = 3 } }
fun z(x: Any) = (x as X.Companion).z
fun main() {
    class X(y: Int)
    val x = X
    println(x.z)
    println(z(X))
    with(X) { println(z) }
    println((X) == null)
    println(X in listOf<Any>(X))
}

// CASE: calls that the built-in types don't take
// NAMES:
fun main() {
    println(Long(5))
    println(Boolean("true"))
    println(Comparable())
}
