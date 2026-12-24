import effects.*
import kotlin.coroutines.*

private var pending: Continuation<String>? = null
private suspend fun work(): Result<String> = Result.success(suspendCoroutine { pending = it })
fun main() {
    val store = Store("old")
    var ran = false
    val go: suspend () -> Unit = {
        update(store) { work() }
        check(store.value == "new")
        ran = true
    }
    go.startCoroutine(object : Continuation<Unit> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(result: Result<Unit>) { result.getOrThrow() }
    })
    check(!ran && store.value == null)
    pending!!.resume("new")
    check(ran && store.value == "new")
}
