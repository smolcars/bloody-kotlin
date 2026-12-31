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
