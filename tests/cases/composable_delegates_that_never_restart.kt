// WRONG CLASSES: $ComposeDefaultImpls.
// PLUGIN: compose
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.tooling.*
import kotlinx.coroutines.*
import l.*
import other.Elsewhere
import other.Renamed
import other.Unrelated

// The members of a class that `by` implements have the annotations of the interface's members, also those of Compose: one of type Unit restarts and is skipped
// unless the interface's is annotated. What counts is the annotation's class and not its name. The members that are called are in open classes: they never restart,
// and print whenever the class with `by` runs them.
val on = mutableStateOf(0)
val inner = mutableStateOf(0)
// Compose doesn't see changes of this one, so only what runs again prints the new number.
var hidden = 0
typealias Alias = NonRestartableComposable
fun show(name: String) = println("$name $hidden ${inner.value}")

interface Plain {
    @Composable fun Show(k: Int)
    @get:Composable val got: Unit
    @Composable fun String.Ext(k: Int)
    @get:Composable val String.ext: Unit
}
interface Marked {
    @NonRestartableComposable @Composable fun Show(k: Int)
    @get:NonRestartableComposable @get:Composable val got: Unit
    @NonRestartableComposable @Composable fun String.Ext(k: Int)
    @get:NonRestartableComposable @get:Composable val String.ext: Unit
}
interface Explicit {
    @ExplicitGroupsComposable @Composable fun Show(k: Int)
    @get:ExplicitGroupsComposable @get:Composable val got: Unit
    @ExplicitGroupsComposable @Composable fun String.Ext(k: Int)
    @get:ExplicitGroupsComposable @get:Composable val String.ext: Unit
}
interface NonSkippable {
    @NonSkippableComposable @Composable fun Show(k: Int)
    @get:NonSkippableComposable @get:Composable val got: Unit
    @NonSkippableComposable @Composable fun String.Ext(k: Int)
    @get:NonSkippableComposable @get:Composable val String.ext: Unit
}
interface Aliased {
    @Alias @Composable fun Show(k: Int)
    @get:Alias @get:Composable val got: Unit
    @Alias @Composable fun String.Ext(k: Int)
    @get:Alias @get:Composable val String.ext: Unit
}
interface Qualified {
    @androidx.compose.runtime.NonRestartableComposable @Composable fun Show(k: Int)
    @get:androidx.compose.runtime.NonRestartableComposable @get:Composable val got: Unit
    @androidx.compose.runtime.NonRestartableComposable @Composable fun String.Ext(k: Int)
    @get:androidx.compose.runtime.NonRestartableComposable @get:Composable val String.ext: Unit
}
open class PlainObject : Plain {
    @Composable override fun Show(k: Int) { show("Plain function $k") }
    @get:Composable override val got: Unit get() { show("Plain getter") }
    @Composable override fun String.Ext(k: Int) { show("Plain extension $k") }
    @get:Composable override val String.ext: Unit get() { show("Plain extension getter") }
}
class ByPlain(x: Plain) : Plain by x
open class MarkedObject : Marked {
    @Composable override fun Show(k: Int) { show("Marked function $k") }
    @get:Composable override val got: Unit get() { show("Marked getter") }
    @Composable override fun String.Ext(k: Int) { show("Marked extension $k") }
    @get:Composable override val String.ext: Unit get() { show("Marked extension getter") }
}
class ByMarked(x: Marked) : Marked by x
open class ExplicitObject : Explicit {
    @Composable override fun Show(k: Int) { show("Explicit function $k") }
    @get:Composable override val got: Unit get() { show("Explicit getter") }
    @Composable override fun String.Ext(k: Int) { show("Explicit extension $k") }
    @get:Composable override val String.ext: Unit get() { show("Explicit extension getter") }
}
class ByExplicit(x: Explicit) : Explicit by x
open class NonSkippableObject : NonSkippable {
    @Composable override fun Show(k: Int) { show("NonSkippable function $k") }
    @get:Composable override val got: Unit get() { show("NonSkippable getter") }
    @Composable override fun String.Ext(k: Int) { show("NonSkippable extension $k") }
    @get:Composable override val String.ext: Unit get() { show("NonSkippable extension getter") }
}
class ByNonSkippable(x: NonSkippable) : NonSkippable by x
open class AliasedObject : Aliased {
    @Composable override fun Show(k: Int) { show("Aliased function $k") }
    @get:Composable override val got: Unit get() { show("Aliased getter") }
    @Composable override fun String.Ext(k: Int) { show("Aliased extension $k") }
    @get:Composable override val String.ext: Unit get() { show("Aliased extension getter") }
}
class ByAliased(x: Aliased) : Aliased by x
open class QualifiedObject : Qualified {
    @Composable override fun Show(k: Int) { show("Qualified function $k") }
    @get:Composable override val got: Unit get() { show("Qualified getter") }
    @Composable override fun String.Ext(k: Int) { show("Qualified extension $k") }
    @get:Composable override val String.ext: Unit get() { show("Qualified extension getter") }
}
class ByQualified(x: Qualified) : Qualified by x
open class ElsewhereObject : Elsewhere {
    @Composable override fun Show(k: Int) { show("Elsewhere function $k") }
    @get:Composable override val got: Unit get() { show("Elsewhere getter") }
    @Composable override fun String.Ext(k: Int) { show("Elsewhere extension $k") }
    @get:Composable override val String.ext: Unit get() { show("Elsewhere extension getter") }
}
class ByElsewhere(x: Elsewhere) : Elsewhere by x
open class UnrelatedObject : Unrelated {
    @Composable override fun Show(k: Int) { show("Unrelated function $k") }
    @get:Composable override val got: Unit get() { show("Unrelated getter") }
    @Composable override fun String.Ext(k: Int) { show("Unrelated extension $k") }
    @get:Composable override val String.ext: Unit get() { show("Unrelated extension getter") }
}
class ByUnrelated(x: Unrelated) : Unrelated by x
open class RenamedObject : Renamed {
    @Composable override fun Show(k: Int) { show("Renamed function $k") }
    @get:Composable override val got: Unit get() { show("Renamed getter") }
    @Composable override fun String.Ext(k: Int) { show("Renamed extension $k") }
    @get:Composable override val String.ext: Unit get() { show("Renamed extension getter") }
}
class ByRenamed(x: Renamed) : Renamed by x
open class LibraryPlainObject : LibraryPlain {
    @Composable override fun Show(k: Int) { show("LibraryPlain function $k") }
    @get:Composable override val got: Unit get() { show("LibraryPlain getter") }
    @Composable override fun String.Ext(k: Int) { show("LibraryPlain extension $k") }
    @get:Composable override val String.ext: Unit get() { show("LibraryPlain extension getter") }
}
class ByLibraryPlain(x: LibraryPlain) : LibraryPlain by x
open class LibraryMarkedObject : LibraryMarked {
    @Composable override fun Show(k: Int) { show("LibraryMarked function $k") }
    @get:Composable override val got: Unit get() { show("LibraryMarked getter") }
    @Composable override fun String.Ext(k: Int) { show("LibraryMarked extension $k") }
    @get:Composable override val String.ext: Unit get() { show("LibraryMarked extension getter") }
}
class ByLibraryMarked(x: LibraryMarked) : LibraryMarked by x
open class LibraryExplicitObject : LibraryExplicit {
    @Composable override fun Show(k: Int) { show("LibraryExplicit function $k") }
    @get:Composable override val got: Unit get() { show("LibraryExplicit getter") }
    @Composable override fun String.Ext(k: Int) { show("LibraryExplicit extension $k") }
    @get:Composable override val String.ext: Unit get() { show("LibraryExplicit extension getter") }
}
class ByLibraryExplicit(x: LibraryExplicit) : LibraryExplicit by x

