import kotlin.coroutines.*

class Box(val a: Any?, val b: Any? = "none") {
    constructor(n: Int, s: String) : this(s, n)
    override fun toString() = "Box($a, $b)"
}

open class Base(val value: Any) {
    override fun toString() = "Base($value)"
}

class Loud(val value: Any) {
    companion object {
        init { println("Loud is initialized") }
    }
}

// The code of parse is copied into the arguments: a try, a loop or a
// suspension point there starts with an empty stack.
inline fun <T> wrap(text: String, parse: (String) -> T) = Box("a", parse(text))
inline fun nested(text: String, parse: String.() -> String) = Box(Box(1, text.parse()), parse.invoke(text))
inline fun forwarded(text: String, parse: (String) -> String) = wrap(text) { parse(it + "2") }
inline fun later(text: String, crossinline parse: (String) -> String): () -> Any = { Box("later", parse(text)) }
inline fun loud(value: () -> Any) = Loud(value())

class Number(text: String) : Base(wrap(text) { try { it.toInt() } catch (e: NumberFormatException) { -1 } })

fun early(text: String): String {
    val box = wrap(text) {
        if (it == "x") return "early"
        try { it.toInt() } finally { println("finally") }
    }
    return box.toString()
}

fun say(value: Any): Any { println(value); return value }

var paused: Continuation<Unit>? = null
suspend fun pause(text: String): String { suspendCoroutine<Unit> { paused = it }; return text }
suspend fun suspending() = forwarded("s") { pause(it) + try { pause("t").toInt() } catch (e: Exception) { pause("u") } }

fun main() {
    for (text in listOf("1", "x")) {
        println(wrap(text) { try { it.toInt() } catch (e: NumberFormatException) { "bad" } })
        println(nested(text) { try { toInt().toString() } catch (e: NumberFormatException) { "bad" } })
        println(forwarded(text) { try { it.toInt().toString() } catch (e: NumberFormatException) { "bad $it" } })
        println(later(text) { var all = ""; for (c in "abc") all += c; all + it }())
        println(Number(text))
        println(early(text))
    }
    // The class is initialized after its arguments, as in kotlinc.
    loud { say("argument") }
    suspend { println(suspending()) }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
    while (paused != null) { val next = paused; paused = null; next?.resume(Unit) }
}
