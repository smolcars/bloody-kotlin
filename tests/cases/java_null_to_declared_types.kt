import l.J

// A null from Java where a declared type doesn't allow it.
fun t(n: String, f: () -> Any?) = println(n + " " + try { f() } catch (e: Throwable) { e.javaClass.simpleName + " " + e.message?.substringBefore(',') })
fun a(b: Boolean): Any = if (b) J.plain() else "x"
fun b(n: Int): Any = when (n) { 1 -> J.plain(); else -> J.eq("s") }
fun c(b: Boolean): Any { return if (b) J.plain() else "x" }
fun d(b: Boolean): Any { val z: Any = if (b) J.plain() else "x"; return z }
fun e(b: Boolean): CharSequence = if (b) J.plain() else "x"
fun f(): Int = J.boxed()
fun g(): Long { val x: Int = J.boxed(); return x + 1L }
fun h(): Int = J.boxed() + 1
fun i(): Boolean { if (J.bool()) return true; return false }
fun i2(): Boolean = J.bool()
fun i3(): Boolean = J.bool() && true
fun i4(): Int { while (J.bool()) return 3; return 4 }
fun i5(): Boolean = !J.bool()
fun j(): Char = J.chr()
fun k(): String = "v" + J.boxed() + J.plain()
fun l(): Double = J.dbl()
fun m(): Int = J.eq(1)
fun n(): UInt = J.eq(1u)
fun o(x: Int, y: Long = 1) = x
fun p(): Int { val a = intArrayOf(1); a[0] = J.boxed(); return a[0] }
fun q(): Int { var s = 1; s = J.boxed(); return s }
fun r(): Int { var s = 1; s += J.boxed(); return s }
fun s(): IntArray = intArrayOf(J.boxed())
fun u(): Boolean = J.boxed() == 1
fun v(): Boolean = J.boxed() > 1
fun w(): Int { for (x in 0..J.boxed()) return x; return 9 }
fun x(): Int { val a = arrayOf(1, 2); return a[J.boxed()] }
fun y(): Int = J.list()[0]
fun y1(): Int = J.list().first()
fun y2(): Int { for (x in J.list()) return x; return 1 }
fun y3(): Int { for (x: Int in J.list()) return x; return 1 }
fun z(): String { for (x in J.strs()) return x; return "" }
fun z1(): String = J.strs()[0]
fun z2(): Int = J.map()["a"]!!
fun z3(): Int = try { J.takeInt(J.boxed()) } catch (e: Exception) { -5 }
fun z4(): Int = when { J.bool() -> 1; else -> 2 }
fun z5(): Int = J.boxed().let { it }
fun z6(): Int = J.fi
fun z7(): Int = J().getProp()
fun z8(): Int = J().prop
var top: Int = 0
fun z9(): Int { top = J.boxed(); return top }
class C(var v: Int)
fun zA(): Int { val c = C(1); c.v = J.boxed(); return c.v }
fun zB(): Int { val c = C(1); c.v += J.boxed(); return c.v }
fun zC(): Any = try { if (J.n() == 1) J.plain() else 3 } catch (e: Exception) { "caught" }
fun zD(): Comparable<*> = try { J.plain() } catch (e: Exception) { "caught" }
fun <T> zE(d: T): T = try { J.eq(d) } catch (e: Exception) { d }
fun <T : Any> zF(d: T): T = try { J.eq(d) } catch (e: Exception) { d }
fun main() {
    t("a") { a(true) }; t("b1") { b(1) }; t("b2") { b(2) }; t("c") { c(true) }; t("d") { d(true) }; t("e") { e(true) }; t("f") { f() }; t("g") { g() }; t("h") { h() }; t("i") { i() }; t("i2") { i2() }; t("i3") { i3() }; t("i4") { i4() }; t("i5") { i5() }; t("j") { j() }; t("k") { k() }
    t("l") { l() }; t("m") { m() }; t("o") { o(J.boxed()) }; t("o2") { o(1, J.lng()) }; t("p") { p() }; t("q") { q() }; t("r") { r() }; t("s") { s() }; t("u") { u() }; t("v") { v() }; t("w") { w() }; t("x") { x() }
    t("y") { y() }; t("y1") { y1() }; t("y2") { y2() }; t("z") { z() }; t("z1") { z1() }; t("z2") { z2() }; t("z3") { z3() }; t("z4") { z4() }; t("z5") { z5() }; t("z6") { z6() }; t("z7") { z7() }; t("z8") { z8() }; t("z9") { z9() }; t("zA") { zA() }; t("zB") { zB() }
    t("zC") { zC() }; t("zD") { zD() }; t("zE") { zE("d") }; t("zF") { zF("d") }; t("zG") { J.takeInt(J.boxed()) }; t("zH") { J.takeInt(if (J.n() == 1) J.boxed() else 2) }; t("zI") { J.takeInt(try { J.boxed() } catch (e: Exception) { 3 }) }
}
// FILE: l/J.java
package l;
import java.util.*;
public class J {
  public static Integer fi;
  public static int n() { return 1; }
  public static String plain() { return null; }
  public static Integer boxed() { return null; }
  public static Long lng() { return null; }
  public static Boolean bool() { return null; }
  public static Character chr() { return null; }
  public static Double dbl() { return null; }
  public Integer getProp() { return null; }
  public static <T> T eq(T t) { return null; }
  public static List<Integer> list() { return Arrays.asList((Integer) null); }
  public static List<String> strs() { return Arrays.asList((String) null); }
  public static Map<String, Integer> map() { Map<String, Integer> m = new HashMap<>(); m.put("a", null); return m; }
  public static int takeInt(int s) { return s; }
}
