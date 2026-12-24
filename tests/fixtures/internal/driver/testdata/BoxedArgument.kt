import kotlin.coroutines.*
import java.lang.reflect.Proxy

interface Sink { suspend fun save(name: String): Long }
fun <T> invoke(block: suspend () -> T): Any? {
    var returned: Any? = "missing"
    block.startCoroutine(object : Continuation<T> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(result: Result<T>) { returned = result.getOrThrow() }
    })
    return returned
}
fun <T> observe(value: T): Any? = value
fun main() {
    val type = Sink::class.java
    val sink = Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, _, _ -> null } as Sink
    check(invoke { observe(sink.save("x")) } == null)
}
