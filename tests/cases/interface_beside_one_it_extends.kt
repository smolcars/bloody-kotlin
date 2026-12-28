// A class that lists an interface and one that extends it has the members of the second, whichever comes first.
// FILE: lib/Lib.kt
package lib

interface Named { val name: Any; fun text(): Any }
interface NamedByDefault : Named { override val name: String get() = "library"; override fun text(): String = "text" }
interface Holds<T> { val held: T; var changes: T }
interface HoldsNumber : Holds<Int> { override val held: Int get() = 8; override var changes: Int get() = 9; set(value) { println("set $value") } }
// FILE: J1.java
public interface J1 { int getX(); int f(); }
// FILE: J2.java
public interface J2 extends J1 { default int getX() { return 1; } default int f() { return 2; } }
// FILE: OfKotlin.java
public interface OfKotlin extends I1 { @Override default int getX() { return 3; } @Override default int f() { return 4; } }
// FILE: Main.kt
import lib.*

interface I1 { val x: Int; fun f(): Int }
interface I2 : I1 { override val x: Int get() = 1; override fun f() = 2 }
interface I3 : I2
class ParentFirst : I1, I2
class ParentLast : I2, I1
class ThreeLevels : I1, I3
class ThreeLevelsLast : I3, I1
object Single : I1, I2
enum class Entries : I1, I2 { ONE }
interface Joined : I1, I2
class OfJoined : Joined
abstract class Abstract : I1, I2
class OfAbstract : Abstract()
class AbstractBeside : Abstract(), I1
abstract class OnlyParent : I1
class AbstractParent : OnlyParent(), I2

interface G1<T> { val x: T; fun f(t: T): T; var v: T }
interface G2 : G1<Int> { override val x: Int get() = 1; override fun f(t: Int) = t + 1; override var v: Int get() = 7; set(value) { println("set $value") } }
interface G3<T : Any> : G1<T> { fun make(): T; override val x: T get() = make(); override fun f(t: T) = t; override var v: T get() = make(); set(value) { println("set $value") } }
class Generic : G1<Int>, G2
class GenericLast : G2, G1<Int>
class StillGeneric : G1<String>, G3<String> { override fun make() = "made" }

interface P1 { val String.e: Int; context(s: String) val c: Int }
interface P2 : P1 { override val String.e: Int get() = length; context(s: String) override val c: Int get() = s.length + 1 }
class OfReceivers : P1, P2 { fun all(s: String) = s.e * 10 + with(s) { c } }

interface Q1 { context(s: String) val d: Int }
interface Q2 : Q1 { context(n: Int) val d: Int get() = n }
abstract class OtherContext : Q1, Q2 { fun ofString() = with("four") { d } }
class OwnContext : OtherContext() { context(s: String) override val d: Int get() = s.length }

interface Reads { val x: Int }
interface Writes { var x: Int }
interface Both : Reads, Writes { override var x: Int get() = 1; set(value) { println("set $value") } }
class ReadsFirst : Reads, Writes, Both
class WritesFirst : Writes, Reads, Both
fun written(a: ReadsFirst, b: WritesFirst) { a.x = 2; b.x += 3; println(a.x + b.x) }

interface Wide { val y: Any; val z: Any; fun w(): Any; fun w(n: Int): Any = n }
interface Specific : Wide { override val y: String get() = "yy"; override val z: String; override fun w() = "four"; override fun w(n: Int) = "$n" }
class MoreSpecific : Wide, Specific { val n = y.length; override val z = "zzz" }
fun specific(a: MoreSpecific) = a.y.length + a.z.length + a.w().length + a.w(123).length

interface Overloads { fun f(x: Any): Int = 1; fun h(): Int = 3; fun g(): String = "g" }
interface MoreOverloads : Overloads { fun <T> f(x: T): String = "generic"; suspend fun h(n: Int = 0): String = "suspend"; fun <T> g(x: T? = null): String = "generic g" }
class Overloaded : Overloads, MoreOverloads
fun overloads(o: Overloaded): Int { val n: Int = o.f(1); return n + o.h() }

class OfLibrary : Named, NamedByDefault, Holds<Int>, HoldsNumber { fun all() = name.length + text().length + held }
interface OwnDefault : Named { override val name: String get() = "own"; override fun text() = "own text" }
class OwnBelowLibrary : Named, OwnDefault

class OfJava : J1, J2
interface KotlinBelow : J1 { override fun getX() = 5; override fun f() = 6 }
class BelowJava : J1, KotlinBelow
class JavaBelow : I1, OfKotlin
class JavaBelowFirst : OfKotlin, I1

fun main() {
    val local = object : I1, I2 {}
    println(listOf<I1>(ParentFirst(), ParentLast(), ThreeLevels(), ThreeLevelsLast(), Single, Entries.ONE, OfJoined(), OfAbstract(), AbstractBeside(), AbstractParent(), local, JavaBelow(), JavaBelowFirst()).map { it.x * 10 + it.f() })
    println(ParentFirst().x + OfJoined().f() + local.x + local.f() + AbstractParent().x)
    for (b in listOf<G1<Int>>(Generic(), GenericLast())) { println("${b.x} ${b.f(4)} ${b.v}"); b.v = 3 }
    Generic().v += 2
    println(StillGeneric().x + StillGeneric().f("a") + StillGeneric().v)
    println(OfReceivers().all("four"))
    println(OwnContext().ofString())
    written(ReadsFirst(), WritesFirst())
    println(MoreSpecific().n + specific(MoreSpecific()))
    println("${overloads(Overloaded())} ${Overloaded().g()} ${Overloaded().g<Int>()}")
    println("${OfLibrary().all()} ${OfLibrary().name.length} ${OfLibrary().changes + 1} ${OwnBelowLibrary().name.length} ${OwnBelowLibrary().text()}")
    OfLibrary().changes = 4
    println(listOf<J1>(OfJava(), BelowJava()).map { it.x * 10 + it.f() })
}
