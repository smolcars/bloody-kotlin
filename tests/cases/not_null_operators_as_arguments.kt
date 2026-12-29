// The branches inside of `x[y]!!` or `(x + y)!!`, an argument, are typed alone. They have no part in the call.
class Handle(val value: Any?) { @Suppress("UNCHECKED_CAST") operator fun <T> get(key: String): T? = value as T? }
class Bag { operator fun <T> plus(x: T): T? = x; operator fun <T> get(x: T): List<T>? = listOf(x) }
fun <T> id(x: T): T = x
fun <T> pick(x: T, y: T): T = if (x == y) x else y
fun <T> one(x: T): List<T> = listOf(x)
fun <T> nothing(): T? = null
fun kind(x: Int) = "Int"
fun kind(x: Long) = "Long"
fun kind(x: String) = "String"
fun kind(x: Any?) = "Any"
fun kinds(x: List<Int>) = "Ints"
fun kinds(x: Any?) = "Any"
val numbers = listOf(1, 2)
fun main() {
    for (b in listOf(true, false)) {
        val first = id((if (b) listOf(1L) else emptyList<Long>() + 2L)[0]!!)
        println(kind(first) + first)
        val open = id((if (b) listOf(1L) else emptyList<Long>().ifEmpty { listOf(3L) })[0]!!)
        println(kind(open) + open)
        val tried = id((try { one(1) } catch (e: Exception) { numbers })[0]!!)
        println(kind(tried) + tried)
        val chosen = pick(numbers[if (b) id(0) else id(1)]!!, numbers[nothing() ?: 1]!!)
        println(kind(chosen) + chosen)
    }
    val a = id((one(1) ?: numbers)[0]!!)
    println(kind(a) + a)
    val m = id(numbers.map { id(it) ?: 5 }[0]!!)
    println(kind(m) + m)
    val c = id((nothing() ?: numbers)[0]!!)
    println(kind(c) + c)
    val d = id(((nothing() ?: 1) + 1)!!)
    println(kind(d) + d)
    val e = id(numbers[nothing() ?: 0]!!)
    println(kind(e) + e)
    val f = listOf((one(1) ?: numbers)[0]!!)
    println(kinds(f) + f)
    val none = Handle(null)
    val g = id(numbers.map { none["n"] ?: it }[0]!!)
    println(kind(g) + g)
    val h = id((nothing() ?: "a")!!)
    println(kind(h) + h)
    val i = id((Bag() + (nothing() ?: 7L))!!)
    println(kind(i) + i)
    val j = pick(Bag()[nothing() ?: 7]!!, one(8))
    println(kinds(j) + j)
    val k: String = id(Handle("text")["k"]!!)
    println(k)
    val l = pick(Handle("text")["k"]!!, "z")
    println(kind(l) + l)
    println(kind((one(1) ?: numbers)[0]!!) + kind(numbers[nothing() ?: 0]!!) + kind(((nothing() ?: 1) + 1)!!))
}
