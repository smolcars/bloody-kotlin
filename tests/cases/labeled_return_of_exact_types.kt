@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")
import kotlin.internal.Exact

class Cell<T>(val value: T)
fun <T> makeCell(make: () -> Cell<T>): Cell<T> = make()

// CASE: type argument
// REJECT: type mismatch
fun <T> first(xs: List<@kotlin.internal.Exact T>) = Cell(xs[0])
fun read(flag: Boolean) = makeCell { if (flag) return@makeCell first(listOf("s")); Cell<Any>(1) }

// CASE: imported annotation
// REJECT: type mismatch
fun <T> first(xs: List<@Exact T>) = Cell(xs[0])
fun read(flag: Boolean) = makeCell { if (flag) return@makeCell first(listOf("s")); Cell<Any>(1) }

// CASE: escaped names
// REJECT: type mismatch
fun <T> first(xs: List<@kotlin.`internal`.`Exact` T>) = Cell(xs[0])
fun read(flag: Boolean) = makeCell { if (flag) return@makeCell first(listOf("s")); Cell<Any>(1) }

// CASE: spaces and comments between names
// REJECT: type mismatch
fun <T> first(xs: List<@kotlin . internal /* here */ . Exact T>) = Cell(xs[0])
fun read(flag: Boolean) = makeCell { if (flag) return@makeCell first(listOf("s")); Cell<Any>(1) }

// CASE: function type
// REJECT: type mismatch
fun <T> first(f: () -> @Exact T) = Cell(f())
fun read(flag: Boolean, f: () -> String) = makeCell { if (flag) return@makeCell first(f); Cell<Any>(1) }

// CASE: alias
// REJECT: type mismatch
typealias Exactly<T> = List<@Exact T>
fun <T> first(xs: Exactly<T>) = Cell(xs[0])
fun read(flag: Boolean) = makeCell { if (flag) return@makeCell first(listOf("s")); Cell<Any>(1) }

// CASE: receiver
// REJECT: type mismatch
fun <T> List<List<@Exact T>>.first() = Cell(this[0][0])
fun read(flag: Boolean, xs: List<List<String>>) = makeCell { if (flag) return@makeCell xs.first(); Cell<Any>(1) }

// CASE: context parameter
// REJECT: type mismatch
context(xs: List<@Exact T>)
fun <T> first() = Cell(xs[0])
context(xs: List<String>)
fun read(flag: Boolean) = makeCell { if (flag) return@makeCell first(); Cell<Any>(1) }

// CASE: results that fit
fun <T> first(xs: List<@Exact T>) = Cell(xs[0])
fun read(flag: Boolean) = makeCell { if (flag) return@makeCell first(listOf("s")); Cell<String>("t") }
fun main() {
    println(read(true).value.length)
    println(read(false).value)
}

// CASE: last call of a lambda
// REJECT: type mismatch
fun <T> first(xs: List<@Exact T>) = Cell(xs[0])
fun <T> later(f: () -> T): T = f()
fun read(flag: Boolean) = makeCell { later { if (flag) return@later first(listOf("s")); Cell<Any>(1) } }
