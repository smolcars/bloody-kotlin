// CASE: hidden setter in the second supertype
open class Q; class R : Q()
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int }
interface J { var R.B: Int }
interface L { var R.B: Int }
abstract class M : J, I { fun f(r: R) {
 r.B = 3
 with(r) { B = 4 }
 println(r.B)
 with(r) { println(B) }
 } }
class N : M() { override var R.B: Int get() = 1; set(v) { println("N $v") }
  }
var R.B: Int get() = 2; set(v) { println("top $v") }
fun main() { N().f(R()) }
// CASE: hidden getter in the second supertype
open class Q; class R : Q()
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int }
interface J { var R.B: Int }
interface L { var R.B: Int }
abstract class M : J, I { fun f(r: R) {
 r.B = 3
 with(r) { B = 4 }
 println(r.B)
 with(r) { println(B) }
 } }
class N : M() { override var R.B: Int get() = 1; set(v) { println("N $v") }
  }
var R.B: Int get() = 2; set(v) { println("top $v") }
fun main() { N().f(R()) }
// CASE: read hidden Any, String
class R
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: Any }
interface J { val R.B: String }
abstract class M : I, J { fun f(r: R) { println(r.B); with(r) { println(B) } } }
class N : M() { override val R.B: String get() = "n" }
val R.B: String get() = "top"
fun main() { N().f(R()) }
// CASE: read String, hidden Any
class R
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: Any }
interface J { val R.B: String }
abstract class M : J, I { fun f(r: R) { println(r.B); with(r) { println(B) } } }
class N : M() { override val R.B: String get() = "n" }
val R.B: String get() = "top"
fun main() { N().f(R()) }
// CASE: read visible, hidden
class R
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: String }
interface J { val R.B: String }
abstract class M : J, I { fun f(r: R) { println(r.B); with(r) { println(B) } } }
class N : M() { override val R.B: String get() = "n" }
val R.B: String get() = "top"
fun main() { N().f(R()) }
// CASE: read hidden val, var
class R
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: String }
interface J { var R.B: String }
abstract class M : I, J { fun f(r: R) { println(r.B); with(r) { println(B) } } }
class N : M() { override var R.B: String get() = "n"; set(v) {} }
val R.B: String get() = "top"
fun main() { N().f(R()) }
// CASE: set visible, hidden above
class R
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int }
interface J { var R.B: Int }
interface L : I
abstract class M : J, L { fun f(r: R) { r.B = 3 } }
class N : M() { override var R.B: Int get() = 1; set(v) { println("N $v") } }
var R.B: Int get() = 2; set(v) { println("top $v") }
fun main() { N().f(R()) }
// CASE: set overridden, hidden
class R
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int }
interface J { var R.B: Int }
interface L : I { override var R.B: Int }
abstract class M : L, I { fun f(r: R) { r.B = 3 } }
class N : M() { override var R.B: Int get() = 1; set(v) { println("N $v") } }
var R.B: Int get() = 2; set(v) { println("top $v") }
fun main() { N().f(R()) }
// CASE: set both above reversed
class R
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int }
interface J { var R.B: Int }
interface L : J, I
abstract class M : L { fun f(r: R) { r.B = 3 } }
class N : M() { override var R.B: Int get() = 1; set(v) { println("N $v") } }
var R.B: Int get() = 2; set(v) { println("top $v") }
fun main() { N().f(R()) }
// CASE: set overrides both
class R
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int }
interface J { var R.B: Int }
interface L : I, J { override var R.B: Int }
abstract class M : L { fun f(r: R) { r.B = 3 } }
class N : M() { override var R.B: Int get() = 1; set(v) { println("N $v") } }
var R.B: Int get() = 2; set(v) { println("top $v") }
fun main() { N().f(R()) }
// CASE: set superclass
class R
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Int }
interface J { var R.B: Int }
abstract class K0 : J
interface L : I
abstract class M : K0(), L { fun f(r: R) { r.B = 3 } }
class N : M() { override var R.B: Int get() = 1; set(v) { println("N $v") } }
var R.B: Int get() = 2; set(v) { println("top $v") }
fun main() { N().f(R()) }
// CASE: own of type argument, other
open class Base<T> { val String.p: String get() = "base" }
class C<T> : Base<T>() { val T.p: String get() = "own" }
fun main() { with(C<Int>()) { println("a".p); println(1.p) } }
// CASE: private in superclass
class R
open class A { private val R.p: String get() = "A"; fun a(b: B, r: R) { with(b) { println(r.p) } } }
class B : A() { fun f(r: R) { println(r.p) } }
val R.p: String get() = "top"
fun main() { B().f(R()); A().a(B(), R()) }
// CASE: diamond default
class R
interface W { val R.p: String get() = "W" }
interface N : W { override val R.p: String get() = "N" }
class C : W, N { fun f(r: R) { println(r.p) } }
interface K : W
class D : K, N { fun f(r: R) { println(r.p) } }
fun main() { C().f(R()); D().f(R()) }
// CASE: casts chosen by type
class R
interface I { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val R.B: Any }
interface J { val R.B: String }
fun g(t: Any, r: R) { if (t is I && t is J) with(t) { println(r.B) }; if (t is J && t is I) with(t) { println(r.B) } }
class N : I, J { override val R.B: String get() = "n" }
fun main() { g(N(), R()) }
// CASE: a private one of another bound
class R
open class I { private var R.p: Int get() = 1; set(v) { println("I") } }
open class H { @set:Deprecated("", level = DeprecationLevel.HIDDEN) private var R.p: Int get() = 1; set(v) { println("H") } }
interface J { var R.p: Int get() = 2; set(v) { println("J") } }
class M : I(), J
class N : H(), J
var R.p: Int get() = 3; set(v) { println("top") }
fun <T> T.f() where T : I, T : J { R().p = 5; println(R().p) }
fun <T> T.g() where T : H, T : J { R().p = 5; println(R().p) }
fun main() { M().f(); N().g() }
// CASE: other context parameters by type arguments
class R
class A
class B
interface I<T> { context(t: T) val R.p: Any get() = "I" }
interface J { context(b: B) val R.p: String get() = "J" }
class M : I<A>, J
val R.p get() = "top"
fun main() { with(M()) { with(A()) { println(R().p) } } }
// CASE: visibilities in a library
// FILE: lib/L.kt
package lib
class R
open class I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) protected open var R.p: String get() = "I"; set(v) {} }
open class P { @set:Deprecated("", level = DeprecationLevel.HIDDEN) internal open var R.p: String get() = "I"; set(v) {} }
interface J { var R.p: String }
class M : I(), J { public override var R.p: String get() = "m"; set(v) { println("M") } }
class O : P(), J { public override var R.p: String get() = "m"; set(v) { println("O") } }
// FILE: Main.kt
import lib.*
var R.p: Any get() = "top"; set(v) { println("top") }
fun <T> T.f() where T : I, T : J { R().p = "1"; println(R().p) }
fun <T> T.g() where T : J, T : I { R().p = "1"; println(R().p) }
fun <T> T.h() where T : P, T : J { R().p = "1"; println(R().p) }
fun main() { M().f(); M().g(); O().h() }
// CASE: bounds protected var var T : I, T : J
class R
open class I { protected open var R.p: String get() = "I"; set(v) {} }
interface J { var R.p: String }
class M : I(), J { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun <T> T.f() where T : I, T : J { R().p = "1"; println(R().p) }
fun main() { M().f() }
// CASE: bounds protected val var T : I, T : J
class R
open class I { protected open val R.p: String get() = "I" }
interface J { var R.p: String }
class M : I(), J { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun <T> T.f() where T : I, T : J { R().p = "1"; println(R().p) }
fun main() { M().f() }
// CASE: bounds protected var var T : J, T : I
class R
open class I { protected open var R.p: String get() = "I"; set(v) {} }
interface J { var R.p: String }
class M : I(), J { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun <T> T.f() where T : J, T : I { R().p = "1"; println(R().p) }
fun main() { M().f() }
// CASE: bounds protected val var T : J, T : I
class R
open class I { protected open val R.p: String get() = "I" }
interface J { var R.p: String }
class M : I(), J { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun <T> T.f() where T : J, T : I { R().p = "1"; println(R().p) }
fun main() { M().f() }
// CASE: bounds internal var var T : I, T : J
class R
open class I { internal open var R.p: String get() = "I"; set(v) {} }
interface J { var R.p: String }
class M : I(), J { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun <T> T.f() where T : I, T : J { R().p = "1"; println(R().p) }
fun main() { M().f() }
// CASE: bounds internal var val T : I, T : J
class R
open class I { internal open var R.p: String get() = "I"; set(v) {} }
interface J { val R.p: String }
class M : I(), J { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun <T> T.f() where T : I, T : J { R().p = "1"; println(R().p) }
fun main() { M().f() }
// CASE: bounds internal var var T : J, T : I
class R
open class I { internal open var R.p: String get() = "I"; set(v) {} }
interface J { var R.p: String }
class M : I(), J { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun <T> T.f() where T : J, T : I { R().p = "1"; println(R().p) }
fun main() { M().f() }
// CASE: bounds internal val var T : J, T : I
class R
open class I { internal open val R.p: String get() = "I" }
interface J { var R.p: String }
class M : I(), J { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun <T> T.f() where T : J, T : I { R().p = "1"; println(R().p) }
fun main() { M().f() }
// CASE: bounds hidden protected var var T : I, T : J
class R
open class I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) protected open var R.p: String get() = "I"; set(v) {} }
interface J { var R.p: String }
class M : I(), J { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun <T> T.f() where T : I, T : J { R().p = "1"; println(R().p) }
fun main() { M().f() }
// CASE: bounds hidden protected var var T : J, T : I
class R
open class I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) protected open var R.p: String get() = "I"; set(v) {} }
interface J { var R.p: String }
class M : I(), J { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun <T> T.f() where T : J, T : I { R().p = "1"; println(R().p) }
fun main() { M().f() }
// CASE: bounds hidden internal var var T : J, T : I
class R
open class I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) internal open var R.p: String get() = "I"; set(v) {} }
interface J { var R.p: String }
class M : I(), J { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun <T> T.f() where T : J, T : I { R().p = "1"; println(R().p) }
fun main() { M().f() }
// CASE: abstract protected var val I(), J
class R
abstract class I { protected abstract var R.p: String }
interface J { val R.p: String }
abstract class M : I(), J
class N : M() { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun g(m: M) { with(m) { R().p = "1"; println(R().p) } }
fun main() { g(N()) }
// CASE: abstract protected var val J, I()
class R
abstract class I { protected abstract var R.p: String }
interface J { val R.p: String }
abstract class M : J, I()
class N : M() { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun g(m: M) { with(m) { R().p = "1"; println(R().p) } }
fun main() { g(N()) }
// CASE: abstract internal var var I(), J
class R
abstract class I { internal abstract var R.p: String }
interface J { var R.p: String }
abstract class M : I(), J
class N : M() { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun g(m: M) { with(m) { R().p = "1"; println(R().p) } }
fun main() { g(N()) }
// CASE: abstract internal var val I(), J
class R
abstract class I { internal abstract var R.p: String }
interface J { val R.p: String }
abstract class M : I(), J
class N : M() { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun g(m: M) { with(m) { R().p = "1"; println(R().p) } }
fun main() { g(N()) }
// CASE: abstract internal var var J, I()
class R
abstract class I { internal abstract var R.p: String }
interface J { var R.p: String }
abstract class M : J, I()
class N : M() { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun g(m: M) { with(m) { R().p = "1"; println(R().p) } }
fun main() { g(N()) }
// CASE: abstract hidden protected var val I(), J
class R
abstract class I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) protected abstract var R.p: String }
interface J { val R.p: String }
abstract class M : I(), J
class N : M() { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun g(m: M) { with(m) { R().p = "1"; println(R().p) } }
fun main() { g(N()) }
// CASE: abstract hidden protected var val J, I()
class R
abstract class I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) protected abstract var R.p: String }
interface J { val R.p: String }
abstract class M : J, I()
class N : M() { public override var R.p: String get() = "m"; set(v) { println("M") } }
var R.p: Any get() = "top"; set(v) { println("top") }
fun g(m: M) { with(m) { R().p = "1"; println(R().p) } }
fun main() { g(N()) }
// CASE: of a type argument, hidden specific C write alone
open class A<T> {
  open var T.p: Int get() = 1; set(v) { println("generic") }
  @set:Deprecated("", level = DeprecationLevel.HIDDEN) open var String.p: Int get() = 2; set(v) { println("specific") }
}
open class D<T> { @set:Deprecated("", level = DeprecationLevel.HIDDEN) open var String.p: Int get() = 2; set(v) { println("base") } }
open class C<T> : D<T>() { open var T.p: Int get() = 1; set(v) { println("own") } }
interface E
interface J { var String.p: Int }
var String.p: Int get() = 0; set(v) { println("top") }
class B : C<String>() { fun f() { "".p = 1 } }
fun main() { B().f() }
// CASE: of a type argument, hidden specific C write beside empty
open class A<T> {
  open var T.p: Int get() = 1; set(v) { println("generic") }
  @set:Deprecated("", level = DeprecationLevel.HIDDEN) open var String.p: Int get() = 2; set(v) { println("specific") }
}
open class D<T> { @set:Deprecated("", level = DeprecationLevel.HIDDEN) open var String.p: Int get() = 2; set(v) { println("base") } }
open class C<T> : D<T>() { open var T.p: Int get() = 1; set(v) { println("own") } }
interface E
interface J { var String.p: Int }
var String.p: Int get() = 0; set(v) { println("top") }
class B : C<String>(), E { fun f() { "".p = 1 } }
fun main() { B().f() }
// CASE: of a type argument, hidden specific C write bound with empty
open class A<T> {
  open var T.p: Int get() = 1; set(v) { println("generic") }
  @set:Deprecated("", level = DeprecationLevel.HIDDEN) open var String.p: Int get() = 2; set(v) { println("specific") }
}
open class D<T> { @set:Deprecated("", level = DeprecationLevel.HIDDEN) open var String.p: Int get() = 2; set(v) { println("base") } }
open class C<T> : D<T>() { open var T.p: Int get() = 1; set(v) { println("own") } }
interface E
interface J { var String.p: Int }
var String.p: Int get() = 0; set(v) { println("top") }
class B : C<String>(), E
fun <X> X.f() where X : C<String>, X : E { "".p = 1 }
fun main() { B().f() }
// CASE: nullable own, private
open class A { private var String.p: Int get() = 1; set(v) { println("A") }
 fun A?.f() { if (this is B) { "".p = 1; println("".p) } }
 fun A.g() { if (this is B) { "".p = 1; println("".p) } } }
class B : A()
var String.p: Int get() = 3; set(v) { println("top") }
fun main() { with(B()) { B().f(); B().g() } }
// CASE: nullable own, private, from outside
open class A { private var String.p: Int get() = 1; set(v) { println("A") }
 companion object { fun A?.f() { if (this is B) { "".p = 1; println("".p) } }
 fun A.g() { if (this is B) { "".p = 1; println("".p) } }
 fun A?.h() { if (this != null) { "".p = 1; println("".p) } }
 fun t(b: B) { b.f(); b.g(); b.h() } } }
class B : A()
var String.p: Int get() = 3; set(v) { println("top") }
fun main() { A.t(B()) }
// CASE: a private one of a superclass beside a smart cast
open class I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) private var String.p: Int get() = 1; set(v) {} }
open class K : I() { var String.p: Int get() = 2; set(v) { println("K") } }
interface J
class M : K(), J
fun f(t: Any) { if (t is K && t is J) with(t) { "".p = 5 } }
fun main() { f(M()) }
// CASE: a more specific one beside two of a type argument
open class A<T> {
    @set:Deprecated("", level = DeprecationLevel.HIDDEN) var T.p: Int get() = 0; set(v) { println("generic") }
    var CharSequence.p: Int get() = 0; set(v) { println("sequence") }
    var String.p: Int get() = 0; set(v) { println("string") }
}
interface J { fun p() {} }
class B : A<CharSequence>(), J { fun f() { "".p = 1 } }
fun main() { B().f() }
// CASE: overrides one of two of a type argument
interface A<T> {
    @set:Deprecated("", level = DeprecationLevel.HIDDEN) var T.p: Int
    var String.p: Int
}
interface J { fun p() {} }
interface B : A<String>, J
class C : B {
    override var String.p: Int get() = 0; set(v) { println("own") }
    fun f() { "".p = 1; with("") { p = 2 } }
}
fun main() { C().f() }
// CASE: two of a type argument for another receiver
class Box<T>
open class A<T> {
    @set:Deprecated("", level = DeprecationLevel.HIDDEN) var T.p: Int get() = 0; set(v) { println("generic") }
    var Box<String>.p: Int get() = 0; set(v) { println("specific") }
}
interface J { fun p() {} }
var Box<Int>.p: Int get() = 0; set(v) { println("top") }
class B : A<Box<String>>(), J { fun f() { Box<Int>().p = 1 } }
fun main() { B().f() }
