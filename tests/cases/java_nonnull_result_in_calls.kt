import l.*

// Java results that break their promise, in lambdas, generic calls and loops.
fun t(n: String, f: () -> Any?) = println(n + " " + try { f() } catch (e: Throwable) { e.javaClass.simpleName + " " + e.message?.substringBefore(',') })
fun <T : Any> q(f: () -> T): T = f()
fun <T : Any> q1(f: () -> T): T { f(); return "q1" as T }
inline fun <T : Any> iq(f: () -> T): T = f()
fun <T> n(f: () -> T): T = f()
fun <T> pr(f: () -> T) { println("p" + f()) }
class K<T>(val v: T) { fun set(x: T) = "set$x" }
class KN<T : Any>(val v: T) { fun set(x: T) = "set$x" }
fun ov(): String? = null
fun main() {
    t("a") { q { J.nn() } }; t("a1") { q1 { J.nn() } }
    t("b") { q<String> { J.nn() } }; t("b1") { q1<String> { J.nn() } }
    t("c") { iq { J.nn() } }; t("d") { iq<String> { J.nn() } }
    t("e") { n { J.nn() } }; t("f") { n<String> { J.nn() } }
    t("g") { pr { J.nn() } }; t("h") { pr<String> { J.nn() } }
    t("i") { pr<String> { J.plain() } }; t("j") { pr { J.plain() } }
    t("k") { val l: () -> String = { J.nn() }; l() }; t("l") { val l = { J.nn() }; l() }; t("m") { val l = fun(): String = J.nn()
 l() }; t("m2") { val l = fun(): String { return J.nn() }; l() }; t("m3") { val l = fun() = J.nn()
 l() }
    t("n") { K(J.nn()).v }; t("o") { K<String>(J.nn()).v }; t("p") { K("x").set(J.nn()) }; t("q") { KN("x").set(J.nn()) }; t("r") { K("x").set(J.plain()) }; t("s") { KN("x").set(J.plain()) }
    t("u") { arrayOf<String>(J.nn()).size }; t("v") { arrayOf<String>(J.plain()).size }; t("w") { listOf<String>(J.plain()) }; t("x") { listOf<String>(J.nn()) }
    t("y") { val a = arrayOf("x"); a[0] = J.nn(); a[0] }; t("z") { val a = mutableListOf("x"); a[0] = J.nn(); a[0] }; t("z1") { val a = mutableListOf("x"); a.add(J.nn()); a[1] }; t("z2") { val a = arrayOf("x"); a[0] = J.plain(); a[0] }; t("z3") { val a = mutableListOf("x"); a[0] = J.plain(); a[0] }
    t("A") { val s: String = ov() ?: J.nn(); s }; t("B") { val s = ov() ?: J.nn(); s }
    t("D") { JI().foo() }; t("E") { val s: String = JI().foo(); s }; t("F") { val i: I = JI(); val s: String = i.foo(); s }; t("G") { val s = JI().foo(); s }
    t("I") { val s: String = J.nns().toString(); s }; t("L") { val s: String = J.obj().toString(); s }; t("N") { val s: List<String> = J.list(); s }; t("P") { val s: Array<String> = J.arr(); s }
    t("Q") { J.nn().also { println(it) } }; t("R") { with(J.nn()) { this } }; t("S") { J.nn().let { x -> x } }
    t("W") { J.gen("x") }; t("X") { val s: String = J.gen("x"); s }; t("Y") { val s = J.gen("x"); s }; t("Z") { val s: String = JG<String>().get(); s }; t("Z1") { val s: String = JG<String>().getN(); s }; t("Z2") { val s = JG<String>().getN(); s }
    t("Z3") { JG<String>().put(J.nn()) }; t("Z4") { object : JI() { override fun foo(): String = super.foo() }.foo() }; t("Z5") { val o: Any = J.obj(); o }; t("Z7") { val e: Throwable = J.ex(); throw e }
    t("Z8") { val r: () -> String = J::nn; r() }; t("Z9") { val r: () -> String = J::plain; r() }
    val lz by lazy { J.nn() }; t("l1") { lz }; val lz2: String by lazy { J.nn() }; val lz3: String by lazy { J.plain() }; t("l3") { lz3 }
}
// FILE: lib/I.kt
package l
interface I { fun foo(): String; val bar: String }
// FILE: l/JI.java
package l;
public class JI implements I { public String foo() { return null; } public String getBar() { return null; } }
// FILE: l/JG.java
package l;
import javax.annotation.Nonnull;
public class JG<T> { public T get() { return null; } @Nonnull public T getN() { return null; } public String put(@Nonnull T t) { return "put" + t; } }
// FILE: l/J.java
package l;
import javax.annotation.Nonnull;
import java.util.*;
public class J {
  public static int n() { return 1; }
  public static String plain() { return null; }
  @Nonnull public static String nn() { return null; }
  @Nonnull public static Object nns() { return new Object() { public String toString() { return null; } }; }
  public static Object obj() { return new Object() { public String toString() { return null; } }; }
  @Nonnull public static List<String> list() { return null; }
  @Nonnull public static String[] arr() { return null; }
  @Nonnull public static RuntimeException ex() { return null; }
  @Nonnull public static <T> T gen(T t) { return null; }
}
// FILE: javax/annotation/Nonnull.java
package javax.annotation;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME) public @interface Nonnull {}
