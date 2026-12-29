@file:OptIn(kotlin.experimental.ExperimentalTypeInference::class)
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
class Flow<T>(val v: List<T>)
@OverloadResolutionByLambdaReturnType @JvmName("a") fun <T> Flow<T>.debounce(timeoutMillis: (T) -> Long): String = "long " + v.map(timeoutMillis)
@OverloadResolutionByLambdaReturnType @JvmName("b") fun <T> Flow<T>.debounce(timeout: (T) -> Duration): String = "duration " + v.map(timeout)
fun main() {
    val f = Flow(listOf("", "abc"))
    println(f.debounce { if (it.isEmpty()) 0 else 300 })
    println(f.debounce { if (it.isEmpty()) 0L else 300L })
    println(f.debounce { if (it.isEmpty()) Duration.ZERO else 300.milliseconds })
    println(f.debounce { query -> if (query.isEmpty()) Duration.ZERO else 1.seconds })
    println(f.debounce { when { it.isEmpty() -> Duration.ZERO; else -> it.length.seconds } })
    println(f.debounce { it.length.toLong() })
    println(f.debounce { val n = it.length; if (n == 0) return@debounce 5L; 6 })
}
