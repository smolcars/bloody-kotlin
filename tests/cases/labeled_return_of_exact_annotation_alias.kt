// REJECT: type mismatch
// FILE: lib/Lib.kt
@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER", "EXPOSED_TYPEALIAS_EXPANDED_TYPE")
package lib

typealias Same = kotlin.internal.Exact

// FILE: Main.kt
@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")
import lib.Same

class Cell<T>(val value: T)
fun <T> makeCell(make: () -> Cell<T>): Cell<T> = make()
fun <T> first(xs: List<@Same T>) = Cell(xs[0])

fun read(flag: Boolean, xs: List<String>) = makeCell {
    if (flag) return@makeCell first(xs)
    Cell<Any>(1)
}

fun localFunction(flag: Boolean, xs: List<String>) {
    fun <T> first(xs: List<@lib.Same T>) = Cell(xs[0])
    makeCell {
        if (flag) return@makeCell first(xs)
        Cell<Any>(1)
    }
}
