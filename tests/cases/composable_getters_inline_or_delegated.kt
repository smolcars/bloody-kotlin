// PLUGIN: compose
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.tooling.*
import kotlin.reflect.KProperty
import kotlinx.coroutines.*
import l.*

// Two kinds of composable getters of type Unit have no restart group and run again with their caller, without an annotation that says so: an inline one, also if only
// its property is inline, and that of a property whose delegate has a composable `getValue`. With another `getValue` it restarts and is skipped like others.
val on = mutableStateOf(0)
val inner = mutableStateOf(0)
// Compose doesn't see changes of this one, so only what runs again prints the new number.
var hidden = 0
fun show(name: String) = println("$name $hidden")
@Composable fun Leaf(n: Int) { println("leaf $n") }
@Composable fun Remembering(n: Int) { println("$n remembers ${remember { n }}") }

// Those with a restart group
val plain: Unit @Composable get() { show("plain") }
val String.plainExtension: Unit @Composable get() { show("plain extension") }
@Composable fun Plain() { show("plain function") }

inline val inlined: Unit @Composable get() { show("inlined") }
@get:Composable inline val inlinedAtProperty: Unit get() { show("inlined at property") }
val inlineGetter: Unit @Composable inline get() { show("inline getter") }
@get:Composable val inlineGetterAtProperty: Unit inline get() { show("inline getter at property") }
inline val inlinedValue: Unit @Composable get() = show("inlined value")
inline val inlinedInferred @Composable get() = show("inlined inferred")
inline val watching: Unit @Composable get() { show("watching ${inner.value}") }
inline val String.extension: Unit @Composable get() { show("extension $this") }
val String.extensionInlineGetter: Unit @Composable inline get() { show("extension inline getter $this") }
inline val <T> List<T>.generic: Unit @Composable get() { show("generic $size") }
inline val <reified T> List<T>.reified: Unit @Composable get() { show("reified ${T::class.simpleName}") }
inline val <reified T> List<T>.reifiedEarly: Unit @Composable get() { if (hidden == 1) return; show("reified early ${T::class.simpleName}"); Leaf(1) }
inline val <reified T> List<T>.reifiedShrinking: Unit @Composable get() { for (i in hidden..1) Remembering(i) }
context(s: String) inline val withContext: Unit @Composable get() { show("context $s") }
inline val early: Unit @Composable get() { if (hidden == 1) return; show("early"); Leaf(1) }
inline val loop: Unit @Composable get() { Leaf(0); for (i in 1..2) Leaf(i) }
inline val branch: Unit @Composable get() { if (hidden == 0) Leaf(1) else println(remember { hidden }) }
inline val shrinking: Unit @Composable get() { for (i in hidden..1) Remembering(i) }
inline val remembering: Unit @Composable get() { println("remembers ${remember { hidden }}") }
inline val nested: Unit @Composable get() { inlined; "n".extension; plain }
inline val number: Int @Composable get() { show("number"); return hidden }
@Composable inline fun Inlined() { show("inline function") }
@get:NonRestartableComposable @get:Composable inline val annotated: Unit get() { show("annotated") }
@get:ExplicitGroupsComposable @get:Composable inline val explicit: Unit get() { show("explicit") }
// One that only reads has no group for an early return either, which is so for functions too.
@get:ReadOnlyComposable @get:Composable inline val readOnlyEarly: Unit get() { if (hidden == 1) return; show("read-only early") }
inline val readOnlyEarlyBefore: Unit @ReadOnlyComposable @Composable get() { if (hidden == 1) return; show("read-only early before get") }
@get:ReadOnlyComposable @get:Composable inline val String.readOnlyEarlyExtension: Unit get() { if (hidden == 1) return; show("read-only early extension") }
@get:ReadOnlyComposable @get:Composable val readOnlyNumber: Int get() { if (hidden == 1) return 5; return 6 }
@get:ReadOnlyComposable @get:Composable val readOnlyRestarting: Unit get() { if (hidden == 1) return; show("read-only restarting") }
@get:ReadOnlyComposable @get:Composable inline val readOnlyShrinking: Unit get() { if (hidden == 5) return; for (i in hidden..1) println(readOnlyFunction(i)) }
@ReadOnlyComposable @Composable fun readOnlyFunction(k: Int): Int { if (k == 1) return 5; return 6 }
@ReadOnlyComposable @NonRestartableComposable @Composable fun ReadOnlyStill() { if (hidden == 1) return; show("read-only still") }
@ReadOnlyComposable @Composable inline fun ReadOnlyInlined() { if (hidden == 1) return; show("read-only inline function") }
@ReadOnlyComposable @NonRestartableComposable @Composable fun ReadOnlyShrinking() { if (hidden == 5) return; for (i in hidden..1) println(readOnlyFunction(i)) }
private inline val hiddenFromOthers: Unit @Composable get() { show("private") }

