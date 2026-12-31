// CASE: gives way
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { val r = R(); val n: R? = r; with(r) { B = "1"; this.B = "2" }; r.B = "3"; n?.B = "4"; println(r.B); println(with(r) { B }); r.let { it.B = it.B }; run { r }.B = "5" }
// CASE: with the annotation at the setter
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") var R.B: String get() = "R"
    @Deprecated("", level = DeprecationLevel.HIDDEN) set(v) { println("R $v") }
fun main() { val r = R(); with(r) { B = "1" }; r.B = "3"; println(r.B) }
// CASE: in the class and in an extension
open class Parent
class R : Parent() { fun f() { B = "1"; this.B = "2"; println(B) } }
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun R.e() { B = "3"; this.B = "4" }
fun main() { R().f(); R().e() }
// CASE: a value that reads it
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { val r = R(); r.B = r.B + "x"; with(r) { B = B + "y" } }
// CASE: with a hidden getter too
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) @get:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { val r = R(); println(r.B); r.B = "1"; with(r) { B = "2"; println(B); B += "3" }; r.B += "4" }
// CASE: in the receiver of an assignment
open class Parent
class R : Parent() { var next: R? = null }
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { val r = R(); run { r.B = "1"; println(r.B); r }.B = run { r.B = "in"; r.B }; with(r) { run { B = "5"; println(B); r }.B = B } }
// CASE: after safe calls
open class Parent
class R : Parent() { val n: R? = null; val m: R? get() = R() }
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { val r: R? = R(); r?.m?.B = "1"; r?.n?.B = "2"; r!!.m!!.B = r.B }
// CASE: of another type
open class Parent; class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: (Int) -> String get() = { "p$it" }; set(v) { println(v(1)) }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: (String) -> String get() = { "r$it" }; set(v) { println(v("s")) }
fun main() { val r = R(); r.B = { "x" + (it + 1) }; with(r) { B = { "y" + (it + 2) }; println(B("q")) } }
// CASE: an element of it
class R
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: Array<Int> get() = arrayOf(1); set(v) { println("R $v") }
fun main() { val r = R(); r.B[0] = 2; r.B[0] += 2; with(r) { B[0]++; println(B[0]) } }
// CASE: of nested receivers
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
class Q
var Q.B: String get() = "Q"; set(v) { println("Q $v") }
fun main() { with(Q()) { with(R()) { B = "1" } }; with(R()) { with(Q()) { B = "2" } } }
// CASE: in an enum with an entry of the name
open class Parent; class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
enum class E { A, B; fun f(r: R) { with(r) { B = "1"; println(B) }; r.B = "2" } }
fun main() { E.A.f(R()) }
// CASE: of a generic class
class R<T>(val t: T)
@get:JvmName("pf") @set:JvmName("spf") var <T> R<T>.p: String get() = "g"; set(v) { println("generic $v") }
@get:JvmName("rf") @set:JvmName("srf") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R<Int>.p: String get() = "int"; set(v) { println("int $v") }
fun main() { val r = R(1); r.p = "1"; with(r) { p = "2"; println(p) } }
// CASE: of bounds
open class Parent; class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun <T : R> g(t: T) { t.B = "3"; with(t) { B = "4" } }
fun main() { g(R()) }
// CASE: with a delegate
import kotlin.reflect.KProperty
class D(val n: String) { operator fun getValue(r: Any?, p: KProperty<*>) = n; operator fun setValue(r: Any?, p: KProperty<*>, v: String) { println(n + v) } }
open class Parent; class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String by D("parent")
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String by D("r")
fun main() { val r = R(); r.B = "1"; with(r) { B = "2"; println(B) } }
// CASE: inline
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@set:JvmName("srb") @get:JvmName("rb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) inline var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { R().B = "1"; with(R()) { B = "2" } }
// CASE: private
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; private set(v) { println("R $v") }
fun main() { R().B = "1"; with(R()) { B = "2" } }
// CASE: references
open class Parent; class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { println(R::B.get(R())); println(R()::B.get()) }
// CASE: references that set it
open class Parent; class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { R::B.set(R(), "1"); R()::B.set("2") }
// CASE: bound references
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { val r = R(); val p = r::B; p.set("1"); p.setValue(r, p, "2"); with(r) { val q = ::B; q.set("3"); println(q.get()) }; val u: kotlin.reflect.KMutableProperty1<R, String> = R::B; u.set(r, "4") }
operator fun <T> kotlin.reflect.KMutableProperty0<T>.setValue(a: Any?, b: kotlin.reflect.KProperty<*>, v: T) { set(v) }
// CASE: a delegate that is a reference
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
var x by R()::B
fun main() { x = "1"; println(x) }
// CASE: with a warning
open class Parent; class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.WARNING) var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { val r = R(); r.B = "1"; with(r) { B = "2" } }
// CASE: with another annotation of the name
annotation class Deprecated(val s: String, val level: DeprecationLevel)
open class Parent; class R : Parent()
@set:JvmName("spb") @get:JvmName("pb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@set:JvmName("srb") @get:JvmName("rb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun main() { val r = R(); with(r) { B = "2" } }
// CASE: of a library
// FILE: lib/Lib.kt
package lib
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
// FILE: Main.kt
import lib.*
fun main() { val r: R? = R(); r?.B = "0"; r!!.B = "1"; println(r.B); with(r) { B = "2"; println(B); this.B = "3" } }
// CASE: inline in a library
// FILE: lib/Lib.kt
package lib
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) inline var R.B: String get() = "R"; set(v) { println("R $v") }
// FILE: Main.kt
import lib.*
fun main() { val r = R(); r.B = "1"; with(r) { B = "2"; println(B) }; R::B.set(r, "3") }
// CASE: internal in a library
// FILE: lib/Lib.kt
package lib
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; internal set(v) { println("R $v") }
// FILE: Main.kt
import lib.*
fun main() { val r = R(); r.B = "1"; with(r) { B = "2"; println(B) } }
// CASE: private in a library
// FILE: lib/Lib.kt
package lib
open class Parent
class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; private set(v) { println("R $v") }
// FILE: Main.kt
import lib.*
fun main() { val r = R(); r.B = "1"; with(r) { B = "2"; println(B) } }
// CASE: after null checks
interface I { @set:Deprecated("", level = DeprecationLevel.HIDDEN) var String.p: Int }
interface J { var String.p: Int }
abstract class JI : J, I
class M : JI() { override var String.p: Int get() = 0; set(v) { println("member $v") } }
open class Parent; class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun f(m: JI, r: R?, s: String?) {
    if (r != null) { r.B = "1"; with(r) { B = "2" } }
    if (s == null) return
    with(m) { s.p = 3 }
    R().B = "4"
    var t: R? = null
    t = R()
    R().B = "5"
}
fun main() { f(M(), R(), "s") }
// CASE: after a comparison of values of one type
open class Parent; class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun f(a: R, b: R) { if (a === b) { a.B = "1"; with(b) { B = "2" } } else a.B = "3" }
fun main() { val r = R(); f(r, r); f(r, R()) }
// CASE: beside a function with a smart cast
open class Parent; class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun g(a: Any) { if (a is String) println(a.length) }
fun f(r: R) { r.B = "1"; with(r) { B = "2" } }
fun main() { g("s"); f(R()) }
// CASE: before a smart cast
open class Parent; class R : Parent()
@get:JvmName("pb") @set:JvmName("spb") var Parent.B: String get() = "visible"; set(v) { println("parent $v") }
@get:JvmName("rb") @set:JvmName("srb") @set:Deprecated("", level = DeprecationLevel.HIDDEN) var R.B: String get() = "R"; set(v) { println("R $v") }
fun f(r: R, a: Any) { r.B = "1"; if (a is String) println(a.length) }
fun main() { f(R(), "s") }
