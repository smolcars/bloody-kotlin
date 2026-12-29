// `String.plus` takes an `Any?`, which says what a generic call after a `+` gives.
fun <T> raw(x: Any?): T = x as T
fun <T> nul(x: Any?): T? = x as T?
fun <T> lit(x: T): T = x
fun <T> make(f: () -> T): T = f()
fun <T : CharSequence> bound(x: Any): T = x as T
fun main() {
    println("a" + raw(7))
    println("a" + nul(7))
    println("a" + nul(null))
    println("a" + nul(7)!!)
    println("a" + (raw(7)))
    println("a" + lit(1) + lit(2L) + lit(null))
    println("a" + make { 5 } + make { null })
    println("a" + (nul(7) ?: "x"))
    println("a" + if ("a".length == 1) raw(7) else raw("b"))
    println("a" + listOf(1).first())
    println("a" + when { else -> nul(7) })
    println("a" + bound("b"))
    val s: String? = null
    println(s + raw(7))
    println("a".plus(raw(7)))
    println("a" + raw<Int>(7))
    var t = "b"; t += raw(8); println(t)
    val a = arrayOf("x"); a[0] += raw(1); println(a[0])
    var n: String? = null; n += raw(9); println(n)
    println("a" + mutableListOf<Any>(3)[0])
}
