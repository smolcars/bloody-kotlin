// FILE: lib/MapInline.kt
class Box<T>(val value: T)
inline fun <T, R> Box<T>.mapValue(transform: (T) -> R): Box<R> =
    Box(transform(value))
// FILE: Main.kt
// CASE: first lambda
inline fun <T> remember(a: Any, b: Any, block: () -> T): T = block()
fun accept(change: (Int) -> Unit) = change(4)
fun use(flag: Boolean, notify: (Int) -> Unit) {
    val listener = remember(notify, flag) {
        if (flag) {
            {}
        } else {
            notify
        }
    }
    accept(listener)
}
fun main() {
    var sum = 0
    use(true) { sum += it }
    check(sum == 0)
    use(false) { sum += it }
    check(sum == 4)
}
// CASE: constructor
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