// Before `get`, for `all`, and with a body in the interface.
interface Before { val got: Unit @NonRestartableComposable @Composable get; @all:NonRestartableComposable val all: Unit @Composable get; val mixed: Unit @NonRestartableComposable @Composable get() { show("mixed") } }
open class BeforeObject : Before { override val got: Unit @Composable get() { show("before get") }; override val all: Unit @Composable get() { show("all") } }
class ByBefore(x: Before) : Before by x
interface Shadowed { annotation class NonRestartableComposable; @NonRestartableComposable @Composable fun Show(k: Int); @get:NonRestartableComposable @get:Composable val got: Unit }
open class ShadowedObject : Shadowed { @Composable override fun Show(k: Int) { show("shadowed $k") }; override val got: Unit @Composable get() { show("shadowed getter") } }
class ByShadowed(x: Shadowed) : Shadowed by x

// Interfaces between the class and the member. If several declare it, the first in the order of the supertypes counts, each with its own before the next, even if
// a later one overrides it.
interface Below : Marked
interface Unmarking : Marked { @Composable override fun Show(k: Int); @get:Composable override val got: Unit }
interface Marking : Plain { @NonRestartableComposable @Composable override fun Show(k: Int); @get:NonRestartableComposable @get:Composable override val got: Unit }
interface Two : Plain, OtherMarked
interface OtherMarked { @NonRestartableComposable @Composable fun Show(k: Int); @get:NonRestartableComposable @get:Composable val got: Unit }
interface TwoBack : OtherMarked, Plain
open class BelowObject : Below, Marked by MarkedObject()
open class UnmarkingObject : Unmarking, Marked by MarkedObject() { @Composable override fun Show(k: Int) { show("unmarking $k") }; override val got: Unit @Composable get() { show("unmarking getter") } }
open class MarkingObject : Marking, Plain by PlainObject() { @Composable override fun Show(k: Int) { show("marking $k") }; override val got: Unit @Composable get() { show("marking getter") } }
open class TwoObject : Two, Plain by PlainObject() { @Composable override fun Show(k: Int) { show("two $k") }; override val got: Unit @Composable get() { show("two getter") } }
open class TwoBackObject : TwoBack, Plain by PlainObject() { @Composable override fun Show(k: Int) { show("two back $k") }; override val got: Unit @Composable get() { show("two back getter") } }
class ByBelow(x: Below) : Below by x
class ByUnmarking(x: Unmarking) : Unmarking by x
class ByMarking(x: Marking) : Marking by x
class ByTwo(x: Two) : Two by x
class ByTwoBack(x: TwoBack) : TwoBack by x
class ByBoth(x: Values2, y: Marked) : Values2 by x, Marked by y
interface Values2 { @Composable fun Rest(k: Int) }

