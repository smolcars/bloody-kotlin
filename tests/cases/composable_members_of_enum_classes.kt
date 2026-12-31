// WRONG CLASSES: $ComposeDefaultImpls.
// PLUGIN: compose
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.tooling.*
import kotlinx.coroutines.*
import l.*

// For Compose's plugin a member of an enum class can be overridden if it is open or an override that isn't final, also if no entry has a body. Such a member of type
// Unit never restarts and isn't skipped when its caller runs again. Its other members follow the usual rules.
val on = mutableStateOf(0)
val inner = mutableStateOf(0)
// Compose doesn't see changes of this one, so only what runs again prints the new number.
var hidden = 0
fun show(name: String) = println("$name $hidden ${inner.value}")
@Composable fun Leaf(k: Int) { println("leaf $k") }

interface Shown {
    @Composable fun Show(k: Int)
    @get:Composable val got: Unit
    @Composable fun String.Ext(k: Int)
    @get:Composable val String.ext: Unit
}
interface Marked {
    @NonRestartableComposable @Composable fun Show(k: Int)
    @get:NonRestartableComposable @get:Composable val got: Unit
    @NonSkippableComposable @Composable fun String.Ext(k: Int)
    @get:ExplicitGroupsComposable @get:Composable val String.ext: Unit
}
interface WithDefault { @Composable fun Show(k: Int = 1) }
interface WithBody { @Composable fun Show(k: Int) { show("body $k") }; @get:Composable val got: Unit get() { show("body getter") } }
interface Valued { @Composable fun Get(k: Int): Int; @get:Composable val got: Int }
interface WithContext { context(s: String) @Composable fun Show(k: Int); context(s: String) @get:Composable val got: Unit }
interface Generic<T> { @Composable fun Show(k: T) }

enum class Plain : Shown {
    A;
    @Composable override fun Show(k: Int) { show("plain $k") }
    override val got: Unit @Composable get() { show("plain getter") }
    @Composable override fun String.Ext(k: Int) { show("plain extension $k") }
    override val String.ext: Unit @Composable get() { show("plain extension getter") }
}
enum class OfLibrary : LibraryShown {
    A;
    @Composable override fun Show(k: Int) { show("of library $k") }
    override val got: Unit @Composable get() { show("of library getter") }
    @Composable override fun String.Ext(k: Int) { show("of library extension $k") }
    override val String.ext: Unit @Composable get() { show("of library extension getter") }
}
enum class Defaults : WithDefault { A; @Composable override fun Show(k: Int) { show("default $k") } }
enum class Inheriting : WithBody { A }
enum class Values : Valued { A; @Composable override fun Get(k: Int): Int { show("value $k"); return remember { k } }; override val got: Int @Composable get() { show("value getter"); return remember { 3 } } }
enum class Contexts : WithContext {
    A;
    context(s: String) @Composable override fun Show(k: Int) { show("context $s $k") }
    context(s: String) override val got: Unit @Composable get() { show("context getter $s") }
}
enum class Generics : Generic<Int> { A; @Composable override fun Show(k: Int) { show("generic $k") } }
enum class Annotated : Shown {
    A;
    @NonRestartableComposable @Composable override fun Show(k: Int) { show("annotated $k") }
    @get:NonSkippableComposable @get:Composable override val got: Unit get() { show("annotated getter") }
    @ExplicitGroupsComposable @Composable override fun String.Ext(k: Int) { show("annotated extension $k") }
    @get:ReadOnlyComposable @get:Composable override val String.ext: Unit get() { show("annotated extension getter") }
}
enum class Flow : Shown {
    A;
    @Composable override fun Show(k: Int) { if (hidden == 1) return; show("early $k"); Leaf(k) }
    override val got: Unit @Composable get() { Leaf(0); for (i in 1..2) Leaf(i) }
    @Composable override fun String.Ext(k: Int) { if (hidden == 0) Leaf(k) else println(remember { hidden }) }
    override val String.ext: Unit @Composable get() { listOf(1, 2).forEach { println(remember { it + hidden }) } }
}
enum class Using(val n: Int) : Shown {
    A(4), B(5);
    @Composable override fun Show(k: Int) { show("using $name $n $k") }
    override val got: Unit @Composable get() { show("using getter $name $n") }
    @Composable override fun String.Ext(k: Int) { show("using extension $name $n $this $k") }
    override val String.ext: Unit @Composable get() { show("using extension getter $name $n $this") }
}

