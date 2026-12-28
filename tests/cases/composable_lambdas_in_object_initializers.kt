// PLUGIN: compose
// The code of an object expression's initializers gets no groups in a composable and remembers no lambdas, but the
// composable lambdas that are inlined there do. Otherwise what is remembered after a condition moves.
import androidx.compose.runtime.*
import kotlinx.coroutines.*

fun use(f: () -> Int) = f()
@Composable fun plain(k: Int, b: Boolean): () -> String = object : () -> String {
    init { if (b) k.let { println(use { it + k }) } }
    val s = remember { println("made"); "s" }
    override fun invoke() = s
}
@Composable fun One() { println(plain(5, on.value % 2 == 0)()) }
@Composable inline fun Box(content: @Composable () -> Unit) { content() }
@Composable inline fun <T> value(content: @Composable () -> T) = content()
@Composable fun grouped(b: Boolean, n: Int): Any = object {
    init { Box { println(if (b) remember { "yes" } else remember { "no" }) } }
    val x = value { if (b) remember { "yes" } else remember { "no" } }
    init { println(x); Box { for (i in 0..n) println(remember { "loop $i" }); println(remember { "after" }) } }
    init { Box { val s: String? = if (b) "a" else null; println(s?.let { remember { it } } ?: remember { "none" }); when (n) { 0 -> println(remember { "zero" }); else -> println(remember { "more" }) } } }
}
@Composable fun Two() { grouped(on.value % 2 == 0, on.value) }
fun show(f: @Composable () -> Unit) = f
@Composable fun instances(k: Int, b: Boolean): Any = object {
    init { if (b) show { println(k) } }
    init { if (b) k.let { show { println(it + k) } } }
    val m = remember { "m" }
    init { if (b) listOf(1).forEach { show { println(it + k) } } }
    val n = remember { "n" }
    val o = if (b) object { val q = k.let { show { println(it) } }; val r = remember { "r" } }.r else ""
    val p = remember { "p" }
    override fun toString() = "$m $n $o $p"
}
@Composable fun Three() { println(instances(on.value, on.value % 2 == 0)) }
interface Ctl { fun get(): Int }
class Impl(val k: Int) : Ctl { override fun get() = k }
@Composable fun given(k: Int): Ctl = object : Ctl by (remember(k) { println("impl"); Impl(k) }) { val z = remember { println("z"); 1 } }
@Composable fun Four() { println(given(on.value).get()) }
fun make(f: () -> Int) = f()
@Composable fun tried(k: Int): Any = object {
    val n = remember { k }
    val m = try { make { k } } catch (e: Exception) { 0 }
    override fun toString() = "$n $m"
}
@Composable fun Five() { println(tried(on.value)) }
@Composable fun Screen() { One(); Two(); Three(); Four(); Five() }
class Nodes : AbstractApplier<Unit>(Unit) {
    override fun insertTopDown(index: Int, instance: Unit) {}
    override fun insertBottomUp(index: Int, instance: Unit) {}
    override fun remove(index: Int, count: Int) {}
    override fun move(from: Int, to: Int, count: Int) {}
    override fun onClear() {}
}
val on = mutableStateOf(0)
fun main() = runBlocking {
    val clock = BroadcastFrameClock()
    withContext(clock) {
        val recomposer = Recomposer(coroutineContext)
        val job = launch { recomposer.runRecomposeAndApplyChanges() }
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
