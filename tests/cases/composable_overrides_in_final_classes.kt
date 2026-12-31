// WRONG CLASSES: $ComposeDefaultImpls.
// PLUGIN: compose
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.tooling.*
import kotlinx.coroutines.*
import l.*

// Composable overrides that no other overrides, which don't use `this`. One that has the default values of the function that it overrides never restarts and
// always runs, as that function's own method for them restarts. One without restarts and is skipped, as a function that overrides nothing. Those that don't
// restart, as they return a value, have a group around them: the next call may be of another override, which remembers something else.
val on = mutableStateOf(0)
val inner = mutableStateOf(0)

class Plain(val n: Int) : Shown { @Composable override fun Show(k: Int) { println("plain $k ${inner.value}") } }
class Default(val n: Int) : WithDefault { @Composable override fun Show(k: Int) { println("default $k ${inner.value}") } }
class LibraryPlain(val n: Int) : LibraryShown { @Composable override fun Show(k: Int) { println("library plain $k ${inner.value}") } }
class LibraryDefault(val n: Int) : LibraryWithDefault { @Composable override fun Show(k: Int) { println("library default $k ${inner.value}") } }
class OfOpen(val n: Int) : Open() { @Composable override fun Show(k: Int) { println("of open $k ${inner.value}") } }
class OfOpenDefault(val n: Int) : OpenDefault() { @Composable override fun Show(k: Int) { println("of open default $k ${inner.value}") } }
class OfMiddle(val n: Int) : Middle() { @Composable override fun Show(k: Int) { println("of middle $k ${inner.value}") } }
open class FinalMember(val n: Int) : Shown { @Composable final override fun Show(k: Int) { println("final member $k ${inner.value}") } }
open class FinalMemberDefault(val n: Int) : WithDefault { @Composable final override fun Show(k: Int) { println("final member default $k ${inner.value}") } }
open class OpenOverride(val n: Int) : Shown { @Composable override fun Show(k: Int) { println("open override $k ${inner.value}") } }
open class OpenOverrideDefault(val n: Int) : WithDefault { @Composable override fun Show(k: Int) { println("open override default $k ${inner.value}") } }
class Own(val n: Int) { @Composable fun Show(k: Int) { println("own $k ${inner.value}") } }
class OwnDefault(val n: Int) { @Composable fun Show(k: Int = 1) { println("own default $k ${inner.value}") } }
class Using(val n: Int) : Shown { @Composable override fun Show(k: Int) { println("using $k $n ${inner.value}") } }
class UsingDefault(val n: Int) : WithDefault { @Composable override fun Show(k: Int) { println("using default $k $n ${inner.value}") } }
class Value(val n: Int) : Valued { @Composable override fun Get(k: Int): Int { println("value $k ${inner.value}"); return remember { k } } }
class Fixed(val n: Int) : Shown { @NonRestartableComposable @Composable override fun Show(k: Int) { println("fixed $k ${inner.value}") } }
class Reading(val n: Int) : Valued { @ReadOnlyComposable @Composable override fun Get(k: Int): Int = k + inner.value }
class Getter(val n: Int) : Gets { override val got: Int @Composable get() = remember { 3 } + inner.value }
class Explicit(val n: Int) : Shown { @ExplicitGroupsComposable @Composable override fun Show(k: Int) { currentComposer.startReplaceGroup(5); println("explicit $k ${inner.value}"); currentComposer.endReplaceGroup() } }
class ReadingUnit(val n: Int) : Shown { @ReadOnlyComposable @Composable override fun Show(k: Int) { println("reading unit $k") } }
class ReadingDefault(val n: Int) : WithDefault { @ReadOnlyComposable @Composable override fun Show(k: Int) { println("reading default $k") } }
class OwnReading(val n: Int) { @ReadOnlyComposable @Composable fun Show(k: Int) { println("own reading $k") } }
class OwnValue(val n: Int) { @Composable fun Get(k: Int): Int = remember { k } + inner.value }
class Context(val n: Int) : WithContext { context(c: String) @Composable override fun Show(k: Int) { println("context $c $k ${inner.value}") } }
class Extension(val n: Int) : WithExtension { @Composable override fun String.Show(k: Int) { println("extension $this $k ${inner.value}") } }
object Single : WithDefault { @Composable override fun Show(k: Int) { println("single $k ${inner.value}") } }
enum class Entry : WithDefault { A { @Composable override fun Show(k: Int) { println("entry $k ${inner.value}") } } }

