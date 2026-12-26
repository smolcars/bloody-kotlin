import l.*

// The same where the type is inferred.
fun t(n: String, f: () -> Any?) = println(n + " " + try { f() } catch (e: Throwable) { e.javaClass.simpleName + " " + e.message?.substringBefore(',') })
fun a() = J.nn()
val b get() = J.nn()
class C { val c = J.nn(); lateinit var d: String }
class C1 { val c: String = J.nn() }
class C2 { val c: String get() { return J.nn() } }
fun d() = try { J.nn() } catch (e: Exception) { "caught" }
class C3 { val c = try { J.nn() } catch (e: Exception) { "caught" } }
fun e() = if (J.n() == 1) J.nn() else "x"
class C4(x: String) { constructor() : this(J.nn()) }
open class C5(x: Any); class C6 : C5(J.nn())
fun interface SK { fun f(): String }
fun sk(s: SK) = s.f()
fun <T> gg(x: T, f: (T) -> T) = f(x)
class Bx<T>(var v: T) { operator fun plusAssign(x: T) { v = x }; operator fun get(i: Int): T = v; operator fun invoke(x: T) = "inv$x"; infix fun inf(x: T) = "inf$x" }
fun ext(vararg s: Any) = s.size
data class D1(val s: String?, val u: String)
suspend fun su(): String = J.nn()
enum class E1 { A, B }
fun wh(s: String) = when (s) { "a" -> 1; else -> 2 }
fun wh2(s: String) = when (s) { "a" -> 1; "b" -> 3; else -> 2 }
fun wh3(s: String) = when { s == "a" -> 1; s == "b" -> 3; else -> 2 }
class Gs { val s: String; val e: E1; init { @Suppress("UNCHECKED_CAST") val m = arrayOfNulls<Any>(2); s = id(m[0]); e = id(m[1]) } ; @Suppress("UNCHECKED_CAST") private fun <T> id(x: Any?): T = x as T
  fun w1() = when (s) { "a" -> 1; else -> 2 }
  fun w2() = when (s) { "a" -> 1; "b" -> 3; else -> 2 }
  fun w3() = when (s) { "a", "b", "c" -> 1; "d" -> 3; else -> 2 }
  fun w4() = when (e) { E1.A -> 1; E1.B -> 2 }
  fun w5() = when (e) { E1.A -> 1; else -> 2 }
  fun w6() = s == "a"
  fun w7() = if (s == "a") 1 else if (s == "b") 2 else 3
  fun w8() = when (val q = s) { "a" -> 1; "b" -> 3; else -> 2 }
}
fun main() {
    t("a") { a() }; t("b") { b }; t("c") { C().c }; t("c1") { C1().c }; t("c2") { C2().c }; t("d") { d() }; t("c3") { C3().c }; t("e") { e() }; t("c4") { C4() }; t("c6") { C6() }
    t("f") { sk { J.nn() } }; t("g") { SK { J.nn() }.f() }; t("h") { J.sam { J.nn() } }; t("i") { J.samn { J.nn() } }; t("j") { J.sam { J.plain() } }; t("k") { J.samn { J.plain() } }; t("k1") { sk { J.plain() } }
    t("l") { gg("x") { J.nn() } }; t("m") { gg("x") { J.plain() } }; t("n") { gg<String>("x") { J.nn() } }; t("o") { gg("x") { if (J.n() == 1) return@gg J.nn(); "y" } }
    t("p") { val b = Bx("x"); b += J.nn(); b[0] }; t("q") { val b = Bx("x"); b += J.plain(); b[0] }; t("r") { Bx("x")(J.nn()) }; t("s") { Bx("x")(J.plain()) }; t("u") { Bx("x") inf J.nn() }; t("v") { Bx("x") inf J.plain() }; t("w") { val b = Bx("x"); b.v = J.nn(); b.v }; t("x") { val b = Bx("x"); b.v = J.plain(); b.v }
    t("y") { ext(J.nn()) }; t("z") { ext(J.plain()) }; t("A") { D1("a", "b").copy(u = J.nn()) }; t("B") { D1("a", "b").copy(u = J.plain()) }; t("C") { D1(J.nn(), "x") }; t("D") { val m = HashMap<String, String>(); m["a"] = J.nn(); m }; t("E") { val m = HashMap<String, String>(); m["a"] = J.plain(); m }; t("F") { val m = mutableMapOf<String, String>(); m[J.plain()] = "x"; m }; t("F2") { val m = mutableMapOf<String, String>(); m.put(J.plain(), "x"); m }; t("F3") { val m = mutableSetOf<String>(); m.add(J.plain()); m }; t("F4") { val m = mutableSetOf<String>(); m += J.plain(); m }; t("F5") { listOf("a").contains(J.plain()) }; t("F6") { J.plain() in listOf("a") }; t("F7") { mapOf("a" to 1)[J.plain()] }; t("F8") { listOf("a") + J.plain() }; t("F9") { "x" to J.plain() }; t("FA") { ArrayList<String>().add(J.plain()) }; t("FB") { val l: MutableList<String?> = ArrayList(); l.add(J.plain()) }
    t("G") { wh(J.plain()) }; val g = Gs(); t("w1") { g.w1() }; t("w2") { g.w2() }; t("w3") { g.w3() }; t("w4") { g.w4() }; t("w6") { g.w6() }; t("w7") { g.w7() }; t("w8") { g.w8() }
    t("H") { val f: (String) -> String = { it }; f(J.nn()) }; t("I") { val f: (String) -> String = { it }; f(J.plain()) }; t("J") { val f: (String) -> Any = { "x" }; f.invoke(J.plain()) }; t("K") { val f: String.() -> Any = { "x" }; J.plain().f() }; t("L") { val r: (String) -> Any = ::wh; r(J.plain()) }
    t("M") { J.JInner(J.plain()).s }; t("N") { with(J()) { f2 } }; t("O") { J().f2 = J.plain(); 1 }; t("P") { J().f2.length }; t("Q") { J.nn() + J.plain() }; t("R") { "${J.nn()}" }; t("S") { J.nn() == J.plain() }; t("T") { J.nn() === J.plain() }; t("U") { J.nn() < "x" }; t("V") { J.nn() in "abc" }; t("X") { J.nn()[0] }
}
// FILE: l/J.java
package l;
import javax.annotation.Nonnull;
import java.util.*;
import java.util.function.*;
public class J {
  public interface S { String f(); }
  public interface SN { @Nonnull String f(); }
  public static class JInner { public String s; public JInner(@Nonnull String s) { this.s = s; } }
  @Nonnull public String f2;
  public static int n() { return 1; }
  public static String sam(S s) { return s.f(); }
  public static String samn(SN s) { return s.f(); }
  public static String plain() { return null; }
  @Nonnull public static String nn() { return null; }
}
// FILE: javax/annotation/Nonnull.java
package javax.annotation;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME) public @interface Nonnull {}
