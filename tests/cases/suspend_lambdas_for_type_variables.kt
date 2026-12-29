// The expected type makes the lambdas for a T suspend functions.
import kotlin.coroutines.*

fun <T> started(block: suspend () -> T): T {
    var result: Result<T>? = null
    block.startCoroutine(object : Continuation<T> {
        override val context get() = EmptyCoroutineContext
        override fun resumeWith(result_: Result<T>) { result = result_ }
    })
    return result!!.getOrThrow()
}

suspend fun next(x: Int): Int = x + 1

fun <T> both(a: T, b: T): List<T> = listOf(a, b)

fun main() {
    val lambdas: List<suspend () -> Int> = listOf({ 1 }, { next(1) })
    println(lambdas.map { started(it) })
    val beside: List<suspend (Int) -> Int> = both(::next, { it * 2 })
    println(beside.map { step -> started { step(4) } })
}
