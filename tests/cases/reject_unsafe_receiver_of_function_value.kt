// REJECT: only safe (?.) or non-null asserted (!!.) calls
// The error in a receiver that is an operator is reported although the calls check it more than once.
class Named(val n: Int)
fun f(b: Named?, show: Int.() -> String, twice: String.() -> String) = (1 + b.n).show().twice()

fun main() = println(f(null, { "a" }, { this }))
