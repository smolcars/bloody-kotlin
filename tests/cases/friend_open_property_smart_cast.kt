// LIBRARY: friend
// A friend's open property is stable where the receiver's class is final.
import lib.*
fun n(i: Int) = println(i)
class Mine : Op() { fun g() { if (this.w != null) n(this.w); if (this.p != null) n(this.p) } }
fun mine(x: Mine) { if (x.w != null) n(x.w) }
fun sub(x: Sub) { if (x.o != null) n(x.o); if (x.v != null) n(x.v); if (x.w != null) n(x.w) }
fun same(x: Same) { if (x.w != null) n(x.w); if (x.i != null) n(x.i) }
fun type(x: Same) { if (x.g is String) println(x.g.length); if (x.g !is String) return; val s: String = x.g; println(s) }
fun types(x: Final) { if (x.any is String) println(x.any.length); if (x.any is Int) n(x.any + 1); if (x.any is Size) println(x.any.n); if (x.any is List<*>) println(x.any.size) }
fun box(x: Holder<Any>) { if (x.t is Int) n(x.t + 1); if (x.t is Size) println(x.t.n) }
fun narrower(x: Fin) { if (x.g != null) println(x.g.length) }
fun data(x: D) { if (x.o != null) n(x.o); x.c!!; n(x.c); with(x) { if (v != null) n(v) } }
fun entry(x: E) { if (x.o != null) n(x.o) }
fun obj() { if (Ob.o != null) n(Ob.o) }
fun sealed(x: Se) { if (x is Se.A && x.a != null) n(x.a); if (x is Se.C && x.a != null) n(x.a) }
fun <T : D> bound(x: T) { if (x.o != null) n(x.o) }
fun D.receiver() { if (o != null) n(o) }
fun safe(x: D?) { if (x?.o != null) n(x.o) }
fun generic(x: Gen<Int>) { if (x.t != null) n(x.t) }
fun cast(x: I) { if (x is D && x.o != null) n(x.o) }
fun main() {
    Mine().g(); mine(Mine()); sub(Sub()); same(Same()); type(Same()); narrower(Fin()); val d = D(1, 2, 3); data(d); entry(E.X); obj()
    sealed(Se.A(1)); sealed(Se.C(2)); bound(d); d.receiver(); safe(d); generic(Gen(7)); cast(d)
    types(Final("abc")); types(Final(1)); types(Final(Size(2))); types(Final(listOf(1))); box(Holder(1)); box(Holder(Size(3)))
}
// FILE: lib/Lib.kt
package lib
interface I { val o: Int?; val c: Int? get() = 1; val v: Int? }
open class Op : I {
    override val o: Int? = 1; override val v: Int? = 1; open val w: Int? = 2; override val c: Int? = 1; val z: Int? = 1
    open val g: Any? = "s"; internal open val i: Int? = 3; open val d: Int? get() = 1; open var m: Int? = 1; protected open val p: Int? = 4
}
class Fin : Op() { override val g: String? = "f"; override val c: Int? get() = 2; val by: Int? by lazy { 1 } }
class Sub : Op() { override val o: Int? = 5; override val w: Int? = 3 }
class Same : Op()
data class D(override val o: Int?, override val c: Int? = 1, override val v: Int?) : I
enum class E : I { X, Y; override val o: Int? = 1; override val v: Int? = 1 }
object Ob : I { override val o: Int? = 1; override val v: Int? = 2 }
sealed class Se { abstract val a: Int?; class A(override val a: Int?) : Se(); open class B(override val a: Int?) : Se(); class C(a: Int?) : B(a) }
class Gen<T>(override val t: T?) : Open<T>(t)
open class Open<T>(open val t: T?)
class Final(val any: Any)
class Holder<T>(val t: T)
@JvmInline value class Size(val n: Int)