class OwnQuiet(val n: Int) { @Composable fun Show(k: Int) { println("own quiet $k") } }
class PlainQuiet(val n: Int) : Shown { @Composable override fun Show(k: Int) { println("plain quiet $k") } }
class DefaultQuiet(val n: Int) : WithDefault { @Composable override fun Show(k: Int) { println("default quiet $k") } }

@Composable fun Leaf(n: Int) { println("leaf $n") }
open class OpenLoop(val n: Int) : Shown { @Composable override fun Show(k: Int) { Leaf(k); for (i in 1..k) Leaf(i) } }
class FinalLoop(val n: Int) : WithDefault { @Composable override fun Show(k: Int) { Leaf(k); for (i in 1..k) Leaf(i) } }
class ValueLoop(val n: Int) : Valued { @Composable override fun Get(k: Int): Int { Leaf(k); for (i in 1..k) Leaf(i); return k } }
class EarlyDefault(val n: Int) : WithDefault { @Composable override fun Show(k: Int) { if (k == 1) return; println("early $k") } }
class EarlyReading(val n: Int) : Valued { @ReadOnlyComposable @Composable override fun Get(k: Int): Int { if (k == 1) return 4; return 5 } }
class ByPlain(val n: Int, s: Shown) : Shown by s
class ByDefault(val n: Int, s: WithDefault) : WithDefault by s
class ByValue(val n: Int, s: Valued) : Valued by s
class ByGetter(val n: Int, s: Gets) : Gets by s
fun interface Making { @Composable fun Make(k: Int): Int }
// The second interface has the default value.
class Two(val n: Int) : Shown, WithDefault { @Composable override fun Show(k: Int) { println("two $k") } }
class Inline(val n: Int) : OpenInline() { @Composable final override inline fun Show(k: Int) { println("inline $k") } }
abstract class OpenInline { @Composable abstract fun Show(k: Int) }
class ExtGetter(val n: Int) : ExtGets { override val String.size: Int @Composable get() = remember { length } }
interface ExtGets { val String.size: Int @Composable get }

class OwnExplicit(val n: Int) { @ExplicitGroupsComposable @Composable fun Show(k: Int) { println("own explicit $k ${inner.value}") } }
open class OpenExplicit(val n: Int) { @ExplicitGroupsComposable @Composable open fun Show(k: Int = 1) { println("open explicit $k ${inner.value}") } }

@JvmInline value class Boxed(val n: Int) : Shown { @Composable override fun Show(k: Int) { println("boxed $k") } }
@JvmInline value class BoxedDefault(val n: Int) : WithDefault { @Composable override fun Show(k: Int) { println("boxed default $k") } }
@JvmInline value class BoxedGetter(val n: Int) : Gets { override val got: Int @Composable get() = remember { 7 } }
class ByExt(val n: Int, s: ExtGets) : ExtGets by s
fun choose(n: Int, a: Valued, b: Valued) = if (n == 0) a else b
class AsText(val n: Int) : Valued { @Composable override fun Get(k: Int): Int = remember { "text" }.length }
class AsList(val n: Int) : Valued { @Composable override fun Get(k: Int): Int = remember { listOf(1) }.size }

@Composable fun Part(name: String, content: @Composable (Int) -> Unit) {
    println("-- $name"); content(on.value)
}

