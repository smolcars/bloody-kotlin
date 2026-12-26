import kotlin.coroutines.*

class Number(val value: Int) {
    fun show(text: String) = "$text$value"
    val double get() = value * 2
}

var paused: Continuation<Unit>? = null
suspend fun pause() = suspendCoroutine<Unit> { paused = it }
suspend fun number(value: Int): Number { pause(); return Number(value) }

suspend operator fun Number.contains(other: Int): Boolean { pause(); return other == value }

// The receiver of a bound reference and the contains of a when's condition
// suspend.
suspend fun reference(text: String): String { val show = number(3)::show; return show(text) }
suspend fun last() = number(4)::double
suspend fun kind(x: Int): String {
    val text = "kind "
    val kind = when (x) { in Number(1) -> "one"; in Number(2), in Number(3) -> "few"; else -> "many" }
    return text + kind
}
suspend fun lastKind(x: Int) = when (x) { !in Number(1) -> "other"; else -> "one" }
suspend inline fun inlineKind(x: Int) = when (x) { in Number(1) -> 1; else -> 0 }
suspend inline fun inlineReference(x: Int) = number(x)::show
suspend fun inlined(x: Int): String { val text = "inlined "; val kind = inlineKind(x); return inlineReference(kind)(text) }

class Scope {
    operator fun Number.contains(other: String) = other.length == value
}
suspend fun <T> scope(block: suspend Scope.() -> T): T = Scope().block()
// Only the condition reads the lambda's receiver.
suspend fun scoped(text: String) = scope { pause(); when (text) { in Number(2) -> "two"; else -> "not two" } }

fun main() {
    suspend {
        println(reference("three "))
        println(last()())
        for (x in 1..4) println(kind(x) + " " + lastKind(x) + " " + inlined(x))
        println(scoped("ab") + " " + scoped("abc"))
    }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
    while (paused != null) { val next = paused; paused = null; next?.resume(Unit) }
}
