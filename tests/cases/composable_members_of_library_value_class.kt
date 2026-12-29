// PLUGIN: compose
import androidx.compose.runtime.*
import kotlinx.coroutines.*
import l.*

// The class's static methods take its value before the parameters, the Composer and its ints.
@Composable fun Screen() {
    val name = Name("n")
    name.show(1)
    name.titled { println("title of $it") }
    name.both({ n, s -> println("$n $s") }) { println("last") }
    name.defaults()
    name.defaults(3)
    println(name.length("abc"))
    with(name) { "x".beside(2) }
    Size(2f).both({ n, s -> println("$n $s") }) { println("last") }
    context("c") {
        inContext({ println(it) }) { 5 }
        inContext({ println(it) }, "u") { 5 }
        name.withContext()
        name.withContext(b = "b")
        inlined()
        own()
        own(b = "b")
    }
}
context(c: String) @Composable fun own(n: Int = 3, b: String = "$n") { println("$c $n $b") }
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
@JvmInline value class Name(val value: String) {
    @Composable fun show(n: Int) { println("$value $n") }
    @Composable fun titled(title: @Composable (String) -> Unit) { title(value) }
    @Composable fun both(a: @Composable (Int, String) -> Unit, b: () -> Unit) { a(1, value); b() }
    @Composable fun defaults(n: Int = 7, other: String = value) { println("$n $other") }
    @Composable fun length(s: String): Int = s.length + value.length
    context(c: String) @Composable fun withContext(n: Int = 3, b: String = value) { println("$c $n $b") }
    @Composable fun String.beside(n: Int) { println("$this $value $n") }
}
@JvmInline value class Size(val value: Float) {
    @Composable fun both(a: @Composable (Int, String) -> Unit, b: () -> Unit) { a(1, "$value"); b() }
}
context(c: String) @Composable fun inContext(a: (String) -> Unit, s: String = "s", b: () -> Int) { a("$c$s${b()}") }
context(c: String) @Composable inline fun inlined(n: Int = 3) { println("$c $n") }
