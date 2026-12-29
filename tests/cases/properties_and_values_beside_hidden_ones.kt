// Which property or function a name means when others of the name are hidden, take other arguments or have a more general type.
interface Plain { val x: Int }
interface HiddenInContext {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    context(_: String) var x: Int
}
fun <T> readPlain(t: T): Int where T : Plain, T : HiddenInContext = t.x
class Both : Plain, HiddenInContext {
    override val x = 3
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    context(_: String) override var x: Int
        get() = 4
        set(value) {}
}

interface NarrowVal { val foo: CharSequence }
interface WideVar { var foo: Any? }
interface HiddenAny { @Deprecated("", level = DeprecationLevel.HIDDEN) val foo: Any? }
fun <T> assign(a: T) where T : NarrowVal, T : WideVar, T : HiddenAny { a.foo = null }

interface Shown { val y: Int }
interface HiddenVar { @Deprecated("", level = DeprecationLevel.HIDDEN) var y: Int }
val Shown.y: String get() = "extension"
fun <T> readExtension(t: T): String where T : Shown, T : HiddenVar = t.y

// The extension of the more specific bound is read, beside a private property too.
open class PrivateY { private val y = 1 }
interface Other
val Any.y: String get() = "any"
val Other.y: String get() = "other"
class OfBoth : PrivateY(), Other
fun <T> readOther(t: T): String where T : PrivateY, T : Other = t.y

// So is the property of another bound, though the private or protected one has a narrower type.
interface WideName { val name: CharSequence }
open class PrivateName(private val name: String)
open class ProtectedLabel { protected open val label: String = "protected" }
interface WideLabel { val label: CharSequence }
class OfNames : PrivateName("private"), WideName { override val name: CharSequence get() = "public" }
class OfLabels : ProtectedLabel(), WideLabel { public override val label: String get() = "label" }
fun <T> readLabel(t: T): CharSequence where T : ProtectedLabel, T : WideLabel = t.label
fun <T> readName(t: T): CharSequence where T : WideName, T : PrivateName = t.name
fun <T> readName2(t: T): CharSequence where T : PrivateName, T : WideName = t.name

// A hidden property with a context parameter is another one, though its type is narrower.
interface WidePlain { val x: Any }
class Wide : WidePlain, HiddenInContext {
    override val x: Any get() = "plain"
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    context(_: String) override var x: Int
        get() = 1
        set(value) {}
}
fun readCast(t: WidePlain): Any = if (t is HiddenInContext) t.x else 0

fun interface Test<T> { fun test(x: T): Boolean }
class Longer : (String) -> Boolean { override fun invoke(x: String) = x.length > 2 }
fun <T> with(t: Test<T>, f: () -> Unit) { println("own") }

open class Finds { open fun <T> find(ids: List<Int>, x: T): String = "base" }
open class FindsTexts : Finds() { fun <T> find(ids: List<String>, x: T): Int = ids.size }
interface FindsAny { fun <T> find(ids: List<Int>, x: T): Any }
class FindsBoth : FindsTexts(), FindsAny
fun type(x: Any) = "any $x"
fun type(x: String) = "string $x"

class OfText(val tag: String) { fun block(a: String) = OfText("member $a") }
fun chain(b: OfText, block: OfText.(Any) -> OfText): String = b.block(1).block("ok").tag

fun shift(xs: List<Int>, shl: Int.(Long) -> String) = buildList { add(xs[0].shl(1L)) }

class PrivateBlock(private val block: (Any) -> String) { fun seen() = block(1) }
fun callVariable(xs: List<PrivateBlock>, block: PrivateBlock.(Any) -> String) = xs[0].block(block)

fun main() {
    println(readPlain(Both()))
    println(readExtension(object : Shown, HiddenVar { override var y = 1 }))
    println(readOther(OfBoth()))
    println(listOf(readName(OfNames()), readName2(OfNames()), readLabel(OfLabels())))
    println(readCast(Wide()))
    val inBuilder = buildList {
        add("x")
        with(Longer()) { println("library") }
    }
    println(inBuilder)
    println(type(FindsBoth().find(listOf(1), 0)))
    println(chain(OfText("init")) { OfText("value $it") })
    println(shift(listOf(1)) { "value" })
    println(callVariable(listOf(PrivateBlock { "member" })) { "value" })
}
