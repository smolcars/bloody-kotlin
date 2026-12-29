// The type arguments of a Java method's result, such as the elements of its list, where the methods that it overrides say whether they can be null.
// CASE: parts of a result that can be null
// NAMES:
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations; import java.lang.annotation.*; @Retention(RetentionPolicy.CLASS) @Target({ElementType.METHOD, ElementType.PARAMETER, ElementType.FIELD, ElementType.TYPE_USE}) public @interface NotNull {}
// FILE: JB.java
import java.util.*; public abstract class JB { public List<String> l() { return null; } public Map<String, List<String>> m() { return null; } public String[] a() { return null; } }
// FILE: JI.java
import java.util.*; public interface JI { List<String> l(); Map<String, List<String>> m(); String[] a(); }
// FILE: JBS.java
public abstract class JBS extends JB implements S0 { }
// FILE: JS.java
import java.util.*; public interface JS extends S0 { List<String> l(); Map<String, List<String>> m(); String[] a(); }
// FILE: JO.java
import java.util.*; public interface JO extends S0, O0 { List<String> l(); Map<String, List<String>> m(); String[] a(); }
// FILE: JOL.java
import java.util.*; public interface JOL extends JO { List<String> l(); }
// FILE: JSL.java
import java.util.*; public interface JSL extends JS { List<String> l(); }
// FILE: JW.java
import java.util.*; public interface JW extends W0, S0 { List<String> l(); }
// FILE: JA.java
import java.util.*; public interface JA extends S0 { ArrayList<String> l(); }
// FILE: JG.java
import java.util.*; public interface JG<X> extends G0<X> { List<X> l(); <Y> Map<X, Y> k(); }
// FILE: JGS.java
import java.util.*; public interface JGS extends KG0 { List<String> l(); <Y> Map<String, Y> k(); }
// FILE: JM.java
import java.util.*; public interface JM extends M0 { List<String> l(); }
// FILE: JMO.java
import java.util.*; public interface JMO extends M0, O0 { List<String> l(); }
// FILE: JNN.java
import java.util.*; import org.jetbrains.annotations.*; public interface JNN extends N0 { @NotNull List<String> l(); }
// FILE: Main.kt
interface S0 { fun l(): List<String?>; fun m(): Map<String, List<String?>?>; fun a(): Array<String?> }
interface O0 { fun l(): List<String>; fun m(): Map<String, List<String>?>; fun a(): Array<String> }
interface W0 { fun l(): Collection<Any?> }
interface M0 { fun l(): MutableList<String?> }
interface N0 { fun l(): MutableList<String>? }
interface G0<X> { fun l(): List<X?>; fun <Y> k(): Map<X, Y?> }
interface KG0 : G0<String>
interface KM : M0 { override fun l(): MutableList<String?> }
abstract class C1 : JB(), S0
interface C2 : JI, S0
interface C3 : JO, S0
interface C4 : W0, JM, KM
interface C5 : W0, KM, JM
interface C6 : JM, W0, KM
interface C7 : W0, JMO
interface C8 : S1, JNN
interface S1 { fun l(): List<String>? }
fun jbs(x: JBS) { println(x.l()[0].length); println(x.m()[""]!![0].length); println(x.m()[""].size); println(x.a()[0].length) }
fun js(x: JS) { println(x.l()[0].length); println(x.m()[""]!![0].length); println(x.m()[""].size); println(x.a()[0].length) }
fun jo(x: JO) { println(x.l()[0].length); println(x.m()[""]!![0].length); println(x.m()[""].size); println(x.a()[0].length) }
fun jol(x: JOL) { println(x.l()[0].length); println(x.m()[""]!![0].length) }
fun jsl(x: JSL) { println(x.l()[0].length); println(x.l().first().length) }
fun jw(x: JW) { println(x.l()[0].length) }
fun ja(x: JA) { println(x.l()[0].length) }
fun jg(x: JG<String>) { println(x.l()[0].length); println(x.k<String>()[""]!!.length) }
fun jgs(x: JGS) { println(x.l()[0].length); println(x.k<Int>().values.first() + 1) }
fun c1(x: C1) { println(x.l()[0].length); println(x.m()[""].size); println(x.a()[0].length) }
fun c2(x: C2) { println(x.l()[0].length); println(x.m()[""].size); println(x.a()[0].length) }
fun c3(x: C3) { println(x.l()[0].length); println(x.a()[0].length) }
fun c4(x: C4) { println(x.l()[0].length) }
fun c5(x: C5) { println(x.l()[0].length) }
fun c6(x: C6) { println(x.l()[0].length) }
fun c7(x: C7) { println(x.l()[0].length) }
fun c8(x: C8) { println(x.l()?.add("")) }
fun main() {}
// CASE: parts of a result that are null and must not be
// FILE: JNulls.java
import java.util.*; public class JNulls implements Texts { public List<String> l() { List<String> l = new ArrayList<>(); l.add(null); return l; } public String[] a() { return new String[] { null }; } public Map<String, List<String>> m() { Map<String, List<String>> m = new HashMap<>(); m.put("", l()); return m; } }
// FILE: Main.kt
interface Texts { fun l(): MutableList<String>; fun a(): Array<String>; fun m(): Map<String, List<String>> }
fun check(what: String, f: () -> Any?) { println("$what: " + try { f() } catch (e: Exception) { e.javaClass.simpleName }) }
fun take(s: String) = "took $s"
fun ret(x: JNulls): String = x.l()[0]
fun main() {
    val x = JNulls()
    check("argument") { take(x.l()[0]) }
    check("variable") { val s: String = x.l()[0]; s }
    check("result") { ret(x) }
    check("loop") { var r = ""; for (s in x.l()) r += take(s); r }
    check("array") { val s: String = x.a()[0]; s }
    check("nested") { val s: String = x.m()[""]!![0]; s }
    check("map") { x.l().map { take(it) } }
    check("first") { take(x.l().first()) }
    check("Kotlin's") { val s: Texts = x; take(s.l()[0]) }
}
// CASE: default values of the one with the most specific result
// FILE: JD.java
import java.util.*; public class JD implements D { public List<String> d(int n) { List<String> l = new ArrayList<>(); l.add(n == 1 ? null : "n" + n); return l; } }
// FILE: JI.java
import java.util.*; public interface JI extends D { List<String> d(int n); }
// FILE: Main.kt
interface D { fun d(n: Int = 1): MutableList<String?> }
interface T { fun d(n: Int): List<String?> }
interface P { fun q(n: Int = 2, s: String = "s"): Any }
interface Q { fun q(n: Int, s: String): String }
class C : T, JD()
class C2 : JD(), T
class C3 : T, JI { override fun d(n: Int): MutableList<String?> = mutableListOf("own $n") }
abstract class C4 : P, Q
class C5 : C4() { override fun q(n: Int, s: String) = "$n $s" }
interface C6 : T, JI
fun six(x: C6) = x.d()[0]
fun main() {
    println(C().d()); println(C().d(3)); println(C2().d()); println(C().d()[0]?.length)
    println(C3().d()); println(six(C3().let { o -> object : C6 { override fun d(n: Int) = o.d(n) } }))
    val x: C4 = C5(); println(x.q().length); println(x.q(s = "t").length); println(x.q(3))
}
