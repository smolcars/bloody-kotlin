// OPTIONS: -jvm-default=disable
// Without JVM default methods a class calls the body that overrides the others, in whichever order it lists the interfaces.
interface I1 { val x: Int; fun f(): Int; val String.e: Int; fun String.g(): Int }
interface I2 : I1 { override val x: Int get() = 1; override fun f() = 2; override val String.e get() = length; override fun String.g() = length + 1 }
interface I3 : I2 { override val x: Int get() = 3; override fun f() = 4; override val String.e get() = length + 2; override fun String.g() = length + 3 }
interface Again : I2 { abstract override val x: Int; abstract override fun f(): Int }
class ParentFirst : I1, I2
class ParentLast : I2, I1
class Three : I1, I2, I3
class ThreeLast : I3, I2, I1
class Skipped : I1, I3
object Single : I1, I2
abstract class Abstract : I1, I2
class OfAbstract : Abstract()
abstract class Without : I1
class BodyBeside : Without(), I2
class Own : I2, Again { override val x = 5; override fun f() = 6 }

interface Holds<T> { var held: T; fun of(t: T): T }
interface HoldsNumber : Holds<Int> { override var held: Int get() = 7; set(value) { println("set $value") }; override fun of(t: Int) = t + 1 }
class Generic : Holds<Int>, HoldsNumber

/// Private members and those with other context parameters aren't beside the body.
interface Hidden { private fun f() = 1; private val x: Int get() = 1; private val Int.e: Int get() = 1; fun hidden() = f() + x + 1.e }
interface InContext { context(s: String) val x: Int get() = s.length }
interface Visible { fun f() = 2; val x: Int get() = 3; val Int.e: Int get() = this + 4 }
class BesideHidden : Hidden, Visible
class BesideContext : Visible, InContext
class ContextFirst : InContext, Visible
class OnlyContext : InContext
interface HoldsInContext<T> { context(t: T) var last: T get() = t; set(value) { println("last $value in $t") } }
class NumberInContext : HoldsInContext<Int>
class ByContext(i: InContext, h: HoldsInContext<String>) : InContext by i, HoldsInContext<String> by h

/// The superclass has generated calls of the bodies that the interface beside it overrides.
interface Bodies { val x: Int get() = 1; fun f() = 2; val String.e: Int get() = 3; fun <T> g(t: T) = "old $t"; fun d(a: Int = 1) = a }
interface Newer : Bodies { override val x: Int get() = 4; override fun f() = 5; override val String.e: Int get() = 6; override fun <T> g(t: T) = "new $t"; override fun d(a: Int) = a + 10 }
interface Newest : Newer { override fun f() = 7 }
open class OfBodies : Bodies
open class OfNewer : OfBodies(), Newer
class OfNewest : OfNewer(), Newest

class Overloads : HoldsNumber, OverloadOf
interface OverloadOf { fun of(t: String) = t.length; val Int.held: Int get() = this }

/// A function with a type parameter and a property with a context parameter don't override those without.
interface Plain { fun p(x: Any) = 1; val q: Int get() = 2 }
interface Others : Plain { fun <T> p(x: T): String; context(s: String) val q: Int }
class BesideGeneric : Plain, Others { override fun <T> p(x: T) = "generic"; context(s: String) override val q: Int get() = s.length }
abstract class PlainAndOthers : Plain, Others
class OfPlainAndOthers : PlainAndOthers() { override fun <T> p(x: T) = "generic"; context(s: String) override val q: Int get() = s.length }

fun all(i: I1) = with(i) { listOf(x, f(), "four".e, "four".g()) }

fun main() {
    val local = object : I1, I2, I3 {}
    for (i in listOf(ParentFirst(), ParentLast(), Three(), ThreeLast(), Skipped(), Single, OfAbstract(), BodyBeside(), Own(), local)) println(all(i))
    for (b in listOf(OfBodies(), OfNewer(), OfNewest())) println("${b.x} ${b.f()} ${with(b) { "e".e }} ${b.g(1)} ${b.d()}")
    val beside = BesideHidden()
    println("${beside.f()} ${beside.x} ${with(beside) { 5.e }} ${beside.hidden()} ${BesideContext().x}")
    for (p in listOf<Plain>(BesideGeneric(), OfPlainAndOthers())) println("${p.p(1)} ${p.q}")
    val delegated = ByContext(OnlyContext(), object : HoldsInContext<String> {})
    for (i in listOf(BesideContext(), ContextFirst(), OnlyContext(), delegated)) println(with("four") { i.x })
    println(ContextFirst().x)
    with(5) { NumberInContext().last += 1 }
    with("five") { delegated.last += "!" }
    val g: Holds<Int> = Generic()
    g.held = 8
    println(g.held + g.of(1))
    val o = Overloads()
    println("${o.of(2)} ${o.of("four")} ${with(o) { 3.held }}")
}
