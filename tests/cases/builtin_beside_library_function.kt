// The standard library's check(Boolean) is called where an import gives
// only a check that takes a function, as Mockito's.
// FILE: lib/Lib.kt
package matchers

inline fun <reified T : Any> check(noinline predicate: (T) -> Unit): String {
    predicate("s" as T)
    return "matcher"
}
fun <T> require(predicate: (T) -> Boolean): String = "matcher"
// FILE: Main.kt
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import matchers.*

fun main() {
    val latch = CountDownLatch(1)
    val executor = Executors.newSingleThreadExecutor()
    val writer = executor.submit {
        check(latch.await(5, TimeUnit.SECONDS))
        println("written")
    }
    latch.countDown()
    writer.get()
    executor.shutdown()
    println(check { it: String -> println(it) })
    println(require<String> { true })
    require(latch.count == 0L)
    try { check(latch.count > 0) } catch (e: IllegalStateException) { println(e.message) }
}
