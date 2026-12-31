// REJECT: type mismatch
// FILE: lib/Lib.kt
@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")
package lib

import kotlin.internal.Exact

class Cell<T>(val value: T)
fun <T> makeCell(make: () -> Cell<T>): Cell<T> = make()
fun <T> first(xs: List<@Exact T>) = Cell(xs[0])
fun <T> List<@Exact T>.head() = Cell(this[0])
class Head<T>(xs: List<@Exact T>) { val x = xs[0] }
fun <T> cell(head: Head<T>) = Cell(head.x)
class Outer<out T>(val value: T) { inner class Inner { fun get(): T = value } }
fun <T> inner(x: Outer<@Exact T>.Inner) = Cell(x.get())
fun <T, L : List<@Exact T>> bound(xs: L): Cell<T> = Cell(xs[0])
typealias Same<T> = List<@Exact T>
class Items<T>(val xs: List<T>)
typealias SameItems<T> = Items<@Exact T>
fun <T> firstOf(items: Items<T>) = Cell(items.xs[0])

// FILE: Main.kt
import lib.*

fun parameter(flag: Boolean, xs: List<String>) = makeCell {
    if (flag) return@makeCell first(xs)
    Cell<Any>(1)
}

fun receiver(flag: Boolean, xs: List<String>) = makeCell {
    if (flag) return@makeCell xs.head()
    Cell<Any>(1)
}

fun constructor(flag: Boolean, xs: List<String>) = makeCell {
    if (flag) return@makeCell cell(Head(xs))
    Cell<Any>(1)
}

fun fits(flag: Boolean, xs: List<String>) = makeCell {
    if (flag) return@makeCell first(xs)
    Cell<String>("s")
}

fun outerArgument(flag: Boolean, x: Outer<String>.Inner) = makeCell {
    if (flag) return@makeCell inner(x)
    Cell<Any>(1)
}

fun typeParameterBound(flag: Boolean, xs: List<String>) = makeCell {
    if (flag) return@makeCell bound(xs)
    Cell<Any>(1)
}

fun aliasedConstructor(flag: Boolean, xs: List<String>) = makeCell {
    if (flag) return@makeCell firstOf(SameItems(xs))
    Cell<Any>(1)
}

fun localFunction(flag: Boolean, xs: List<String>) {
    fun <T> first(xs: Same<T>) = Cell(xs[0])
    makeCell {
        if (flag) return@makeCell first(xs)
        Cell<Any>(1)
    }
}
