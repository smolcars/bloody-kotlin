// FILE: lib/InlineAliasLib.kt
package links

inline fun <T, R> Result<T>.chain(next: (T) -> Result<R>): Result<R> =
    map(next).fold({ it }, { Result.failure(it) })
// FILE: Main.kt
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