class Member(val n: Int) {
    inline val at: Unit @Composable get() { show("member") }
    val getter: Unit @Composable inline get() { show("member inline getter") }
    inline val String.ext: Unit @Composable get() { show("member extension") }
    val plain: Unit @Composable get() { show("member plain") }
    companion object { inline val inCompanion: Unit @Composable get() { show("companion") } }
}
open class Open(val n: Int) { inline val at: Unit @Composable get() { show("in open") } }
open class OpenReadOnly(val n: Int) { @get:ReadOnlyComposable @get:Composable open val early: Unit get() { if (hidden == 1) return; show("read-only open") } }
interface WithPrivate { private inline val own: Unit @Composable get() { show("private of an interface") }; @Composable fun Call() { own } }
class CallingPrivate(val n: Int) : WithPrivate
object Single { inline val at: Unit @Composable get() { show("object") } }
@JvmInline value class Boxed(val n: Int) { inline val at: Unit @Composable get() { show("boxed") } }
enum class Entry { A; inline val at: Unit @Composable get() { show("enum") } }

class D(val name: String) { @Composable operator fun getValue(r: Any?, p: KProperty<*>) { show("$name ${p.name}") } }
class Plainly(val name: String) { operator fun getValue(r: Any?, p: KProperty<*>) { show("$name ${p.name}") } }
class Watching { @Composable operator fun getValue(r: Any?, p: KProperty<*>) { show("delegate watching ${inner.value}") } }
class Of<T>(val value: T) { @Composable operator fun getValue(r: Any?, p: KProperty<*>): T { show("generic delegate"); return value } }
class Bounded<T : Unit>(val value: T) { @Composable operator fun getValue(r: Any?, p: KProperty<*>): T { show("bounded delegate"); return value } }
class Method { @Suppress("UNCHECKED_CAST") @Composable operator fun <T> getValue(r: Any?, p: KProperty<*>): T { show("generic method"); return Unit as T } }
@Composable operator fun <T> List<T>.getValue(r: Any?, p: KProperty<*>): T { show("list delegate"); return this[0] }
class PlainlyOf<T>(val value: T) { operator fun getValue(r: Any?, p: KProperty<*>): T { show("plain generic delegate"); return value } }
// In a class or with a receiver only an inline `getValue` that doesn't read the property works: JetBrains' compiler fails to create the `KProperty` then.
class Inline(val name: String) { @Composable inline operator fun getValue(r: Any?, p: KProperty<*>) { show(name) } }
class InlinePlainly(val name: String) { inline operator fun getValue(r: Any?, p: KProperty<*>) { show(name) } }
class Early { @Composable operator fun getValue(r: Any?, p: KProperty<*>) { if (hidden == 1) return; show("early delegate"); Leaf(1) } }
class Still { @NonRestartableComposable @Composable operator fun getValue(r: Any?, p: KProperty<*>) { show("still delegate") } }
class Looping { @NonRestartableComposable @Composable operator fun getValue(r: Any?, p: KProperty<*>) { for (i in hidden..1) Remembering(i) } }
class Counting { @Composable operator fun getValue(r: Any?, p: KProperty<*>): Int { show("counting"); return hidden } }
class Provider { operator fun provideDelegate(r: Any?, p: KProperty<*>) = D("provided") }
class ProviderOfPlain { operator fun provideDelegate(r: Any?, p: KProperty<*>) = Plainly("provided plain") }
class Bare(val name: String)
@Composable operator fun Bare.getValue(r: Any?, p: KProperty<*>) { show("extension $name") }
interface Delegate { @Composable operator fun getValue(r: Any?, p: KProperty<*>) }
class Implementation : Delegate { @Composable override operator fun getValue(r: Any?, p: KProperty<*>) { show("implementation") } }

