// PLUGIN: compose
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.tooling.*
import kotlinx.coroutines.*
import l.*

// A composable getter of type Unit restarts and is skipped like a function, unless an annotation of Compose's is on it: before `get`, or on the property with
// the target `get` or `all`. What counts is the annotation's class and not its name.
val on = mutableStateOf(0)
val inner = mutableStateOf(0)
// Compose doesn't see changes of this one, so only what runs again prints the new number.
var hidden = 0
typealias Alias = NonRestartableComposable
fun show(name: String) = println("$name $hidden")

val plain: Unit @Composable get() { show("plain") }
@get:Composable val plainAtProperty: Unit get() { show("plain at property") }
val before: Unit @NonRestartableComposable @Composable get() { show("before get") }
@get:NonRestartableComposable @get:Composable val atProperty: Unit get() { show("at property") }
val watching: Unit @Composable get() { show("watching ${inner.value}") }
@get:NonRestartableComposable @get:Composable val watchingAtProperty: Unit get() { show("watching at property ${inner.value}") }
val watchingBefore: Unit @NonRestartableComposable @Composable get() { show("watching before get ${inner.value}") }
@get:NonRestartableComposable val mixed: Unit @Composable get() { show("mixed") }
@get:Composable val mixedBack: Unit @NonRestartableComposable get() { show("mixed back") }
@get:[NonRestartableComposable Composable] val list: Unit get() { show("list") }
@all:NonRestartableComposable val all: Unit @Composable get() { show("all") }
@get:NonRestartableComposable @get:Composable val value: Unit get() = show("value")
@get:NonRestartableComposable @get:Composable val inferred get() = show("inferred")
@get:NonRestartableComposable @get:Composable val String.extension: Unit get() { show("extension") }
val String.extensionBefore: Unit @NonRestartableComposable @Composable get() { show("extension before get") }
val String.extensionPlain: Unit @Composable get() { show("extension plain") }
context(s: String) @get:NonRestartableComposable @get:Composable val withContext: Unit get() { show("context $s") }
context(s: String) @get:Composable val withContextPlain: Unit get() { show("context plain $s") }

@get:Alias @get:Composable val alias: Unit get() { show("alias") }
val aliasBefore: Unit @Alias @Composable get() { show("alias before get") }
@Alias @Composable fun AliasFunction() { show("alias function") }
@get:androidx.compose.runtime.NonRestartableComposable @get:Composable val qualified: Unit get() { show("qualified") }

@get:ExplicitGroupsComposable @get:Composable val explicit: Unit get() { show("explicit") }
val explicitBefore: Unit @ExplicitGroupsComposable @Composable get() { show("explicit before get") }
@get:NonSkippableComposable @get:Composable val nonSkippable: Unit get() { show("non skippable") }
val nonSkippableBefore: Unit @NonSkippableComposable @Composable get() { show("non skippable before get") }
@get:ReadOnlyComposable @get:Composable val readOnly: Unit get() { show("read only") }

@Composable fun Leaf(n: Int) { println("leaf $n") }
@get:NonRestartableComposable @get:Composable val early: Unit get() { if (hidden == 1) return; show("early"); Leaf(1) }
@get:NonRestartableComposable @get:Composable val loop: Unit get() { Leaf(0); for (i in 1..2) Leaf(i) }
@get:NonRestartableComposable @get:Composable val branch: Unit get() { if (hidden == 0) Leaf(1) else println(remember { hidden }) }
@get:ExplicitGroupsComposable @get:Composable val explicitLoop: Unit get() { for (i in 1..2) println(i); if (hidden == 5) return; show("explicit loop") }
// Fewer calls in the loop the next time don't change what the caller remembers after it, also if the code can return before.
@Composable fun Remembering(n: Int) { println("$n remembers ${remember { n }}") }
@get:ExplicitGroupsComposable @get:Composable val explicitShrinking: Unit get() { if (hidden == 5) return; for (i in hidden..1) Remembering(i) }
@get:ExplicitGroupsComposable @get:Composable val explicitRepeating: Unit get() { if (hidden == 5) return; repeat(2 - hidden) { Remembering(it) } }
@get:NonRestartableComposable @get:Composable val shrinking: Unit get() { if (hidden == 5) return; for (i in hidden..1) Remembering(i) }
@ExplicitGroupsComposable @Composable fun ExplicitShrinking() { if (hidden == 5) return; for (i in hidden..1) Remembering(i) }
val plainLoop: Unit @Composable get() { Leaf(0); for (i in 1..2) Leaf(i) }

