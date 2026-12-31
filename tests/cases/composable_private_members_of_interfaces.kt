// PLUGIN: compose
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.tooling.*
import kotlinx.coroutines.*
import l.*

// A private composable member of type Unit is the only one of an interface that has a restart group. The method of the lambda that runs it again is in the interface
// then, where the JVM allows no final methods, or without default methods in its `DefaultImpls`.
val on = mutableStateOf(0)
val inner = mutableStateOf(0)
// Compose doesn't see changes of this one, so only what runs again prints the new number.
var hidden = 0
fun show(name: String) = println("$name $hidden ${inner.value}")
@Composable fun Leaf(k: Int) { println("leaf $k") }

interface Shown {
    val name: String
    @Composable private fun own() { show("own") }
    @Composable private fun using(k: Int) { show("using $name $k") }
    private val got: Unit @Composable get() { show("getter") }
    @get:Composable private val gotUsing: Unit get() { show("getter $name") }
    @Composable private fun String.ext(k: Int) { show("extension $this $k $name") }
    private val String.extGot: Unit @Composable get() { show("extension getter $this $name") }
    @Composable private fun defaults(k: Int = 1, s: String = name) { show("defaults $k $s") }
    @Composable private fun wide(l: Long, d: Double, vararg k: Int) { show("wide $l $d ${k.toList()}") }
    context(c: String) @Composable private fun inContext(k: Int) { show("context $c $k") }
    context(c: String) private val gotInContext: Unit @Composable get() { show("context getter $c") }
    @Composable private fun <T> generic(t: T) { show("generic $t") }
    @Composable private fun boxed(n: UInt, r: Result<Int>) { show("boxed $n $r") }
    @Composable private fun around(content: @Composable (Int) -> Unit) { show("around"); content(1); listOf(2).forEach { content(it) } }
    @Composable private fun early(k: Int) { if (inner.value == 1) return; show("early $k"); Leaf(k) }
    @Composable private fun nested(k: Int) { show("nested $k"); own(); "n".ext(k); val run = { println("lambda $name $k") }; run() }
    // Those that never restart
    @Composable private fun value(k: Int): Int { show("value $k"); return remember { k } }
    private val gotValue: Int @Composable get() { show("value getter"); return remember { 3 } }
    @NonRestartableComposable @Composable private fun annotated(k: Int) { show("annotated $k") }
    private inline val inlined: Unit @Composable get() { show("inlined") }

    @Composable fun Own() { own() }
    @Composable fun Using(k: Int) { using(k) }
    @Composable fun Got() { got }
    @Composable fun GotUsing() { gotUsing }
    @Composable fun Ext(k: Int) { "e".ext(k); "e".extGot }
    @Composable fun Defaults(k: Int) { defaults(); defaults(k); defaults(s = "s") }
    @Composable fun Wide() { wide(1, 2.0, 3, 4) }
    @Composable fun InContext() { context("c") { inContext(1); gotInContext } }
    @Composable fun Generic() { generic(1); generic(name) }
    @Composable fun Boxed() { boxed(1u, Result.success(2)) }
    @Composable fun Around() { around { using(it); got } }
    @Composable fun Early() { early(1) }
    @Composable fun Nested(k: Int) { nested(k) }
    @Composable fun Values() { println(value(1)); println(gotValue); annotated(1); inlined }
    @Composable fun Lambda(): @Composable () -> Unit = { own(); using(8) }
    fun plain() = plainly()
    private fun plainly() = name
}
interface Generic<T : Any> {
    val held: T
    @Composable private fun own(t: T) { show("held $t $held") }
    @Composable private fun T.ext() { show("held extension $this") }
    private val T.got: Unit @Composable get() { show("held getter $this") }
    @Composable fun Call(t: T) { own(t); t.ext(); held.got }
}
interface Another : Shown { @Composable private fun second() { show("another") }; @Composable fun Second() { second() } }
fun interface Drawn { @Composable fun Draw(k: Int); @Composable private fun own(k: Int) { show("drawn $k"); Draw(k) }; @Composable fun Twice() { own(1); own(2) } }
sealed interface Sealed { @Composable private fun own() { show("sealed") }; @Composable fun Call() { own() }; class In(val n: Int) : Sealed; data object Single : Sealed }
interface Outer {
    interface Inner { @Composable private fun own() { show("inner interface") }; @Composable fun Call() { own() } }
    companion object { @Composable private fun own() { show("companion") }; @Composable fun Call() { own() }; private val got: Unit @Composable get() { show("companion getter") }; @Composable fun Got() { got } }
}
val drawn = Drawn { show("drawing $it") }
// The members of a companion block are static methods of the interface, and those that aren't private restart as well.
interface Block {
    companion {
        @Composable private fun own(k: Int) { show("block $k") }
        @Composable private fun defaults(k: Int = 1, s: String = "s") { show("block defaults $k $s") }
        private val got: Unit @Composable get() { show("block getter") }
        @Composable fun Show(k: Int) { show("block public $k") }
        val shown: Unit @Composable get() { show("block public getter") }
        @Composable fun Call(k: Int) { own(k); defaults(); defaults(k); got }
    }
}
class Of(override val name: String) : Shown
class Both(override val name: String) : Another { @Composable private fun own() { show("class own") }; @Composable fun Third() { own() } }
class Held(override val held: Int) : Generic<Int>
class Inside(val n: Int) : Outer.Inner
enum class Entry : Shown { A }
object Single : Shown { override val name get() = "single" }
class By(s: Shown) : Shown by s
class OfLibrary(override val name: String) : LibraryShown
abstract class Between : Shown
class Below(override val name: String) : Between()
interface Overriding : Shown { @Composable override fun Own() { super.Own(); mine() }; @Composable private fun mine() { show("overriding") } }
class OfOverriding(override val name: String) : Overriding

