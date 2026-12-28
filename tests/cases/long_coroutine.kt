import kotlin.coroutines.*

// Resuming jumps over more than 32 KiB of code.
private var resume: Continuation<Int>? = null
private suspend fun signal(): Int = suspendCoroutine { resume = it }
private inline fun two(f: () -> Unit) { f(); f() }
private inline fun eight(f: () -> Unit) = two { two { two { f() } } }
private suspend fun process(s: String): String {
    var n = signal()
    eight { eight { eight { two { n = n * 3 + s.length } } } }
    n += signal()
    return s + n
}

fun main() {
    var result = ""
    suspend { process("abc") }.startCoroutine(Continuation(EmptyCoroutineContext) { result = it.getOrThrow() })
    resume!!.resume(1)
    check(result == "")
    resume!!.resume(2)
    println(result)
}
