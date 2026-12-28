// A value that is of several types at once is read as the one that has the property.
// CASE: String and Int
interface Named { val name: String }

fun stringAndInt(x: Any?) = if (x is String && x is Int) x.length else -1
fun intAndString(x: Any?) = if (x is Int && x is String) x.length else -2
fun intAndChar(x: Any?) = if (x is Int && x is Char) x.code else -3
fun namedAndString(x: Any?) = if (x is Named && x is String) x.name + x.length else "neither"

fun main() {
    println("${stringAndInt("abc")} ${intAndString(1)} ${intAndChar('c')} ${namedAndString("abc")}")
}
// CASE: union type
// OPTIONS: -XXLanguage:+RichErrors -Xallow-kotlin-package
// FILE: kotlin.kt
package kotlin

abstract class RichError
// FILE: Main.kt
error object Empty

fun known(text: String): String | Empty = if (text.isEmpty()) Empty else text

fun main() {
    val length: Int | Empty = known("abc")|.length
    println(length == 3)
    val none: Int | Empty = known("")|.length
    println(none == Empty)
}
