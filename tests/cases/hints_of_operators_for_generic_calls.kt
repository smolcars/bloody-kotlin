class Money(val n: Int) { override fun toString() = "$n$" }
operator fun IntRange.contains(s: String): Boolean = s.length in 0..2
operator fun Int.plus(m: Money): Money = Money(this + m.n)
operator fun Int.rangeTo(m: Money): Money = Money(m.n - this)
operator fun Long.times(m: List<Money>): Int = m.size
fun <T> pass(f: () -> T): T = f()
fun <T> both(f: (T) -> Unit, g: () -> T): T { val v = g(); f(v); return v }
fun main() {
    println(pass { "a" } in 0..2)
    println(both({ x: String -> println(x) }, { "abc" }) in 0..2)
    println(both({ x: String -> println(x) }, { "abc" }) !in 0..2)
    println(1 + pass { Money(2) })
    println(1 + both({ x: Money -> println(x) }, { Money(3) }))
    println(1..pass { Money(4) })
    println(1..both({ x: Money -> println(x) }, { Money(5) }))
    println(2L * both({ x: List<Money> -> println(x) }, { listOf(Money(6)) }))
    val n: Int? = 1
    println(both({ x: Int? -> println(x) }, { n }) in 0..2)
    println(both({ x: Int? -> println(x) }, { n }) == 1)
    println(n ?: both({ x: String -> println(x) }, { "b" }))
    val a: Any = both({ x: String -> println(x) }, { "c" })
    println(a)
}