class Member(val n: Int) {
    @get:NonRestartableComposable @get:Composable val at: Unit get() { show("member") }
    val before: Unit @NonRestartableComposable @Composable get() { show("member before get") }
    val plain: Unit @Composable get() { show("member plain") }
    @get:NonRestartableComposable @get:Composable val String.ext: Unit get() { show("member extension") }
    val String.extPlain: Unit @Composable get() { show("member extension plain") }
}
class Generic<T>(val t: T) { @get:NonRestartableComposable @get:Composable val at: Unit get() { show("generic") } }
class Outer { companion object { @get:NonRestartableComposable @get:Composable val at: Unit get() { show("companion") }; val plain: Unit @Composable get() { show("companion plain") } } }
object Single { @get:NonRestartableComposable @get:Composable val at: Unit get() { show("object") } }
class Shadowing {
    annotation class NonRestartableComposable
    @get:NonRestartableComposable @get:Composable val at: Unit get() { show("nested shadow") }
    val before: Unit @NonRestartableComposable @Composable get() { show("nested shadow before get") }
    @get:androidx.compose.runtime.NonRestartableComposable @get:Composable val real: Unit get() { show("past the nested shadow") }
}

interface Shown { @get:Composable val got: Unit; val String.ext: Unit @Composable get }
class Overriding(val n: Int) : Shown {
    @get:NonRestartableComposable @get:Composable override val got: Unit get() { show("override") }
    @get:NonRestartableComposable @get:Composable override val String.ext: Unit get() { show("override extension") }
}
class OverridingPlain(val n: Int) : Shown {
    override val got: Unit @Composable get() { show("override plain") }
    override val String.ext: Unit @Composable get() { show("override extension plain") }
}
open class Open(val n: Int) {
    @get:NonRestartableComposable @get:Composable open val got: Unit get() { show("open") }
    open val plain: Unit @Composable get() { show("open plain") }
}
interface Default { @get:NonRestartableComposable @get:Composable val got: Unit get() { show("interface") } }
class Defaulted(val n: Int) : Default
// An annotation of the overridden getter isn't one of the override.
interface Marked { @get:NonRestartableComposable @get:Composable val got: Unit }
class Unmarked(val n: Int) : Marked { override val got: Unit @Composable get() { show("unmarked") } }
class DelegatingPlain(val n: Int, s: Shown) : Shown by s
@JvmInline value class Boxed(val n: Int) { @get:NonRestartableComposable @get:Composable val got: Unit get() { show("boxed") } }

@Composable fun Part(content: @Composable (Int) -> Unit) { content(on.value) }