@get:Composable val delegated: Unit by D("delegate")
@get:Composable val delegatedInferred by D("inferred")
@get:Composable val delegatedPlainly: Unit by Plainly("plain delegate")
@get:Composable val delegatedWatching: Unit by Watching()
@get:Composable val delegatedOf: Unit by Of(Unit)
@get:Composable val delegatedProjected: Unit by (Of(Unit) as Of<out Unit>)
@get:Composable val delegatedStar: Unit by (Bounded(Unit) as Bounded<*>)
@get:Composable val delegatedMethod: Unit by Method()
@get:Composable val delegatedList: Unit by listOf(Unit)
@get:Composable val delegatedPlainlyOf: Unit by PlainlyOf(Unit)
@get:Composable val delegatedInline: Unit by Inline("inline delegate")
@get:Composable val delegatedInlinePlainly: Unit by InlinePlainly("inline plain delegate")
@get:Composable val delegatedEarly: Unit by Early()
@get:Composable val delegatedStill: Unit by Still()
@get:Composable val delegatedLooping: Unit by Looping()
@get:Composable val delegatedCounting: Int by Counting()
@get:Composable val delegatedProvided: Unit by Provider()
@get:Composable val delegatedProvidedPlainly: Unit by ProviderOfPlain()
@get:Composable val delegatedByExtension: Unit by Bare("bare")
@get:Composable val delegatedByInterface: Unit by (Implementation() as Delegate)
@get:Composable val delegatedAnonymously: Unit by object : Delegate { @Composable override operator fun getValue(r: Any?, p: KProperty<*>) { show("anonymous") } }
@get:Composable val String.delegatedExtension: Unit by Inline("delegate of an extension")
@get:Composable val String.delegatedExtensionPlainly: Unit by InlinePlainly("plain delegate of an extension")
@get:NonRestartableComposable @get:Composable val delegatedAnnotated: Unit by D("annotated")
@get:NonRestartableComposable @get:Composable val delegatedPlainlyAnnotated: Unit by Plainly("plain annotated")
@get:Composable val delegatedToLibrary: Unit by LibraryDelegate("to library")
@get:Composable val delegatedToLibraryPlainly: Unit by LibraryPlainly("plain to library")

class Delegating(val n: Int) {
    @get:Composable val at: Unit by Inline("member delegate")
    @get:Composable val plainly: Unit by InlinePlainly("plain member delegate")
    @get:Composable val String.ext: Unit by Inline("member extension delegate")
    companion object { @get:Composable val inCompanion: Unit by Inline("companion delegate") }
}
interface Shown { @get:Composable val got: Unit }
class Overriding(val n: Int) : Shown { @get:Composable override val got: Unit by Inline("override") }
class OverridingFinally(val n: Int) : Shown { @get:Composable final override val got: Unit by Inline("final override") }
class OverridingPlainly(val n: Int) : Shown { @get:Composable override val got: Unit by InlinePlainly("plain override") }
open class Overridable(val n: Int) {
    @get:Composable open val open: Unit by Inline("open")
    @get:Composable open val openPlainly: Unit by InlinePlainly("plain open")
    @get:Composable val closed: Unit by Inline("closed")
}
object DelegatingObject { @get:Composable val at: Unit by Inline("object delegate") }
enum class DelegatingEntry { A; @get:Composable val at: Unit by Inline("enum delegate") }
class ByShown(val n: Int, s: Shown) : Shown by s

@Composable fun Part(content: @Composable (Int) -> Unit) { content(on.value) }

