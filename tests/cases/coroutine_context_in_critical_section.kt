// FILE: lib/Lib.kt
package lib

inline fun <T> locked(lock: Any, block: () -> T): T = synchronized(lock) { block() }
// FILE: Main.kt
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import kotlin.coroutines.*
import lib.locked

class Name(val name: String) : AbstractCoroutineContextElement(Name) {
    companion object : CoroutineContext.Key<Name>
}

suspend fun suspending() = "suspending"

// Reading coroutineContext doesn't suspend: a critical section may.
suspend fun names(lock: Any): List<Any?> {
    val first = synchronized(lock) {
        val name = coroutineContext[Name] ?: return emptyList()
        try { name.name } finally { println(coroutineContext[Name]?.name) }
    }
    val second = suspending() + ReentrantLock().withLock { coroutineContext[Name]?.name }
    val inLambda: suspend () -> Any? = { synchronized(lock) { coroutineContext[Name]?.name } }
    return listOf(first, second, inLambda(), locked(lock) { coroutineContext[Name]?.name })
}

fun main() {
    suspend { println(names(Any())) }.startCoroutine(Continuation(Name("context")) { it.getOrThrow() })
    suspend { println(names(Any())) }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
}
