// REJECT: only safe (?.) or non-null asserted (!!.) calls
// The error in a receiver that is a call with a lambda is reported although the calls check it more than once.
class Named(val n: Int)
fun f(b: Named?, show: Int.() -> String, twice: String.() -> String) = b.n.let { it }.show().twice()

fun main() = println(f(null, { "a" }, { this }))
