// PLUGIN: compose
import androidx.compose.runtime.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import l.*
class VM : UVM<Int, String, Long> {
    override val state = MutableStateFlow(1)
    override val effect = MutableSharedFlow<Long>(replay = 1).apply { tryEmit(5) }
    override fun event(event: String) = println(event)
}
@Composable fun Screen(vm: VM, onDone: (Long) -> Unit) {
    val (state, dispatch) = vm.observe { onDone(it) }
    dispatch("e" + state.value)
    println(nested("n") { println("ran") }())
    println(both({ "a$it" }, { "b$it" })(1))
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
        val vm = VM()
        Composition(Nodes(), recomposer).setContent { Screen(vm) { println("done $it") } }
        repeat(5) { yield() }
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
import kotlinx.coroutines.flow.*
interface UVM<STATE, EVENT, EFFECT> {
    val state: StateFlow<STATE>
    val effect: SharedFlow<EFFECT>?
    fun event(event: EVENT)
}
data class StateDispatch<STATE, EVENT>(val state: State<STATE>, val dispatch: (EVENT) -> Unit)
@Composable inline fun <reified STATE, EVENT, EFFECT> UVM<STATE, EVENT, EFFECT>.observe(crossinline handleEffect: (EFFECT) -> Unit): StateDispatch<STATE, EVENT> {
    val collectedState = state.collectAsState()
    val dispatch: (EVENT) -> Unit = { event(it) }
    effect?.let { effect -> LaunchedEffect(key1 = effect) { effect.collect { handleEffect(it) } } }
    return StateDispatch(state = collectedState, dispatch = dispatch)
}
@Composable inline fun nested(s: String, crossinline f: () -> Unit): () -> String = { val g = { f(); s }; g() }
@Composable inline fun both(crossinline f: (Int) -> String, noinline g: (Int) -> String): (Int) -> String { val h = { x: Int -> g(x) }; return { h(it) + f(it) } }
