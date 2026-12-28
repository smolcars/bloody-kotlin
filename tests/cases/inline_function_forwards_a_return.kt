// FILE: lib/InlineBridge.kt
inline fun invokeBody(body: () -> Unit) = body()
// FILE: Main.kt
inline fun stopNow(reason: String) { throw IllegalStateException(reason) }

inline fun resumeAfter(fallback: String, body: () -> Unit): String {
    try { invokeBody(body) } catch (expected: IllegalStateException) {}
    return fallback
}

inline fun leaf(tag: String): String = tag + resumeAfter("!") { stopNow("stop") }
inline fun middle(tag: String): String = leaf(tag)
inline fun outer(tag: String): String = middle(tag)

fun main() {
    if (leaf("a") != "a!") throw AssertionError()
    if (outer("b") != "b!") throw AssertionError()
}
