// A label before parentheses is the function's in them. A label can be named `_` in backticks.
// The old parser couldn't read the type arguments of `Unit`.
fun main() {
    val g = m@ (fun(): Int { return@m 4 })
    val h = n@ ((fun(x: Int): Int { if (x > 1) return x; return@n listOf(5).map { it + x }.first() }))
    println("${g()} ${h(1)} ${h(2)}")
    var n = 0
    `_`@ while (true) { if (++n > 3) break@`_` }
    println(n)
    println(Unit<Int>)
}
