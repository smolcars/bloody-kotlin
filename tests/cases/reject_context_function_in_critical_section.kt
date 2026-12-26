// REJECT: suspension point is inside a critical section
import kotlin.coroutines.*

// A call of a suspend function is refused, even if its copy only reads
// coroutineContext.
suspend inline fun current() = coroutineContext

suspend fun size(lock: Any) = synchronized(lock) { current().fold(0) { n, _ -> n + 1 } }

fun main() {
    suspend { println(size(Any())) }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
}
