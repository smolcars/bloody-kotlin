// CASE: with a hidden getter gives way
open class Parent
class R : Parent()
val Parent.B: String get() = "visible"
@get:Deprecated("gone", level = DeprecationLevel.HIDDEN)
val R.B: String get() = "hidden"
class E { fun q(r: R) = with(r) { B } }
fun main() { println(E().q(R())) }
// CASE: reads
fun t(x: String) = "String"; fun t(x: Any) = "Any"
open class Parent
class R : Parent() { fun own() = t(B) + B + C + this.B; fun lambda() = run { B } }
@get:JvmName("pb") val Parent.B: Any get() = "visible"
@get:JvmName("rb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: String get() = "hidden"
@get:JvmName("pc") val Parent.C: Any get() = "visible"
@get:JvmName("rc") val R.C: String @Deprecated("", level = DeprecationLevel.HIDDEN) get() = "hidden"
fun R.ext() = "$B ${this.C} ${t(B)}"
fun main() {
    val r = R(); val n: R? = r
    println(with(r) { t(B) + B + C }); println(t(r.B) + r.B + r.C); println(n?.B); println(n?.C); println(r.own()); println(r.lambda()); println(r.ext())
    println(r.let { it.B })
}
// CASE: assignments
open class Parent
class R : Parent() { fun own() { B = "own"; this.B = "this"; C = "c own" } }
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "hidden"; set(v) { println("R $v") }
@get:JvmName("pc") @set:JvmName("spc") var Parent.C: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rc") @set:JvmName("src") var R.C: String @Deprecated("", level = DeprecationLevel.HIDDEN) get() = "hidden"; set(v) { println("R $v") }
fun R.ext() { B = "ext"; this.C = "ext" }
fun main() {
    val r = R(); val n: R? = r
    with(r) { B = "1"; C = "2"; println(B + C) }
    r.B = "3"; r.C = "4"; n?.B = "5"; n?.C = "6"; println(r.B + r.C); r.own(); r.ext()
    r.B = r.B + "x"; with(r) { B = B + "y"; B = run { C } }
    r.let { it.B = it.C }
}
// CASE: compound assignments
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "hidden"; set(v) { println("R $v") }
@get:JvmName("pc") @set:JvmName("spc") var Parent.C: Int get() = 1; set(v) { println("parent $v") }
@get:JvmName("rc") @set:JvmName("src") @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.C: Int get() = 10; set(v) { println("R $v") }
fun main() {
    val r = R()
    r.B += "1"; with(r) { B += "2" }; r.C++; with(r) { C++; ++C; C += 5 }; println(r.C++)
}
// CASE: compound assignments by operators of a class
class V(val s: String) { operator fun plus(o: String) = V(s + o); operator fun inc() = V(s + "i") }
open class Parent
class R : Parent() { fun own() { B += "o"; B++; this.B += "t"; ++this.B } }
class S { var B = V("outer") }
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: V get() = V("visible"); set(v) { println("parent ${v.s}") }
@get:JvmName("rb") @set:JvmName("srb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: V get() = V("hidden"); set(v) { println("R ${v.s}") }
@get:JvmName("rc") @set:JvmName("src") @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.C: V get() = V("hidden"); set(v) { println("R ${v.s}") }
var C = V("top")
fun r() = R().also { println("r") }
fun main() {
    val r = R(); val n: R? = r
    r.B += "1"; with(r) { B += "2"; B++; ++B }; r.B++; r() .B += "3"; r().B++; println((++r.B).s); n?.B += "4"; n?.B++; r.own()
    with(r) { C += "5"; println(C.s); C++; println(C.s); C = V("6"); println(C.s) }
}
// CASE: in the receiver of an assignment
open class Parent
class R : Parent() { var next: R? = null }
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "hidden"; set(v) { println("R $v") }
@get:JvmName("pc") @set:JvmName("spc") var Parent.C: R get() = R().also { println("parent C") }; set(v) { println("parent C set") }
@get:JvmName("rc") @set:JvmName("src") @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.C: R get() = R().also { println("hidden C") }; set(v) { println("R C set") }
fun main() {
    val r = R()
    run { r.B = "1"; println(r.B); r }.B = "2"
    run { r.B += "3"; r }.B = "4"
    with(r) { run { B = "5"; println(B); r }.B = B; C.C = r; C.C.C = C; run { println(B); this }.B = "6" }
    r.C.C = r; r.C.B = r.C.B
}
// CASE: with a hidden property
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "hidden"; set(v) { println("R $v") }
fun main() { val r = R(); println(r.B); r.B = "1"; with(r) { B = "2"; println(B) } }
// CASE: with visible accessors
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { val r = R(); println(r.B); r.B = "1"; with(r) { B = "2"; println(B) } }
// CASE: with a warning
open class Parent; class R : Parent()
val Parent.B: String get() = "visible"
@get:JvmName("rb") @get:Deprecated("", level = DeprecationLevel.WARNING) val R.B: String get() = "warned"
fun main() { val r = R(); println(r.B); println(with(r) { B }) }
// CASE: of a class
open class Parent; class R : Parent()
class M {
    @get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
    @get:JvmName("rb") @set:JvmName("srb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "hidden"; set(v) { println("R $v") }
    fun f(r: R) { println(r.B); r.B = "1"; r.B += "2"; with(r) { println(B); B = "3"; B += "4" } }
}
fun main() { M().f(R()); with(M()) { val r = R(); println(r.B); r.B = "5"; with(r) { println(B); B = "6" } } }
// CASE: of a class, an object and a companion before one at top level
open class Parent
class R : Parent()
val Parent.B: String get() = "top"
class M { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: String get() = "hidden"; fun f(r: R) = r.B + with(r) { B } }
object O { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: String get() = "hidden"; class N { fun f(r: R) = r.B + with(r) { B } } }
class C { companion object { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: String get() = "hidden" }; fun f(r: R) = r.B + with(r) { B } }
fun main() { val r = R(); println(M().f(r)); println(O.N().f(r)); println(C().f(r)); println(with(M()) { r.B }); println(with(M()) { with(r) { B } }) }
// CASE: before an outer receiver and the top level
class R; class S { val B = "outer" }
@get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: String get() = "hidden"
val D = "top"
@get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.D: String get() = "hidden"
class Own { val B = "own"; fun f(r: R) = with(r) { B } }
fun main() { val r = R(); println(with(S()) { with(r) { B } }); println(with(r) { D }); println(Own().f(r)) }
// CASE: assignments before an outer receiver and the top level
class R; class S { var B = "outer" }
@get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "hidden"; set(v) { println("R $v") }
var D = "top"
@get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.D: String get() = "hidden"; set(v) { println("R $v") }
fun main() { val r = R(); val s = S(); with(s) { with(r) { B = "1"; println(B) } }; with(r) { D = "2"; println(D) } }
// CASE: whose value is called
open class Parent
class R : Parent()
@get:JvmName("pf") val Parent.f: () -> String get() = { "visible" }
@get:JvmName("rf") @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.f: () -> String get() = { "hidden" }
fun main() { val r = R(); println(r.f()); println(with(r) { f() }) }
// CASE: of a generic class
class R<T>
@get:JvmName("pf") val <T> R<T>.p: String get() = "visible"
@get:JvmName("rf") @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R<Int>.p: String get() = "hidden"
fun main() { val r = R<Int>(); println(r.p); println(with(r) { p }) }
// CASE: of a nullable receiver
open class Parent; class R : Parent()
val Parent?.B: String get() = "visible"
@get:JvmName("rb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R?.B: String get() = "hidden"
fun main() { val r: R? = R(); println(r.B); println(with(r) { B }); println(null.B) }
// CASE: in an enum with an entry of the name
open class Parent; class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "hidden"; set(v) { println("R $v") }
@get:JvmName("ra") @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.A: String get() = "hidden"
enum class E { A, B; fun f(r: R) { with(r) { println(B); B = "1"; B += "2"; println(A); println(r.B); r.B = "3" } } }
fun main() { E.A.f(R()) }
// CASE: of smart casts and bounds
open class Parent; open class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "hidden"; set(v) { println("R $v") }
fun <T : R> f(t: T) { println(t.B); t.B = "1"; with(t) { println(B); B = "2" } }
fun g(x: Any) { if (x is R) { println(x.B); x.B = "3"; with(x) { println(B); B = "4" } } }
fun h(x: Parent) { if (x is R) { println(x.B); x.B = "5"; with(x) { println(B); B = "6" } } }
fun Parent.i() { if (this is R) { println(B); B = "7"; println(this.B); this.B = "8" } }
fun main() { f(R()); g(R()); h(R()); R().i() }
// CASE: with context parameters
open class Parent; class R : Parent(); class X
context(x: X) @get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
context(x: X) @get:JvmName("rb") @set:JvmName("srb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "hidden"; set(v) { println("R $v") }
fun main() { context(X()) { val r = R(); println(r.B); r.B = "1"; r.B += "2"; with(r) { println(B); B = "3"; B += "4" } } }
// CASE: whose types are left out
open class Parent
class R : Parent(); class Q : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("qb") @set:JvmName("sqb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) var Q.B: String get() = "hidden"; set(v) { println("Q $v") }
@get:JvmName("rb") @set:JvmName("srb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B get() = with(Q()) { B }; set(v) { println("R $v") }
@get:JvmName("rc") val R.C get() = with(Q()) { B + other() }
fun other() = with(Q()) { B }
fun main() { val r = R(); with(r) { B = "1"; println(B) }; println(R::C.get(r)); println((r::C)()) }
// CASE: whose types a reference needs first
open class Parent
class Q : Parent()
val f = Q::C
val c = f(Q())
@get:JvmName("qc") val Q.C get() = B
@get:JvmName("pb") val Parent.B get() = "visible"
@get:JvmName("qb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) val Q.B get() = "hidden"
fun main() { println(c) }
// CASE: of a library
// FILE: lib/Lib.kt
package lib
open class Parent
class R : Parent()
@get:JvmName("pb") val Parent.B: String get() = "visible"
@get:JvmName("rb") @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: String get() = "hidden"
// FILE: Main.kt
import lib.*
fun main() { val r = R(); println(r.B); with(r) { println(B) } }
// CASE: assignments without another property
class R
@get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "hidden"; set(v) { println("R $v") }
fun main() { val r = R(); r.B = "1"; with(r) { B = "2" }; (r).B = "3" }
// CASE: that overrides, in an enum with an entry of the name
class R
open class M { open val R.B: String get() = "parent" }
class S : M() { @get:Deprecated("", level = DeprecationLevel.HIDDEN) override val R.B: String get() = "hidden" }
enum class E { B; fun f() = with(S()) { with(R()) { B } } }
fun main() { println(E.B.f()) }
// CASE: that overrides, before one at top level
class R
open class M { open val R.B: String get() = "parent" }
class S : M() { @get:Deprecated("", level = DeprecationLevel.HIDDEN) override val R.B: String get() = "hidden" }
class T : M() { @Deprecated("", level = DeprecationLevel.HIDDEN) override val R.B: String get() = "hidden" }
interface I { val R.B: String }
class U : I { override val R.B: String @Deprecated("", level = DeprecationLevel.HIDDEN) get() = "hidden"; fun f(r: R) = r.B + with(r) { B } }
val R.B: String get() = "visible"
fun main() { val r = R(); with(S()) { println(r.B); with(r) { println(B) } }; with(T()) { println(r.B); with(r) { println(B) } }; println(U().f(r)) }
// CASE: that is overridden
class R
open class M { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open val R.B: String get() = "hidden" }
class S : M() { override val R.B: String get() = "own" }
val R.B: String get() = "visible"
fun main() { val r = R(); with(S()) { println(r.B); with(r) { println(B) } } }
// CASE: of one of two supertypes
class R
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: Any }
interface J { val R.B: String }
interface N { @Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: Any }
abstract class K : I, J
abstract class L : J, I
abstract class M : N, J
class S : K() { override val R.B: String get() = "S" }
class T : L() { override val R.B: String get() = "T" }
class U : M() { override val R.B: String get() = "U" }
val R.B: String get() = "visible"
fun main() {
    val (k: K, l: L, m: M) = Triple(S(), T(), U()); val r = R()
    with(k) { println(r.B); with(r) { println(B) } }; with(l) { println(r.B) }; with(m) { println(r.B) }
}
// CASE: beside an inherited one with another context or receiver
class R; class Q<T>
open class Base<T> {
    context(x: T) val R.B: String get() = "base"
    context(x: T) val R.D: String get() = "base"
    open val Q<T>.C: String get() = "base"
    @get:JvmName("ge") val <U> Q<U>.E: String get() = "base"
}
class S : Base<String>() {
    context(x: Int) @Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: String get() = "hidden"
    context(x: Int) @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.D: String get() = "hidden"
    @get:JvmName("sc") @get:Deprecated("", level = DeprecationLevel.HIDDEN) val Q<Int>.C: String get() = "hidden"
}
val R.B: String get() = "top"
val R.D: String get() = "top"
val <T> Q<T>.C: String get() = "top"
fun main() { context("abc") { with(S()) { with(R()) { println(B + D) }; println(Q<String>().C); println(Q<Int>().C); println(Q<Int>().E) } } }
// CASE: of a type parameter beside one of its argument
open class Parent { val String.B get() = "member" }
class S<T> : Parent() { @Deprecated("", level = DeprecationLevel.HIDDEN) val T.B get() = "hidden" }
class U<T> { @get:JvmName("tb") @Deprecated("", level = DeprecationLevel.HIDDEN) val T.B get() = "hidden"; val String.B get() = "own" }
open class Base<T> { context(x: String) val Int.B get() = "context" }
class V<T> : Base<T>() { context(x: T) @Deprecated("", level = DeprecationLevel.HIDDEN) val Int.B get() = "hidden" }
val String.B get() = "top"
val Int.B get() = "top"
fun main() {
    with(S<String>()) { println("".B); with("") { println(B) } }; with(U<String>()) { println("".B); with("") { println(B) } }
    context("x") { with(V<String>()) { println(1.B); with(1) { println(B) } } }
}
// CASE: beside a private one of the superclass
class R
open class Base { private val R.B: String get() = "private"; fun f(s: S) = with(s) { R().B } }
class S : Base() { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: String get() = "hidden" }
val R.B: String get() = "top"
fun main() { println(Base().f(S())); println(with(S()) { R().B }) }
// CASE: that overrides, in a generic class
class R; class Q<T>
open class Base<T> { context(x: T) open val R.B: String get() = "base"; open val Q<T>.C: String get() = "base"; open val <U : Any> Q<U>.D: String get() = "base" }
open class Mid : Base<String>() {
    context(x: String) @get:Deprecated("", level = DeprecationLevel.HIDDEN) override val R.B: String get() = "hidden"
    @get:Deprecated("", level = DeprecationLevel.HIDDEN) override val Q<String>.C: String get() = "hidden"
    @get:Deprecated("", level = DeprecationLevel.HIDDEN) override val <V : Any> Q<V>.D: String get() = "hidden"
}
class S : Mid()
val R.B: String get() = "top"
val <T> Q<T>.C: String get() = "top"
val <T> Q<T>.D: String get() = "top"
fun main() { context("abc") { with(S()) { with(R()) { println(B) }; println(Q<String>().C + Q<String>().D) } } }
// CASE: with a hidden property, by its target
open class Parent; class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @property:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "hidden"; set(v) { println("R $v") }
@property:Deprecated("", level = DeprecationLevel.HIDDEN) val R.C: String get() = "hidden"
enum class E { B, C; fun f() = with(R()) { C } }
fun main() { val r = R(); println(r.B); r.B = "1"; with(r) { B = "2"; println(B) }; println(E.B.f()) }
// CASE: by an annotation class of that name
// FILE: a/A.kt
package a
@Target(AnnotationTarget.PROPERTY_GETTER) annotation class Deprecated(val level: L)
enum class L { HIDDEN }
open class P
class R : P()
// FILE: b/B.kt
package b
import a.*
import a.Deprecated
@get:JvmName("pb") val P.B: String get() = "parent"
@get:JvmName("rb") @get:Deprecated(level = L.HIDDEN) val R.B: String get() = "R"
@get:JvmName("pc") val P.C: String get() = "parent"
@get:JvmName("rc") @get:kotlin.Deprecated("", level = DeprecationLevel.HIDDEN) val R.C: String get() = "hidden"
// FILE: Main.kt
import a.R
import b.*
enum class E { B; fun f() = with(R()) { B + C } }
fun main() { println(with(R()) { B + C }); println(R().C); println(E.B.f()) }
