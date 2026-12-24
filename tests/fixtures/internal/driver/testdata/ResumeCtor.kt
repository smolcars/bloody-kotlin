import kotlin.coroutines.*

class Members(val a: List<Int>, val b: List<Int>)
var waiting: Continuation<Int>? = null
suspend fun pause(): Int = suspendCoroutine { waiting = it }
suspend fun load(items: List<Int>): Members = Members(
    a = Box(items.first()).mapValue { listOf(it + pause()) }.value,
    b = items.map { it * pause() }.toList()
)

fun main() {
    var result: Members? = null
    suspend { load(listOf(2)) }.startCoroutine(object : Continuation<Members> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(r: Result<Members>) { result = r.getOrThrow() }
    })
    check(result == null)
    waiting!!.resume(3)
    check(result == null)
    waiting!!.resume(4)
    check(result!!.a.single() == 5 && result!!.b.single() == 8)
}