@Composable fun Part(content: @Composable (Int) -> Unit) { content(on.value) }

// A new object each time has other arguments, `Entry.A` and `Single` the same ones, so theirs are skipped.
val parts: List<Pair<String, @Composable (Int) -> Unit>> = listOf(
    "Entry.A.Own()" to { n -> println(n); Entry.A.Own() },
    "Entry.A.Using(1)" to { n -> println(n); Entry.A.Using(1) },
    "Entry.A.Using(n)" to { n -> println(n); Entry.A.Using(n) },
    "Entry.A.Got()" to { n -> println(n); Entry.A.Got() },
    "Entry.A.GotUsing()" to { n -> println(n); Entry.A.GotUsing() },
    "Entry.A.Ext(1)" to { n -> println(n); Entry.A.Ext(1) },
    "Entry.A.Defaults(2)" to { n -> println(n); Entry.A.Defaults(2) },
    "Entry.A.Wide()" to { n -> println(n); Entry.A.Wide() },
    "Entry.A.InContext()" to { n -> println(n); Entry.A.InContext() },
    "Entry.A.Generic()" to { n -> println(n); Entry.A.Generic() },
    "Entry.A.Boxed()" to { n -> println(n); Entry.A.Boxed() },
    "Entry.A.Around()" to { n -> println(n); Entry.A.Around() },
    "Entry.A.Early()" to { n -> println(n); Entry.A.Early() },
    "Entry.A.Nested(1)" to { n -> println(n); Entry.A.Nested(1) },
    "Entry.A.Values()" to { n -> println(n); Entry.A.Values() },
    "Entry.A.Lambda()()" to { n -> println(n); Entry.A.Lambda()() },
    "Of('o').Own()" to { n -> println(n); Of("o").Own() },
    "Of('o').Using(1)" to { n -> println(n); Of("o").Using(1) },
    "Of('o').Using(n)" to { n -> println(n); Of("o").Using(n) },
    "Of('o').Got()" to { n -> println(n); Of("o").Got() },
    "Of('o').GotUsing()" to { n -> println(n); Of("o").GotUsing() },
    "Of('o').Ext(1)" to { n -> println(n); Of("o").Ext(1) },
    "Of('o').Defaults(2)" to { n -> println(n); Of("o").Defaults(2) },
    "Of('o').Wide()" to { n -> println(n); Of("o").Wide() },
    "Of('o').InContext()" to { n -> println(n); Of("o").InContext() },
    "Of('o').Generic()" to { n -> println(n); Of("o").Generic() },
    "Of('o').Boxed()" to { n -> println(n); Of("o").Boxed() },
    "Of('o').Around()" to { n -> println(n); Of("o").Around() },
    "Of('o').Early()" to { n -> println(n); Of("o").Early() },
    "Of('o').Nested(1)" to { n -> println(n); Of("o").Nested(1) },
    "Of('o').Values()" to { n -> println(n); Of("o").Values() },
    "Of('o').Lambda()()" to { n -> println(n); Of("o").Lambda()() },
    "Single.Own()" to { n -> println(n); Single.Own() },
    "Single.Using(1)" to { n -> println(n); Single.Using(1) },
    "By(Of('b')).Using(1)" to { n -> println(n); By(Of("b")).Using(1) },
    "By(Single).Got()" to { n -> println(n); By(Single).Got() },
    "Below('b').Using(1)" to { n -> println(n); Below("b").Using(1) },
    "Both('b').Own()" to { n -> println(n); Both("b").Own() },
    "Both('b').Second()" to { n -> println(n); Both("b").Second() },
    "Both('b').Third()" to { n -> println(n); Both("b").Third() },
    "OfOverriding('v').Own()" to { n -> println(n); OfOverriding("v").Own() },
    "Held(1).Call(2)" to { n -> println(n); Held(1).Call(2) },
    "drawn.Twice()" to { n -> println(n); drawn.Twice() },
    "Sealed.In(1).Call()" to { n -> println(n); Sealed.In(1).Call() },
    "Sealed.Single.Call()" to { n -> println(n); Sealed.Single.Call() },
    "Inside(1).Call()" to { n -> println(n); Inside(1).Call() },
    "Outer.Call()" to { n -> println(n); Outer.Call() },
    "Outer.Got()" to { n -> println(n); Outer.Got() },
    "Block.Call(1)" to { n -> println(n); Block.Call(1) },
    "Block.Show(1)" to { n -> println(n); Block.Show(1) },
    "Block.Show(n)" to { n -> println(n); Block.Show(n) },
    "Block.shown" to { n -> println(n); Block.shown },
    "object : Shown { override val name = 'anonymous' }.Using(1)" to { n -> println(n); object : Shown { override val name = "anonymous" }.Using(1) },
    "println(Entry.A.plain())" to { n -> println(n); println(Entry.A.plain()) },
    "OfLibrary('l').Using(1)" to { n -> println(n); OfLibrary("l").Using(1) },
    "OfLibrary('l').Got()" to { n -> println(n); OfLibrary("l").Got() },
    "OfLibrary('l').Ext(1)" to { n -> println(n); OfLibrary("l").Ext(1) },
    "OfLibrary('l').Defaults(2)" to { n -> println(n); OfLibrary("l").Defaults(2) },
    "InLibrary.Using(1)" to { n -> println(n); InLibrary.Using(1) },
    "InLibrary.Got()" to { n -> println(n); InLibrary.Got() },
    "InLibrary.Ext(1)" to { n -> println(n); InLibrary.Ext(1) },
    "InLibrary.Defaults(2)" to { n -> println(n); InLibrary.Defaults(2) },
)

