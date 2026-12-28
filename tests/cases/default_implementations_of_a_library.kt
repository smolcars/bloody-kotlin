// LIBRARY OPTIONS: -jvm-default=disable
// FILE: lib/WaitInline.kt
package lib
import kotlin.coroutines.*
var next: Continuation<String>? = null
open class Receiver {
    protected suspend inline fun <reified T> await(): T {
        val value = suspendCoroutine<String> { next = it }
        return if (value.isEmpty()) error("empty") else value as T
    }
}
// FILE: lib/Delegating.kt
package lib
interface Creator {
    fun create(first: String = "O", second: String = "K", flag: Boolean = false): String
}
class Impl : Creator {
    override fun create(first: String, second: String, flag: Boolean) = first + second
}
object Factory : Creator by Impl()
// FILE: Main.kt
// CASE: inline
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
// CASE: delegated
// Our library has create$default only in the interface.
// KNOWN BUG: ours then jetbrains: NoClassDefFoundError: lib/Creator$DefaultImpls
// KNOWN BUG: ours then ours: NoClassDefFoundError: lib/Creator$DefaultImpls
import lib.*
fun main() {
    check(Factory.create() == "OK")
    check(Factory.create(second = "!") == "O!")
}
