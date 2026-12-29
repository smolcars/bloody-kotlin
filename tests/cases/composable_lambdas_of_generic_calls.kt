// PLUGIN: compose
// A lambda for a type parameter is composable if the result of its call has to be: as an argument, a body, or among others.
import androidx.compose.runtime.*
import kotlinx.coroutines.*

@Composable fun Text(s: String) { println(s) }
fun <E> same(e: E): E = e
fun <E> second(a: E, b: E): E = b
fun <E, R> E.made(make: (E) -> R): R = make(this)
fun taken(f: @Composable () -> Unit) = f
fun takenAll(fs: List<@Composable () -> Unit>) = fs
fun body(): @Composable () -> Unit = same { Text("body") }
val given: @Composable () -> Unit = { Text("given") }

@Composable fun Screen() {
    taken(same({ Text("argument") }))()
    taken(second(given, { Text("beside") }))()
    taken(1.made { { Text("made $it") } })()
    body()()
    for (f in takenAll(listOf({ Text("first") }, { Text("second") }))) f()
    for (f in takenAll(listOfNotNull(given, { Text("not null") }, null))) f()
    val listed: List<@Composable () -> Unit> = listOf({ Text("listed") })
    for (f in listed) f()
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
        val composition = Composition(Nodes(), recomposer)
        composition.setContent { Screen() }
        recomposer.cancel(); job.join()
    }
}
// FILE: android/os/Looper.kt
package android.os
class Looper { fun getThread() = Thread.currentThread(); companion object { private val main = Looper(); @JvmStatic fun getMainLooper() = main } }
interface Parcelable { interface Creator<T>; interface ClassLoaderCreator<T> : Creator<T> }
object Trace { @JvmStatic fun beginSection(s: String) {}; @JvmStatic fun endSection() {} }
