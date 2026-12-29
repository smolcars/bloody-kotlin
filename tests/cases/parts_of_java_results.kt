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
fun c8(x: C8) { println(x.l().add("")) }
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
// CASE: a mutable collection of Kotlin beside a read-only one
// FILE: org/jetbrains/annotations/Nullable.java
package org.jetbrains.annotations; import java.lang.annotation.*; @Retention(RetentionPolicy.CLASS) @Target({ElementType.METHOD, ElementType.PARAMETER, ElementType.FIELD, ElementType.TYPE_USE}) public @interface Nullable {}
// FILE: JB.java
import java.util.*; public class JB implements R, N { public List<String> l() { return new ArrayList<>(); } public List<String> o() { return new ArrayList<>(); } }
// FILE: JC.java
import java.util.*; public class JC implements S { public List<String> l() { return new ArrayList<>(); } public Map<String, String> m() { return new HashMap<>(); } public Iterator<String> i() { return new ArrayList<>(Arrays.asList("i")).iterator(); } public Set<String> n() { return new HashSet<>(); } }
// FILE: JG.java
import java.util.*; public class JG implements G<String> { public List<String> g(String s) { return new ArrayList<>(Arrays.asList(s)); } }
// FILE: JI.java
import java.util.*; public interface JI extends S { List<String> l(); Map<String, String> m(); Iterator<String> i(); Set<String> n(); }
// FILE: JN.java
import java.util.*; import org.jetbrains.annotations.*; public class JN implements S, N { @Nullable public List<String> l() { return new ArrayList<>(); } @Nullable public Map<String, String> m() { return null; } public Iterator<String> i() { return null; } public Set<String> n() { return null; } @Nullable public List<String> o() { return new ArrayList<>(); } }
// FILE: Main.kt
interface S { fun l(): MutableList<String>?; fun m(): MutableMap<String, String>?; fun i(): MutableIterator<String>?; fun n(): MutableSet<String?>? }
interface T { fun l(): List<String>?; fun m(): Map<String, String>?; fun i(): Iterator<String>?; fun n(): Set<String?>? }
interface N { fun o(): MutableList<String> }
interface O { fun o(): List<String> }
interface R { fun l(): Collection<String>?; fun o(): List<String>? }
interface G<X> { fun g(x: X): MutableList<X>? }
interface H { fun g(x: String): List<String>? }
interface A : T, JI
class AC : JC(), A
class C : T, JC()
class D : JC(), T
class E : T, O, JN()
class F : O, JB()
class K : H, JG()
class L : H, JG() { override fun g(x: String): MutableList<String>? = super<JG>.g(x) }
fun a(x: A): String { val l = x.l(); l?.add("l"); val m = x.m(); m?.put("k", "v"); val i = x.i(); i?.next(); i?.remove(); val n = x.n(); n?.add(null); return "$l $m $n" }
fun main() {
    println(a(AC()))
    val c = C().l(); c?.add("c"); println(c)
    val d = D().l(); d?.add("d"); println(d)
    val e = E().l(); e?.add("e"); println(e)
    val o = E().o(); o.add("o"); println(o)
    val f = F().o(); f.add("f"); println(f)
    val k = K().g("k"); k?.add("g"); println(k)
    val l = L().g("l"); l?.add("g"); println(l)
    val s: List<String>? = C().l(); println(s)
    println(C().l()?.let { it += "x"; it }); println(C().l().orEmpty().size)
}
// CASE: named arguments for a Java method
// FILE: JC.java
public class JC implements S { public java.util.List<String> l(int n, String k) { return new java.util.ArrayList<>(java.util.Arrays.asList(n + k)); } }
// FILE: JI.java
public interface JI extends S { java.util.List<String> l(int n, String k); }
// FILE: Main.kt
interface S { fun l(n: Int, k: String): MutableList<String> }
interface T { fun l(n: Int, k: String): List<String> }
interface A : T, JI { fun own() = l(n = 1, k = "own") }
open class C : T, JC() { fun own() = l(k = "own", n = 2); fun qualified() = this.l(k = "this", n = 3); inner class I { fun outer() = l(k = "outer", n = 4) } }
class P : JC() { fun own() = l(k = "own", n = 5) }
interface D : JI, T
class AI : JC(), A
fun a(x: A) = x.l(k = "a", n = 6)
fun b(x: C) = x.l(k = "b", n = 7)
fun c(x: D) = x.l(k = "c", n = 8)
fun d(x: JI) = x.l(k = "d", n = 9)
fun e(x: A) = with(x) { l(k = "e", n = 10) }
fun A.f() = l(k = "f", n = 11)
fun JI.g() = l(k = "g", n = 12)
fun JC.h() = l(k = "h", n = 13)
fun C.i() = l(k = "i", n = 14)
class DI : JC(), D
fun main() {
    val x = AI()
    println(x.own()); println(C().own()); println(C().qualified()); println(C().I().outer()); println(P().own())
    println(a(x)); println(b(C())); println(c(DI())); println(d(x)); println(e(x)); println(x.f()); println(x.g()); println(x.h()); println(C().i())
    a(x).add(""); b(C()).add(""); c(DI()).add(""); e(x).add("")
    println(object : C() { fun q() = l(k = "q", n = 15) }.q())
    println(object : C() { fun q() = super.l(k = "q", n = 16) }.q())
}
// CASE: ambiguous names of parameters of a Java method
// NAMES:
// FILE: JD.java
public interface JD extends S, S2 { java.util.List<String> l(int n, String k); }
// FILE: JI.java
public interface JI extends S { java.util.List<String> l(int n, String k); }
// FILE: JP.java
public interface JP { java.util.List<String> l(int n, String k); }
// FILE: Main.kt
interface S { fun l(n: Int, k: String): MutableList<String> }
interface S2 { fun l(m: Int, k: String): MutableList<String> }
interface T { fun l(n: Int, k: String): List<String> }
interface T2 { fun l(m: Int, k: String): List<String> }
interface A : T2, JI { fun own() = l(n = 1, k = "own"); fun own2() = l(m = 1, k = "own") }
interface B : T, JD { fun own() = l(n = 1, k = "own"); fun own2() = l(m = 1, k = "own") }
interface C : T, JP { fun own() = l(n = 1, k = "own") }
interface D : JP { fun own() = l(n = 1, k = "own") }
fun a(x: A) { x.l(n = 1, k = ""); x.l(m = 1, k = "") }
fun b(x: B) { x.l(n = 1, k = ""); x.l(m = 1, k = "") }
fun c(x: C) { x.l(n = 1, k = "") }
fun d(x: D) { x.l(n = 1, k = "") }
fun A.e() { l(n = 1, k = ""); l(m = 1, k = "") }
fun B.f() { l(n = 1, k = ""); l(m = 1, k = "") }
fun main() {}
