// The type of a Java method's result or parameter where the methods that it overrides, or those beside it in a class that inherits it, say different things.
// FILE: Shared.kt
interface N { fun f(): String? }
interface S { fun f(): String }
interface G<T> { fun i(): T; fun h(): T? }
interface PN { fun q(x: String) }
interface PQ { fun q(x: String?) }
interface X1 : JIN, S
interface X2 : S, JIN
interface X3 : N, JINN
interface X4 : JINN, N
abstract class X5 : Un(), N
abstract class X6 : JG1<String>(), G<String>
abstract class X7 : JG1<String?>(), G<String?>
abstract class X8 : Conf(), N
abstract class X9 : Conf(), S
abstract class Y1 : JB(), JIN
abstract class Y2 : JB(), JINN
abstract class Y3 : JB(), JMk
interface Y4 : JIU, N
interface KM : N { override fun f(): String }
abstract class Y5 : JB(), KM, N
abstract class Y6 : JBKM()
abstract class KC : JQ(), PN
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations; import java.lang.annotation.*; @Retention(RetentionPolicy.CLASS) @Target({ElementType.METHOD, ElementType.PARAMETER, ElementType.FIELD, ElementType.TYPE_USE}) public @interface NotNull {}
// FILE: org/jetbrains/annotations/Nullable.java
package org.jetbrains.annotations; import java.lang.annotation.*; @Retention(RetentionPolicy.CLASS) @Target({ElementType.METHOD, ElementType.PARAMETER, ElementType.FIELD, ElementType.TYPE_USE}) public @interface Nullable {}
// FILE: org/jspecify/annotations/NullMarked.java
package org.jspecify.annotations;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME) @Target({ElementType.TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.PACKAGE, ElementType.MODULE})
public @interface NullMarked {}
// FILE: org/jspecify/annotations/NullUnmarked.java
package org.jspecify.annotations;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME) @Target({ElementType.TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.PACKAGE, ElementType.MODULE})
public @interface NullUnmarked {}
// FILE: A.java
import org.jetbrains.annotations.*; public abstract class A implements I { public @Nullable String f(){return null;} public void q(@NotNull String x){} }
// FILE: B.java
public interface B extends I { }
// FILE: Conf.java
import org.jetbrains.annotations.*; public abstract class Conf implements S { public @Nullable String f(){return null;} }
// FILE: ConfN.java
public abstract class ConfN extends Conf implements N { }
// FILE: ConfS.java
public abstract class ConfS extends Conf implements S { }
// FILE: Dia.java
import org.jetbrains.annotations.*; public abstract class Dia extends A implements B { public @Nullable String f(){return null;} }
// FILE: Dia2.java
import org.jetbrains.annotations.*; public abstract class Dia2 extends A implements B { public void q(@NotNull String x){} }
// FILE: I.java
import org.jetbrains.annotations.*; public interface I { @NotNull String f(); void q(@Nullable String x); }
// FILE: JB.java
public abstract class JB { public String f(){return null;} }
// FILE: JBIN.java
public abstract class JBIN extends JB implements JIN { }
// FILE: JBKM.java
public abstract class JBKM extends JB implements KM, N { }
// FILE: JBMk.java
public abstract class JBMk extends JB implements JMk { }
// FILE: JG1.java
public abstract class JG1<T> implements G<T> { public T i(){return null;} public T h(){return null;} }
// FILE: JIN.java
import org.jetbrains.annotations.*; public interface JIN { @Nullable String f(); }
// FILE: JINN.java
import org.jetbrains.annotations.*; public interface JINN { @NotNull String f(); }
// FILE: JIU.java
import org.jspecify.annotations.*; @NullUnmarked public interface JIU { String f(); }
// FILE: JMk.java
import org.jspecify.annotations.*; @NullMarked public interface JMk { String f(); }
// FILE: JNS.java
public interface JNS extends JIN, S { }
// FILE: JQ.java
public abstract class JQ { public void q(String x){} }
// FILE: M0.java
import org.jetbrains.annotations.*; public class M0 { public void q(@NotNull String x){} }
// FILE: M1.java
import org.jetbrains.annotations.*; public class M1 extends M0 { public void q(@Nullable String x){} }
// FILE: M2.java
import org.jetbrains.annotations.*; public class M2 extends M1 { public void q(@NotNull String x){} }
// FILE: Un.java
import org.jspecify.annotations.*; @NullUnmarked public abstract class Un { public String f(){return null;} }
// FILE: UnN.java
public abstract class UnN extends Un implements N { }
// FILE: W0.java
import org.jetbrains.annotations.*; public class W0 { public @NotNull Object f(){return "";} public void q(@Nullable String x){} }
// FILE: Wide.java
import org.jetbrains.annotations.*; public class Wide extends W0 { public @Nullable String f(){return null;} public void q(@NotNull String x){} }
// FILE: Wide2.java
public class Wide2 extends Wide { public String f(){return null;} }
// CASE: results of methods beside others
// NAMES:
// FILE: Main.kt
fun use(x1: X1, x2: X2, x3: X3, x4: X4, x5: X5, x6: X6, x7: X7, x8: X8, x9: X9, y1: Y1, y2: Y2, y3: Y3, y4: Y4, y5: Y5, y6: Y6, unn: UnN, cn: ConfN, cs: ConfS, jm: JBMk, jn: JBIN, js: JNS) {
    val a01: Unit = x1.f()
    val a02: Unit = x2.f()
    val a03: Unit = x3.f()
    val a04: Unit = x4.f()
    val a05: Unit = x5.f()
    val a06: Unit = x6.i()
    val a07: Unit = x7.i()
    val a08: Unit = x8.f()
    val a09: Unit = x9.f()
    val b01: Unit = y1.f()
    val b02: Unit = y2.f()
    val b03: Unit = y3.f()
    val b04: Unit = y4.f()
    val b05: Unit = y5.f()
    val b06: Unit = y6.f()
    val c01: Unit = unn.f()
    val c02: Unit = cn.f()
    val c03: Unit = cs.f()
    val c04: Unit = jm.f()
    val c05: Unit = jn.f()
    val c06: Unit = js.f()
}
fun main() {}
// CASE: types that annotations of Java disagree about
// NAMES:
// FILE: Main.kt
fun use(d: Dia, d2: Dia2, m2: M2, k: KC, w: Wide, w2: Wide2) {
    val a1: Unit = d.f()
    d2.q(null)
    m2.q(null)
    k.q(null)
    val a2: Unit = w.f()
    val a3: Unit = w2.f()
    w.q(null)
}
fun main() {}
// CASE: override of one of two methods whose parameters differ
// NAMES:
// FILE: Above.java
import org.jetbrains.annotations.*; public interface Above { Above foo(@NotNull String name); }
// FILE: Below.java
import org.jetbrains.annotations.*; public interface Below extends Above { @NotNull Below foo(@Nullable String name); }
// FILE: Main.kt
abstract class Kotlins : Above { override fun foo(name: String): Above = this }
abstract class First : Kotlins(), Below { abstract override fun foo(name: String?): Below }
abstract class Second : Below, Kotlins() { abstract override fun foo(name: String?): Below }
abstract class Third : Kotlins(), Below { abstract override fun foo(name: String): Below }
abstract class Neither : Kotlins(), Below
abstract class Other { open fun foo(name: String): Any = this }
abstract class Fourth : Other(), Below { abstract override fun foo(name: String?): Below }
fun useOther(a: Fourth) { val t: Unit = a.foo("") }
fun use(a: First, b: Below, c: Second) { a.foo(null); b.foo(null); c.foo(null); a.foo(""); c.foo(""); val t: Unit = a.foo("") }
fun main() {}
// CASE: results in a supertype that implements another interface
// NAMES:
// FILE: JP.java
public class JP { public String f() { return "p"; } }
// FILE: JPN.java
public class JPN extends JP implements N { }
// FILE: Main.kt
class A1 : JPN(), S
abstract class KA : JP(), N
class A2 : KA(), S
class A3 : JP(), N, S
interface NS : N, S
abstract class A4 : JPN(), NS
class A5(x: JPN) : N by x, S
abstract class A6 : KA(), N
fun main() {}
// CASE: overrides of functions without a declared type
// NAMES:
// FILE: JL.java
public class JL extends Later { public String f() { return null; } public String g() { return null; } public String h() { return null; } }
// FILE: Main.kt
fun a(x: JL) = x.f().length
fun b(x: JL) = x.g().length
fun c(x: JL) = x.h().length
fun d(x: JL): Unit = x.h()
open class Later { open fun f() = later(); open fun g(): String? = null; open fun h() = "" }
fun later(): String? = null
fun main() {}
// CASE: methods that a class's own function doesn't override
// NAMES:
// FILE: Above.java
import org.jetbrains.annotations.*; public interface Above { Above foo(@NotNull String name); }
// FILE: Below.java
import org.jetbrains.annotations.*; public interface Below extends Above { @NotNull Below foo(@Nullable String name); }
// FILE: Not.java
import org.jetbrains.annotations.*; public interface Not extends Above { Below foo(@NotNull String name); }
// FILE: Plain.java
public interface Plain { Below foo(String name); }
// FILE: Main.kt
abstract class Kotlins : Above { override fun foo(name: String): Above = this }
interface Anys { fun foo(name: String): Any }
interface Strings { fun foo(name: String): String }
abstract class A : Kotlins(), Plain { abstract override fun foo(name: String?): Below }
abstract class B : Plain, Kotlins() { abstract override fun foo(name: String?): Below }
abstract class C : Anys, Plain { abstract override fun foo(name: String?): Below }
abstract class D : Anys, Below { abstract override fun foo(name: String?): Below }
abstract class E : Anys, Not { abstract fun foo(name: String?): Any }
abstract class F : Not, Anys { abstract fun foo(name: String?): Any }
abstract class G : Kotlins(), Not { abstract fun foo(name: String?): Any }
abstract class H : Anys, Strings { abstract fun foo(name: String?): Any }
fun above(x: Above) {}
fun below(x: Below) {}
fun string(x: String) {}
fun a(x: A) { above(x.foo("")); below(x.foo("")); below(x.foo(null)) }
fun b(x: B) { above(x.foo("")); below(x.foo("")); below(x.foo(null)) }
fun c(x: C) { above(x.foo("")); below(x.foo(null)) }
fun d(x: D) { above(x.foo("")); below(x.foo(null)) }
fun e(x: E) { below(x.foo("")); below(x.foo(null)) }
fun f(x: F) { below(x.foo("")); below(x.foo(null)) }
fun g(x: G) { below(x.foo("")); below(x.foo(null)) }
fun h(x: H) { string(x.foo("")); string(x.foo(null)) }
fun main() {}
// CASE: results of other types beside those of Java
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// FILE: JS.java
public class JS { public String s() { return null; } public String t() { return null; } public String u() { return null; } public java.util.List<String> l() { return null; } }
// FILE: Main.kt
interface Nullable { fun s(): Any?; fun t(): CharSequence?; fun u(): String?; fun l(): Collection<String>? }
interface Present { fun s(): Any; fun t(): CharSequence; fun u(): String; fun l(): Collection<String> }
abstract class A : JS(), Nullable
abstract class B : JS(), Present
abstract class C : Nullable, Present
fun a(a: A) {
    println(a.s().length)
    println(a.t().length)
    println(a.u().length)
    println(a.l().size)
}
fun b(b: B) {
    println(b.s() ?: 1)
    println(b.t() ?: 1)
    println(b.u() ?: 1)
    println(b.l() ?: 1)
}
fun c(c: C) { println(c.s() ?: 1); println(c.u().length) }
fun main() {}
// CASE: a Java method that overrides the best of the others
// NAMES:
// FILE: All.java
public interface All extends Some { String v(); java.util.List<String> l(); java.util.Iterator<String> it(); java.util.Map<String, String> m(); Integer n(); }
// FILE: Base.java
public abstract class Base implements Some { public String v() { return null; } public java.util.List<String> l() { return null; } public java.util.Iterator<String> it() { return null; } public java.util.Map<String, String> m() { return null; } public Integer n() { return null; } }
// FILE: Raw.java
import java.util.*; public interface Raw extends Nulls { List<String> l(); Iterator<String> it(); String[] a(); Collection<List<String>> n(); }
// FILE: Generic.java
public abstract class Generic { public <T> T g() { return null; } }
// FILE: Main.kt
interface Some { fun v(): String; fun l(): MutableList<String>; fun it(): MutableIterator<String>; fun m(): MutableMap<String, String>; fun n(): Int }
interface Less { fun v(): String?; fun l(): List<String>?; fun it(): Iterator<String>?; fun m(): Map<String, String>?; fun n(): Int? }
interface OrNull { fun <T> g(): T? }
interface Nulls { fun l(): MutableList<String?>; fun it(): MutableIterator<String?>; fun a(): Array<String?>; fun n(): MutableCollection<List<String?>> }
interface FewerNulls { fun l(): List<String?>; fun it(): Iterator<String?>; fun a(): Any; fun n(): Collection<List<String?>> }
interface T1 : Less, All
interface T2 : All, Less
abstract class T3 : Base(), Less
abstract class T4 : Generic(), OrNull
interface T5 : FewerNulls, Raw
fun a(x: T1) { x.v().length; x.l().add(""); x.it().remove(); x.m().clear(); x.n() + 1 }
fun b(x: T2) { x.v().length; x.l().add(""); x.it().remove(); x.m().clear(); x.n() + 1 }
fun c(x: T3) { x.v().length; x.l().add(""); x.it().remove(); x.m().clear(); x.n() + 1 }
fun d(x: T4) = x.g<String>().length
fun e(x: T5) { println(x.l()[0].length); println(x.it().next().length); println(x.a()[0].length); println(x.n().first()[0].length) }
fun main() {}
// CASE: the one of the inherited methods that a call takes
// FILE: Above.java
import org.jetbrains.annotations.*; public interface Above { Above foo(@NotNull String name); }
// FILE: Below.java
import org.jetbrains.annotations.*; public interface Below extends Above { @NotNull Below foo(@NotNull String name); }
// FILE: Lower.java
import org.jetbrains.annotations.*; public interface Lower extends Below { @NotNull Lower foo(@NotNull String name); }
// FILE: Made.java
public class Made extends Both { public Lower foo(String name) { return this; } }
// FILE: Compared.java
public interface Compared<T> { Object compare(java.util.List<T> with); }
// FILE: ComparedToo.java
public interface ComparedToo<T> extends Compared<T> { Object compare(java.util.List<T> with); }
// FILE: Main.kt
interface Names { operator fun iterator(): Iterator<String> }
class NameList : AbstractMutableList<String>(), Names {
    private val all = arrayListOf("a", "b")
    override val size: Int get() = all.size
    override fun get(index: Int): String = all[index]
    override fun set(index: Int, element: String): String = all.set(index, element)
    override fun removeAt(index: Int): String = all.removeAt(index)
    override fun add(index: Int, element: String) { all.add(index, element) }
}
abstract class Anything : Above { abstract fun foo(name: String?): Any }
abstract class Both : Anything(), Below, Lower
abstract class OfTexts : Compared<String> { override fun compare(with: List<String>): Any = "texts $with" }
class Texts : OfTexts(), ComparedToo<String>
fun which(x: Any) = println("Any")
fun which(x: Above) = println("Above")
fun which(x: Below) = println("Below")
fun which(x: Lower) = println("Lower")
fun main() {
    val names = NameList()
    val i = names.iterator()
    println(i.next())
    i.remove()
    println(names)
    val both: Both = Made()
    which(both.foo(""))
    which(both.foo(null))
    val compare = Texts()::compare
    println(compare(listOf("a")))
    println(Texts().compare(listOf("b")))
}
// CASE: parts of a result that can be null
// NAMES:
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
