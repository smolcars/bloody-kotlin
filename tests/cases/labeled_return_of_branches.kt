class Cell<T>(val value: T)
open class Animal
class Dog : Animal()
fun <T> makeCell(make: () -> Cell<T>): Cell<T> = make()
fun <T> later(f: () -> T): T = f()
fun <T> maybe(f: () -> T): T? = f()
fun <A, R> given(x: A, f: (A) -> R): R = f(x)
inline fun <R> inner(f: () -> R): R = f()

// CASE: a call that passes a lambda
fun read(flag: Boolean, n: Int): Cell<Any> = makeCell {
    if (n == 0) return@makeCell given(n) { x -> if (flag) return@given Cell("q"); Cell(x) }
    return@makeCell later { Cell(2L) }
}

fun main() {
    println(read(true, 0).value)
    println(read(false, 0).value)
    println(read(false, 1).value)
}

// CASE: branches
fun read(n: Int): Cell<Any> = makeCell {
    if (n == 0) return@makeCell (maybe { null as Cell<Any>? } ?: Cell("elvis"))
    if (n < 3) return@makeCell if (n == 1) Cell("if") else later { Cell(2) }
    if (n < 5) return@makeCell when (n) { 3 -> Cell('w'); else -> Cell(4L) }
    return@makeCell try { Cell("try".substring(n)) } catch (e: Exception) { Cell("caught") }
}

fun main() { for (n in listOf(0, 1, 2, 3, 4, 9)) println(read(n).value) }

// CASE: the type of the others
fun read(flag: Boolean, s: String?) = makeCell outer@{
    inner { if (flag) return@outer given(1) { x -> Cell("s$x") }; Cell(s) }
}

fun main() {
    val result: Cell<String?> = read(true, null)
    println(result.value)
    println(read(false, null).value)
}

// CASE: a number beside a Long
fun read(flag: Boolean) = makeCell { if (flag) return@makeCell later { Cell(1) }; Cell<Long>(2L) }

fun main() {
    val n: Long = read(true).value
    println(n + read(false).value)
}

// CASE: a lambda that leaves the outer one
fun read(n: Int) = makeCell outer@{
    if (n < 3) return@outer inner {
        if (n == 0) return@outer Cell("outer")
        if (n == 1) return@inner Cell(1)
        Cell(2L)
    }
    Cell<Any>(n)
}

fun main() { for (n in 0..3) println(read(n).value) }

// CASE: what a returned lambda assigns
fun read(flag: Boolean): Int {
    var s: String? = "abc"
    val result = makeCell { if (flag) return@makeCell inner { s = null; Cell(1) }; Cell<Any>(2) }
    return (s?.length ?: -1) + result.value.toString().length
}

fun main() {
    println(read(true))
    println(read(false))
}

// CASE: two types beside another one
fun read(flag: Boolean) = makeCell {
    return@makeCell given(1) { x ->
        if (flag) return@given Cell<Any>(x)
        later { if (!flag) return@later Cell(Dog()); Cell(null as Any) }
    }
}

fun main() { println(read(true).value) }

// CASE: a call with another type
// REJECT: type mismatch: inferred type is String but Int was expected
fun read(flag: Boolean) = makeCell { return@makeCell given(1) { x -> if (flag) return@given Cell<Int>(x); Cell("s") } }

// CASE: a call in the last lambda with another type
// REJECT: type mismatch: inferred type is Animal but Int was expected
fun read(flag: Boolean, n: Int, dog: Dog) = makeCell { return@makeCell given(n) { x ->
        if (flag) return@given Cell<Int>(x)
        if (n == 2) return@given Cell(Animal())
        later { if (flag) return@later Cell(dog); Cell(null) }
    } }

// CASE: the right side of an elvis
// REJECT: type mismatch: inferred type is Any but Int was expected
fun read(flag: Boolean, dog: Dog, x: Any) = inner {
    if (flag) return@inner Cell<Long?>(1L)
    inner result@{
        return@result (maybe { if (flag) return@maybe Cell<Dog>(dog); makeCell { if (flag) return@makeCell Cell(null); Cell(x) } }
            ?: makeCell { if (flag) return@makeCell Cell<Int>(1); return@makeCell Cell<Any>(x) })
    }
}

// CASE: an elvis beside a call with another type
// REJECT: type mismatch: inferred type is Any but String was expected
fun read(flag: Boolean, a: Any?, x: Any) = inner {
    if (flag) return@inner (maybe { if (flag) return@maybe Cell(a); makeCell { if (flag) return@makeCell Cell(null); Cell<Any?>("s") } } ?: Cell(2L))
    makeCell { if (flag) return@makeCell Cell(x); makeCell { if (flag) return@makeCell Cell<String>("s"); Cell("t") } }
}

// CASE: an elvis with another type
// REJECT: type mismatch
fun read(flag: Boolean, n: Long?) = makeCell outer@{ inner { if (flag) return@outer given(1) { if (flag) return@given (maybe { if (flag) return@maybe Cell(n); Cell<Int>(1) } ?: Cell<Long>(2L)); Cell("s") }; Cell<Any?>(null) } }

// CASE: an if with another type
// REJECT: type mismatch: inferred type is String but Int was expected
fun read(flag: Boolean) = makeCell { return@makeCell if (flag) Cell<Int>(1) else Cell("s") }

// CASE: only one of two parts is wrong
// REJECT: type mismatch: inferred type is String but Int was expected
fun right(flag: Boolean) = maybe { if (flag) return@maybe Cell<Dog>(Dog()); makeCell { if (flag) return@makeCell Cell(null); Cell("s" as Any) } }
fun wrong(flag: Boolean) = makeCell { return@makeCell later { if (flag) return@later Cell<Int>(1); Cell("s") } }

// CASE: a number of another type
// REJECT: type mismatch
fun read(flag: Boolean, n: Long?) = makeCell outer@{ inner { if (flag) return@outer given(1) { if (flag) return@given (maybe { if (flag) return@maybe Cell(n); Cell<Int>(1) } ?: Cell<Long>(2L)); return@given when (n) { 3L -> Cell("s"); else -> Cell(it) } }; (maybe { if (flag) return@maybe Cell<Nothing?>(null); makeCell { Cell(null) } } ?: Cell("t")) } }

// CASE: a lambda in the argument of a returned call
fun <T> id(x: T) = x
fun read(flag: Boolean) = given(1) { x -> return@given id(makeCell { if (flag) return@makeCell id(Cell(2L)); Cell<Any>("s") }) }

fun main() {
    println(read(true).value)
    println(read(false).value)
}

// CASE: a lambda in a branch of a returned call
fun read(n: Int, s: String?) = given(1) {
    if (n == 0) return@given Cell(1L)
    return@given later { if (n == 1) Cell(s) else makeCell { if (n == 2) return@makeCell Cell(Dog()); Cell(n) } }
}

fun main() {
    println(read(0, null).value)
    println(read(1, null).value)
    println(read(3, null).value)
}
