// WRONG CLASSES: has no line numbers
// PLUGIN: compose
import androidx.compose.runtime.*
import kotlinx.coroutines.*
import l.*

// Composable functions whose parameters have a class with a `)` in its name.
class Blue : Theme { @Composable override fun Paint(a: `A)J`, l: Long) { Text("blue ${a.v} $l") } }
class Red : Wide() { @Composable override fun Paint(a: `A)J`, l: Long) { super.Paint(a, l); Text("red $l") } }
@Composable fun Own(a: `A)J`, l: Long = 3L, m: Meters = Meters(l), body: @Composable (`A)J`) -> Unit = { Text("own ${it.v}") }) { Text("$l $m"); body(a) }
@Composable fun read(a: `A)J`, l: Long = 4L): Long = remember(a) { a.v + l }
@Composable inline fun Around(a: `A)J`, l: Long = 5L, body: @Composable (`A)J`, Long) -> Unit) { body(a, l) }
@Composable fun Screen() {
    val a = `A)J`(3)
    Own(a); Own(a, 1L) { Text("given") }
    Text("${read(a)} ${read(a, 1L)}"); Around(a) { b, l -> Text("around ${b.v} $l") }
    val t: Theme = Blue(); t.Paint(a); Red().Paint(a, 9L); Label(a); Label(a, "x"); Text(a.color)
}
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
// FILE: lib/l.kt
package l
import androidx.compose.runtime.*

class `A)J`(val v: Int)
@JvmInline value class Meters(val m: Long)
@Composable fun Text(s: String) { println(s) }
interface Theme { @Composable fun Paint(a: `A)J`, l: Long = 7L) }
open class Wide : Theme { @Composable override fun Paint(a: `A)J`, l: Long) { Text("wide ${a.v} $l") } }
val `A)J`.color: String @Composable get() = remember { "color$v" }
@Composable fun Label(a: `A)J`, s: String = "label", m: Meters? = Meters(2L)) { Text("$s ${a.v} $m") }
