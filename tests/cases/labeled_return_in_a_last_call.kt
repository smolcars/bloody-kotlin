class Cell<T>(val value: T)
fun <T> makeCell(make: () -> Cell<T>): Cell<T> = make()
fun <T> later(f: () -> T): T = f()
fun <A, R> given(x: A, f: (A) -> R): R = f(x)
inline fun <R> inner(f: () -> R): R = f()
fun <T> id(x: T): T = x

// CASE: expected
fun main() {
    val result: Cell<Any> = makeCell { later { return@later Cell("q") } }
    println(result.value)
}

// CASE: early
fun read(flag: Boolean) = makeCell { later { if (flag) return@later Cell("q"); Cell<Any>(2) } }

fun main() {
    println(read(true).value)
    println(read(false).value)
}

// CASE: three lambdas
fun read(flag: Boolean): Cell<Any> = makeCell { later { given(1) { x -> if (flag) return@given Cell("q"); return@given Cell(x) } } }

fun main() {
    println(read(true).value)
    println(read(false).value)
}

// CASE: both labels
fun read(n: Int) = makeCell outer@{
    inner {
        if (n == 0) return@outer Cell("outer")
        if (n == 1) return@inner Cell(1)
        Cell<Any>(2L)
    }
}

fun main() { for (n in 0..2) println(read(n).value) }

// CASE: beside a return of the outer lambda
fun read(flag: Boolean) = makeCell {
    if (flag) return@makeCell Cell<Any>(1)
    later { return@later Cell("q") }
}

fun main() {
    println(read(true).value)
    println(read(false).value)
}

// CASE: a number beside a Long
fun read(flag: Boolean) = makeCell { later { if (flag) return@later Cell(1); Cell<Long>(2L) } }

fun main() {
    val n: Long = read(true).value
    println(n + read(false).value)
}

// CASE: an array of the expected class
inline fun <reified T> array(x: T): Array<T> = arrayOf(x)
fun <T> makeArray(make: () -> Array<T>): Array<T> = make()

fun main() {
    val result: Array<Any> = makeArray { later { return@later array("q") } }
    println(result.javaClass.name)
    result[0] = 1
    println(result[0])
}

// CASE: overloads by an argument
fun <T> show(x: Cell<T>, make: () -> Cell<T>) = "cell " + make().value
fun show(x: Int, make: () -> Any) = "any " + (make() as Cell<*>).value

fun main() {
    println(show(Cell<Any>(1)) { later { return@later Cell("q") } })
    println(show(1) { later { return@later Cell("q") } })
}

// CASE: functional interface
fun interface Maker<T> { fun make(): Cell<T> }
fun <T> run(maker: Maker<T>): Cell<T> = maker.make()

fun main() {
    val result: Cell<Any> = run { later { return@later Cell("q") } }
    println(result.value)
}

// CASE: exception
fun read(flag: Boolean): Cell<Any> = makeCell { later { if (flag) return@later Cell("q"); throw IllegalStateException("no") } }

fun main() {
    println(read(true).value)
    try { read(false) } catch (e: IllegalStateException) { println(e.message) }
}

// CASE: smart casts after it
fun read(s: String?): Int {
    val x: String
    val result: Cell<Any> = run { run { if (s == null) return -1; x = s; return@run Cell(s) } }
    return x.length + result.value.toString().length
}

fun main() {
    println(read(null))
    println(read("ab"))
}

// CASE: a returned branch beside a returned call
fun <T> maybe(f: () -> T): T? = f()

fun read(flag: Boolean, n: Long) = inner {
    later {
        if (flag) return@later Cell("s")
        makeCell {
            if (n > 1) return@makeCell (maybe { Cell(1) } ?: Cell(n))
            Cell(3)
        }
    }
}

fun main() {
    println(read(true, 1).value)
    println(read(false, 1).value)
}

// CASE: a returned call that passes a lambda
fun read(flag: Boolean, other: Boolean) = inner {
    later {
        if (flag) return@later Cell("s")
        makeCell {
            if (other) return@makeCell Cell("t")
            return@makeCell inner { Cell(1) }
        }
    }
}

fun main() {
    println(read(true, false).value)
    println(read(false, true).value)
    println(read(false, false).value)
}

// CASE: null
// REJECT: type mismatch
fun read(flag: Boolean) = makeCell { later { if (flag) return@later Cell(null); Cell<String>("s") } }

// CASE: null that is not expected
// REJECT: type mismatch
fun read(): Cell<String> = makeCell { later { return@later Cell(null) } }

// CASE: null through an inline lambda
// REJECT: type mismatch
fun read(flag: Boolean) = makeCell outer@{ inner { if (flag) return@outer Cell(null); Cell<String>("s") } }

// CASE: null beside a return of the outer lambda
// REJECT: type mismatch
fun read(flag: Boolean) = makeCell { if (flag) return@makeCell Cell<String>("s"); later { return@later Cell(null) } }

// CASE: other type
// REJECT: type mismatch
fun read(): Cell<Any> = makeCell { later { return@later Cell<String>("q") } }

// CASE: other number
// REJECT: type mismatch
fun <T> choose(n: Int, make: () -> Cell<T>): Cell<T> = make()
fun <T> choose(n: Long, make: () -> Cell<T>): Cell<T> = make()

fun read(flag: Boolean, n: Int) = choose(n) { choose(n) { if (flag) return@choose Cell(1); later { if (!flag) return@later Cell(n); Cell<Long>(2L) } } }

// CASE: bound
// REJECT: type mismatch
// REJECT: cannot infer type for type parameter
fun <T : Number> number(x: T) = Cell(x)

fun read(): Cell<Any> = makeCell { later { return@later number("a") } }

// CASE: overload that does not fit
// REJECT: type mismatch
fun pick(make: () -> Cell<String>) = make().value

fun read() = pick { later { return@later Cell(1) } }
