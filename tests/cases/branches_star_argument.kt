// The type of a parameter isn't an expected type for the branches of an if
// that is an argument, or that ends a lambda: a call in one takes its type
// from the others, where a result's Promise<*> says nothing.
interface Promise<T>
class Of<T>(val value: T) : Promise<T> { override fun toString() = "Of($value)" }

inline fun <reified T> make(): Promise<T> = object : Promise<T> {
    override fun toString() = "make ${T::class.simpleName}"
}
inline fun <reified T> named(list: List<T>): List<T> {
    println(T::class.simpleName)
    return list
}

fun show(p: Promise<*>) = println(p)
fun both(list: List<*>, value: Comparable<*>) = println("$list $value")
fun over(p: Promise<*>) = println("star $p")
fun over(p: Any) = println("any $p")

fun arguments(x: Int, p: Promise<String>) {
    show(if (x == 0) p else make())
    show(if (x == 0) p else { if (x == 1) make() else make() })
    show(if (x == 0) (if (x == 1) make() else p) else make())
    show(try { if (x == 0) p else make() } catch (e: Exception) { make() })
    over(when (x) { 0 -> p; else -> make() })
    listOf(p).forEach { show(if (x == 0) it else make()) }
    both(if (x == 0) named(listOf(1)) else named(listOf(2L)), if (x == 0) 1 else 2L)
    both(when (x) { 0 -> named(mutableListOf<Any>(1)); else -> named(listOf(null, "s")) }, "")
}

fun ends(x: Int, p: Promise<String>): Promise<*> = run { if (x == 0) p else make() }
fun endsNested(x: Int, p: Promise<String>): Promise<*> = run {
    if (x == 0) p else { if (x == 1) make() else make() }
}
fun tried(x: Int, p: Promise<String>): Promise<*> =
    if (x == 0) p else try { make() } catch (e: Exception) { p }

fun triedNested(x: Int, p: Promise<String>): Promise<*> =
    try { if (x == 0) p else make() } catch (e: Exception) { p }
fun literals(x: Int): Comparable<*> =
    try { if (x == 0) 1L else 2 } catch (e: Exception) { 3 }

fun main() {
    for (x in 0..2) {
        println("${triedNested(x, Of("s"))} ${literals(x)::class.simpleName}")
        arguments(x, Of("s"))
        println("${ends(x, Of("s"))} ${endsNested(x, Of("s"))} ${tried(x, Of("s"))}")
    }
}
