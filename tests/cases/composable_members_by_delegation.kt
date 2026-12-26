// PLUGIN: compose
import androidx.compose.runtime.*
import kotlinx.coroutines.*
import l.*

// Delegated composable members, and a composable default in a value class.
@Composable fun Screen() { println(Icons.A.image); println(Icons.B.painter); val i: Icon = Icons.B; println(i.image); println(Wrap(Icons.A).image); println(Wrap(Icons.A).draw(3)) }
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
        Composition(Nodes(), recomposer).setContent { Screen() }
        recomposer.cancel(); job.join()
    }
}
// FILE: android/os/Looper.kt
package android.os
class Looper { fun getThread() = Thread.currentThread(); companion object { private val main = Looper(); @JvmStatic fun getMainLooper() = main } }
interface Parcelable { interface Creator<T>; interface ClassLoaderCreator<T> : Creator<T> }
object Trace { @JvmStatic fun beginSection(s: String) {}; @JvmStatic fun endSection() {} }
// FILE: lib/L.kt
package l
import androidx.compose.runtime.*
enum class Icons(private val icon: Icon) : Icon by icon { A(Icon.D(1)), B(Icon.D(2)) }
class Wrap(i: Icon) : Icon by i
interface Icon {
    @get:Composable val painter: Int
    @get:Composable val image: String
    @Composable fun draw(n: Int): String = remember(n) { "drawn $n" }
    @JvmInline value class D(val d: Int) : Icon { @get:Composable override val painter: Int get() = remember(d) { d }; @get:Composable override val image: String get() = "$d" }
}
