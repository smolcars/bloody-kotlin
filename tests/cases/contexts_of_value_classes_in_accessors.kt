// A context parameter of a type parameter arrives boxed in the accessors that override those of the supertype, also where their names are the same.
// FILE: lib/Lib.kt
package l
@JvmInline value class V(val v: Any?)
@JvmInline value class S(val v: String)
interface B<T> { context(t: T) var p: String; context(t: T) val T.x: T; context(t: T, u: T) val q: String; context(t: T) fun f(): String; context(n: Int, t: T) var r: T }
abstract class A<T> { context(t: T) open var p: String get() = "A$t"; set(x) { println("set$t$x") } }
open class LV : B<V> { var s = ""
  context(t: V) override var p: String get() = "g${t.v}$s"; set(x) { s = x + t.v }
  context(t: V) override val V.x: V get() = if (t.v == null) this else t
  context(t: V, u: V) override val q: String get() = "${t.v}${u.v}"
  context(t: V) override fun f() = "f${t.v}"
  var h = V("h"); context(n: Int, t: V) override var r: V get() = if (n == 1) t else h; set(x) { h = if (n == 1) t else x } }
open class LR : B<Result<String>> { var s = ""
  context(t: Result<String>) override var p: String get() = "g${t.getOrNull()}$s"; set(x) { s = x + t.getOrNull() }
  context(t: Result<String>) override val Result<String>.x: Result<String> get() = this
  context(t: Result<String>, u: Result<String>) override val q: String get() = "${t.getOrNull()}"
  context(t: Result<String>) override fun f() = "f"
  context(n: Int, t: Result<String>) override var r: Result<String> get() = t; set(x) {} }
interface Val<T> { context(t: T) val p: String }
interface Var : Val<Result<String>> { context(t: Result<String>) override var p: String }
// FILE: Main.kt
import l.*
class CR : B<Result<String>> { var s = ""
  context(t: Result<String>) override var p: String get() = "g${t.getOrNull()}$s"; set(x) { s = x + t.getOrNull() }
  context(t: Result<String>) override val Result<String>.x: Result<String> get() = if (t.isSuccess) this else t
  context(t: Result<String>, u: Result<String>) override val q: String get() = "${t.getOrNull()}${u.getOrNull()}"
  context(t: Result<String>) override fun f() = "f${t.getOrNull()}"
  var h: Result<String> = Result.success("h"); context(n: Int, t: Result<String>) override var r: Result<String> get() = if (n == 1) t else h; set(x) { h = if (n == 1) t else x } }
class CV : B<V> { var s = ""
  context(t: V) override var p: String get() = "g${t.v}$s"; set(x) { s = x + t.v }
  context(t: V) override val V.x: V get() = if (t.v == null) this else t
  context(t: V, u: V) override val q: String get() = "${t.v}${u.v}"
  context(t: V) override fun f() = "f${t.v}"
  var h = V("h"); context(n: Int, t: V) override var r: V get() = if (n == 1) t else h; set(x) { h = if (n == 1) t else x } }
class AV : A<V>() { context(t: V) override var p: String get() = super.p + t.v; set(x) { super.p = x + t.v } }
class AR : A<Result<String>>() { context(t: Result<String>) override var p: String get() = super.p + t.getOrNull(); set(x) { super.p = x + t.getOrNull() } }
open class M1 : A<V>() { context(t: V) override var p: String get() = "m" + t.v; set(x) { println(x + t.v) } }
class M2 : M1() { context(t: V) override var p: String get() = "n" + t.v + super.p; set(x) { super.p = "n$x" } }
fun <T> go(b: B<T>, t: T, u: T) { with(b) { context(t) { println(b.p); b.p = "x"; println(b.p); println(f()); println(u.x); println(q); context(7) { println(r); r = u; println(r) }; context(1) { println(r); r = u; println(r) } } } }
fun <T> ga(a: A<T>, t: T) { with(a) { context(t) { println(p); p = "y" } } }
fun main() { go(CS(), S("a"), S("b")); go(LV(), V("a"), V("b")); go(Sub(), V("a"), V("b")); go(By(CV()), V("a"), V("b"))
  val j: P = Joined(); context(V("j")) { println(j.p); j.p = "x"; println(j.p) }
  go(CR(), Result.success("a"), Result.success("b")); go(CV(), V("a"), V("b"))
  ga(AV(), V("k")); ga(AR(), Result.success("r")); ga(M1(), V("1")); ga(M2(), V("2")); ga(object : A<V>() {}, V("o"))
  val c = CR(); context(Result.success("z")) { c.p = "1"; println(c.p) }; val d = CV(); context(V("z")) { d.p = "1"; println(d.p) }; more()
}
class CS : B<S> { var s = ""
  context(t: S) override var p: String get() = "g${t.v}$s"; set(x) { s = x + t.v }
  context(t: S) override val S.x: S get() = t
  context(t: S, u: S) override val q: String get() = "${t.v}${u.v}"
  context(t: S) override fun f() = "f${t.v}"
  var h = S("h"); context(n: Int, t: S) override var r: S get() = if (n == 1) t else h; set(x) { h = if (n == 1) t else x } }
