// A nested, imported or same-package class named Short, Long, String or
// Unit hides the built-in type, also as an object's value and in calls, and
// when a library declares it. A star import's doesn't, and a class without
// an object isn't a value.
// FILE: lib/Lib.kt
package lib
sealed class Json {
    class String(val s: kotlin.String) : Json()
    class Int(val s: kotlin.Int) : Json()
    object Short : Json() { const val N = 7; override fun toString() = "json short" }
}
object Double { override fun toString() = "starred"; const val N = 7 }
open class Base { open class Char(val c: kotlin.Int); object Byte : Char(1) { override fun toString() = "base byte" } }
// FILE: lib/Same.kt
package app
object Float { const val N = 5; override fun toString() = "own float" }
class Boolean(val b: Int = 6)
// FILE: Main.kt
package app
import lib.*
import lib.Json.Int as JInt
import lib.Json.Short
import lib.Json.String

sealed class Duration {
    companion object { @JvmField val SHORT: Duration = Short; val LONG: Duration = Long; fun all() = listOf(Short, Long, Unit) }
    private data object Short : Duration()
    private data object Long : Duration() { const val MAX_VALUE = "max" }
    private data object Unit : Duration()
    fun max() = Long.MAX_VALUE
    fun name() = when (this) { Short -> "s"; is Long -> "l"; Unit -> "u" }
}
class Sub : Base() { fun byte(): Char = Byte; fun char(x: Char) = x.c + Char(2).c }
class Calls {
    object String { operator fun invoke() = "invoked"; operator fun invoke(c: CharArray) = "invoked${c.size}" }
    class Any(val n: Int = 3)
    fun all() = listOf(String(), String(charArrayOf('a')), Any().n)
}
class NoObject { class Long; val value: kotlin.Any = Long; object Char; val called = Char(65) }

fun json(j: Json): Any = when (j) { is String -> j.s; is JInt -> j.s; Short -> Short.N }
fun main() {
    println("${Duration.SHORT} ${Duration.LONG} ${Duration.all()} ${Duration.LONG.max()} ${Duration.all().map { it.name() }}")
    println("${json(String("a"))} ${json(JInt(2))} ${json(Short)} $Short")
    println("$Float ${Float.N} ${Boolean().b} ${Double.MAX_VALUE > Float.N} ${(Double as Any) == lib.Double}")
    println("${Sub().byte()} ${Sub().char(Base.Byte)} ${Calls().all()}")
    println("${NoObject().value is NoObject.Long} ${NoObject().called}")
}