interface PlainBelow : Plain
interface OtherBelow : OtherMarked
interface Deep : PlainBelow, OtherMarked
interface DeepBack : OtherBelow, Plain
interface Diamond : PlainBelow, Marking
interface DiamondBack : Marking, PlainBelow
open class DeepObject : Deep, DeepBack, Plain by PlainObject() { @Composable override fun Show(k: Int) { show("deep $k") }; override val got: Unit @Composable get() { show("deep getter") } }
open class DiamondObject : Diamond, DiamondBack, Plain by PlainObject() { @Composable override fun Show(k: Int) { show("diamond $k") }; override val got: Unit @Composable get() { show("diamond getter") } }
class ByDeep(x: Deep) : Deep by x
class ByDeepBack(x: DeepBack) : DeepBack by x
class ByDiamond(x: Diamond) : Diamond by x
class ByDiamondBack(x: DiamondBack) : DiamondBack by x
// Class files don't have the annotation, so a library's interface that comes first has none.
interface LibraryFirst : LibraryMarked, Marked
interface LibraryLast : Marked, LibraryPlain
open class LibraryMixedObject : LibraryFirst, LibraryLast {
    @Composable override fun Show(k: Int) { show("library mixed $k") }
    @get:Composable override val got: Unit get() { show("library mixed getter") }
    @Composable override fun String.Ext(k: Int) {}
    @get:Composable override val String.ext: Unit get() {}
}
class ByLibraryFirst(x: LibraryFirst) : LibraryFirst by x { @Composable override fun String.Ext(k: Int) {}; @get:Composable override val String.ext: Unit get() {} }
class ByLibraryLast(x: LibraryLast) : LibraryLast by x { @Composable override fun String.Ext(k: Int) {}; @get:Composable override val String.ext: Unit get() {} }

// Functions with the names of accessors that aren't there, and properties that differ in their context parameters.
interface Named {
    @get:NonRestartableComposable @get:Composable val x: Unit
    @Composable fun setX(k: Int)
    @get:Composable val y: Unit
    @NonRestartableComposable @Composable fun setY(k: Int)
}
open class NamedObject : Named {
    override val x: Unit @Composable get() { show("x") }
    @Composable override fun setX(k: Int) { show("set x $k") }
    override val y: Unit @Composable get() { show("y") }
    @Composable override fun setY(k: Int) { show("set y $k") }
}
class ByNamed(x: Named) : Named by x
interface Overloaded {
    context(s: String) @get:NonRestartableComposable @get:Composable val x: Unit
    context(i: Int) @get:Composable val x: Unit
    context(c: Char) @get:NonRestartableComposable @get:Composable val x: Unit
}
open class OverloadedObject : Overloaded {
    context(s: String) override val x: Unit @Composable get() { show("string $s") }
    context(i: Int) override val x: Unit @Composable get() { show("int $i") }
    context(c: Char) override val x: Unit @Composable get() { show("char $c") }
}
class ByOverloaded(x: Overloaded) : Overloaded by x

interface JvmNamed {
    @Suppress("INAPPLICABLE_JVM_NAME") @get:JvmName("grab") @get:NonRestartableComposable @get:Composable val got: Unit
    @Suppress("INAPPLICABLE_JVM_NAME") @get:JvmName("take") @get:Composable val plain: Unit
}
open class JvmNamedObject : JvmNamed {
    @Suppress("INAPPLICABLE_JVM_NAME") @get:JvmName("grab") override val got: Unit @Composable get() { show("grab") }
    @Suppress("INAPPLICABLE_JVM_NAME") @get:JvmName("take") override val plain: Unit @Composable get() { show("take") }
}
class ByJvmNamed(x: JvmNamed) : JvmNamed by x

