// FILE: lib/Lib.kt
package lib

class Box(val a: Any?, val b: Any? = "none") {
    override fun toString() = "Box($a, $b)"
}

class Loud(val value: Any) {
    companion object {
        init { println("Loud is initialized") }
    }
}

inline fun <T> wrap(text: String, parse: (String) -> T) = Box("a", parse(text))
inline fun <T> passed(text: String, parse: (String) -> T) = wrap(text, parse)
inline fun choice(text: String, parse: (String) -> String) =
    Box(if (text == "1") parse(text) else "no", Box(text, if (text != "1") parse(text) else null))
inline fun all(text: String, parse: (String) -> String): Any {
    var box: Any = "end"
    for (i in 1..2) box = try { Box(i, Box(parse(text + i), box)) } finally { println(Box("done", parse("$i"))) }
    return box
}
inline fun loud(value: () -> Any) = Loud(value())
inline fun loudLater(crossinline value: () -> Any) = Loud({ value() }.let { it() })
// FILE: Main.kt
import kotlin.coroutines.*
import lib.*

fun say(value: Any): Any { println(value); return value }

fun early(text: String): String {
    val box = wrap(text) {
        if (it == "x") return "early"
        try { it.toInt() } finally { println("finally") }
    }
    return box.toString()
}

var paused: Continuation<Unit>? = null
suspend fun pause(text: String): String { suspendCoroutine<Unit> { paused = it }; return text }
suspend fun suspending() = choice("s") { pause(it) + try { pause("t").toInt() } catch (e: Exception) { pause("u") } }

fun main() {
    // The library's code creates the object before it calls the lambda.
    for (text in listOf("1", "x")) {
        println(wrap(text) { try { it.toInt() } catch (e: NumberFormatException) { "bad" } })
        println(passed(text) { try { it.toInt() } catch (e: NumberFormatException) { "bad" } })
        println(choice(text) { try { it.toInt().toString() } catch (e: NumberFormatException) { "bad" } })
        println(all(text) { try { it.toInt().toString() } catch (e: NumberFormatException) { "bad $it" } })
        println(early(text))
    }
    loud { say("argument") }
    loudLater { say("later") }
    suspend { println(suspending()) }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
    while (paused != null) { val next = paused; paused = null; next?.resume(Unit) }
}
