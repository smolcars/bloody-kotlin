// Which branch gives a literal its type: a chain of else ifs that ends in literals alone
// takes the Long of a branch before them only if the whole chain is a Long, and so does
// an if on the right of an elvis. A typed collection decides its literals.

fun name(x: Any?) = "${x?.javaClass?.simpleName} $x"
inline fun <reified T> log(x: T): T {
    print("${T::class.simpleName} ")
    return x
}
fun <V> first(list: MutableList<V>, value: V) { list[0] = value }
@JvmName("extensionFirst")
fun <V> MutableList<V>.first(value: V) { this[0] = value }
fun left(set: Boolean): Long? = if (set) 7L else null

fun chain(n: Int, total: Long) {
    println(name(if (n == 0) "s" else if (n == 1) total else if (n == 2) 300 else -1))
    println(name(if (n == 0) "s" else if (n == 1) total else if (n == 2) null else -1))
    println(name(if (n == 0) "s" else if (n == 1) total else { if (n == 2) 300 else -1 }))
    println(name(if (n == 0) "s" else if (n == 1) total else 300))
    println(name(if (n == 0) total else if (n == 1) 1 else if (n == 2) 300 else -1))
    println(name(if (n == 0) total else if (n == 1) null else if (n == 2) 300 else -1))
    println(name(when (n) { 0 -> "s"; 1 -> total; 2 -> 300; else -> -1 }))
    val kept = if (n == 0) total else if (n == 1) 1 else if (n == 2) 300 else -1
    println(kept.countOneBits())
    val mixed = if (n == 0) n else if (n == 1) total else if (n == 2) 300 else -1
    println(name(mixed))
}

fun elvis(n: Int, few: Short) {
    println(name(if (n == 3) "s" else left(n == 0) ?: if (n == 1) 1 else 2))
    println(name(if (n == 3) 5L else left(n == 0) ?: if (n == 1) 1 else 2))
    println(name(if (n == 3) null else left(n == 0) ?: if (n == 1) 1 else 2))
    println(name(when (n) { 3 -> 1.5; else -> left(n == 0) ?: try { 1 } catch (e: Exception) { 2 } }))
    println(name(if (n == 3) 5L else left(n == 0) ?: if (n == 1) "s" else 2))
    println(name(if (n == 3) 5L else left(n == 0) ?: if (n == 1) few else 2))
    val any: Any? = if (n == 3) 5L else left(n == 0) ?: if (n == 1) 1 else 2
    println(name(any))
    val kept = if (n == 3) 5L else left(n == 0) ?: if (n == 1) 1 else 2
    println(kept.countOneBits())
}

fun collections(maybe: Long?, first: Boolean) {
    val totals = mutableMapOf<String, Long>()
    totals["a"] = maybe ?: log(1)
    totals["b"] = if (first) 0 else log(1)
    println(totals)
    val list = mutableListOf(5L)
    first(list, if (first) 0 else log(1))
    list.first(maybe ?: log(1))
    println(list)
}

fun main() {
    for (n in 0..3) {
        chain(n, 7)
        elvis(n, 3)
    }
    collections(null, true)
    collections(5, false)
}