interface Generic<T> { @NonRestartableComposable @Composable fun Show(k: T): Unit; @get:NonRestartableComposable @get:Composable val got: T; @Composable fun Rest(k: T) }
open class GenericObject : Generic<Unit> { @Composable override fun Show(k: Unit) { show("generic") }; override val got: Unit @Composable get() { show("generic getter") }; @Composable override fun Rest(k: Unit) { show("generic rest") } }
class ByGeneric(x: Generic<Unit>) : Generic<Unit> by x
interface Defaults { @NonRestartableComposable @Composable fun Show(k: Int = 4); @Composable fun Rest(k: Int = 5); @NonRestartableComposable @Composable fun Body(k: Int) { show("body $k") } }
open class DefaultsObject : Defaults { @Composable override fun Show(k: Int) { show("defaults $k") }; @Composable override fun Rest(k: Int) { show("defaults rest $k") } }
class ByDefaults(x: Defaults) : Defaults by x
interface Values { @NonRestartableComposable @Composable fun Show(k: Int): Int; @get:NonRestartableComposable @get:Composable val got: Int }
open class ValuesObject : Values { @Composable override fun Show(k: Int): Int { show("values $k"); return remember { k } }; override val got: Int @Composable get() { show("values getter"); return 1 } }
class ByValues(x: Values) : Values by x
interface Contexts { context(s: String) @NonRestartableComposable @Composable fun Show(k: Int); context(s: String) @get:NonRestartableComposable @get:Composable val got: Unit }
open class ContextsObject : Contexts { context(s: String) @Composable override fun Show(k: Int) { show("contexts $s $k") }; context(s: String) override val got: Unit @Composable get() { show("contexts getter $s") } }
class ByContexts(x: Contexts) : Contexts by x

open class OpenBy(x: Marked) : Marked by x
class UnderOpenBy(x: Marked) : OpenBy(x)
open class OpenByPlain(x: Plain) : Plain by x
enum class Entry(x: Marked) : Marked by x { A(MarkedObject()) }
object Single : Marked by MarkedObject()
// Its getters of type Unit would clash, also with kotlinc.
interface Functions { @NonRestartableComposable @Composable fun Show(k: Int); @Composable fun Rest(k: Int) }
open class FunctionsObject : Functions { @Composable override fun Show(k: Int) { show("functions $k") }; @Composable override fun Rest(k: Int) { show("functions rest $k") } }
@JvmInline value class Boxed(val x: Functions) : Functions by x
val expression = object : Marked by MarkedObject() {}
val expressionPlain = object : Plain by PlainObject() {}
class Outer { class Nested(x: Marked) : Marked by x; companion object : Marked by MarkedObject() }
class Overriding(x: Marked) : Marked by x { @Composable override fun Show(k: Int) { show("overriding $k") } }

// The other supertypes of the class count too, in the order in which it names them, but none that declares the member less visible.
abstract class PlainClass {
    @Composable abstract fun Show(k: Int)
    @get:Composable abstract val got: Unit
    @Composable abstract fun String.Ext(k: Int)
    @get:Composable abstract val String.ext: Unit
}
abstract class MarkedClass {
    @NonRestartableComposable @Composable abstract fun Show(k: Int)
    @get:NonRestartableComposable @get:Composable abstract val got: Unit
    @NonRestartableComposable @Composable abstract fun String.Ext(k: Int)
    @get:NonRestartableComposable @get:Composable abstract val String.ext: Unit
}
abstract class ProtectedClass {
    @Composable protected abstract fun Show(k: Int)
    @get:Composable protected abstract val got: Unit
    @Composable protected abstract fun String.Ext(k: Int)
    @get:Composable protected abstract val String.ext: Unit
}
abstract class InternalClass {
    @Composable internal abstract fun Show(k: Int)
    @get:Composable internal abstract val got: Unit
    @Composable internal abstract fun String.Ext(k: Int)
    @get:Composable internal abstract val String.ext: Unit
}
abstract class BelowPlain : Plain
class PlainFirst(x: Marked) : Plain, Marked by x
class PlainLast(x: Marked) : Marked by x, Plain
class MarkedFirst(x: Plain) : Marked, Plain by x
class MarkedLast(x: Plain) : Plain by x, Marked
class PlainBelowFirst(x: Marked) : PlainBelow, Marked by x
class PlainClassFirst(x: Marked) : PlainClass(), Marked by x
class PlainClassLast(x: Marked) : Marked by x, PlainClass()
class MarkedClassFirst(x: Plain) : MarkedClass(), Plain by x, Marked
class BelowPlainFirst(x: Marked) : BelowPlain(), Marked by x
class ProtectedFirst(x: Marked) : ProtectedClass(), Marked by x
class InternalFirst(x: Marked) : InternalClass(), Marked by x
class DelegatingFirst(x: Marked) : OpenByPlain(PlainObject()), Marked by x
class LibraryPlainFirst(x: Marked) : LibraryPlain, Marked by x
// A supertype whose members have types that are inferred from such classes.
open class Inferring {
    @Composable open fun Show(k: Int) { println("${wrap(MarkedObject()) is Inferring} $k") }
    fun wrap(x: Marked) = (object : Inferring(), Marked by x {} as Marked)
    fun Show(x: Marked) = (object : Inferring(), Marked by x {} as Marked)
    val got2 get() = (object : Inferring(), Marked by MarkedObject() {} as Marked)
    fun local(x: Marked) = run { class Local : Inferring(), Marked by x; Local() as Marked }
}
class InferringFirst(x: Marked) : Inferring(), Marked by x
val ordered: List<Pair<String, Marked>> = listOf(
    "Inferring.wrap" to Inferring().wrap(MarkedObject()), "Inferring.Show" to Inferring().Show(MarkedObject()), "Inferring.got2" to Inferring().got2,
    "Inferring.local" to Inferring().local(MarkedObject()), "InferringFirst" to InferringFirst(MarkedObject()),
    "PlainFirst" to PlainFirst(MarkedObject()), "PlainLast" to PlainLast(MarkedObject()), "MarkedFirst" to MarkedFirst(PlainObject()), "MarkedLast" to MarkedLast(PlainObject()),
    "PlainBelowFirst" to PlainBelowFirst(MarkedObject()), "PlainClassFirst" to PlainClassFirst(MarkedObject()), "PlainClassLast" to PlainClassLast(MarkedObject()),
    "MarkedClassFirst" to MarkedClassFirst(PlainObject()), "BelowPlainFirst" to BelowPlainFirst(MarkedObject()), "ProtectedFirst" to ProtectedFirst(MarkedObject()),
    "InternalFirst" to InternalFirst(MarkedObject()), "DelegatingFirst" to DelegatingFirst(MarkedObject()), "LibraryPlainFirst" to LibraryPlainFirst(MarkedObject()),
)