class Nodes : AbstractApplier<Unit>(Unit) {
    override fun insertTopDown(index: Int, instance: Unit) {}
    override fun insertBottomUp(index: Int, instance: Unit) {}
    override fun remove(index: Int, count: Int) {}
    override fun move(from: Int, to: Int, count: Int) {}
    override fun onClear() {}
}

// The groups below, with an R where one can run again.
fun shape(group: CompositionGroup): String {
    val below = group.compositionGroups.joinToString("") { shape(it) }
    return (if (group.data.any { it is RecomposeScope }) "R" else "") + "($below)"
}

fun main() = runBlocking {
    val clock = BroadcastFrameClock()
    withContext(clock) {
        for ((name, content) in parts) {
            on.value = 0; inner.value = 0; hidden = 0; libraryInner.value = 0; libraryHidden = 0; Snapshot.sendApplyNotifications()
            val recomposer = Recomposer(coroutineContext)
            val job = launch { recomposer.runRecomposeAndApplyChanges() }
            val composition = Composition(Nodes(), recomposer)
            var data: CompositionData? = null
            println("-- $name")
            composition.setContent { data = currentComposer.compositionData; Part(content) }
            suspend fun frames() { Snapshot.sendApplyNotifications(); repeat(5) { yield(); clock.sendFrame(0); yield() } }
            // The recomposer runs everything again once when it starts.
            println("start"); frames()
            println(data!!.compositionGroups.joinToString("") { shape(it) })
            println("again"); hidden = 1; libraryHidden = 1; on.value = 1; frames()
            println("inside"); inner.value = 1; libraryInner.value = 1; frames()
            println(data!!.compositionGroups.joinToString("") { shape(it) })
            composition.dispose(); recomposer.cancel(); job.join()
        }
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
var libraryHidden = 0
val libraryInner = mutableStateOf(0)
fun libraryShow(name: String) = println("$name $libraryHidden ${libraryInner.value}")
interface LibraryShown {
    val name: String
    @Composable private fun using(k: Int) { libraryShow("library $name $k") }
    private val got: Unit @Composable get() { libraryShow("library getter") }
    @Composable private fun String.ext(k: Int) { libraryShow("library extension $this $k $name") }
    private val String.extGot: Unit @Composable get() { libraryShow("library extension getter $this $name") }
    @Composable private fun defaults(k: Int = 1, s: String = name) { libraryShow("library defaults $k $s") }
    @Composable fun Using(k: Int) { using(k) }
    @Composable fun Got() { got }
    @Composable fun Ext(k: Int) { "e".ext(k); "e".extGot }
    @Composable fun Defaults(k: Int) { defaults(); defaults(k) }
}
object InLibrary : LibraryShown { override val name get() = "in library" }
// CASE: default
// OPTIONS: -Xcompanion-blocks-and-extensions
// CASE: no_compatibility
// OPTIONS: -Xcompanion-blocks-and-extensions -jvm-default=no-compatibility
// LIBRARY OPTIONS: -jvm-default=no-compatibility
// CASE: disable
// OPTIONS: -Xcompanion-blocks-and-extensions -jvm-default=disable
// LIBRARY OPTIONS: -jvm-default=disable
// CASE: library_without_default_methods
// OPTIONS: -Xcompanion-blocks-and-extensions
// LIBRARY OPTIONS: -jvm-default=disable
