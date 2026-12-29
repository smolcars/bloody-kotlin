// A lambda or an overloaded reference beside a reference, in a call that is part of another one
fun <T> id(x: T): T = x
fun <T> two(a: T, b: T) = listOf(a, b)
fun <T> count(a: T, b: T) = 2

fun fa(x: Int) = "a$x"
fun ov(a: Int) = "int$a"
fun ov(a: String) = "string$a"

class P(val a: Int) {
    fun m(x: Int) = "m$x"
    fun m(x: String) = "ms$x"
    fun q(x: Int) = "q$x"
}

fun show(functions: List<(Int) -> String>) = functions.joinToString { it(1) }

fun main() {
    println(show(run { two(::fa) { "l$it" } }))
    println(show(run { two(::fa) { x -> "l$x" } }))
    println(show(run { two({ "l$it" }, ::fa) }))
    println(show(run { listOf(::fa).plus { "l$it" } }))
    println(show(id(two(::fa) { "l$it" })))
    println(show(with(P(1)) { two(::q) { "l$it" } }))
    println(show(buildList { addAll(two(::fa) { "l$it" }) }))
    println(show(if (P(1).a == 1) two(::fa) { "l$it" } else listOf(::fa)))
    println(show(sequence { yieldAll(two(::fa) { "l$it" }) }.toList()))

    println(listOf(count(::fa, ::ov)))
    println(show(id(two(::fa, ::ov))))
    println(show(run { two(::fa, ::ov) }))
    println(show(buildList { addAll(two(::fa, ::ov)) }))
    println(if (P(1).a == 1) count(::fa, ::ov) else 0)
    println(count(P::q, P::m))
}
