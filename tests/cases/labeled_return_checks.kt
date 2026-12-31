class Cell<T>(val value: T)
fun <T> makeCell(make: () -> Cell<T>): Cell<T> = make()
fun <T> id(x: T): T = x

// CASE: shadowed label
fun main() {
    val result: Cell<Any> = makeCell label@{
        val inner: Cell<String> = makeCell label@{ return@label Cell("ok") }
        return@label Cell(inner.value)
    }
    println(result.value)
}

// CASE: deferred inline body
inline fun <reified T> array(x: T): Array<T> = arrayOf(x)
fun <T> makeArray(make: () -> Array<T>): Array<T> = make()
inline fun <T> provide(f: (T) -> Array<T>): Array<T> = f(null as T)

fun read(flag: Boolean): Array<String> = makeArray outer@{
    provide { x ->
        if (flag) return@outer array("ok")
        arrayOf(x)
    }
}

fun main() {
    val result: Array<String> = read(true)
    println(result[0])
}

// CASE: deferred bound
// REJECT: type mismatch
// REJECT: cannot infer type for type parameter
interface Named
class Helper { fun <T : Named> namedCell(x: T): Cell<T> = Cell(x) }
inline fun <T> provide(f: (T) -> Cell<T>): Cell<T> = f(null as T)

fun bad(flag: Boolean, h: Helper): Cell<Any> = makeCell outer@{
    if (true) provide { x ->
        if (flag) return@outer (if (flag) h else h).namedCell(123)
        Cell(x)
    } else Cell<Any>(1)
}

// CASE: fallback
fun <T> firstOf(a: () -> T, b: () -> T): T = a()

fun length(flag: Boolean, s: String?): Int {
    val r = firstOf({ if (flag) return@firstOf id("a"); "b" }, { s ?: s })
    return r?.length ?: 0
}

fun main() {
    println(length(true, null))
    println(length(false, "s"))
}

// CASE: bare return
fun <T> make(f: () -> T): T = f()
fun <T> materialize(): T = error("unreachable")

fun read(flag: Boolean, other: Boolean) = make {
    if (flag) return@make
    if (other) return@make materialize()
    return@make id(Unit)
}

fun main() {
    println(read(true, false))
    println(read(false, false))
}

// CASE: retried body
fun <T> emptyCell(): Cell<T> = error("unreachable")
inline fun <R> inner(f: () -> R, g: () -> R): R = f()

fun read(flag: Boolean, s: String?): Cell<Any> = makeCell outer@{
    val x: String? = inner(
        {
            if (flag) return@outer emptyCell()
            "hi"
        },
        { s ?: s }
    )
    Cell<Any>(x ?: "")
}

fun main() { println(read(false, null).value) }

// CASE: receiver trial
class Log { fun show(x: String) = println("member $x") }
fun show(x: Int) = println("top $x")

fun read(flag: Boolean) = run outer@{
    with(Log()) { show(run { if (flag) return@outer emptyList(); 1 }) }
    listOf("d")
}

fun main() {
    println(read(true))
    println(read(false))
}

// CASE: null check in receiver trial
class Log { fun show(x: String) = println("member $x") }
fun show(x: Int) = println("top $x")

fun read(x: Int?) = makeCell outer@{
    with(Log()) { show(x ?: return@outer Cell("ok")) }
    Cell<Any>(2)
}

fun main() {
    println(read(null).value)
    println(read(3).value)
}

// CASE: an extension after a member that does not fit
class Log { fun show(x: String) = println("member $x") }
fun Log.show(x: Int) = println("ext $x")

fun read(x: Int?) = makeCell outer@{
    Log().show(x ?: return@outer Cell("ok"))
    Cell<Any>(2)
}

fun main() {
    println(read(null).value)
    println(read(3).value)
}

// CASE: a member before an extension that does not fit
class Log { fun show(x: Int) = println("member $x") }
fun Log.show(x: String) = println("ext $x")

fun read(x: Int?) = makeCell outer@{
    Log().show(x ?: return@outer Cell("ok"))
    Cell<Any>(2)
}

fun main() {
    println(read(null).value)
    println(read(3).value)
}

// CASE: a library function after one of the program
fun listOf(x: String) = "top"

fun read(x: Int?) = makeCell outer@{
    println(listOf(x ?: return@outer Cell("ok")))
    Cell<Any>(2)
}

fun main() {
    println(read(null).value)
    println(read(3).value)
}

// CASE: a returned lambda result in the argument of a member
class Log { fun show(x: String) = println("member $x") }
fun show(x: Any) = println("top $x")
fun text(prefix: String = "p", f: () -> String) = prefix + f()

fun read(flag: Boolean) = makeCell outer@{
    with(Log()) { show(text { return@text "x" }) }
    if (flag) return@outer Cell("ok")
    Cell<Any>(2)
}

fun main() {
    println(read(true).value)
    println(read(false).value)
}

// CASE: a returned call that needs the other results
// OPTIONS: -XXLanguage:+ContextSensitiveResolutionUsingExpectedType
enum class Color { RED }
fun <T> wrap(x: T) = Cell(x)

fun read(flag: Boolean) = makeCell {
    if (flag) return@makeCell wrap(RED)
    Cell(Color.RED)
}

fun main() {
    println(read(true).value)
    println(read(false).value)
}

// CASE: a returned call that passes a lambda
fun <T> later(f: () -> T): T = f()

fun main() { println(makeCell { return@makeCell id(later { Cell("ok") }) }.value.length) }