val byPlain = ByPlain(PlainObject())
val byMarked = ByMarked(MarkedObject())
val byExplicit = ByExplicit(ExplicitObject())
val byNonSkippable = ByNonSkippable(NonSkippableObject())
val byAliased = ByAliased(AliasedObject())
val byQualified = ByQualified(QualifiedObject())
val byElsewhere = ByElsewhere(ElsewhereObject())
val byUnrelated = ByUnrelated(UnrelatedObject())
val byRenamed = ByRenamed(RenamedObject())
val byLibraryPlain = ByLibraryPlain(LibraryPlainObject())
val byLibraryMarked = ByLibraryMarked(LibraryMarkedObject())
val byLibraryExplicit = ByLibraryExplicit(LibraryExplicitObject())
val byShadowed = ByShadowed(ShadowedObject())
val byBelow = ByBelow(BelowObject())
val byUnmarking = ByUnmarking(UnmarkingObject())
val byMarking = ByMarking(MarkingObject())
val byTwo = ByTwo(TwoObject())
val byTwoBack = ByTwoBack(TwoBackObject())
val byDeep = ByDeep(DeepObject())
val byDeepBack = ByDeepBack(DeepObject())
val byDiamond = ByDiamond(DiamondObject())
val byDiamondBack = ByDiamondBack(DiamondObject())
val byLibraryFirst = ByLibraryFirst(LibraryMixedObject())
val byLibraryLast = ByLibraryLast(LibraryMixedObject())
val byNamed = ByNamed(NamedObject())
val byJvmNamed = ByJvmNamed(JvmNamedObject())
val byOverloaded = ByOverloaded(OverloadedObject())
val byBefore = ByBefore(BeforeObject())
val byBoth = ByBoth(object : Values2 { @Composable override fun Rest(k: Int) { show("both $k") } }, MarkedObject())
val byGeneric = ByGeneric(GenericObject())
val byDefaults = ByDefaults(DefaultsObject())
val byValues = ByValues(ValuesObject())
val byContexts = ByContexts(ContextsObject())
val openBy = OpenBy(MarkedObject())
val underOpenBy = UnderOpenBy(MarkedObject())
val openByPlain = OpenByPlain(PlainObject())
val boxed = Boxed(FunctionsObject())
val nested = Outer.Nested(MarkedObject())
val overriding = Overriding(MarkedObject())
val asMarked: Marked = byMarked
val inLibrary = LibraryBy(LibraryMarkedObject())
val inLibraryPlain = LibraryByPlain(LibraryPlainObject())

@Composable fun Part(content: @Composable (Int) -> Unit) { content(on.value) }

