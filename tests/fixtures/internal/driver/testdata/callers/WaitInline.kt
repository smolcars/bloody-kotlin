package lib
import kotlin.coroutines.*
var next: Continuation<String>? = null
open class Receiver {
    protected suspend inline fun <reified T> await(): T {
        val value = suspendCoroutine<String> { next = it }
        return if (value.isEmpty()) error("empty") else value as T
    }
}
