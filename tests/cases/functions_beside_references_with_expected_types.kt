// The expected type of a call gives a lambda or an overloaded reference beside a reference its parameters
fun fa(x: Int) = "a$x"
fun ov(x: Int) = "i$x"
fun ov(x: String) = "s$x"
fun <T> id(x: T): T = x
fun <T> two(a: T, b: T) = listOf(a, b)
fun <T> List<T>.pl(element: T): List<T> = listOf(this[0], element)
fun show(functions: List<(Int) -> String>) = println(functions.map { it(1) })
fun showAny(functions: List<(Int) -> Any>) = println(functions.map { it(1) })
fun showN(functions: List<((Int) -> String)?>) = println(functions.map { it?.invoke(1) })
fun main() {
    show(run { listOf(::fa).plus { "l$it" } })
    show(run { listOf(::fa).pl { "l$it" } })
    show(listOf(::fa).pl { x -> "l$x" })
    show(two(::fa) { "l$it" })
    show(run { two(::fa, ::ov) })
    show(run { listOf(::fa).pl(::ov) })
    showAny(two(id(::fa)) { it })
    showN(run { two(::fa) { "l$it" } })
    showN(run { two(::fa, null) })
    showN(run { listOf(null, ::fa, { "l$it" }) })
    show(run { listOf(::fa).plus(listOf<(Int) -> String>({ "l$it" })) })
    val a: Array<(Int) -> String> = run { arrayOf(::fa, { "l$it" }) }
    println(a[1](1))
    val m: MutableList<(Int) -> String> = run { mutableListOf(::fa, { "l$it" }) }
    m += { "p$it" }
    m.add(::ov)
    show(m)
}