// Ordinary members, and those that say whether they can be overridden.
enum class Own {
    A;
    @Composable fun Show(k: Int) { show("own $k") }
    val got: Unit @Composable get() { show("own getter") }
    @Composable fun String.Ext(k: Int) { show("own extension $k") }
    val String.ext: Unit @Composable get() { show("own extension getter") }
    @Composable fun Default(k: Int = 1) { show("own default $k") }
    @Composable internal fun Internal(k: Int) { show("internal $k") }
    @Composable private fun Private(k: Int) { show("private $k") }
    private val hiddenGot: Unit @Composable get() { show("private getter") }
    @Composable fun CallPrivate() { Private(1); hiddenGot }
    @Composable open fun Open(k: Int) { show("open $k") }
    open val openGot: Unit @Composable get() { show("open getter") }
    @Composable open fun OpenDefault(k: Int = 1) { show("open default $k") }
    @Composable open fun OpenGet(k: Int): Int = remember { k } + inner.value
    open val openValue: Int @Composable get() { if (hidden == 1) return 7; return remember { 6 } }
    @Composable open fun OpenLoop(k: Int) { Leaf(k); for (i in 1..k) Leaf(i) }
    @NonRestartableComposable @Composable open fun OpenAnnotated(k: Int) { show("open annotated $k") }
    @ExplicitGroupsComposable @Composable open fun OpenExplicit(k: Int) { show("open explicit $k") }
    @ReadOnlyComposable @Composable open fun OpenReading(k: Int) { show("open reading $k") }
    @Composable internal open fun OpenInternal(k: Int) { show("open internal $k") }
    @Composable inline fun Inline(k: Int) { show("inline $k") }
    @Composable fun Get(k: Int): Int = remember { k } + inner.value
    companion object { @Composable fun Show(k: Int) { show("companion $k") }; val got: Unit @Composable get() { show("companion getter") } }
    class Nested : Shown {
        @Composable override fun Show(k: Int) { show("nested $k") }
        override val got: Unit @Composable get() { show("nested getter") }
        @Composable override fun String.Ext(k: Int) { show("nested extension $k") }
        override val String.ext: Unit @Composable get() { show("nested extension getter") }
    }
}
enum class Final : Shown {
    A;
    @Composable final override fun Show(k: Int) { show("final $k") }
    final override val got: Unit @Composable get() { show("final getter") }
    @Composable final override fun String.Ext(k: Int) { show("final extension $k") }
    final override val String.ext: Unit @Composable get() { show("final extension getter") }
}

// With entries that have bodies, whose own members can't be overridden.
enum class Bodies : Shown {
    A {
        @Composable override fun Show(k: Int) { show("entry $k") }
        override val got: Unit @Composable get() { show("entry getter") }
        @Composable override fun String.Ext(k: Int) { show("entry extension $k") }
        override val String.ext: Unit @Composable get() { show("entry extension getter") }
        @Composable override fun Abstract(k: Int) { show("entry abstract $k"); Inside(k) }
        @Composable fun Inside(k: Int) { show("inside entry $k") }
    },
    B { @Composable override fun Abstract(k: Int) { show("entry abstract $k") } };
    @Composable override fun Show(k: Int) { show("beside bodies $k") }
    override val got: Unit @Composable get() { show("beside bodies getter") }
    @Composable override fun String.Ext(k: Int) { show("beside bodies extension $k") }
    override val String.ext: Unit @Composable get() { show("beside bodies extension getter") }
    @Composable abstract fun Abstract(k: Int)
    @Composable fun Ordinary(k: Int) { show("ordinary beside bodies $k") }
}

