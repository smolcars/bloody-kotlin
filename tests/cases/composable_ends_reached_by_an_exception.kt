// PLUGIN: compose
// A composable function with a result ends in a call whose contract says that it runs a lambda, which never ends. An exception that the called function catches gets to the end
// anyway, where the groups that the function has opened end too.
@file:OptIn(kotlin.contracts.ExperimentalContracts::class)
import androidx.compose.runtime.*
import kotlin.contracts.*
import kotlinx.coroutines.*
fun <T> caught(action: () -> T): T? { contract { callsInPlace(action, InvocationKind.EXACTLY_ONCE) }; try { return action() } catch (e: ArithmeticException) { return null } }
class Down(var n: Int) { fun step() { n--; println(6 / n) } }
@JvmInline value class Name(val s: String)
open class Screens {
    @Composable open fun text(n: Int): String { println(remember { "text $n" }); val d = Down(2); caught { while (true) { d.step() } } }
    @Composable open fun any(n: Int): Any? { println(remember { "any $n" }); val d = Down(2); caught { while (true) { d.step() } } }
    @Composable open fun name(n: Int): Name? { println(remember { "name $n" }); val d = Down(2); caught { while (true) { d.step() } } }
}
@Composable fun Early(n: Int): Long { if (n == 2) return remember { 5L }; val d = Down(2); caught { while (true) { d.step() } } }
@Composable fun <T> Generic(n: Int): T { if (n > 5) return remember { TODO() }; println(remember { "generic $n" }); val d = Down(2); caught { while (true) { d.step() } } }
@Composable fun Local(n: Int): String? {
    @Composable fun f(): String? { if (n == 2) return remember { "two" }; val d = Down(2); caught { while (true) { d.step() } } }
    return f()
}
@Composable inline fun Copied(n: Int): String? { if (n == 2) return remember { "copied" }; println(remember { "copy $n" }); val d = Down(2); caught { while (true) { d.step() } } }
val text: String? @Composable get() { println(remember { "getter" }); val d = Down(2); caught { while (true) { d.step() } } }
@Composable fun Screen() {
    val n = on.value; val s = Screens()
    println(s.text(n)); println(remember { "a$n" }); println(s.any(n)); println(remember { "b$n" }); println(s.name(n)); println(remember { "c$n" }); println(Early(n)); println(remember { "d$n" })
    println(Generic<Any?>(n)); println(remember { "e$n" }); println(Local(n)); println(remember { "f$n" }); println(Copied(n)); println(remember { "g$n" }); println(text); println(remember { "h$n" })
}
fun main() { go() }
class Nodes : AbstractApplier<Unit>(Unit) {
    override fun insertTopDown(index: Int, instance: Unit) {}
    override fun insertBottomUp(index: Int, instance: Unit) {}
    override fun remove(index: Int, count: Int) {}
    override fun move(from: Int, to: Int, count: Int) {}
    override fun onClear() {}
}
val on = mutableStateOf(0)
fun go() = runBlocking {
    val clock = BroadcastFrameClock()
    withContext(clock) {
        val recomposer = Recomposer(coroutineContext)
        val job = launch { try { recomposer.runRecomposeAndApplyChanges() } catch (e: CancellationException) {} catch (e: Exception) { println("failed ${e.javaClass.simpleName}"); System.exit(0) } }
        Composition(Nodes(), recomposer).setContent { Screen() }
        for (i in 1..3) {
            on.value = i; androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            while (!clock.hasAwaiters) yield()
            clock.sendFrame(i.toLong()); yield()
        }
        recomposer.cancel(); job.join()
    }
}
// FILE: android/os/Looper.kt
package android.os
class Looper { fun getThread() = Thread.currentThread(); companion object { private val main = Looper(); @JvmStatic fun getMainLooper() = main } }
interface Parcelable { interface Creator<T>; interface ClassLoaderCreator<T> : Creator<T> }
object Trace { @JvmStatic fun beginSection(s: String) {}; @JvmStatic fun endSection() {} }
