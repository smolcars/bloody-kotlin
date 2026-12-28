// PLUGIN: compose
import androidx.compose.runtime.*
import kotlinx.coroutines.*
import l.*

// The initializers of an object expression in a composable call composables: its constructor takes the Composer.
@Composable fun one(): Ctl = object : Ctl { private val n = remember { made("one") }; override fun get() = n.length }
@Composable fun two(k: Int, w: Long): Ctl = object : Ctl {
    val s = remember(k) { made("two $k"); k }
    val t: Long
    init { t = remember { w + 1 }; Text("init $s $t") }
    override fun get() = s + t.toInt()
}
@Composable fun nested(k: Int) = object : Ctl {
    val s = object : Ctl { val t = remember(k) { made("nested $k") }; override fun get() = t.length }
    override fun get() = s.get() + k
}
@Composable fun delegated(k: Int) = object : Ctl { var s by remember { mutableStateOf(k) }; override fun get() = ++s }
@Composable fun branches(k: Int, b: Boolean) = object : Ctl {
    val t: Int
    init { if (b) { t = remember(k) { made("branch"); 2 } } else { t = 1 }; for (i in 0..1) Text("loop ${remember { i }}") }
    override fun get() = t
}
@Composable private fun calls(k: Int) = object : Ctl {
    val a = add(k); val b = k.let { add(it, 5) }; val c = colour; val body: @Composable (Int) -> Unit = { Text("body $it $k") }
    val same = currentComposer
    override fun get() = a + b + c
}
@Composable fun <T : Any> generic(v: T, make: (T) -> Int) = object : Ctl { val s = remember(v) { make(v) }; override fun get() = s }
@Composable fun chosen(b: Boolean) { val o = if (b) object : Ctl { val s = remember { made("chosen") }; override fun get() = s.length } else null; Text("${o?.get()}") }
@Composable fun list(l: List<Int>) { l.forEach { i -> val o = object : Ctl { val s = remember { made("item $i") }; override fun get() = s.length }; Text("${o.get()}") } }
@Composable fun omitted(c: Ctl = object : Ctl { val s = remember { made("default") }; override fun get() = s.length }) { Text("${c.get()}") }
class Shown(val k: Int) { @Composable operator fun getValue(r: Any?, p: kotlin.reflect.KProperty<*>) = remember(k) { made("shown $k").length } }
@Composable fun read(k: Int): Ctl { val n by Shown(k); return object : Ctl { val s = n; val f = try { { s } } finally {}; override fun get() = f() } }
class Host(val h: Int) { @Composable fun member(k: Int) = object : Ctl { val s = remember(h, k) { h + k }; override fun get() = s + h } }
@Composable inline fun here(k: Int, crossinline f: (Int) -> Int) = object : Ctl { val s = remember(k) { made("here $k"); f(k) }; override fun get() = f(s) }
val state = mutableStateOf(1)
@Composable fun Screen() {
    val k = state.value
    Text("screen $k ${one().get()} ${two(k, 3L).get()} ${nested(k).get()} ${delegated(k).get()} ${branches(k, true).get()} ${branches(k, false).get()}")
    val c = calls(k); c.body(4); Text("${c.get()} ${c.same === currentComposer}")
    Text("${generic("text") { it.length }.get()} ${Host(2).member(k).get()} ${read(k).get()}")
    key(k) { chosen(true) }; chosen(false); list(listOf(1, 2)); omitted()
    Text("${here(k) { it + 10 }.get()} ${there(k).get()} ${thereWith(k) { it + 20 }.get()}")
}
class Nodes : AbstractApplier<Unit>(Unit) {
    override fun insertTopDown(index: Int, instance: Unit) {}
    override fun insertBottomUp(index: Int, instance: Unit) {}
    override fun remove(index: Int, count: Int) {}
    override fun move(from: Int, to: Int, count: Int) {}
    override fun onClear() {}
}
fun main() = runBlocking {
    val clock = BroadcastFrameClock()
    withContext(clock) {
        val recomposer = Recomposer(coroutineContext)
        val job = launch { recomposer.runRecomposeAndApplyChanges() }
        Composition(Nodes(), recomposer).setContent { Screen() }
        for (i in 2..3) {
            state.value = i; androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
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
// FILE: lib/l.kt
package l
import androidx.compose.runtime.*

interface Ctl { fun get(): Int }
fun made(s: String): String { println("made $s"); return s }
@Composable fun Text(s: String) { println(s) }
@Composable fun add(k: Int, by: Int = 1): Int = remember(k) { k + by }
val colour: Int @Composable get() = remember { 7 }
@Composable inline fun there(k: Int): Ctl = object : Ctl { val s = remember(k) { made("there $k"); k }; override fun get() = s }
@Composable inline fun thereWith(k: Int, crossinline f: (Int) -> Int): Ctl = object : Ctl { val s = remember(k) { f(k) }; override fun get() = f(s) }
