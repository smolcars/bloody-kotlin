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

// CASE: calls with lambdas in the arguments and values before `?.` that go past a built-in class
// FILE: model/Model.kt
package model
class List<T> { companion object { val name = "n"; fun f() = "f" } }
class Comparable(val x: String = "c")
class Annotation(val x: String = "a")
class Target(val x: Any?)
class IntArray(val x: Any?)
class Deprecated(val a: Any?, val b: Any?)
class Array(val x: Any?)
class Throwable(val x: Any?, val y: Int, val z: Int)
// FILE: Main.kt
import model.*
fun go(x: Any?) { println(if (x == null) "null" else x::class.java.name + " " + x.toString().substringBefore("@")) }
fun <T, R> ap(t: T, f: (T) -> R): R = f(t)
fun main() {
    go(List?.name)
    go(List?.f())
    go(ap("q", ::Annotation).x)
    go(ap("q", ::Comparable).x)
    go(Target("a".let { it }))
    go(Target(run { 3 }))
    go(IntArray(listOf("x").first { true }))
    go(IntArray(listOf(1).first { true }))
    go((IntArray(object { }).x == null).toString())
    go(Deprecated("a".let { it }, 3))
    go(Deprecated(listOf(1).map { it + 1 }, "x"))
    go(Array(listOf("a").first { it == "a" }))
    go(IntArray(3) { it })
    go(IntArray("a") )
    go(Throwable("a".let { it }, 1, 2))
    go(Array(2) { it.toString() }.size)
    go(IntArray(if (3 > 2) "a" else "b"))
    go(IntArray(when { else -> 3 }))
}

// CASE: references to built-in classes without an expected function type
// NAMES:
fun f(x: Any?) = x
val a: Any? = ::IntArray
val b = ::Deprecated
val c = f(::Target)
val d: Any? = ::Array
val e = ::IntProgression
val g: (Int) -> IntArray = ::IntArray
val h = listOf(3).map(::IntArray)

// CASE: a class without a companion object as the receiver of an operator
// NAMES:
// ONLY OURS: Main.kt:14:15: NO_COMPANION_OBJECT
// ONLY OURS: Main.kt:15:5: NO_COMPANION_OBJECT
class X {
    companion object {
        operator fun not() = 1
        operator fun unaryPlus() = 1
        operator fun iterator() = listOf(1).iterator()
        operator fun get(i: Int) = "a"
        operator fun set(i: Int, v: String) {}
    }
}
fun main() {
    class X(y: Int)
    println(!X)
    println(+X)
    for (i in X) println(i)
    X[1] += "b"
}

// CASE: star-imported functions with the name of a built-in function or constructor
// FILE: p/StarFuns.kt
package p

fun <T> List(size: Int, init: (Int) -> T): kotlin.String = "p.List($size)"
fun <T> MutableList(size: Int, init: (Int) -> T): kotlin.String = "p.MutableList($size)"
fun Char(code: Int): kotlin.String = "p.Char($code)"
fun Throwable(message: kotlin.String?): kotlin.String = "p.Throwable($message)"
fun Any(): kotlin.String = "p.Any"
fun IntArray(size: Int): kotlin.String = "p.IntArray($size)"
fun IntRange(start: Int, end: Int): kotlin.String = "p.IntRange($start,$end)"
fun String(): kotlin.String = "p.String()"
fun String(chars: CharArray): kotlin.String = "p.String(chars)"
fun listOf(x: Int): kotlin.String = "p.listOf($x)"

// FILE: Main.kt
import p.*

fun main() {
    println(List(2) { it })
    println(MutableList(2) { it + 1 })
    println(Char(65))
    println(Throwable("t").message)
    println(Any()::class.java.name)
    println(IntArray(2).size)
    println(IntRange(1, 3))
    println("'" + String() + "'")
    println(String(charArrayOf('a', 'b')))
    println(listOf(1))
}

// CASE: built-in functions before star imports even when the file's package declares another overload
// FILE: p/StarFuns.kt
package p

fun Char(code: Int): kotlin.String = "p.Char($code)"
fun <T> List(size: Int, init: (Int) -> T): kotlin.String = "p.List($size)"

// FILE: q/Main.kt
package q
import p.*

fun Char(name: kotlin.String): kotlin.String = "q.Char($name)"
fun List(name: kotlin.String): kotlin.String = "q.List($name)"

fun main() {
    println(Char(65))
    println(Char("hi"))
    println(List(2) { it })
    println(List("hi"))
}
