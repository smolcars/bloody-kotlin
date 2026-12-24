import kotlin.coroutines.*

private suspend fun <T> receive(value: T): T = value
private class Job<T>(val value: T) {
    suspend fun await(): T = value
    suspend fun wide(): Long = 2L
}
private suspend fun settle(job: Job<Result<String>>?) {
    job?.await()
    job?.wide()
    check(job == null || job.await().getOrThrow() == "yes")
}

private suspend fun run(): String {
    settle(null)
    settle(Job(Result.success("yes")))
    receive(2L)
    receive(2.0)
    receive(4)
    return "ok"
}
fun main() {
    var ran = false
    val block: suspend () -> String = { run() }
    block.startCoroutine(object : Continuation<String> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(result: Result<String>) {
            check(result.getOrThrow() == "ok")
            ran = true
        }
    })
    check(ran)
}
