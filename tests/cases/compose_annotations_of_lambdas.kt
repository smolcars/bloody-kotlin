// PLUGIN: compose
// Compose keeps a lambda for the next composition unless @DontMemoize says otherwise, wherever that stands: before a trailing lambda,
// behind a member, beside other annotations or before a label. What gets the same lambda again is skipped then. @Composable lets a lambda call composables in the same places.
import androidx.compose.runtime.*
import kotlinx.coroutines.*

@Composable fun Kept(name: String, f: () -> Unit) { println(name) }
class Holder { @Composable fun Kept(name: String, f: () -> Unit) { println("member $name") } }
val holder = Holder()

@Composable fun Screen(n: Int, label: String) {
    println("composition $n")
    val plain = { println(label) }
    Kept("plain", plain)
    val dont = @DontMemoize { println(label) }
    Kept("dont", dont)
    val beside = @Suppress("x") @DontMemoize { println(label) }
    Kept("beside", beside)
    val other = @Suppress("x") { println(label) }
    Kept("other", other)
    Kept("trailing") { println(label) }
    Kept("trailing dont") @DontMemoize { println(label) }
    Kept("labelled dont") @DontMemoize l@{ println(label); return@l }
    holder.Kept("trailing") { println(label) }
    holder.Kept("trailing dont") @DontMemoize { println(label) }
    Shown(@Composable { Text("argument") })
    Shown(@androidx.compose.runtime.Composable { Text("full name") })
    val composable = @Suppress("x") @Composable { Text("value") }
    composable()
    val both = remember { taken(1) @Composable @DontMemoize l@{ Text("both"); return@l } }
    both()
}
@Composable fun Text(s: String) { println(s) }
@Composable fun Shown(f: @Composable () -> Unit) { f() }
fun taken(n: Int, f: @Composable () -> Unit) = f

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
        val n = mutableStateOf(1)
        val composition = Composition(Nodes(), recomposer)
        val content = @Composable { Screen(n.value, "label") }
        composition.setContent(content)
        n.value = 2
        composition.setContent(content)
        recomposer.cancel(); job.join()
    }
}
// FILE: android/os/Looper.kt
package android.os
class Looper { fun getThread() = Thread.currentThread(); companion object { private val main = Looper(); @JvmStatic fun getMainLooper() = main } }
interface Parcelable { interface Creator<T>; interface ClassLoaderCreator<T> : Creator<T> }
object Trace { @JvmStatic fun beginSection(s: String) {}; @JvmStatic fun endSection() {} }
