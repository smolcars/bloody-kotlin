// PLUGIN: compose
// The iterator, hasNext and next of a for loop can be composable.
import androidx.compose.runtime.*
import kotlinx.coroutines.*
class It(var n: Int) { @Composable operator fun next(): Int { remember { 1 }; return n-- }
  @Composable operator fun hasNext(): Boolean = n > 0 }
class V { @Composable operator fun iterator(): It = remember { It(3) } }
class P { operator fun iterator() = listOf(1, 2).iterator() }
@Composable fun Sum(v: V): Int { var s = 0; for (i in v) { s += i }; return s }
@Composable fun Ok(v: P): Int { var s = 0; for (i in v) { s += i }; return s }
@Composable fun Twice(v: V): Int { var s = 0; for (i in v) { for (j in P()) { if (j == 2) continue; s += i * j } }; return s }
class OnlyNext(var n: Int) { @Composable operator fun next(): String = remember { "n" } + n--; operator fun hasNext() = n > 0 }
class U { operator fun iterator() = OnlyNext(2 + on.value) }
@Composable fun Continued(u: U) { for (s in u) { if (s == "n2") continue; println(remember { "r$s" }) }; println(remember { "after" }) }
@Composable fun Broken(u: U) { for (s in u) { println(remember { "b$s" }); if (s == "n2") break }; println(remember { "end" }) }
@Composable fun Nested(v: V) { for (i in v) for (s in U()) println(s + remember { i }) }
@Composable fun Screen() { Continued(U()); Broken(U()); Nested(V()); println(Sum(V())); println(Ok(P())); println(Twice(V())); for (s in U()) println(s) }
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
