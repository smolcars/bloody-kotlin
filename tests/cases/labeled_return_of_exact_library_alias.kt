// REJECT: type mismatch
// FILE: lib/Lib.kt
@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")
package lib

class Cell<T>(val value: T)
fun <T> makeCell(make: () -> Cell<T>): Cell<T> = make()
typealias Same<T> = List<@kotlin.internal.Exact T>
typealias Alike<T> = Same<T>
fun <T> firstOfSame(xs: Same<T>) = Cell(xs[0])

// FILE: Main.kt
import lib.*

fun read(flag: Boolean, xs: List<String>) = makeCell {
    if (flag) return@makeCell first(xs)
    Cell<Any>(1)
}

fun libraryFunction(flag: Boolean, xs: List<String>) = makeCell {
    if (flag) return@makeCell firstOfSame(xs)
    Cell<Any>(1)
}

fun aliasOfAlias(flag: Boolean, xs: List<String>) = makeCell {
    if (flag) return@makeCell firstOfAlike(xs)
    Cell<Any>(1)
}

// FILE: Other.kt
import lib.*

fun <T> first(xs: Same<T>) = Cell(xs[0])
fun <T> firstOfAlike(xs: Alike<T>) = Cell(xs[0])
