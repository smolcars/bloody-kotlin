import l.J

// Where a null from Java is noticed: in branches, inside try and in what they are used for.
fun t(n: String, f: () -> Any?) = println(n + " " + try { f() } catch (e: Throwable) { e.javaClass.simpleName + " " + e.message?.substringBefore(',') })
fun a(b: Boolean): String = if (b) J.plain() else "x"
fun b(n: Int): String = when (n) { 1 -> J.plain(); 2 -> { val x = 1; J.plain() } else -> J.eq("s") }
fun c(b: Boolean): String { if (b) { return J.plain() }; return "x" }
fun d(): String { return J.eq("x") }
fun e(): String = J.plain() ?: "elv"
fun f(): String = run { J.plain() }
fun g(): String = try { try { J.plain() } finally { print("fin ") } } catch (e: Exception) { "caught " + e.message }
fun h(): String = try { throw Exception("z") } catch (e: Exception) { J.plain() }
fun i(): String { val s: String = try { J.plain() } catch (e: Exception) { "caught" }; return s }
fun j(): String { var s = ""; s = try { J.plain() } catch (e: Exception) { "caught" }; return s }
fun k(): String { val s = try { J.plain() } catch (e: Exception) { "caught" }; return "" + s }
fun l(): Int = try { J.boxed() } catch (e: Exception) { -1 }
fun m(b: Boolean): Int = if (b) J.boxed() else -1
fun n(): Int { val x: Int = try { J.boxed() } catch (e: Exception) { -1 }; return x }
fun o(): Any = try { J.plain() } catch (e: Exception) { "caught" }
fun p(): String? = try { J.plain() } catch (e: Exception) { "caught" }
fun <T : Any> q(f: () -> T): T = f()
fun r(): String = try { q { J.plain() } } catch (e: Exception) { "caught " + e.message }
fun s(): String = try { q<String> { J.plain() } } catch (e: Exception) { "caught " + e.message }
fun u(b: Boolean): String = if (b) try { J.plain() } catch (e: Exception) { "caught " + e.message } else "x"
fun v(): String = try { if (J.n() == 1) { J.plain() } else { "x" } } catch (e: Exception) { "caught " + e.message }
fun w(): String = try { J.f } catch (e: Exception) { "caught " + e.message }
fun x(): String = J.f
class C(val s: String = try { J.plain() } catch (e: Exception) { "caught " + e.message })
fun y(s: String) = "y" + s
fun yy(s: Any) = "y" + s
val z: String by lazy { try { J.plain() } catch (e: Exception) { "caught " + e.message } }
fun main() {
    t("a") { a(true) }; t("b1") { b(1) }; t("b3") { b(3) }; t("c") { c(true) }; t("d") { d() }; t("e") { e() }; t("f") { f() }; t("g") { g() }; t("h") { h() }
    t("i") { i() }; t("j") { j() }; t("k") { k() }; t("l") { l() }; t("m") { m(true) }; t("n") { n() }; t("o") { o() }; t("p") { p() }; t("r") { r() }; t("s") { s() }
    t("u") { u(true) }; t("v") { v() }; t("w") { w() }; t("x") { x() }; t("C") { C().s }; t("z") { z }
    t("y1") { y(try { J.plain() } catch (e: Exception) { "caught " + e.message }) }
    t("y2") { y(if (J.n() == 1) J.plain() else "x") }
    t("y3") { yy(try { J.plain() } catch (e: Exception) { "caught " + e.message }) }
    t("y4") { yy(if (J.n() == 1) J.plain() else "x") }
    t("y5") { yy(J.eq("s")) }
    t("y6") { y(run { J.plain() }) }
    t("y7") { y(J.plain()) }
    t("y8") { y(J.eq("s")) }
    t("y9") { val l: List<String> = listOf(J.plain()); l }
    t("yA") { val a: Array<String> = arrayOf(J.plain()); a[0] }
    t("yB") { "x".plus(J.plain()) }
    t("yC") { J.plain().length }
    t("yD") { J.take(try { J.plain() } catch (e: Exception) { "caught " + e.message }) }
    t("yE") { J.takeNn(try { J.plain() } catch (e: Exception) { "caught " + e.message }) }
}
// FILE: l/J.java
package l;
public class J {
  public static String f;
  public static int n() { return 1; }
  public static String plain() { return null; }
  public static Integer boxed() { return null; }
  public static <T> T eq(T t) { return null; }
  public static String take(String s) { return "got " + s; }
  public static String takeNn(@javax.annotation.Nonnull String s) { return "got " + s; }
}
// FILE: javax/annotation/Nonnull.java
package javax.annotation;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME) public @interface Nonnull {}
