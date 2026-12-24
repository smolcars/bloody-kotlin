import kotlin.coroutines.*
import lib.*
class Caller : Receiver() {
    suspend fun run(n: Int) = await<String>().length + await<String>().length + n
}
fun main() {
    var got = -1
    suspend { Caller().run(4) }.startCoroutine(object : Continuation<Int> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(r: Result<Int>) { got = r.getOrThrow() }
    })
    check(got == -1)
    next!!.resume("hello")
    check(got == -1)
    next!!.resume("ab")
    check(got == 11)
}
