// FILE: lib/Setter.kt
package wiring
class Setting(val key: String)
fun Setting(file: java.io.File) = Setting(file.name)
// FILE: Main.kt
// CASE: lambda of Unit
private var count = 0
private fun choose() { count++ }
private fun show(): String { count++; return "shown" }
private fun listen(body: () -> Unit) = body()
private fun emit(key: String?) {
    listen { key?.let { show() } ?: choose() }
}
fun main() {
    emit(null)
    emit("key")
    check(count == 2)
}
// CASE: boxed last statement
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
fun main() {
    val type = Sink::class.java
    val sink = Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, _, _ -> null } as Sink
    check(invoke { sink.save("x") } == null)
}
// CASE: boxed argument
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
// CASE: setter of a library
import wiring.Setting
import java.io.File

fun main() {
    val result = Setting(File("base", "child").apply { check(name.isNotEmpty()) })
    check(result.key == "child")
}
