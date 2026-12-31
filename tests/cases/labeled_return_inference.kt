class Cell<T>(val value: T)
fun <T> makeCell(make: () -> Cell<T>): Cell<T> = make()

// CASE: last
fun main() {
    val result: Cell<Any> = makeCell { Cell("ok") }
    println(result.value)
}

// CASE: returned
fun main() {
    val result: Cell<Any> = makeCell { return@makeCell Cell("ok") }
    println(result.value)
}

// CASE: explicit
fun main() {
    val result = makeCell<Any> { return@makeCell Cell("ok") }
    println(result.value)
}

// CASE: early
fun choose(flag: Boolean) = makeCell {
    if (flag) return@makeCell Cell("ok")
    Cell<Any>(1)
}

fun main() {
    println(choose(true).value)
    println(choose(false).value)
}

// CASE: nested
inline fun <R> inner(f: () -> R): R = f()

fun choose(flag: Boolean) = makeCell outer@{
    val n: Int = inner {
        if (flag) return@outer Cell("ok")
        return@inner 1
    }
    Cell<Any>(n)
}

fun main() {
    println(choose(true).value)
    println(choose(false).value)
}

// CASE: incompatible
// REJECT: type mismatch
fun wrong(): Cell<Any> = makeCell { return@makeCell Cell<String>("ok") }
