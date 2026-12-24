import kotlin.coroutines.*
import links.chain

private var resume: Continuation<String>? = null
private suspend fun waitForValue(): String = suspendCoroutine { resume = it }
private suspend fun run(): String = Result.success("a").chain { value ->
    Result.success(value + waitForValue())
}.getOrThrow()

fun main() {
    var actual = ""
    val block: suspend () -> String = { run() }
    block.startCoroutine(object : Continuation<String> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(result: Result<String>) { actual = result.getOrThrow() }
    })
    check(actual.isEmpty())
    resume!!.resume("b")
    check(actual == "ab")
}
