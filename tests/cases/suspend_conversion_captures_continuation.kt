// A lambda converted to a suspend `fun interface` that captures a continuation, before other variables, `this`, and in a variable that changes.
import kotlin.coroutines.*
import kotlin.coroutines.intrinsics.*

fun interface Action { suspend fun run(): String }

class Printer(val name: String) : Continuation<String> {
    override val context: CoroutineContext get() = EmptyCoroutineContext
    override fun resumeWith(result: Result<String>) = println("$name: ${result.getOrNull()}")

    fun action(other: Continuation<String>, text: String) = Action {
        other.resume(text)
        "$name ran"
    }
}

fun resuming(c: Continuation<String>): Action = Action {
    c.resume("resumed")
    "done"
}

fun changing(first: Continuation<String>, second: Continuation<String>): Action {
    var current = first
    val action = Action {
        current.resume("before")
        current = second
        val value = suspendCoroutineUninterceptedOrReturn<String> { "value" }
        current.resume(value)
        "changed"
    }
    return action
}

fun start(action: Action) {
    val block: suspend () -> String = { action.run() }
    block.startCoroutine(Printer("result"))
}

fun main() {
    start(resuming(Printer("a")))
    start(Printer("b").action(Printer("c"), "text"))
    start(changing(Printer("d"), Printer("e")))
}
