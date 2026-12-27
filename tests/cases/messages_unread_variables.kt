// MESSAGES: -Wextra
// Variables that nobody reads, values that are never read, and variables that could be a `val`.
package unread

fun use(n: Any?) {}
fun flag(): Boolean = true
fun later(f: () -> Unit) {}

fun straight() {
    var d = 1; use(d); d = 2; var e = 1; e = 2; use(e); var f: Int; f = 1; use(f); var g = 1; g++; var h = 1; h += 1
    var (k, l) = 1 to 2; use(k); use(l)
}

fun branches() {
    var a = 1; if (flag()) { a = 2 } else { a = 3 }; use(a)
    var b: Int; if (flag()) { b = 2 } else { b = 3 }; use(b)
    var c: Int; when (flag()) { true -> c = 1; false -> { c = 2; c = 3 } }; use(c)
    var d = 1; use(d); if (flag()) { d = 2; return }; use(d)
    var f = 1; try { f = 2 } finally { use(f) }
}

fun loops() {
    var a = 1; while (flag()) { use(a); a = 2 }
    var c = 1; for (x in 1..2) { c = x; if (flag()) break; c = 3 }; use(c)
    var d = 1; do { d = 2 } while (d < 1); var e = 1; while (true) { e = 2; if (flag()) continue; use(e); break }
    var f: Int; while (flag()) { f = 1; use(f) }; var g = 0; while (g++ < 3) {}
}

fun lambdas() {
    var a = 1; listOf(1).forEach { a = it }; use(a); var b = 1; listOf(1).forEach { if (b == it) b = 2 }; b = 3
    var c = 1; later { c = 2 }; use(c); var d = 1; later { use(d) }; d = 2; var f = 1; val g = { f = 2 }; g(); fun h() { use(f) }; h()
    var i: Int; run { i = 1 }; use(i); lateinit var j: String; j = "a"; use(j)
}

fun jumps() {
    var a = 1; try { a = 2; later {} } catch (e: Exception) { use(a) }
    var b = 1; while (flag()) { try { b = 2; if (flag()) break } finally { use(b) } }
    var c = 1; listOf(1).forEach { if (it == 1) { c = 2; return@forEach }; c = 3 }; use(c)
    var d = 1; when (val n = 1) { d -> use(n); else -> d = 2 }
}

class Initializers {
    val a = run { var b = 1; use(b); var c: Int; c = 1; use(c); 1 }
    init { var d = 1; use(d); d = 2; var e = 1; use(e) }
    companion object { init { var f = 1; use(f) } }
    fun g() { var h = 1; use(h) }
}
