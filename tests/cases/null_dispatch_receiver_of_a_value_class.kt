// Null from Java isn't a receiver for the extensions that a value class has as members.
// FILE: lib/J.java
package l;
public class J { public static <T> T nul() { return null; } }
// FILE: Main.kt
import l.J
@JvmInline value class N(val s: String) { fun Int.me() = "me$this"; val Int.pr get() = "pr$this"; fun own() = "own"; fun Int.use() = "u$this$s" }
@JvmInline value class A(val s: Any?) { fun Int.me() = "me$this" }
@JvmInline value class I(val s: Int) { fun Int.me() = "me$this" }
@JvmInline value class Q(val s: String?) { fun Int.me() = "me$this" }
class P { fun Int.me() = "me$this" }
fun t(n: String, f: () -> Any?) = println("$n " + try { f() } catch (e: Throwable) { e.javaClass.simpleName })
fun N.ext() = "ext"
@JvmInline value class L(val s: String) { inline fun Int.me() = "me$this"; inline operator fun Int.plus(o: String) = "plus$this"; inline val Int.pr get() = "pr$this" }
@JvmInline value class LI(val s: Int) { inline fun Int.me() = "me$this" }
fun ran(): Int { println("ran"); return 1 }
fun none(): Int? { println("none"); return null }
interface W { fun Int.wi() = "wi$this" }
@JvmInline value class NW(val s: String) : W { fun Int.me() = "me$this"; operator fun Int.plus(o: NW) = "plus$this"; operator fun Int.invoke() = "call$this"; operator fun Int.get(i: Int) = "get$this" }
fun main() {
  t("1") { val n = J.nul<N>(); with(n) { 1.me() } }
  t("2") { val n = J.nul<N>(); with(n) { 1.pr } }
  t("3") { val n = J.nul<N>(); with(n) { own() } }
  t("4") { val n = J.nul<N>(); with(n) { ext() } }
  t("5") { val n = J.nul<N>(); n.run { 1.me() } }
  t("6") { val n = J.nul<N>(); n.apply { 1.me() }; "x" }
  t("7") { val n = J.nul<N>(); with(n) { 1.use() } }
  t("8") { val n = J.nul<A>(); with(n) { 1.me() } }
  t("9") { val n = J.nul<I>(); with(n) { 1.me() } }
  t("10") { val n = J.nul<Q>(); with(n) { 1.me() } }
  t("11") { val n = J.nul<P>(); with(n) { 1.me() } }
  t("12") { val n = J.nul<N>(); n.own() }
  t("13") { val n = J.nul<N>(); n.let { it.own() } }
  t("14") { val n = J.nul<N>(); n.ext() }
  t("15") { val n = J.nul<N>(); val f: N.() -> String = { 1.me() }; n.f() }
  t("16") { with(J.nul<N>()) { 1.me() } }
  t("17") { val n = J.nul<N>(); with(n) { { 1.me() }() } }
  t("18") { val n = J.nul<NW>(); with(n) { 1.wi() } }
  t("19") { val n = J.nul<NW>(); with(n) { 1.me() } }
  t("20") { val n = J.nul<NW>(); with(n) { 1 + NW("a") } }
  t("21") { val n = J.nul<NW>(); with(n) { val i = 1; i() } }
  t("22") { val n = J.nul<NW>(); with(n) { 1[2] } }
  t("23") { with(NW("a")) { 1.wi() + 1.me() + (1 + NW("a")) + 1[2] } }
  // The check comes before the receiver of an inline extension.
  t("25") { with(J.nul<L>()) { ran().me() } }; t("26") { with(J.nul<L>()) { ran() + "a" } }; t("27") { with(J.nul<L>()) { ran().pr } }; t("28") { with(J.nul<LI>()) { ran().me() } }; t("29") { with(J.nul<L>()) { none()?.me() } }; t("30") { with(L("a")) { ran().me() } }
  t("24") { val n: N? = null; with(n) { if (this != null) 1.me() else "null" } }
}
