// WRONG CLASSES: WithDefault$ComposeDefaultImpls.Show$default
// PLUGIN: compose
// Composable members of local classes and object expressions run every time,
// members of all other classes are skipped when nothing they get has changed. So is a lambda
// that is converted to a fun interface, unless a variable that it uses has changed.
import androidx.compose.runtime.*
import kotlinx.coroutines.*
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
interface Shown { @Composable fun Show(k: Int) }
interface WithDefault { @Composable fun Show(s: String = "d") }
@Composable fun remembered(n: Int): Shown = object : Shown { val s = remember { "s" }; @Composable override fun Show(k: Int) { println("remembered $n $k") } }
fun ordinary(n: Int): Shown = object : Shown { @Composable override fun Show(k: Int) { println("ordinary $n") } }
@Composable fun local(n: Int): Shown { class L : Shown { @Composable override fun Show(k: Int) { println("local $n") } }; return L() }
@Composable fun inner(n: Int): Shown { class O { inner class I : Shown { @Composable override fun Show(k: Int) { println("inner $n") } } }; return O().I() }
@Composable fun defaults(n: Int): WithDefault = object : WithDefault { @Composable override fun Show(s: String) { println("defaults $n $s") } }
@Composable fun kept(n: Int) { val o = remember { object { @Composable fun Show() { println("kept $n") } } }; o.Show() }
@Composable fun early(n: Int) { val o = object { @Composable fun Show(k: Int) { if (k == 0) return; println("early $k"); println(remember { "once" }) } }; o.Show(n); println(remember { "after" }) }
@Composable fun content(n: Int) { val o = object { @Composable fun Show(c: @Composable () -> Unit) { c() } }; o.Show { println("content $n") }; o.Show { println("same") } }
@Composable fun deeper(n: Int) { val o = object { @Composable fun Show() { val p = object { @Composable fun Deep() { println("deep $n") } }; p.Deep(); @Composable fun f() { println("f $n") }; f() } }; o.Show() }
fun interface Convertible { @Composable fun Show(k: Int) }
@Composable fun converted(n: Int) { val c = Convertible { k -> println("converted $k") }; c.Show(1); Convertible { println("captures $n") }.Show(1) }
@Composable fun Taking(c: Convertible) { c.Show(2) }
fun make(n: Int) = Convertible { println("made $n") }
class Holder(val n: Int) { @Composable fun argument(m: Int) { Convertible { println("argument $m") }.Show(1) }; @Composable fun own() { Convertible { println("own $n") }.Show(1) } }
@Composable fun passing(n: Int) { Taking { println("passed $n $it") } }
@Composable fun taken() { Taking { println("taken $it"); val o = object { @Composable fun Show() { println("in taken") } }; o.Show() } }
enum class Entry : Shown { A { @Composable override fun Show(k: Int) { println("entry") } } }
object Single : Shown { @Composable override fun Show(k: Int) { println("object") } }
class Outer { inner class In : Shown { @Composable override fun Show(k: Int) { println("in") } }; companion object { @Composable fun Show(k: Int) { println("companion") } } }
@Composable fun Screen() {
    val n = on.value
    remembered(n).Show(1); ordinary(n).Show(1); local(n).Show(1); inner(n).Show(1); defaults(n).Show(); kept(n); early(n); content(n); deeper(n); converted(n); taken(); passing(n); make(n).Show(1); Holder(n).argument(n); Holder(n).own()
    val o = remember { Outer() }; Entry.A.Show(1); Single.Show(1); o.In().Show(1); Outer.Show(1)
}
fun main() { go() }
// FILE: android/os/Looper.kt
package android.os
class Looper { fun getThread() = Thread.currentThread(); companion object { private val main = Looper(); @JvmStatic fun getMainLooper() = main } }
interface Parcelable { interface Creator<T>; interface ClassLoaderCreator<T> : Creator<T> }
object Trace { @JvmStatic fun beginSection(s: String) {}; @JvmStatic fun endSection() {} }