class Sub : LV() { context(t: V) override var p: String get() = "sub${t.v}" + super.p; set(x) { super.p = "sub$x" } }
class By(b: B<V>) : B<V> by b
interface P { context(t: V) var p: String }
open class Has { var s = ""; context(t: V) open var p: String get() = "has${t.v}$s"; set(x) { s = x + t.v } }
class Joined : Has(), P
interface G<T> { context(t: T) val p: Any }
interface H<T> { context(t: T) val p: String }
class GH : G<Result<String>>, H<Result<String>> { context(t: Result<String>) override val p: String get() = t.getOrThrow() }
open class HasG : G<Result<String>> { context(t: Result<String>) override val p: String get() = t.getOrThrow() }
interface W<T, U> { context(t: T) var p: U }
class BoxedValue : W<Int, V> { context(t: Int) override var p: V get() = V("g$t"); set(x) { println("$t${x.v}") } }
class BoxedContext : W<V, String> { context(t: V) override var p: String get() = "g${t.v}"; set(x) { println("${t.v}$x") } }
interface X<T> { var p: T }
interface Y<T> { var p: T }
class XY : X<Result<String>>, Y<Result<String>> { override var p: Result<String> = Result.success("a"); set(x) { println(x.getOrNull()); field = x } }
fun <T, U> gw(w: W<T, U>, t: T, u: U) { context(t) { w.p = u; println(w.p) } }
class SubLR : LR(), H<Result<String>> { context(t: Result<String>) override var p: String get() = "sub" + super.p; set(x) { super.p = "sub$x" } }
class GLR : LR(), G<Result<String>>
interface AbstractP : B<Result<String>> { context(t: Result<String>) override var p: String }
class OfAbstractP : CR0(), AbstractP
abstract class CR0 : B<Result<String>> { context(t: Result<String>) override val Result<String>.x: Result<String> get() = this
  context(t: Result<String>, u: Result<String>) override val q: String get() = ""
  context(t: Result<String>) override fun f() = "f"
  context(n: Int, t: Result<String>) override var r: Result<String> get() = t; set(x) {}
  context(t: Result<String>) override var p: String get() = "p${t.getOrNull()}"; set(x) { println(x + t.getOrNull()) } }
interface DefaultP : W<Result<String>, String> { context(t: Result<String>) override var p: String get() = "d${t.getOrNull()}"; set(x) { println(x + t.getOrNull()) } }
class OfDefaultP : DefaultP
class ByP(b: DefaultP) : DefaultP by b
abstract class AbstractG : G<Result<String>>, H<Result<String>> { context(t: Result<String>) abstract override val p: String }
class OfAbstractG : AbstractG() { context(t: Result<String>) override val p: String get() = "a${t.getOrNull()}" }
interface VarOfVal : H<Result<String>> { context(t: Result<String>) override var p: String }
class OfVarOfVal : VarOfVal { context(t: Result<String>) override var p: String get() = "v${t.getOrNull()}"; set(x) { println(x + t.getOrNull()) } }
class ByVarOfVal(v: VarOfVal) : VarOfVal by v
interface AbstractR : W<Result<String>, Result<String>> { context(t: Result<String>) override var p: Result<String> }
class OfAbstractR : AbstractR { context(t: Result<String>) override var p: Result<String> get() = t; set(x) { println("${t.getOrNull()}${x.getOrNull()}") } }
class ByR(r: AbstractR) : AbstractR by r
fun made() { context(Result.success("r")) { for (r in listOf(OfAbstractR(), ByR(OfAbstractR()))) { r.p = Result.success("5"); println(r.p.getOrNull()); (r as W<Result<String>, Result<String>>).p = Result.success("6") } }
  made2() }