val parts: List<Pair<String, @Composable (Int) -> Unit>> = listOf(
    "Plain.Show" to { n -> println(n); byPlain.Show(1) },
    "Plain.got" to { n -> println(n); byPlain.got },
    "Plain.Ext" to { n -> println(n); with(byPlain) { "s".Ext(1) } },
    "Plain.ext" to { n -> println(n); with(byPlain) { "s".ext } },
    "Marked.Show" to { n -> println(n); byMarked.Show(1) },
    "Marked.got" to { n -> println(n); byMarked.got },
    "Marked.Ext" to { n -> println(n); with(byMarked) { "s".Ext(1) } },
    "Marked.ext" to { n -> println(n); with(byMarked) { "s".ext } },
    "Explicit.Show" to { n -> println(n); byExplicit.Show(1) },
    "Explicit.got" to { n -> println(n); byExplicit.got },
    "Explicit.Ext" to { n -> println(n); with(byExplicit) { "s".Ext(1) } },
    "Explicit.ext" to { n -> println(n); with(byExplicit) { "s".ext } },
    "NonSkippable.Show" to { n -> println(n); byNonSkippable.Show(1) },
    "NonSkippable.got" to { n -> println(n); byNonSkippable.got },
    "NonSkippable.Ext" to { n -> println(n); with(byNonSkippable) { "s".Ext(1) } },
    "NonSkippable.ext" to { n -> println(n); with(byNonSkippable) { "s".ext } },
    "Aliased.Show" to { n -> println(n); byAliased.Show(1) },
    "Aliased.got" to { n -> println(n); byAliased.got },
    "Aliased.Ext" to { n -> println(n); with(byAliased) { "s".Ext(1) } },
    "Aliased.ext" to { n -> println(n); with(byAliased) { "s".ext } },
    "Qualified.Show" to { n -> println(n); byQualified.Show(1) },
    "Qualified.got" to { n -> println(n); byQualified.got },
    "Qualified.Ext" to { n -> println(n); with(byQualified) { "s".Ext(1) } },
    "Qualified.ext" to { n -> println(n); with(byQualified) { "s".ext } },
    "Elsewhere.Show" to { n -> println(n); byElsewhere.Show(1) },
    "Elsewhere.got" to { n -> println(n); byElsewhere.got },
    "Elsewhere.Ext" to { n -> println(n); with(byElsewhere) { "s".Ext(1) } },
    "Elsewhere.ext" to { n -> println(n); with(byElsewhere) { "s".ext } },
    "Unrelated.Show" to { n -> println(n); byUnrelated.Show(1) },
    "Unrelated.got" to { n -> println(n); byUnrelated.got },
    "Unrelated.Ext" to { n -> println(n); with(byUnrelated) { "s".Ext(1) } },
    "Unrelated.ext" to { n -> println(n); with(byUnrelated) { "s".ext } },
    "Renamed.Show" to { n -> println(n); byRenamed.Show(1) },
    "Renamed.got" to { n -> println(n); byRenamed.got },
    "Renamed.Ext" to { n -> println(n); with(byRenamed) { "s".Ext(1) } },
    "Renamed.ext" to { n -> println(n); with(byRenamed) { "s".ext } },
    "LibraryPlain.Show" to { n -> println(n); byLibraryPlain.Show(1) },
    "LibraryPlain.got" to { n -> println(n); byLibraryPlain.got },
    "LibraryPlain.Ext" to { n -> println(n); with(byLibraryPlain) { "s".Ext(1) } },
    "LibraryPlain.ext" to { n -> println(n); with(byLibraryPlain) { "s".ext } },
    "LibraryMarked.Show" to { n -> println(n); byLibraryMarked.Show(1) },
    "LibraryMarked.got" to { n -> println(n); byLibraryMarked.got },
    "LibraryMarked.Ext" to { n -> println(n); with(byLibraryMarked) { "s".Ext(1) } },
    "LibraryMarked.ext" to { n -> println(n); with(byLibraryMarked) { "s".ext } },
    "LibraryExplicit.Show" to { n -> println(n); byLibraryExplicit.Show(1) },
    "LibraryExplicit.got" to { n -> println(n); byLibraryExplicit.got },
    "LibraryExplicit.Ext" to { n -> println(n); with(byLibraryExplicit) { "s".Ext(1) } },
    "LibraryExplicit.ext" to { n -> println(n); with(byLibraryExplicit) { "s".ext } },
    "Shadowed.Show" to { n -> println(n); byShadowed.Show(1) },
    "Shadowed.got" to { n -> println(n); byShadowed.got },
    "Below.Show" to { n -> println(n); byBelow.Show(1) },
    "Below.got" to { n -> println(n); byBelow.got },
    "Unmarking.Show" to { n -> println(n); byUnmarking.Show(1) },
    "Unmarking.got" to { n -> println(n); byUnmarking.got },
    "Marking.Show" to { n -> println(n); byMarking.Show(1) },
    "Marking.got" to { n -> println(n); byMarking.got },
    "Two.Show" to { n -> println(n); byTwo.Show(1) },
    "Two.got" to { n -> println(n); byTwo.got },
    "TwoBack.Show" to { n -> println(n); byTwoBack.Show(1) },
    "TwoBack.got" to { n -> println(n); byTwoBack.got },
    "Deep.Show" to { n -> println(n); byDeep.Show(1) },
    "Deep.got" to { n -> println(n); byDeep.got },
    "DeepBack.Show" to { n -> println(n); byDeepBack.Show(1) },
    "DeepBack.got" to { n -> println(n); byDeepBack.got },
    "Diamond.Show" to { n -> println(n); byDiamond.Show(1) },
    "Diamond.got" to { n -> println(n); byDiamond.got },
    "DiamondBack.Show" to { n -> println(n); byDiamondBack.Show(1) },
    "DiamondBack.got" to { n -> println(n); byDiamondBack.got },
    "LibraryFirst.Show" to { n -> println(n); byLibraryFirst.Show(1) },
    "LibraryFirst.got" to { n -> println(n); byLibraryFirst.got },
    "LibraryLast.Show" to { n -> println(n); byLibraryLast.Show(1) },
    "LibraryLast.got" to { n -> println(n); byLibraryLast.got },
    "Named.x" to { n -> println(n); byNamed.x },
    "Named.setX" to { n -> println(n); byNamed.setX(1) },
    "Named.y" to { n -> println(n); byNamed.y },
    "Named.setY" to { n -> println(n); byNamed.setY(1) },
    "Overloaded.string" to { n -> println(n); context("s") { byOverloaded.x } },
    "Overloaded.int" to { n -> println(n); context(1) { byOverloaded.x } },
    "Overloaded.char" to { n -> println(n); context('c') { byOverloaded.x } },
    "JvmNamed.got" to { n -> println(n); byJvmNamed.got },
    "JvmNamed.plain" to { n -> println(n); byJvmNamed.plain },
    "Before.got" to { n -> println(n); byBefore.got },
    "Before.all" to { n -> println(n); byBefore.all },
    "Before.mixed" to { n -> println(n); byBefore.mixed },
    "Both.Rest" to { n -> println(n); byBoth.Rest(1) },
    "Both.Show" to { n -> println(n); byBoth.Show(1) },
    "Both.got" to { n -> println(n); byBoth.got },
    "Generic.Show" to { n -> println(n); byGeneric.Show(Unit) },
    "Generic.got" to { n -> println(n); byGeneric.got },
    "Generic.Rest" to { n -> println(n); byGeneric.Rest(Unit) },
    "Defaults.Show" to { n -> println(n); byDefaults.Show() },
    "Defaults.Show(1)" to { n -> println(n); byDefaults.Show(1) },
    "Defaults.Rest" to { n -> println(n); byDefaults.Rest() },
    "Defaults.Body" to { n -> println(n); byDefaults.Body(1) },
    "Values.Show" to { n -> println(n); println(byValues.Show(1)) },
    "Values.got" to { n -> println(n); println(byValues.got) },
    "Contexts.Show" to { n -> println(n); context("c") { byContexts.Show(1) } },
    "Contexts.got" to { n -> println(n); context("c") { byContexts.got } },
    "OpenBy.Show" to { n -> println(n); openBy.Show(1) },
    "OpenBy.got" to { n -> println(n); openBy.got },
    "OpenBy.Ext" to { n -> println(n); with(openBy) { "s".Ext(1) } },
    "OpenBy.ext" to { n -> println(n); with(openBy) { "s".ext } },
    "UnderOpenBy.Show" to { n -> println(n); underOpenBy.Show(1) },
    "UnderOpenBy.got" to { n -> println(n); underOpenBy.got },
    "UnderOpenBy.Ext" to { n -> println(n); with(underOpenBy) { "s".Ext(1) } },
    "UnderOpenBy.ext" to { n -> println(n); with(underOpenBy) { "s".ext } },
    "OpenByPlain.Show" to { n -> println(n); openByPlain.Show(1) },
    "OpenByPlain.got" to { n -> println(n); openByPlain.got },
    "OpenByPlain.Ext" to { n -> println(n); with(openByPlain) { "s".Ext(1) } },
    "OpenByPlain.ext" to { n -> println(n); with(openByPlain) { "s".ext } },
    "Entry.Show" to { n -> println(n); Entry.A.Show(1) },
    "Entry.got" to { n -> println(n); Entry.A.got },
    "Entry.Ext" to { n -> println(n); with(Entry.A) { "s".Ext(1) } },
    "Entry.ext" to { n -> println(n); with(Entry.A) { "s".ext } },
    "Single.Show" to { n -> println(n); Single.Show(1) },
    "Single.got" to { n -> println(n); Single.got },
    "Single.Ext" to { n -> println(n); with(Single) { "s".Ext(1) } },
    "Single.ext" to { n -> println(n); with(Single) { "s".ext } },
    "Boxed.Show" to { n -> println(n); boxed.Show(1) },
    "Boxed.Rest" to { n -> println(n); boxed.Rest(1) },
    "expression.Show" to { n -> println(n); expression.Show(1) },
    "expression.got" to { n -> println(n); expression.got },
    "expression.Ext" to { n -> println(n); with(expression) { "s".Ext(1) } },
    "expression.ext" to { n -> println(n); with(expression) { "s".ext } },
    "expressionPlain.Show" to { n -> println(n); expressionPlain.Show(1) },
    "expressionPlain.got" to { n -> println(n); expressionPlain.got },
    "expressionPlain.Ext" to { n -> println(n); with(expressionPlain) { "s".Ext(1) } },
    "expressionPlain.ext" to { n -> println(n); with(expressionPlain) { "s".ext } },
    "Nested.Show" to { n -> println(n); nested.Show(1) },
    "Nested.got" to { n -> println(n); nested.got },
    "Nested.Ext" to { n -> println(n); with(nested) { "s".Ext(1) } },
    "Nested.ext" to { n -> println(n); with(nested) { "s".ext } },
    "companion.Show" to { n -> println(n); Outer.Show(1) },
    "companion.got" to { n -> println(n); Outer.got },
    "companion.Ext" to { n -> println(n); with(Outer) { "s".Ext(1) } },
    "companion.ext" to { n -> println(n); with(Outer) { "s".ext } },
    "asMarked.Show" to { n -> println(n); asMarked.Show(1) },
    "asMarked.got" to { n -> println(n); asMarked.got },
    "asMarked.Ext" to { n -> println(n); with(asMarked) { "s".Ext(1) } },
    "asMarked.ext" to { n -> println(n); with(asMarked) { "s".ext } },
    "LibraryBy.Show" to { n -> println(n); inLibrary.Show(1) },
    "LibraryBy.got" to { n -> println(n); inLibrary.got },
    "LibraryBy.Ext" to { n -> println(n); with(inLibrary) { "s".Ext(1) } },
    "LibraryBy.ext" to { n -> println(n); with(inLibrary) { "s".ext } },
    "LibraryByPlain.Show" to { n -> println(n); inLibraryPlain.Show(1) },
    "LibraryByPlain.got" to { n -> println(n); inLibraryPlain.got },
    "LibraryByPlain.Ext" to { n -> println(n); with(inLibraryPlain) { "s".Ext(1) } },
    "LibraryByPlain.ext" to { n -> println(n); with(inLibraryPlain) { "s".ext } },
    "Overriding.Show" to { n -> println(n); overriding.Show(1) },
    "Overriding.got" to { n -> println(n); overriding.got },
)
val partsOfOrdered = ordered.flatMap { (name, x) ->
    listOf<Pair<String, @Composable (Int) -> Unit>>(
        "$name.Show" to { n -> println(n); x.Show(1) },
        "$name.got" to { n -> println(n); x.got },
        "$name.Ext" to { n -> println(n); with(x) { "s".Ext(1) } },
        "$name.ext" to { n -> println(n); with(x) { "s".ext } },
    )
}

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
        for ((name, content) in parts + partsOfOrdered) {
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
// FILE: Other.kt
package other
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable as Known
// Not Compose's, although its simple name is that of one.
annotation class NonRestartableComposable
interface Elsewhere {
    @androidx.compose.runtime.NonRestartableComposable @Composable fun Show(k: Int)
    @get:androidx.compose.runtime.NonRestartableComposable @get:Composable val got: Unit
    @androidx.compose.runtime.NonRestartableComposable @Composable fun String.Ext(k: Int)
    @get:androidx.compose.runtime.NonRestartableComposable @get:Composable val String.ext: Unit
}
interface Unrelated {
    @NonRestartableComposable @Composable fun Show(k: Int)
    @get:NonRestartableComposable @get:Composable val got: Unit
    @NonRestartableComposable @Composable fun String.Ext(k: Int)
    @get:NonRestartableComposable @get:Composable val String.ext: Unit
}
interface Renamed {
    @Known @Composable fun Show(k: Int)
    @get:Known @get:Composable val got: Unit
    @Known @Composable fun String.Ext(k: Int)
    @get:Known @get:Composable val String.ext: Unit
}
// FILE: lib/Lib.kt
package l
import androidx.compose.runtime.*
interface LibraryPlain {
    @Composable fun Show(k: Int)
    @get:Composable val got: Unit
    @Composable fun String.Ext(k: Int)
    @get:Composable val String.ext: Unit
}
interface LibraryMarked {
    @NonRestartableComposable @Composable fun Show(k: Int)
    @get:NonRestartableComposable @get:Composable val got: Unit
    @NonRestartableComposable @Composable fun String.Ext(k: Int)
    @get:NonRestartableComposable @get:Composable val String.ext: Unit
}
interface LibraryExplicit {
    @ExplicitGroupsComposable @Composable fun Show(k: Int)
    @get:ExplicitGroupsComposable @get:Composable val got: Unit
    @ExplicitGroupsComposable @Composable fun String.Ext(k: Int)
    @get:ExplicitGroupsComposable @get:Composable val String.ext: Unit
}
class LibraryBy(x: LibraryMarked) : LibraryMarked by x
class LibraryByPlain(x: LibraryPlain) : LibraryPlain by x
