// WRONG CLASSES: has no line numbers
// PLUGIN: compose
import androidx.compose.runtime.*
import kotlinx.coroutines.*
import l.*

// A composable extension that a library class overrides has the interface's default values.
@Composable fun Screen() {
    with(TextRenderer()) { "a".Render(1); "b".Render(2, "?"); Render("c") }
    with(NumberRenderer()) { 3.Render(1); 4.Render(2, "?") }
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
// FILE: lib/Lib.kt
package l
import androidx.compose.runtime.*
interface Renderer<T> {
    @Composable fun T.Render(times: Int, suffix: String = ".", accept: (String) -> Boolean = { true })
    @Composable fun Render(value: T, suffix: String = "!") { value.Render(3, suffix) }
}
class TextRenderer : Renderer<String> {
    @Composable override fun String.Render(times: Int, suffix: String, accept: (String) -> Boolean) { if (accept(this)) println(repeat(times) + suffix) }
}
class NumberRenderer : Renderer<Int> {
    @Composable override fun Int.Render(times: Int, suffix: String, accept: (String) -> Boolean) { if (accept("$this")) println("${this * times}$suffix") }
}
