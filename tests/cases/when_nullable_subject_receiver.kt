// REJECT: only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver
enum class E { A, B }
class R(val t: E?, val i: Int)

fun a(r: R?) = when (r?.t) { E.A -> 1; else -> r.i }

fun main() = println(a(null))
