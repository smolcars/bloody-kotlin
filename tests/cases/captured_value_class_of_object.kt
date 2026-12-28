// A variable that a lambda changes, of a value class whose type argument is the class of an object.
@JvmInline value class Wide<T>(val n: Long)
@JvmInline value class Real<T>(val n: Double)
@JvmInline value class Narrow<T>(val n: Int)

fun <T> wide(t: T) = Wide<T>(1L)
fun <T> real(t: T) = Real<T>(2.5)
fun <T> narrow(t: T) = Narrow<T>(3)

inline fun <T> copied(crossinline block: () -> T): Any? {
    var value = wide(object { val x = block() })
    val change = { value = Wide(value.n + 1) }
    change()
    return listOf(value.n, block())
}

fun main() {
    var w = wide(object {})
    var r = real(object {})
    var n = narrow(object {})
    val change = { w = Wide(w.n + 1); r = Real(r.n + 1); n = Narrow(n.n + 1) }
    change()
    println(listOf(w.n, r.n, n.n))
    println(copied { "s" })
}
