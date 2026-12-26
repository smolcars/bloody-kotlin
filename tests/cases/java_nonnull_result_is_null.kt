import l.J

// A Java method that promises no null and returns one.
fun t(n: String, f: () -> Any?) = println(n + " " + try { f() } catch (e: Throwable) { e.javaClass.simpleName + " " + e.message?.substringBefore(',') })
fun a(): String = J.nn()
fun b(): String { val s = J.nn(); return "" + s }
fun c(): String { val s: String = J.nn(); return "" + s }
fun d(): String? = J.nn()
fun e(): Any = J.nn()
fun f(): Any? = J.nn()
fun g(): Int = J.nn().length
fun h(): String { val s = J.nn(); return s }
fun i(): String = J.fnn
fun j(): String = J().getSnn()
fun k(): String = J().snn
fun l(b: Boolean): String = if (b) J.nn() else "x"
fun l2(b: Boolean): Any = if (b) J.nn() else "x"
fun l3(b: Boolean): String { val s = if (b) J.nn() else "x"; return "" + s }
fun m(): String = try { J.nn() } catch (e: Exception) { "caught" }
fun n(): String { val s = try { J.nn() } catch (e: Exception) { "caught" }; return "" + s }
fun <T> id(t: T) = t
fun o(s: String) = "o"
fun p(s: Any) = "p"
fun q(s: Any?) = "q" + s
var top = "x"
fun r(): String { top = J.nn(); return "r" }
fun s(): String { var v = "x"; v = J.nn(); return "" + v }
class C(val s: String = J.nn())
class D(val s: String = try { J.nn() } catch (e: Exception) { "caught" })
fun u(): List<String> = listOf(J.nn())
fun v(): Pair<String, Int> = J.nn() to 1
fun w(): String = "a" + J.nn()
fun x(): Boolean = J.nn() == "s"
fun y(): String = J.nn() + "x"
fun z(): String = J.nn()!!
fun zA(): String = J.nn() ?: "elv"
fun zB(): String = J.nn().let { "let" }
fun zC(): String = J.nn().run { "run" }
fun zD(): String { for (x in J.nl()) return "x"; return "" }
fun zE(): String = with(J.nn()) { "with" }
val zF: String get() = J.nn()
fun zG(f: () -> String) = f()
fun zH(f: () -> String?) = f()
fun zI(f: (String) -> Unit) = f(J.nn())
fun zJ(): String = J.nn().ext()
fun String.ext() = "ext"
inline fun zK(f: () -> String) = f()
fun zL(): String = J.nn() as String
fun zM(): Boolean = J.nn() is String
fun zN(): CharSequence = J.nn()
fun zO(): String = when (val s = J.nn()) { "a" -> s; else -> "w" }
fun <T : Any> zP(t: T) = "zP"
fun zQ(): Array<String> = arrayOf(J.nn())
fun zR(vararg s: String) = "zR"
fun zS(s: String = J.nn()) = "zS"
class E(d: String) { val s = J.nn(); val x: String = J.nn() }
fun zT(): String { J.nn(); return "zT" }
fun zU(): String { J.nn().hashCode(); return "zT" }
fun zV(): Lazy<String> = lazy { J.nn() }
fun zW(): String { throw IllegalStateException(J.nn()) }
fun zX(): String = buildString { append(J.nn()) }
fun main() {
    t("a") { a() }; t("b") { b() }; t("c") { c() }; t("d") { d() }; t("e") { e() }; t("f") { f() }; t("g") { g() }; t("h") { h() }; t("i") { i() }; t("j") { j() }; t("k") { k() }
    t("l") { l(true) }; t("l2") { l2(true) }; t("l3") { l3(true) }; t("m") { m() }; t("n") { n() }; t("o1") { o(J.nn()) }; t("o2") { p(J.nn()) }; t("o3") { q(J.nn()) }; t("o4") { id(J.nn()) }; t("o5") { id<String>(J.nn()) }
    t("r") { r() }; t("s") { s() }; t("C") { C() }; t("D") { D().s }; t("u") { u() }; t("v") { v() }; t("w") { w() }; t("x") { x() }; t("y") { y() }; t("z") { z() }
    t("zA") { zA() }; t("zB") { zB() }; t("zC") { zC() }; t("zD") { zD() }; t("zE") { zE() }; t("zF") { zF }; t("zG") { zG { J.nn() } }; t("zH") { zH { J.nn() } }; t("zI") { zI { } }; t("zK") { zK { J.nn() } }; t("zK2") { zK { if (J.n() == 1) J.nn() else "x" } }; t("zK3") { zK { return@t J.nn() } }
    t("zL") { zL() }; t("zM") { zM() }; t("zN") { zN() }; t("zO") { zO() }; t("zP") { zP(J.nn()) }; t("zQ") { zQ().size }; t("zR") { zR(J.nn()) }; t("zR2") { zR(*arrayOf(J.nn())) }; t("zS") { zS() }; t("E") { E("") }; t("zT") { zT() }; t("zV") { zV().value }; t("zW") { zW() }; t("zX") { zX() }
    t("jo") { J.tk(J.nn()) }; t("jp") { J.tkp(J.nn()) }; t("jq") { J().snn = J.nn(); 1 }
}
// FILE: l/J.java
package l;
import androidx.annotation.NonNull;
import java.util.*;
public class J {
  @NonNull public static String fnn;
  public static int n() { return 1; }
  @NonNull public static String nn() { return null; }
  @NonNull public static List<String> nl() { return null; }
  @NonNull public String getSnn() { return null; }
  public void setSnn(@NonNull String s) { }
  public static String tk(@NonNull String s) { return "tk" + s; }
  public static String tkp(String s) { return "tkp" + s; }
}
// FILE: androidx.annotation/NonNull.java
package androidx.annotation;
import java.lang.annotation.*;
@Retention(RetentionPolicy.CLASS) public @interface NonNull {}
