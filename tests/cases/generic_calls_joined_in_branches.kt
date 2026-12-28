// The branches are solved together with the calls that end them.

inline fun <reified T> log(x: T): T {
    print("${T::class.simpleName} ")
    return x
}
fun <T> id(x: T): T = x
fun <T> two(a: T, b: T): List<T> = listOf(a, b)
fun <T> none(): T? = null

fun main() {
    val c = "".isEmpty()
    val long = 7L
    val a = if (c) log(1) else long
    println(a)
    val b: Long? = none<Long>() ?: log(2)
    println(b)
    val d = when { c -> two(1, long); else -> two(long, 2) }
    println(d.map { it::class.simpleName })
    val e = try { id(if (c) log(3) else null) } catch (e: Exception) { log(4L) }
    println(e)
    val f = if (c) 1u + 2u else 4u
    println(id(f))
    println(id(1u shl 2))
    val g = when (long) { 7L -> null to mapOf("a" to 1); else -> "b" to emptyMap() }
    println(g.second["a"]?.plus(1))
}
