// The subject of a when over an enum has no use after it, but a suspension point behind it saves
// it for debuggers, with the branches' own suspension points in between.
enum class Kind { A, B }

fun interface Sink { suspend fun emit(value: Any?) }

suspend fun a(): Int = 1
suspend fun b(): Int = 2
suspend fun show(n: Int): Int { println("show $n"); return n }

suspend fun both(k: Kind) { show(when (k) { Kind.A -> a(); Kind.B -> b() }) }
suspend fun first(k: Kind) { show(when (k) { Kind.A -> a(); Kind.B -> 3 }) }
suspend fun last(k: Kind): Int = show(when (k) { Kind.A -> 4; else -> b() }) + show(when (k) { Kind.A -> a(); Kind.B -> 5 })

// Suspending calls that are never reached.
suspend fun stops(k: Kind, stop: Boolean): Int {
    val text = "text $k"
    val n = show(when (k) { Kind.A -> a(); Kind.B -> if (!stop) b() else { return 0; a() } })
    println(text)
    return n
}
suspend fun throws(k: Kind): Int {
    val text = "text $k"; val long = 7L
    try { show(if (k == Kind.A) throw IllegalStateException(text) else b()); show(throw IllegalStateException("$text $long")) } catch (e: IllegalStateException) { println(e.message) }
    while (true) { return a(); val more = 1.5; show(b()); println(more) }
}

suspend fun again(k: Kind) {
    var n = 0
    while (n < 3) {
        val kept = "$k$n"
        n += show(when (k) { Kind.A -> a(); Kind.B -> b() })
        println(kept)
    }
}

fun lambda(k: Kind): suspend Sink.() -> Unit = { emit(when (k) { Kind.A -> a(); Kind.B -> b() }); emit(k) }

suspend fun main() {
    for (k in Kind.entries) {
        both(k)
        first(k)
        println(last(k))
        again(k)
        println("${stops(k, false)} ${stops(k, true)} ${throws(k)}")
        lambda(k)(Sink { println("emit $it") })
    }
}