val parts: List<Pair<String, @Composable (Int) -> Unit>> = listOf(
    "plain" to { n -> println(n); plain }, "plainAtProperty" to { n -> println(n); plainAtProperty },
    "before" to { n -> println(n); before }, "atProperty" to { n -> println(n); atProperty },
    "watching" to { n -> println(n); watching }, "watchingAtProperty" to { n -> println(n); watchingAtProperty }, "watchingBefore" to { n -> println(n); watchingBefore },
    "mixed" to { n -> println(n); mixed }, "mixedBack" to { n -> println(n); mixedBack }, "list" to { n -> println(n); list }, "all" to { n -> println(n); all },
    "value" to { n -> println(n); value }, "inferred" to { n -> println(n); inferred }, "read" to { n -> println(n); println(atProperty) },
    "extension" to { n -> println(n); "s".extension }, "extensionBefore" to { n -> println(n); "s".extensionBefore }, "extensionPlain" to { n -> println(n); "s".extensionPlain },
    "withContext" to { n -> println(n); context("c") { withContext } }, "withContextPlain" to { n -> println(n); context("c") { withContextPlain } },
    "renamed.at" to { n -> println(n); renamed.at }, "renamed.before" to { n -> println(n); renamed.before },
    "alias" to { n -> println(n); alias }, "aliasBefore" to { n -> println(n); aliasBefore }, "AliasFunction" to { n -> println(n); AliasFunction() },
    "qualified" to { n -> println(n); qualified },
    "explicit" to { n -> println(n); explicit }, "explicitBefore" to { n -> println(n); explicitBefore },
    "nonSkippable" to { n -> println(n); nonSkippable }, "nonSkippableBefore" to { n -> println(n); nonSkippableBefore }, "readOnly" to { n -> println(n); readOnly },
    "early" to { n -> println(n); early }, "loop" to { n -> println(n); loop }, "branch" to { n -> println(n); branch },
    "explicitLoop" to { n -> println(n); explicitLoop }, "plainLoop" to { n -> println(n); plainLoop },
    "explicitShrinking" to { n -> explicitShrinking; Remembering(90 + n) }, "explicitRepeating" to { n -> explicitRepeating; Remembering(90 + n) },
    "shrinking" to { n -> shrinking; Remembering(90 + n) }, "ExplicitShrinking" to { n -> ExplicitShrinking(); Remembering(90 + n) },
    "Member.at" to { n -> Member(n).at }, "Member.before" to { n -> Member(n).before }, "Member.plain" to { n -> Member(n).plain },
    "Member.ext" to { n -> with(Member(n)) { "s".ext } }, "Member.extPlain" to { n -> with(Member(n)) { "s".extPlain } },
    "Generic" to { n -> Generic(n).at }, "Outer.at" to { n -> println(n); Outer.at }, "Outer.plain" to { n -> println(n); Outer.plain }, "Single" to { n -> println(n); Single.at },
    "Shadowing.at" to { n -> println(n); Shadowing().at }, "Shadowing.before" to { n -> println(n); Shadowing().before }, "Shadowing.real" to { n -> println(n); Shadowing().real },
    "Overriding" to { n -> Overriding(n).got }, "OverridingPlain" to { n -> OverridingPlain(n).got },
    "Overriding.ext" to { n -> with(Overriding(n)) { "s".ext } }, "OverridingPlain.ext" to { n -> with(OverridingPlain(n)) { "s".ext } },
    "Open.got" to { n -> Open(n).got }, "Open.plain" to { n -> Open(n).plain }, "Defaulted" to { n -> Defaulted(n).got }, "Unmarked" to { n -> Unmarked(n).got }, "DelegatingPlain" to { n -> DelegatingPlain(n, OverridingPlain(3)).got },
    "Boxed" to { n -> Boxed(n).got },
    "Local" to { n -> println(n); (object { @get:NonRestartableComposable @get:Composable val got: Unit get() { show("local") } }).got },
    "other.at" to { n -> println(n); other.at }, "other.before" to { n -> println(n); other.before }, "other.real" to { n -> println(n); other.real }, "other.starred" to { n -> println(n); other.starred },
    "libraryAt" to { n -> println(n); libraryAt }, "libraryPlain" to { n -> println(n); libraryPlain }, "LibraryMember" to { n -> LibraryMember(n).at },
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
            on.value = 0; inner.value = 0; hidden = 0; libraryHidden = 0; Snapshot.sendApplyNotifications()
            val recomposer = Recomposer(coroutineContext)
            val job = launch { recomposer.runRecomposeAndApplyChanges() }
            val composition = Composition(Nodes(), recomposer)
            var data: CompositionData? = null
            println("-- $name")
            composition.setContent { data = currentComposer.compositionData; Part(content) }
            println(data!!.compositionGroups.joinToString("") { shape(it) })
            suspend fun frames() { Snapshot.sendApplyNotifications(); repeat(5) { yield(); clock.sendFrame(0); yield() } }
            println("again"); hidden = 1; libraryHidden = 1; on.value = 1; frames()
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
// FILE: Other.kt
package other
import androidx.compose.runtime.*
import show
// Not Compose's, although its simple name is that of one.
annotation class NonRestartableComposable
@get:NonRestartableComposable @get:Composable val at: Unit get() { show("unrelated") }
val before: Unit @NonRestartableComposable @Composable get() { show("unrelated before get") }
@get:androidx.compose.runtime.NonRestartableComposable @get:Composable val real: Unit get() { show("past the unrelated") }
@get:ExplicitGroupsComposable @get:Composable val starred: Unit get() { show("starred") }
// FILE: Renamed.kt
package renamed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable as Renamed
import show
@get:Renamed @get:Composable val at: Unit get() { show("renamed") }
val before: Unit @Renamed @Composable get() { show("renamed before get") }
// FILE: lib/Lib.kt
package l
import androidx.compose.runtime.*
var libraryHidden = 0
@get:NonRestartableComposable @get:Composable val libraryAt: Unit get() { println("library $libraryHidden") }
val libraryPlain: Unit @Composable get() { println("library plain $libraryHidden") }
class LibraryMember(val n: Int) { @get:NonRestartableComposable @get:Composable val at: Unit get() { println("library member $libraryHidden") } }
