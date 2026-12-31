// FILE: lib/Lib.kt
@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")
package lib

class Holder<T>(val value: T)
typealias Pin<T> = Holder<@kotlin.internal.Exact T>
typealias Same<T> = List<@kotlin.internal.Exact T>

// FILE: A.kt
import lib.*

// What these use an alias for doesn't matter to calls elsewhere, whichever file is checked first.
fun pinned() = Pin("pinned").value

fun local(): String {
    fun <T> first(xs: Same<T>) = xs[0]
    return first(listOf("local"))
}

// FILE: Main.kt
class Cell<T>(val value: T)
fun <T> makeCell(make: () -> Cell<T>): Cell<T> = make()

fun read(flag: Boolean) = makeCell {
    if (flag) return@makeCell Cell("ok")
    Cell<Any>(2)
}

fun main() {
    println(read(true).value)
    println(read(false).value)
    println(pinned() + local())
}
