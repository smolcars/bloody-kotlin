// PLUGIN: compose
import androidx.compose.runtime.*
import kotlinx.coroutines.*

// A jump out of the lambda runs the finally block of a composable inline function, which passes its own parameters on.
@Composable fun Text(s: String, n: Int) { println("$s $n") }
@Composable inline fun Wrap(x: Int, block: (Int) -> Unit) { try { block(x) } finally { Text("wrap", x) } }
@Composable fun Screen(a: Int, early: Boolean) { Wrap(a) { x -> Wrap(x + 1) { y -> if (early) return; println("in $x $y") }; println("between") }; Text("end", a) }
class Nodes : AbstractApplier<Unit>(Unit) {
    override fun insertTopDown(index: Int, instance: Unit) {}
    override fun insertBottomUp(index: Int, instance: Unit) {}
    override fun remove(index: Int, count: Int) {}
    override fun move(from: Int, to: Int, count: Int) {}
    override fun onClear() {}
}
fun main() = runBlocking {
    withContext(BroadcastFrameClock()) {
        val recomposer = Recomposer(coroutineContext)
        val job = launch { recomposer.runRecomposeAndApplyChanges() }
        for (early in listOf(false, true)) Composition(Nodes(), recomposer).setContent { Screen(3, early) }
        recomposer.cancel(); job.join()
    }
}
// FILE: android/os/Looper.kt
package android.os
class Looper { fun getThread() = Thread.currentThread(); companion object { private val main = Looper(); @JvmStatic fun getMainLooper() = main } }
interface Parcelable { interface Creator<T>; interface ClassLoaderCreator<T> : Creator<T> }
object Trace { @JvmStatic fun beginSection(s: String) {}; @JvmStatic fun endSection() {} }