val parts: List<Pair<String, @Composable (Int) -> Unit>> = listOf(
    "plain" to { n -> println(n); plain },
    "'s'.plainExtension" to { n -> println(n); "s".plainExtension },
    "Plain()" to { n -> println(n); Plain() },
    "inlined" to { n -> println(n); inlined },
    "inlinedAtProperty" to { n -> println(n); inlinedAtProperty },
    "inlineGetter" to { n -> println(n); inlineGetter },
    "inlineGetterAtProperty" to { n -> println(n); inlineGetterAtProperty },
    "inlinedValue" to { n -> println(n); inlinedValue },
    "inlinedInferred" to { n -> println(n); inlinedInferred },
    "watching" to { n -> println(n); watching },
    "'s'.extension" to { n -> println(n); "s".extension },
    "'s'.extensionInlineGetter" to { n -> println(n); "s".extensionInlineGetter },
    "listOf(1).generic" to { n -> println(n); listOf(1).generic },
    "listOf(1).reified" to { n -> println(n); listOf(1).reified },
    "listOf(1).reifiedEarly" to { n -> println(n); listOf(1).reifiedEarly },
    "context('c') { withContext }" to { n -> println(n); context("c") { withContext } },
    "early" to { n -> println(n); early },
    "loop" to { n -> println(n); loop },
    "branch" to { n -> println(n); branch },
    "remembering" to { n -> println(n); remembering },
    "nested" to { n -> println(n); nested },
    "println(number)" to { n -> println(n); println(number) },
    "Inlined()" to { n -> println(n); Inlined() },
    "annotated" to { n -> println(n); annotated },
    "explicit" to { n -> println(n); explicit },
    "hiddenFromOthers" to { n -> println(n); hiddenFromOthers },
    "readOnlyEarly" to { n -> println(n); readOnlyEarly },
    "readOnlyEarlyBefore" to { n -> println(n); readOnlyEarlyBefore },
    "'s'.readOnlyEarlyExtension" to { n -> println(n); "s".readOnlyEarlyExtension },
    "println(readOnlyNumber)" to { n -> println(n); println(readOnlyNumber) },
    "readOnlyRestarting" to { n -> println(n); readOnlyRestarting },
    "println(readOnlyFunction(n))" to { n -> println(n); println(readOnlyFunction(n)) },
    "ReadOnlyStill()" to { n -> println(n); ReadOnlyStill() },
    "ReadOnlyInlined()" to { n -> println(n); ReadOnlyInlined() },
    "OpenReadOnly(n).early" to { n -> println(n); OpenReadOnly(n).early },
    "println(inlined)" to { n -> println(n); println(inlined) },
    "Member(n).at" to { n -> println(n); Member(n).at },
    "Member(n).getter" to { n -> println(n); Member(n).getter },
    "with(Member(n)) { 's'.ext }" to { n -> println(n); with(Member(n)) { "s".ext } },
    "Member(n).plain" to { n -> println(n); Member(n).plain },
    "Member.inCompanion" to { n -> println(n); Member.inCompanion },
    "Open(n).at" to { n -> println(n); Open(n).at },
    "CallingPrivate(n).Call()" to { n -> println(n); CallingPrivate(n).Call() },
    "Single.at" to { n -> println(n); Single.at },
    "Boxed(n).at" to { n -> println(n); Boxed(n).at },
    "Entry.A.at" to { n -> println(n); Entry.A.at },
    "delegated" to { n -> println(n); delegated },
    "delegatedInferred" to { n -> println(n); delegatedInferred },
    "delegatedPlainly" to { n -> println(n); delegatedPlainly },
    "delegatedWatching" to { n -> println(n); delegatedWatching },
    "delegatedOf" to { n -> println(n); delegatedOf },
    "delegatedProjected" to { n -> println(n); delegatedProjected },
    "delegatedStar" to { n -> println(n); delegatedStar },
    "delegatedMethod" to { n -> println(n); delegatedMethod },
    "delegatedList" to { n -> println(n); delegatedList },
    "delegatedPlainlyOf" to { n -> println(n); delegatedPlainlyOf },
    "delegatedInline" to { n -> println(n); delegatedInline },
    "delegatedInlinePlainly" to { n -> println(n); delegatedInlinePlainly },
    "delegatedEarly" to { n -> println(n); delegatedEarly },
    "delegatedStill" to { n -> println(n); delegatedStill },
    "println(delegatedCounting)" to { n -> println(n); println(delegatedCounting) },
    "delegatedProvided" to { n -> println(n); delegatedProvided },
    "delegatedProvidedPlainly" to { n -> println(n); delegatedProvidedPlainly },
    "delegatedByExtension" to { n -> println(n); delegatedByExtension },
    "delegatedByInterface" to { n -> println(n); delegatedByInterface },
    "delegatedAnonymously" to { n -> println(n); delegatedAnonymously },
    "'s'.delegatedExtension" to { n -> println(n); "s".delegatedExtension },
    "'s'.delegatedExtensionPlainly" to { n -> println(n); "s".delegatedExtensionPlainly },
    "delegatedAnnotated" to { n -> println(n); delegatedAnnotated },
    "delegatedPlainlyAnnotated" to { n -> println(n); delegatedPlainlyAnnotated },
    "delegatedToLibrary" to { n -> println(n); delegatedToLibrary },
    "delegatedToLibraryPlainly" to { n -> println(n); delegatedToLibraryPlainly },
    "println(delegated)" to { n -> println(n); println(delegated) },
    "Delegating(n).at" to { n -> println(n); Delegating(n).at },
    "Delegating(n).plainly" to { n -> println(n); Delegating(n).plainly },
    "with(Delegating(n)) { 's'.ext }" to { n -> println(n); with(Delegating(n)) { "s".ext } },
    "Delegating.inCompanion" to { n -> println(n); Delegating.inCompanion },
    "Overriding(n).got" to { n -> println(n); Overriding(n).got },
    "OverridingFinally(n).got" to { n -> println(n); OverridingFinally(n).got },
    "OverridingPlainly(n).got" to { n -> println(n); OverridingPlainly(n).got },
    "Overridable(n).open" to { n -> println(n); Overridable(n).open },
    "Overridable(n).openPlainly" to { n -> println(n); Overridable(n).openPlainly },
    "Overridable(n).closed" to { n -> println(n); Overridable(n).closed },
    "DelegatingObject.at" to { n -> println(n); DelegatingObject.at },
    "DelegatingEntry.A.at" to { n -> println(n); DelegatingEntry.A.at },
    "ByShown(n, Overriding(3)).got" to { n -> println(n); ByShown(n, Overriding(3)).got },
    "libraryInlined" to { n -> println(n); libraryInlined },
    "libraryInlineGetter" to { n -> println(n); libraryInlineGetter },
    "libraryPlain" to { n -> println(n); libraryPlain },
    "'s'.libraryExtension" to { n -> println(n); "s".libraryExtension },
    "LibraryMember(n).at" to { n -> println(n); LibraryMember(n).at },
    "libraryDelegated" to { n -> println(n); libraryDelegated },
    "libraryDelegatedPlainly" to { n -> println(n); libraryDelegatedPlainly },
    "LibraryMember(n).delegated" to { n -> println(n); LibraryMember(n).delegated },
    "LibraryMember(n).delegatedPlainly" to { n -> println(n); LibraryMember(n).delegatedPlainly },
    "libraryEarly" to { n -> println(n); libraryEarly },
    "libraryReadOnlyEarly" to { n -> println(n); libraryReadOnlyEarly },
    "shrinking" to { n -> shrinking; Remembering(90 + n) },
    "readOnlyShrinking" to { n -> readOnlyShrinking; Remembering(90 + n) },
    "ReadOnlyShrinking()" to { n -> ReadOnlyShrinking(); Remembering(90 + n) },
    "listOf(1).reifiedShrinking" to { n -> listOf(1).reifiedShrinking; Remembering(90 + n) },
    "delegatedLooping" to { n -> delegatedLooping; Remembering(90 + n) },
    "libraryShrinking" to { n -> libraryShrinking; Remembering(90 + n) },
    "object" to { n -> println(n); (object { @get:Composable val got: Unit by Inline("local"); inline val at: Unit @Composable get() { show("local inline") } }).let { it.got; it.at } },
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
// FILE: lib/Lib.kt
package l
import androidx.compose.runtime.*
import kotlin.reflect.KProperty
var libraryHidden = 0
class LibraryDelegate(val name: String) { @Composable operator fun getValue(r: Any?, p: KProperty<*>) { println("$name $libraryHidden") } }
class LibraryInline(val name: String) { @Composable inline operator fun getValue(r: Any?, p: KProperty<*>) { println("$name $libraryHidden") } }
class LibraryInlinePlainly(val name: String) { inline operator fun getValue(r: Any?, p: KProperty<*>) { println("$name $libraryHidden") } }
class LibraryPlainly(val name: String) { operator fun getValue(r: Any?, p: KProperty<*>) { println("$name $libraryHidden") } }
val libraryPlain: Unit @Composable get() { println("library plain $libraryHidden") }
inline val libraryInlined: Unit @Composable get() { println("library inlined $libraryHidden") }
val libraryInlineGetter: Unit @Composable inline get() { println("library inline getter $libraryHidden") }
inline val String.libraryExtension: Unit @Composable get() { println("library extension $libraryHidden") }
inline val libraryEarly: Unit @Composable get() { if (libraryHidden == 1) return; println("library early") }
@get:ReadOnlyComposable @get:Composable inline val libraryReadOnlyEarly: Unit get() { if (libraryHidden == 1) return; println("library read-only early") }
inline val libraryShrinking: Unit @Composable get() { for (i in libraryHidden..1) println("$i remembers ${remember { i }}") }
@get:Composable val libraryDelegated: Unit by LibraryDelegate("library delegate")
@get:Composable val libraryDelegatedPlainly: Unit by LibraryPlainly("library plain delegate")
class LibraryMember(val n: Int) {
    inline val at: Unit @Composable get() { println("library member $libraryHidden") }
    @get:Composable val delegated: Unit by LibraryInline("library member delegate")
    @get:Composable val delegatedPlainly: Unit by LibraryInlinePlainly("library plain member delegate")
}
