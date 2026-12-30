import kotlin.coroutines.*
import l.*

suspend fun tailCaller(): V? = fTailSlow()
suspend fun tailCallerNN(): V = fNNSlow()

fun runSuspend(block: suspend () -> Unit) {
    var done = false
    var err: Throwable? = null
    block.startCoroutine(object : Continuation<Unit> {
        override val context: CoroutineContext = EmptyCoroutineContext
        override fun resumeWith(result: Result<Unit>) {
            err = result.exceptionOrNull()
            done = true
        }
    })
    while (!done) {
        val r = resumeLater ?: error("stuck")
        resumeLater = null
        r()
    }
    err?.let { throw it }
}

fun main() = runSuspend {
    println("fFast=" + fFast())
    println("fFastNull=" + fFastNull())
    println("fSlow=" + fSlow())
    println("fSlowNull=" + fSlowNull())
    println("fNNFast=" + fNNFast())
    println("fNNSlow=" + fNNSlow())
    println("fNested=" + fNested())
    println("fTailFast=" + fTailFast())
    println("fTailSlow=" + fTailSlow())
    println("tailCaller=" + tailCaller())
    println("tailCallerNN=" + tailCallerNN())
}
// FILE: lib/l/Lib.kt
package l
import kotlin.coroutines.*

@JvmInline value class V(val s: String)

var resumeLater: (() -> Unit)? = null
suspend fun suspendOnce() = suspendCoroutine<Unit> { cont ->
    resumeLater = { cont.resume(Unit) }
}

suspend fun gFast(): V? = V("fast")
suspend fun gFastNull(): V? = null
suspend fun gSlow(): V? { suspendOnce(); return V("slow") }
suspend fun gSlowNull(): V? { suspendOnce(); return null }
suspend fun gNNFast(): V = V("nnFast")
suspend fun gNNSlow(): V { suspendOnce(); return V("nnSlow") }
fun h(): V = V("fallback")

suspend inline fun fFast(): V = gFast() ?: h()
suspend inline fun fFastNull(): V = gFastNull() ?: h()
suspend inline fun fSlow(): V = gSlow() ?: h()
suspend inline fun fSlowNull(): V = gSlowNull() ?: h()
suspend inline fun fNNFast(): V = gNNFast()
suspend inline fun fNNSlow(): V = gNNSlow()
suspend inline fun fNested(): V = fNNSlow()
suspend inline fun fTailFast(): V? = gFast()
suspend inline fun fTailSlow(): V? = gSlow()