fun made2() { context(Result.success("m")) { val a: AbstractP = OfAbstractP(); a.p = "1"; println(a.p); val d: DefaultP = ByP(OfDefaultP()); d.p = "2"; println(d.p); gw(d, Result.success("w"), "3")
  val g: AbstractG = OfAbstractG(); println(g.p); println((g as G<Result<String>>).p); println((g as H<Result<String>>).p)
  for (v in listOf(OfVarOfVal(), ByVarOfVal(OfVarOfVal()))) { v.p = "4"; println(v.p); println((v as H<Result<String>>).p) } } }
// The overridden accessor takes a box because of what it overrides itself.
interface C1<T> { context(t: T) val p: Any; context(t: T) fun f(): Any }
interface C2 : C1<Result<String>> { context(t: Result<String>) override val p: Any; context(t: Result<String>) override fun f(): Any }
class C3 : C2 { context(t: Result<String>) override val p: String get() = t.getOrThrow(); context(t: Result<String>) override fun f(): String = t.getOrThrow() }
open class C4 { context(t: Result<String>) val p: String get() = "4" + t.getOrThrow(); context(t: Result<String>) fun f(): String = "4" + t.getOrThrow() }
class C5 : C4(), C2
interface D1<T> { context(t: T) val p: Any }
abstract class D2 : D1<V> { context(t: V) abstract override val p: Any }
class D3 : D2() { context(t: V) override val p: String get() = "d${t.v}" }
// One overridden member takes the box and the other the value, so the bridge of one of them boxes it.
interface E1<U> { context(t: Result<String>) var p: U; context(t: Result<String>) fun f(u: U): String }
interface E2<T> { context(t: T) var p: Int; context(t: T) fun f(u: Int): String }
class E3 : E1<Int>, E2<Result<String>> { context(t: Result<String>) override var p: Int get() = t.getOrThrow().length; set(x) { println("${t.getOrNull()}$x") }; context(t: Result<String>) override fun f(u: Int) = "${t.getOrNull()}$u" }
// Only the getter of a `var` takes a box, if it overrides a `val`.
class OfVar : Var { context(t: Result<String>) override var p: String get() = "v${t.getOrNull()}"; set(x) { println(x + t.getOrNull()) } }
fun chain() { context(Result.success("w")) { val v: Var = OfVar(); v.p = "x"; println(v.p); println((v as Val<Result<String>>).p) }
  context(Result.success("e")) { val e = E3(); e.p = 1; println("${e.p}${e.f(1)}"); val a: E1<Int> = e; a.p = 2; println("${a.p}${a.f(2)}"); val b: E2<Result<String>> = e; b.p = 3; println("${b.p}${b.f(3)}") }
  context(Result.success("c")) { for (c in listOf<C2>(C3(), C5())) { println(c.p); println(c.f()); println((c as C1<Result<String>>).p); println((c as C1<Result<String>>).f()) } }
  context(V("v")) { val d: D2 = D3(); println(d.p); println((d as D1<V>).p) } }
fun more() { made(); chain(); context(Result.success("l")) { val l = LR(); l.p = "1"; println(l.p); val s = SubLR(); s.p = "2"; println(s.p); println((GLR() as G<Result<String>>).p) }
  val c = GH(); context(Result.success("hi")) { println((c as G<Result<String>>).p); println((c as H<Result<String>>).p); println(c.p); println((HasG() as G<Result<String>>).p) }
  gw(BoxedValue(), 1, V("v")); gw(BoxedContext(), V("a"), "b"); val x = XY(); (x as X<Result<String>>).p = Result.success("x"); (x as Y<Result<String>>).p = Result.success("y"); println(x.p) }
