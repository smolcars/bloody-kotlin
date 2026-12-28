// FILE: lib/UpdateLib.kt
package effects
class Store<T>(var value: T?)
suspend inline fun <T> update(
    state: Store<T>,
    transform: (Throwable) -> Throwable = { it },
    run: suspend () -> Result<T>
): Result<T> {
    val previous = state.value
    state.value = null
    return run().fold(
        { state.value = it; Result.success(it) },
        { state.value = previous; Result.failure(transform(it)) }
    )
}
// FILE: Main.kt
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
