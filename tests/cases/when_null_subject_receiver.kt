// A branch of when (r?.t) that r?.t gets to only if it isn't null leaves r not null.
enum class E { A, B }
class R(val t: E?, val i: Int)

fun a(r: R?) = when (r?.t) { null -> -1; E.A -> r.i; else -> r.i + r.t.ordinal }
fun b(r: R?) = when (r?.t) { E.A -> r.i; E.B -> r.t.ordinal; null -> -1 }
fun c(r: R?) = when (r?.t) { is E -> r.t.ordinal; else -> -1 }
fun d(r: R?) = when (r?.t) { !is E -> -1; else -> r.t.ordinal + r.i }

fun main() {
    for (r in listOf(null, R(E.A, 5), R(E.B, 6), R(null, 7))) println(listOf(a(r), b(r), c(r), d(r)))
}
