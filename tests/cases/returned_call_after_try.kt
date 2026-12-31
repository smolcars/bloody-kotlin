class Cell<T>(val value: T)
fun <T> id(x: T): T = x
fun <T> later(f: () -> T): T = f()
fun <T> makeCell(make: () -> Cell<T>): Cell<T> = make()
fun <T> first(a: () -> Cell<T>, b: () -> Cell<T>): Cell<T> { b(); return a() }
inline fun <R> inner(f: () -> R): R = f()

// What is checked after this has nothing to do with it.
fun attempt() = try { Cell(1) } catch (e: Exception) { Cell(2) }

// CASE: valid
fun read(flag: Boolean, s: String): Cell<String> = inner { return@inner id(makeCell { if (!flag) return@makeCell Cell("t"); Cell(s) }) }

fun main() {
    println(attempt().value)
    println(read(true, "s").value)
    println(read(false, "s").value)
}

// CASE: in the lambda
fun read(flag: Boolean): Cell<Any> = makeCell {
    val n = try { Cell(1) } catch (e: Exception) { Cell(2) }
    if (flag) return@makeCell Cell("s")
    try { Cell(n.value + 1) } catch (e: Exception) { Cell("t") }
}

fun main() {
    println(read(true).value)
    println(read(false).value)
}

// CASE: other type
// REJECT: type mismatch
fun read(flag: Boolean, s: String): Cell<String> = inner { return@inner id(makeCell { if (!flag) return@makeCell Cell(1); Cell(s) }) }

// CASE: null
// REJECT: type mismatch
fun read(flag: Boolean, s: String): Cell<String> = inner { return@inner id(makeCell { if (!flag) return@makeCell Cell(null); Cell(s) }) }

// CASE: null in a call that ends a lambda
// REJECT: cannot infer type for type parameter
// REJECT: type mismatch
fun read(): Cell<String> = inner { return@inner id(first({ later { return@later Cell(null) } }, { Cell("s") })) }
