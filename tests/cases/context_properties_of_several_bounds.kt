// Of the properties of one name in several bounds or smart casts, the one is read whose context arguments are there.
interface InContext { context(_: String) val x: Any }
interface InOther { context(_: Int) val x: Int }
interface Plain { val x: Int }
interface Sub : InContext { context(_: String) override val x: Int }
class All : InContext, InOther, Plain, Sub {
    context(_: String) override val x: Int get() = 1
    context(_: Int) override val x: Int get() = 2
    override val x get() = 3
}

// A property that the code doesn't see is not one of them.
open class Protected { protected val x: Int = 4 }
open class Private(private val x: Int)
class OfProtected : Protected(), InContext { context(_: String) override val x: Int get() = 5 }
class OfPrivate : Private(6), InContext { context(_: String) override val x: Int get() = 7 }
val x = "top"
fun <T> readBesideProtected(t: T): Any where T : InContext, T : Protected = with("") { t.x }
fun <T> readBesidePrivate(t: T): Any where T : InContext, T : Private = with("") { t.x }
class Reader : Protected() { fun <T> read(t: T): Any where T : InContext, T : Protected = with("") { t.x } }
fun <T> readImplicitly(t: T): Any where T : InContext, T : Protected = with("") { with(t) { x } }

// A context parameter of the interface's type parameter.
interface Shown<C> { context(_: C) val x: String }
interface Wide { context(_: String) val x: Any }
class ShownWide : Shown<String>, Wide { context(_: String) override val x: String get() = "both" }
fun <T> readShown(t: T): String where T : Shown<String>, T : Wide = with("") { t.x }
fun <T> readUnshown(t: T): Any where T : Shown<Int>, T : Plain = with("") { t.x }
class ShownPlain : Shown<Int>, Plain { context(_: Int) override val x: String get() = "shown"; override val x get() = 8 }

// A reference is to the property that has the type expected.
fun <T> readReference(t: T): Int where T : Plain, T : InContext = with("") { val r: () -> Int = t::x; r() }

interface Marker
interface Both : Plain, InContext
class OfBoth : Marker, Both { context(_: String) override val x: Any get() = "context"; override val x get() = 9 }
fun <T> readReferenceOfOneBound(t: T): Int where T : Marker, T : Both = with("") { val r: () -> Int = t::x; r() }

// Without context parameters it is the one with the narrower type.
interface Named { val name: Any }
interface NamedText { val name: String }
class OfName(override val name: String) : Named, NamedText
fun <T> readNarrower(t: T): String where T : Named, T : NamedText = t.name

// An assignment is to the property whose context arguments are there, too.
interface InContextVar { context(_: String) var y: Int }
interface PlainVar { var y: Int }
class Vars : InContextVar, PlainVar {
    context(_: String) override var y: Int
        get() = 0
        set(value) { println("context $value") }
    override var y = 0
}
fun <T> write(t: T) where T : InContextVar, T : PlainVar { t.y = 1; println(t.y) }

fun readCast(t: InContext): Any = if (t is Plain) t.x else 0
fun readCast2(t: Plain): Any = if (t is InContext) t.x else 0
fun <T> readPlain(t: T): Any where T : InContext, T : Plain = t.x
fun <T> readPlain2(t: T): Any where T : Plain, T : InOther = t.x
fun <T> readText(t: T): Any where T : InContext, T : InOther = with("") { t.x }
fun <T> readNumber(t: T): Any where T : InContext, T : InOther = with(1) { t.x }
fun <T> readOverridden(t: T): Int where T : InContext, T : Sub = with("") { t.x }

fun main() {
    val all = All()
    println(listOf(readCast(all), readCast2(all), readPlain(all), readPlain2(all), readText(all), readNumber(all), readOverridden(all)))
    println(listOf(readBesideProtected(OfProtected()), readBesidePrivate(OfPrivate()), readImplicitly(OfProtected()), Reader().read(OfProtected())))
    println(listOf(readShown(ShownWide()), readUnshown(ShownPlain())))
    println(listOf(readReference(all), readReferenceOfOneBound(OfBoth()), readNarrower(OfName("name"))))
    write(Vars())
}
