// Code in the header of a class calls local functions and creates local classes of the code around it, whose `this` it needs.
interface R { fun go(): Any? }
open class P(val v: Any?)
@JvmInline value class V(val q: Int) {
  fun val1(): Any? { fun h() = q
    return (object : P(object : R { override fun go() = h() }) {}.v as R).go() }
  fun val2(): Any? { fun h() = q
    return (object : P({ h() }) {}.v as () -> Any?)() }
}
open class B(open val z: Int)
class A(val q: Int) {
  fun one(): Any? { fun h() = q
    return (object : P(object : R { override fun go() = h() }) {}.v as R).go() }
  fun ctorDef(): Any? { fun h() = q
    return object : R { override fun go(): Any? {
      class L(val v: R = object : R { override fun go() = h() })
      return L().v.go() } }.go() }
  fun second(): Any? { fun h() = q
    class L(val v: Any?) { constructor() : this(object : R { override fun go() = h() }) }
    return (L().v as R).go() }
  fun deleg(): Any? { fun h() = q
    return object : R by object : R { override fun go() = h() } {}.go() }
  fun local(): Any? { fun h() = q
    class L : P(object : R { override fun go() = h() })
    return (L().v as R).go() }
  fun lam(): Any? { fun h() = q
    return (object : P({ h() }) {}.v as () -> Any?)() }
  fun lamDef(): Any? { fun h() = q
    class L(val v: () -> Any? = { h() })
    return L().v() }
  fun ref(): Any? { fun h() = q
    return (object : P(::h) {}.v as () -> Any?)() }
  fun direct(): Any? { fun h() = q
    return object : P(h()) {}.v }
  fun deep(): Any? { fun h() = q
    return (object : P(object : P(object : R { override fun go() = h() }) {}) {}.v as P).let { (it.v as R).go() } }
  fun deepLam(): Any? { fun h() = q
    return ((object : P(object : P({ h() }) {}) {}.v as P).v as () -> Any?)() }
  fun inBody(): Any? { fun h() = q
    return (object : P(object : R { override fun go(): Any? = object : R { override fun go() = { h() }() }.go() }) {}.v as R).go() }
  fun runIn(): Any? { fun h() = q
    return object : P(run { h() }) {}.v }
  fun nestedLam(): Any? { fun h() = q
    return (object : P({ { h() } }) {}.v as () -> () -> Any?)()() }
  fun lazyIn(): Any? { fun h() = q
    return object : R { val x by lazy { h() }; override fun go() = object : P({ x.toString() + h() }) {}.v.let { (it as () -> Any?)() } }.go() }
  fun h3(): Any? = object : P(run { fun h() = 3
    object : R { override fun go() = h() }.go() }) {}.v
  fun h4(): Any? = object : P(run { fun h() = q
    object : R { override fun go() = h() }.go() }) {}.v
  fun h5(): Any? = object : R { override fun go(): Any? = object : P(run { fun h() = q
    object : R { override fun go() = h() }.go() }) {}.v }.go()
  fun sib(): Any? { class X { fun p() = q }
    class Y { fun p() = X().p() }
    return Y().p() }
  fun sib2(): Any? { class X { fun p() = q }
    return object : R { override fun go(): Any? = object : R { override fun go() = X().p() }.go() }.go() }
  fun sibHeader(): Any? { class X { fun p() = q }
    return (object : P(object : R { override fun go() = X().p() }) {}.v as R).go() }
  fun sibLam(): Any? { class X { fun p() = q }
    class Y { fun p() = { X().p() }() }
    return Y().p().toString() + (object : P({ X().p() }) {}.v as () -> Any?)() }
  fun sibInner(): Any? { class X { inner class I { fun p() = q }; fun p() = I().p() }
    class Y { fun p() = X().I().p() + X().p() }
    return Y().p() }
  fun runDecl(): Any? { fun h() = q
    return object : P(run { class L { fun p() = h() }; L().p() }) {}.v }
  fun superArg(): Any? { fun h() = q
    return object : B(h()) { override val z = super.z + h(); fun t() = z + h() }.t() }
  fun String.ext(): Any? { fun h() = length + q
    return (object : P(object : R { override fun go() = h() }) {}.v as R).go() }
  fun ext2() = "ab".ext()
  fun def(x: R = run { fun h() = q
    object : R { override fun go() = h() } }) = x.go()
}
enum class E(val r: R) { ONE(run { fun h() = 5
    object : R { override fun go() = h() } }) { val k = 1 } }
fun main() {
  val a = A(7)
  fun t(n: String, f: () -> Any?) { val r = try { f() } catch (e: Throwable) { e.toString().lines()[0].take(70) }; println("$n => $r") }
  t("one") { a.one() }; t("ctorDef") { a.ctorDef() }; t("second") { a.second() }; t("deleg") { a.deleg() }; t("local") { a.local() }
  t("lam") { a.lam() }; t("lamDef") { a.lamDef() }; t("ref") { a.ref() }; t("direct") { a.direct() }; t("deep") { a.deep() }; t("deepLam") { a.deepLam() }
  t("inBody") { a.inBody() }; t("runIn") { a.runIn() }; t("nestedLam") { a.nestedLam() }; t("lazyIn") { a.lazyIn() }
  t("h3") { a.h3() }; t("h4") { a.h4() }; t("h5") { a.h5() }; t("sib") { a.sib() }; t("sib2") { a.sib2() }; t("sibHeader") { a.sibHeader() }
  t("sibLam") { a.sibLam() }; t("sibInner") { a.sibInner() }; t("runDecl") { a.runDecl() }; t("superArg") { a.superArg() }; t("ext2") { a.ext2() }; t("def") { a.def() }
  t("val1") { V(8).val1() }; t("val2") { V(8).val2() }; t("enum") { E.ONE.r.go() }
}
