import l.J

// A null from Java as an argument for a parameter that doesn't allow it.
fun t(n: String, f: () -> Any?) = println(n + " " + try { f() } catch (e: Throwable) { e.javaClass.simpleName + " " + e.message?.substringBefore(',') })
class A { val p: String by lazy { J.plain() }; val q by lazy { J.plain() }; val r: String by lazy(LazyThreadSafetyMode.NONE) { J.nn() } }
val tp: String by lazy { J.plain() }
fun d(s: String = if (J.n() == 1) J.plain() else "x") = "d"
fun d2(s: String = try { J.plain() } catch (e: Exception) { "caught" }) = s
inline fun d3(s: String = try { J.plain() } catch (e: Exception) { "caught" }) = s
fun va(vararg s: String) = "va" + s.size
fun <T> vt(vararg s: T) = "vt" + s.size
class G<T : Any>(var v: T) { fun put(t: T) { v = t }; fun <R> two(t: T, r: R) = "two$t$r"; fun dflt(t: T, n: Int = 1) = "dflt$t"; fun vr(vararg t: T) = "vr" + t.size }
class GG<K, V> { fun f(k: K, v: V, l: List<K>) = "f$k$v$l"; operator fun set(k: K, v: V) { println("set$k$v") } }
open class B<T> { open fun f(t: T) = "f$t" }
class S : B<String>() { fun h() = f(J.plain()); fun h2() = this.f(J.plain()); fun h3() = super.f(J.plain()) }
interface Flow2<T> { var value: T }
class F2<T>(override var value: T) : Flow2<T>
fun <T> own(t: T, g: G<String>) = g.put(J.plain())
fun sam(r: Runnable) = r.run()
fun main() {
    t("a") { A().p }; t("b") { A().q }; t("d") { tp }; t("e") { d() }; t("f") { d2() }; t("g") { d3() }
    t("h") { va(J.plain()) }; t("i") { va("x", J.plain()) }; t("j") { vt(J.plain()) }; t("k") { vt("x", J.plain()) }; t("l") { vt<String>("x", J.plain()) }; t("m") { listOf("x", J.plain()) }; t("n") { listOf<String>("x", J.plain()) }; t("o") { setOf("x", J.nn()) }; t("p") { mapOf("x" to J.plain()) }; t("q") { arrayOf("x", J.plain()).size }; t("r") { mutableListOf("x", J.plain()) }
    t("s") { G("x").put(J.plain()) }; t("u") { G("x").two(J.plain(), J.plain()) }; t("v") { G("x").dflt(J.plain()) }; t("w") { G("x").vr(J.plain()) }; t("x") { GG<String, Int>().f(J.plain(), 1, listOf()) }; t("y") { GG<String, Int>().f("a", J.boxed(), listOf()) }; t("z") { GG<String, Int>().f("a", 1, J.list()) }
    t("A") { val g = GG<String, String>(); g["a"] = J.plain() }; t("B") { val g = GG<String, String?>(); g["a"] = J.plain() }; t("C") { val g = GG<String, String>(); g[J.plain()] = "x" }
    t("D") { S().h() }; t("E") { S().h2() }; t("F") { S().h3() }; t("G") { S().f(J.plain()) }; t("H") { val f: Flow2<String> = F2("x"); f.value = J.plain(); f.value }; t("I") { val f: Flow2<String?> = F2("x"); f.value = J.plain(); f.value }
    t("J") { own(1, G("x")) }; t("K") { val l: List<String> = listOf("a"); l.indexOf(J.plain()) }; t("L") { mutableListOf("a").remove(J.plain()) }; t("M") { mutableListOf("a").add(0, J.plain()) }; t("N") { mutableMapOf("a" to 1).remove(J.plain()) }; t("O") { mutableMapOf("a" to 1).getOrDefault(J.plain(), 1) }; t("P") { mutableMapOf("a" to 1).containsKey(J.plain()) }; t("Q") { mutableListOf("a").containsAll(J.list()) }; t("R") { mutableListOf("a").addAll(J.list()) }; t("S") { mutableMapOf("a" to 1).putAll(J.map()) }; t("T") { mutableMapOf("a" to 1).putIfAbsent(J.plain(), 1) }; t("T2") { mutableListOf("a").removeAll(J.list()) }
    t("U") { val s: Set<String> = setOf("a"); s.contains(J.plain()) }; t("V") { with(mutableListOf("a")) { add(J.plain()); this } }; t("W") { mutableListOf("a").apply { add(J.plain()) } }; t("X") { mutableListOf("a").also { it.add(J.plain()) } }; t("X1") { buildList<String> { add(J.plain()) } }; t("X2") { buildList { add("x"); add(J.plain()) } }
    t("Y") { ArrayDeque<String>().addLast(J.plain()) }; t("Z") { HashSet<String>().add(J.plain()) }; t("Z1") { val l = ArrayList<String>(); l += J.plain(); l }; t("Z2") { val l = ArrayList<String>(); l.add(J.plain()); l }; t("Z3") { StringBuilder().append(J.plain()).toString() }; t("Z4") { val l: MutableList<String> = ArrayList<String>(); l.add(J.plain()); l }; t("Z5") { val m: MutableMap<String, String> = HashMap(); m["x"] = J.plain(); m }; t("Z6") { val c: MutableCollection<String> = ArrayList(); c.add(J.plain()) }; t("Z7") { val c = mutableListOf<Int>(); c.add(J.boxed()) }; t("Z8") { val p = Pair("a", "b"); p.copy(first = J.plain()) }; t("Z9") { Result.success("x").getOrDefault(J.plain()) }; t("Z0") { val c = java.util.concurrent.atomic.AtomicReference("x"); c.set(J.plain()); c.get() }
    t("2") { val c = Comparator<String> { a, b -> 1 }; c.compare(J.plain(), "x") }; t("3") { val f: (Int) -> Int = { it }; f(J.boxed()) }; t("4") { val f: suspend (String) -> Int = { 1 }; f.toString().length > 0 }; t("5") { val f: ((String) -> Any)? = { "x" }; f?.invoke(J.plain()) }; t("6") { val f: (String?) -> Any = { "x" }; f(J.plain()) }
}
// FILE: l/J.java
package l;
import javax.annotation.Nonnull;
import java.util.*;
public class J {
  public static int n() { return 1; }
  public static String plain() { return null; }
  public static Integer boxed() { return null; }
  @Nonnull public static String nn() { return null; }
  public static List<String> list() { return null; }
  public static Map<String, Integer> map() { return null; }
}
// FILE: javax/annotation/Nonnull.java
package javax.annotation;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME) public @interface Nonnull {}