open class ShownObject : Shown {
    @Composable override fun Show(k: Int) { show("by $k") }
    override val got: Unit @Composable get() { show("by getter") }
    @Composable override fun String.Ext(k: Int) { show("by extension $k") }
    override val String.ext: Unit @Composable get() { show("by extension getter") }
}
open class MarkedObject : Marked {
    @Composable override fun Show(k: Int) { show("by marked $k") }
    override val got: Unit @Composable get() { show("by marked getter") }
    @Composable override fun String.Ext(k: Int) { show("by marked extension $k") }
    override val String.ext: Unit @Composable get() { show("by marked extension getter") }
}
open class DefaultObject : WithDefault { @Composable override fun Show(k: Int) { show("by default $k") } }
open class ValuedObject : Valued { @Composable override fun Get(k: Int): Int { show("by value $k"); return remember { k } }; override val got: Int @Composable get() { show("by value getter"); return 3 } }
open class BodyObject : WithBody
open class ContextObject : WithContext {
    context(s: String) @Composable override fun Show(k: Int) { show("by context $s $k") }
    context(s: String) override val got: Unit @Composable get() { show("by context getter $s") }
}
enum class By(x: Shown) : Shown by x { A(ShownObject()); @Composable fun Own(k: Int) { show("own beside by $k") } }
enum class ByMarked(x: Marked) : Marked by x { A(MarkedObject()) }
enum class ByObject : Shown by ShownObject() { A }
enum class ByDefault(x: WithDefault) : WithDefault by x { A(DefaultObject()) }
enum class ByValued(x: Valued) : Valued by x { A(ValuedObject()) }
enum class ByBody(x: WithBody) : WithBody by x { A(BodyObject()) }
enum class ByContext(x: WithContext) : WithContext by x { A(ContextObject()) }
enum class ByBodies(x: Shown) : Shown by x { A(ShownObject()), B(ShownObject()) { @Composable override fun Show(k: Int) { show("entry over by $k") } } }
enum class ByPartly(x: Shown) : Shown by x { A(ShownObject()); @Composable override fun Show(k: Int) { show("partly $k") }; @Composable final override fun String.Ext(k: Int) { show("partly extension $k") } }
enum class ByLibrary(x: LibraryShown) : LibraryShown by x { A(LibraryObject()) }
class ByClass(x: Shown) : Shown by x
val byClass = ByClass(ShownObject())
val nested = Own.Nested()
val asShown: Shown = Plain.A

@Composable fun Part(content: @Composable (Int) -> Unit) { content(on.value) }

