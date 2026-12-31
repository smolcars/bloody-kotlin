// REJECT: type mismatch
// FILE: Escaped.kt
@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")
import kotlin.`internal`.Exact

class Cell<T>(val value: T)
fun <T> makeCell(make: () -> Cell<T>): Cell<T> = make()
fun <T> escaped(xs: List<@Exact T>) = Cell(xs[0])

fun read(flag: Boolean, xs: List<String>) = makeCell {
    if (flag) return@makeCell escaped(xs)
    Cell<Any>(1)
}