val parts: List<Pair<String, @Composable (Int) -> Unit>> = listOf(
    "OwnQuiet" to { n -> OwnQuiet(n).Show(1) }, "PlainQuiet" to { n -> PlainQuiet(n).Show(1) }, "DefaultQuiet" to { n -> DefaultQuiet(n).Show(1) },
    "Plain" to { n -> Plain(n).Show(1) }, "Default" to { n -> Default(n).Show(1) }, "omitted" to { n -> Default(n).Show() },
    "LibraryPlain" to { n -> LibraryPlain(n).Show(1) }, "LibraryDefault" to { n -> LibraryDefault(n).Show(1) }, "library omitted" to { n -> LibraryDefault(n).Show() },
    "OfOpen" to { n -> OfOpen(n).Show(1) }, "OfOpenDefault" to { n -> OfOpenDefault(n).Show(1) }, "OfMiddle" to { n -> OfMiddle(n).Show() },
    "FinalMember" to { n -> FinalMember(n).Show(1) }, "FinalMemberDefault" to { n -> FinalMemberDefault(n).Show() },
    "OpenOverride" to { n -> OpenOverride(n).Show(1) }, "OpenOverrideDefault" to { n -> OpenOverrideDefault(n).Show(1) },
    "Own" to { n -> Own(n).Show(1) }, "OwnDefault" to { n -> OwnDefault(n).Show() },
    "Using" to { n -> Using(n).Show(1) }, "UsingDefault" to { n -> UsingDefault(n).Show(1) },
    "Value" to { n -> println(Value(n).Get(1)) }, "Fixed" to { n -> Fixed(n).Show(1) }, "Reading" to { n -> println(Reading(n).Get(1)) },
    "Getter" to { n -> println(Getter(n).got) }, "Explicit" to { n -> Explicit(n).Show(1) }, "OwnValue" to { n -> println(OwnValue(n).Get(1)) },
    "Context" to { n -> context("c") { Context(n).Show() } }, "Extension" to { n -> with(Extension(n)) { "e".Show() } },
    "Single" to { n -> println(n); Single.Show(1) }, "Entry" to { n -> println(n); Entry.A.Show() },
    "OpenLoop" to { n -> OpenLoop(n).Show(2) }, "FinalLoop" to { n -> FinalLoop(n).Show(2) }, "ValueLoop" to { n -> println(ValueLoop(n).Get(2)) },
    "EarlyDefault" to { n -> EarlyDefault(n).Show(1) }, "EarlyReading" to { n -> println(EarlyReading(n).Get(1)) },
    "ByPlain" to { n -> ByPlain(n, PlainQuiet(3)).Show(1) }, "ByDefault" to { n -> ByDefault(n, DefaultQuiet(3)).Show() },
    "ByValue" to { n -> println(ByValue(n, Value(3)).Get(1)) }, "ByGetter" to { n -> println(ByGetter(n, Getter(3)).got) },
    "Making" to { n -> println(Making { it + remember { 1 } }.Make(n)) }, "Two" to { n -> Two(n).Show(1) }, "Inline" to { n -> Inline(n).Show(1) },
    "Local" to { n -> println((object : Valued { @Composable override fun Get(k: Int) = remember { k } }).Get(1)) },
    "LocalUnit" to { n -> (object : WithDefault { @Composable override fun Show(k: Int) { println("local $k") } }).Show() },
    "ExtGetter" to { n -> with(ExtGetter(n)) { println("four".size) } },
    "OwnExplicit" to { n -> OwnExplicit(n).Show(1) }, "OpenExplicit" to { n -> OpenExplicit(n).Show() },
    "Boxed" to { n -> Boxed(n).Show(1) }, "BoxedDefault" to { n -> BoxedDefault(n).Show(1) }, "BoxedGetter" to { n -> println(BoxedGetter(n).got) },
    "ByExt" to { n -> with(ByExt(n, ExtGetter(n))) { println("four".size) } },
    "Choose" to { n -> println(choose(n, AsText(n), AsList(n)).Get(1)) },
    "ReadingUnit" to { n -> ReadingUnit(n).Show(1) }, "ReadingDefault" to { n -> ReadingDefault(n).Show(1) }, "OwnReading" to { n -> OwnReading(n).Show(1) },
    "Renamed" to { n -> other.Renamed(n).Show(1) }, "Unrelated" to { n -> other.Unrelated(n).Show(1) }, "UnrelatedOverride" to { n -> other.UnrelatedOverride(n).Show(1) },
    // Overrides at one place in two files with one name aren't one function.
    "same places" to { n -> (if (n == 0) one.Remembering() else two.Remembering()).Show() },
    "same places, values" to { n -> println((if (n == 0) one.Valuing() else two.Valuing()).Get(1)) },
    "same places, restarting" to { n -> (if (n == 0) one.Restarting() else two.Restarting()).Show(1) },
    "LibraryMade" to { n -> made(n).Show() }, "LibraryFinal" to { n -> LibraryFinal(n).Show(1) }, "LibraryOwn" to { n -> LibraryOwn(n).Show(1) },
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
            on.value = 0; inner.value = 0; Snapshot.sendApplyNotifications()
            val recomposer = Recomposer(coroutineContext)
            val job = launch { recomposer.runRecomposeAndApplyChanges() }
            val composition = Composition(Nodes(), recomposer)
            var data: CompositionData? = null
            composition.setContent { data = currentComposer.compositionData; Part(name, content) }
            println(data!!.compositionGroups.joinToString("") { shape(it) })
            suspend fun frames() { Snapshot.sendApplyNotifications(); repeat(5) { yield(); clock.sendFrame(0); yield() } }
            println("again"); on.value = 1; frames()
            println("inside"); inner.value = 1; frames()
            composition.dispose(); recomposer.cancel(); job.join()
        }
    }
}
// FILE: android/os/Looper.kt
package android.os
class Looper { fun getThread() = Thread.currentThread(); companion object { private val main = Looper(); @JvmStatic fun getMainLooper() = main } }
interface Parcelable { interface Creator<T>; interface ClassLoaderCreator<T> : Creator<T> }
object Trace { @JvmStatic fun beginSection(s: String) {}; @JvmStatic fun endSection() {} }
// FILE: Declared.kt
import androidx.compose.runtime.*
interface Shown { @Composable fun Show(k: Int) }
interface WithDefault { @Composable fun Show(k: Int = 1) }
interface Valued { @Composable fun Get(k: Int): Int }
interface Gets { val got: Int @Composable get }
interface WithContext { context(c: String) @Composable fun Show(k: Int = 1) }
interface WithExtension { @Composable fun String.Show(k: Int = 1) }
abstract class Open { @Composable open fun Show(k: Int) { println("open") } }
open class OpenDefault { @Composable open fun Show(k: Int = 1) { println("open default") } }
abstract class Middle : WithDefault
// FILE: one/Widget.kt
package one
import androidx.compose.runtime.*
import Shown
import Valued
import WithDefault
class Remembering : WithDefault { @Composable override fun Show(k: Int) { println(remember { "text" }.length) } }
class Valuing : Valued { @Composable override fun Get(k: Int): Int = remember { "text" }.length }
class Restarting : Shown { @Composable override fun Show(k: Int) { println(remember { "text" }.length) } }
// FILE: two/Widget.kt
package two
import androidx.compose.runtime.*
import Shown
import Valued
import WithDefault
class Remembering : WithDefault { @Composable override fun Show(k: Int) { println(remember { listOf(1) }.size) } }
class Valuing : Valued { @Composable override fun Get(k: Int): Int = remember { listOf(1) }.size }
class Restarting : Shown { @Composable override fun Show(k: Int) { println(remember { listOf(1) }.size) } }
// FILE: Other.kt
package other
import androidx.compose.runtime.*
import androidx.compose.runtime.ExplicitGroupsComposable as Manual
import Shown
// Not Compose's, although its simple name is that of one.
annotation class ExplicitGroupsComposable
class Unrelated(val n: Int) { @ExplicitGroupsComposable @Composable fun Show(k: Int) { println("unrelated $k") } }
class Renamed(val n: Int) { @Manual @Composable fun Show(k: Int) { println("renamed $k") } }
class UnrelatedOverride(val n: Int) : Shown { @ExplicitGroupsComposable @Composable override fun Show(k: Int) { println("unrelated override $k") } }
// FILE: lib/Lib.kt
package l
import androidx.compose.runtime.*
interface LibraryShown { @Composable fun Show(k: Int) }
interface LibraryWithDefault { @Composable fun Show(k: Int = 1) }
private class Made(val n: Int) : LibraryWithDefault { @Composable override fun Show(k: Int) { println("made $k") } }
fun made(n: Int): LibraryWithDefault = Made(n)
class LibraryFinal(val n: Int) : LibraryWithDefault { @Composable override fun Show(k: Int) { println("library final $k") } }
class LibraryOwn(val n: Int) { @Composable fun Show(k: Int) { println("library own $k") } }