val parts: List<Pair<String, @Composable (Int) -> Unit>> = listOf(
    "Plain.Show" to { n -> println(n); Plain.A.Show(1) },
    "Plain.got" to { n -> println(n); Plain.A.got },
    "Plain.Ext" to { n -> println(n); with(Plain.A) { "s".Ext(1) } },
    "Plain.ext" to { n -> println(n); with(Plain.A) { "s".ext } },
    "OfLibrary.Show" to { n -> println(n); OfLibrary.A.Show(1) },
    "OfLibrary.got" to { n -> println(n); OfLibrary.A.got },
    "OfLibrary.Ext" to { n -> println(n); with(OfLibrary.A) { "s".Ext(1) } },
    "OfLibrary.ext" to { n -> println(n); with(OfLibrary.A) { "s".ext } },
    "InLibrary.Show" to { n -> println(n); InLibrary.A.Show(1) },
    "InLibrary.got" to { n -> println(n); InLibrary.A.got },
    "InLibrary.Ext" to { n -> println(n); with(InLibrary.A) { "s".Ext(1) } },
    "InLibrary.ext" to { n -> println(n); with(InLibrary.A) { "s".ext } },
    "asShown.Show" to { n -> println(n); asShown.Show(1) },
    "asShown.got" to { n -> println(n); asShown.got },
    "asShown.Ext" to { n -> println(n); with(asShown) { "s".Ext(1) } },
    "asShown.ext" to { n -> println(n); with(asShown) { "s".ext } },
    "Annotated.Show" to { n -> println(n); Annotated.A.Show(1) },
    "Annotated.got" to { n -> println(n); Annotated.A.got },
    "Annotated.Ext" to { n -> println(n); with(Annotated.A) { "s".Ext(1) } },
    "Annotated.ext" to { n -> println(n); with(Annotated.A) { "s".ext } },
    "Flow.Show" to { n -> println(n); Flow.A.Show(1) },
    "Flow.got" to { n -> println(n); Flow.A.got },
    "Flow.Ext" to { n -> println(n); with(Flow.A) { "s".Ext(1) } },
    "Flow.ext" to { n -> println(n); with(Flow.A) { "s".ext } },
    "Using.Show" to { n -> println(n); Using.A.Show(1) },
    "Using.got" to { n -> println(n); Using.A.got },
    "Using.Ext" to { n -> println(n); with(Using.A) { "s".Ext(1) } },
    "Using.ext" to { n -> println(n); with(Using.A) { "s".ext } },
    "Own.Show" to { n -> println(n); Own.A.Show(1) },
    "Own.got" to { n -> println(n); Own.A.got },
    "Own.Ext" to { n -> println(n); with(Own.A) { "s".Ext(1) } },
    "Own.ext" to { n -> println(n); with(Own.A) { "s".ext } },
    "Final.Show" to { n -> println(n); Final.A.Show(1) },
    "Final.got" to { n -> println(n); Final.A.got },
    "Final.Ext" to { n -> println(n); with(Final.A) { "s".Ext(1) } },
    "Final.ext" to { n -> println(n); with(Final.A) { "s".ext } },
    "Nested.Show" to { n -> println(n); nested.Show(1) },
    "Nested.got" to { n -> println(n); nested.got },
    "Nested.Ext" to { n -> println(n); with(nested) { "s".Ext(1) } },
    "Nested.ext" to { n -> println(n); with(nested) { "s".ext } },
    "Bodies.Show" to { n -> println(n); Bodies.A.Show(1) },
    "Bodies.got" to { n -> println(n); Bodies.A.got },
    "Bodies.Ext" to { n -> println(n); with(Bodies.A) { "s".Ext(1) } },
    "Bodies.ext" to { n -> println(n); with(Bodies.A) { "s".ext } },
    "beside bodies.Show" to { n -> println(n); Bodies.B.Show(1) },
    "beside bodies.got" to { n -> println(n); Bodies.B.got },
    "beside bodies.Ext" to { n -> println(n); with(Bodies.B) { "s".Ext(1) } },
    "beside bodies.ext" to { n -> println(n); with(Bodies.B) { "s".ext } },
    "By.Show" to { n -> println(n); By.A.Show(1) },
    "By.got" to { n -> println(n); By.A.got },
    "By.Ext" to { n -> println(n); with(By.A) { "s".Ext(1) } },
    "By.ext" to { n -> println(n); with(By.A) { "s".ext } },
    "ByMarked.Show" to { n -> println(n); ByMarked.A.Show(1) },
    "ByMarked.got" to { n -> println(n); ByMarked.A.got },
    "ByMarked.Ext" to { n -> println(n); with(ByMarked.A) { "s".Ext(1) } },
    "ByMarked.ext" to { n -> println(n); with(ByMarked.A) { "s".ext } },
    "ByObject.Show" to { n -> println(n); ByObject.A.Show(1) },
    "ByObject.got" to { n -> println(n); ByObject.A.got },
    "ByObject.Ext" to { n -> println(n); with(ByObject.A) { "s".Ext(1) } },
    "ByObject.ext" to { n -> println(n); with(ByObject.A) { "s".ext } },
    "ByBodies.Show" to { n -> println(n); ByBodies.A.Show(1) },
    "ByBodies.got" to { n -> println(n); ByBodies.A.got },
    "ByBodies.Ext" to { n -> println(n); with(ByBodies.A) { "s".Ext(1) } },
    "ByBodies.ext" to { n -> println(n); with(ByBodies.A) { "s".ext } },
    "ByBodies entry.Show" to { n -> println(n); ByBodies.B.Show(1) },
    "ByBodies entry.got" to { n -> println(n); ByBodies.B.got },
    "ByBodies entry.Ext" to { n -> println(n); with(ByBodies.B) { "s".Ext(1) } },
    "ByBodies entry.ext" to { n -> println(n); with(ByBodies.B) { "s".ext } },
    "ByPartly.Show" to { n -> println(n); ByPartly.A.Show(1) },
    "ByPartly.got" to { n -> println(n); ByPartly.A.got },
    "ByPartly.Ext" to { n -> println(n); with(ByPartly.A) { "s".Ext(1) } },
    "ByPartly.ext" to { n -> println(n); with(ByPartly.A) { "s".ext } },
    "ByLibrary.Show" to { n -> println(n); ByLibrary.A.Show(1) },
    "ByLibrary.got" to { n -> println(n); ByLibrary.A.got },
    "ByLibrary.Ext" to { n -> println(n); with(ByLibrary.A) { "s".Ext(1) } },
    "ByLibrary.ext" to { n -> println(n); with(ByLibrary.A) { "s".ext } },
    "ByInLibrary.Show" to { n -> println(n); ByInLibrary.A.Show(1) },
    "ByInLibrary.got" to { n -> println(n); ByInLibrary.A.got },
    "ByInLibrary.Ext" to { n -> println(n); with(ByInLibrary.A) { "s".Ext(1) } },
    "ByInLibrary.ext" to { n -> println(n); with(ByInLibrary.A) { "s".ext } },
    "ByClass.Show" to { n -> println(n); byClass.Show(1) },
    "ByClass.got" to { n -> println(n); byClass.got },
    "ByClass.Ext" to { n -> println(n); with(byClass) { "s".Ext(1) } },
    "ByClass.ext" to { n -> println(n); with(byClass) { "s".ext } },
    "Using, changing" to { n -> println(n); Using.entries[n].Show(1) },
    "Using.got, changing" to { n -> println(n); Using.entries[n].got },
    "Default" to { n -> println(n); Defaults.A.Show(1) },
    "Default, omitted" to { n -> println(n); Defaults.A.Show() },
    "Inheriting.Show" to { n -> println(n); Inheriting.A.Show(1) },
    "Inheriting.got" to { n -> println(n); Inheriting.A.got },
    "Values.Get" to { n -> println(n); println(Values.A.Get(1)) },
    "Values.got" to { n -> println(n); println(Values.A.got) },
    "Contexts.Show" to { n -> println(n); context("c") { Contexts.A.Show(1) } },
    "Contexts.got" to { n -> println(n); context("c") { Contexts.A.got } },
    "Generics" to { n -> println(n); Generics.A.Show(1) },
    "Own.Default()" to { n -> println(n); Own.A.Default() },
    "Own.Default(1)" to { n -> println(n); Own.A.Default(1) },
    "Own.Internal(1)" to { n -> println(n); Own.A.Internal(1) },
    "Own.CallPrivate()" to { n -> println(n); Own.A.CallPrivate() },
    "Own.Open(1)" to { n -> println(n); Own.A.Open(1) },
    "Own.openGot" to { n -> println(n); Own.A.openGot },
    "Own.OpenDefault()" to { n -> println(n); Own.A.OpenDefault() },
    "Own.OpenDefault(1)" to { n -> println(n); Own.A.OpenDefault(1) },
    "Own.Inline(1)" to { n -> println(n); Own.A.Inline(1) },
    "Own.OpenLoop(2)" to { n -> println(n); Own.A.OpenLoop(2) },
    "Own.OpenAnnotated(1)" to { n -> println(n); Own.A.OpenAnnotated(1) },
    "Own.OpenExplicit(1)" to { n -> println(n); Own.A.OpenExplicit(1) },
    "Own.OpenReading(1)" to { n -> println(n); Own.A.OpenReading(1) },
    "Own.OpenInternal(1)" to { n -> println(n); Own.A.OpenInternal(1) },
    "Own.Get" to { n -> println(n); println(Own.A.Get(1)) },
    "Own.OpenGet" to { n -> println(n); println(Own.A.OpenGet(1)) },
    "Own.openValue" to { n -> println(n); println(Own.A.openValue) },
    "companion.Show" to { n -> println(n); Own.Show(1) },
    "companion.got" to { n -> println(n); Own.got },
    "Bodies.Abstract" to { n -> println(n); Bodies.A.Abstract(1) },
    "Bodies.Abstract of B" to { n -> println(n); Bodies.B.Abstract(1) },
    "Bodies.Ordinary" to { n -> println(n); Bodies.A.Ordinary(1) },
    "By.Own" to { n -> println(n); By.A.Own(1) },
    "ByDefault" to { n -> println(n); ByDefault.A.Show(1) },
    "ByDefault, omitted" to { n -> println(n); ByDefault.A.Show() },
    "ByValued.Get" to { n -> println(n); println(ByValued.A.Get(1)) },
    "ByValued.got" to { n -> println(n); println(ByValued.A.got) },
    "ByBody.Show" to { n -> println(n); ByBody.A.Show(1) },
    "ByBody.got" to { n -> println(n); ByBody.A.got },
    "ByContext.Show" to { n -> println(n); context("c") { ByContext.A.Show(1) } },
    "ByContext.got" to { n -> println(n); context("c") { ByContext.A.got } },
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
            on.value = 0; inner.value = 0; hidden = 0; Snapshot.sendApplyNotifications()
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
            println("again"); hidden = 1; on.value = 1; frames()
            println("inside"); inner.value = 1; frames()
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
interface LibraryShown {
    @Composable fun Show(k: Int)
    @get:Composable val got: Unit
    @Composable fun String.Ext(k: Int)
    @get:Composable val String.ext: Unit
}
open class LibraryObject : LibraryShown {
    @Composable override fun Show(k: Int) { println("library $k") }
    override val got: Unit @Composable get() { println("library getter") }
    @Composable override fun String.Ext(k: Int) { println("library extension $k") }
    override val String.ext: Unit @Composable get() { println("library extension getter") }
}
enum class InLibrary : LibraryShown {
    A;
    @Composable override fun Show(k: Int) { println("in library $k") }
    override val got: Unit @Composable get() { println("in library getter") }
    @Composable override fun String.Ext(k: Int) { println("in library extension $k") }
    override val String.ext: Unit @Composable get() { println("in library extension getter") }
}
enum class ByInLibrary(x: LibraryShown) : LibraryShown by x { A(LibraryObject()) }
