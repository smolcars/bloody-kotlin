// Expressions whose branches have a non-public common superclass, both from another package (AbstractStringBuilder) and from the same package.
// CASE: different package
fun pickRun(b: Boolean): String = run { if (b) return@run StringBuilder("a"); StringBuffer("b") }.toString()
fun pickIf(b: Boolean): String = (if (b) StringBuilder("c") else StringBuffer("d")).toString()
fun pickHash(b: Boolean): Boolean = run { if (b) return@run StringBuilder("e"); StringBuffer("f") }.hashCode() != 0
fun pickCharSeq(b: Boolean): CharSequence = run { if (b) return@run StringBuilder("gh"); StringBuffer("ij") }
fun pickCharSeqLoop(b: Boolean): Int {
    val z = if (b) StringBuilder("ab") else StringBuffer("cde")
    for (i in 0..1) {}
    val cs: CharSequence = z
    return cs.length
}
internal inline fun sbStr(b: Boolean): String = (if (b) StringBuilder("a") else StringBuffer("b")).toString()
fun main() {
    println(pickRun(true) + pickRun(false))
    println(pickIf(true) + pickIf(false))
    println("${pickHash(true)} ${pickHash(false)}")
    println("${pickCharSeq(true).length}:${pickCharSeq(false).length}:${pickCharSeqLoop(true)}:${pickCharSeqLoop(false)}:${sbStr(true)}${sbStr(false)}")
}
// CASE: different package with public superclass
// FILE: p/Top.java
package p;
public class Top { public String top() { return "top"; } }
// FILE: p/Base.java
package p;
abstract class Base extends Top {
    public String fld = "bf";
    public String hi() { return "hi"; }
}
// FILE: p/X.java
package p;
import java.io.Serializable;
public class X extends Base implements Serializable { @Override public String hi() { return "X"; } }
// FILE: p/Y.java
package p;
import java.io.Serializable;
public class Y extends Base implements Serializable { @Override public String hi() { return "Y"; } }
// FILE: Main.kt
import p.*
fun loopHash(b: Boolean): Boolean {
    val z = if (b) X() else Y()
    for (i in 0..1) {}
    return z.hashCode() != 0
}
fun loopTop(b: Boolean): String {
    val z = if (b) X() else Y()
    for (i in 0..1) {}
    val t: Top = z
    return t.top()
}
fun reassignedHash(b: Boolean): Boolean {
    var z = if (b) X() else Y()
    if (!b) z = Y()
    return z.hashCode() != 0
}
fun tryHash(b: Boolean): Boolean {
    val z = try { if (b) X() else Y() } catch (_: Exception) { X() }
    return z.hashCode() != 0
}
fun capturedHash(b: Boolean): Boolean {
    val z = if (b) X() else Y()
    val f = { z.hashCode() != 0 }
    return f()
}
fun capturedVar(b: Boolean): Boolean {
    var z = if (b) X() else Y()
    val f = { z = Y(); z.hashCode() != 0 }
    return f()
}
fun capturedObj(b: Boolean): Boolean {
    val z = if (b) X() else Y()
    val o = object { fun h() = z.hashCode() != 0 }
    return o.h()
}
fun capturedLocal(b: Boolean): Boolean {
    val z = if (b) X() else Y()
    class L { fun h() = z.hashCode() != 0 }
    return L().h()
}
fun main() {
    println("${loopHash(true)}:${loopHash(false)}:${loopTop(true)}:${loopTop(false)}")
    println("${reassignedHash(true)}:${reassignedHash(false)}:${tryHash(true)}:${capturedHash(false)}")
    println("${capturedVar(true)}:${capturedObj(true)}:${capturedLocal(true)}")
}
// CASE: same package
// FILE: q/IF.java
package q;
public interface IF {
    String ab();
    default String dn() { return "dn"; }
}
// FILE: q/Top.java
package q;
public class Top {
    public String f = "tf";
    public String top() { return "top"; }
}
// FILE: q/Base.java
package q;
abstract class Base extends Top implements IF {
    public String fld = "bf";
    private String nm = "bn";
    public static String st() { return "st"; }
    public String hi() { return "hi"; }
    public String getName() { return nm; }
    public void setName(String s) { nm = s; }
}
// FILE: q/X.java
package q;
import java.io.Serializable;
public class X extends Base implements Serializable {
    @Override public String hi() { return "X"; }
    @Override public String ab() { return "abX"; }
}
// FILE: q/Y.java
package q;
import java.io.Serializable;
public class Y extends Base implements Serializable {
    @Override public String hi() { return "Y"; }
    @Override public String ab() { return "abY"; }
}
// FILE: q/Caller.java
package q;
public class Caller { public static String callDirect(boolean b) { return MainKt.hiPlainDirect(b); } }
// FILE: Main.kt
package q
fun hi(b: Boolean) = (if (b) X() else Y()).hi()
fun hiRun(b: Boolean) = run { if (b) return@run X(); Y() }.hi()
fun lst() = listOf(X(), Y())[0].hi()
fun top(b: Boolean) = (if (b) X() else Y()).top()
@JvmName("hiPlainDirect")
internal fun hiPlain(b: Boolean) = (if (b) X() else Y()).hi()
private inline fun hiInl(b: Boolean) = (if (b) X() else Y()).hi()
private fun takeBase(b: Base): String = b.hi()
fun passBase(b: Boolean): String {
    val z = if (b) X() else Y()
    for (i in 0..1) {}
    return takeBase(z)
}
fun objPlain(b: Boolean): Any {
    val z = if (b) X() else Y()
    return object { override fun toString() = z.hi() }
}
private inline fun objPriv(b: Boolean): Any {
    val z = if (b) X() else Y()
    return object { override fun toString() = z.hi() }
}
internal inline fun hiPublicSub(x: X) = "${x.hi()}:${x.name}:${x.fld}:${x.f}:${X.st()}"
fun sameInterface(b: Boolean): String {
    val z = if (b) X() else Y()
    val r = z::ab
    val w = with(z) { ab() + dn() }
    val s: java.io.Serializable = if (b) X() else Y()
    val sc = if (s is Base) s.ab() + s.dn() else "no"
    val ls = listOf(X(), Y()).map { it.ab() }.joinToString(",")
    return "${z.ab()}:${z.dn()}:${r()}:$w:$sc:$ls"
}
fun sameObjMethods(b: Boolean): String {
    val z = if (b) X() else Y()
    val r = z::toString
    return "${z.hashCode() == z.hashCode()}:${z.equals(z)}:${r().isNotEmpty()}"
}
fun sameFields(b: Boolean): String {
    val z = if (b) X() else Y()
    val r = z::fld
    val before = "${z.fld}:${z.f}:${r.get()}"
    z.fld = "w"
    z.f += "!"
    val zNull: Base? = if (b) X() else null
    val lam = { z.fld + ":" + z.f }
    val w = with(z) { fld = "w2"; fld + top() }
    return "$before:${lam()}:${zNull?.fld}:$w"
}
fun sameProps(b: Boolean): String {
    val z = if (b) X() else Y()
    val a = z.name
    z.name = "k"
    z.name += "!"
    return "$a:${z.name}"
}
fun sameSmart(b: Boolean): String {
    val a: Any = if (b) X() else Y()
    val r1 = if (a is Base && a is java.io.Serializable) a.hi() + a.fld else "no"
    val s: java.io.Serializable = if (b) X() else Y()
    val r2 = if (s is Base) s.hi() + s.fld else "no"
    return "$r1:$r2"
}
fun main() {
    println("${hi(true)}${hi(false)}:${hiRun(true)}${hiRun(false)}:${lst()}:${top(true)}:${hiInl(true)}${hiInl(false)}:${Caller.callDirect(true)}${Caller.callDirect(false)}:${hiPublicSub(X())}")
    println("${passBase(true)}${passBase(false)}:${objPlain(true)}${objPriv(false)}")
    println("${sameObjMethods(true)}:${sameFields(true)}:${sameProps(false)}:${sameSmart(true)}:${sameSmart(false)}:${sameInterface(true)}:${sameInterface(false)}")
}
// CASE: cross-package inline objects and suspend lambdas
// FILE: p/Top.java
package p;
public class Top { public String top() { return "top"; } }
// FILE: p/Base.java
package p;
abstract class Base extends Top {
    public String fld = "bf";
    public String hi() { return "hi"; }
}
// FILE: p/X.java
package p;
import java.io.Serializable;
public class X extends Base implements Serializable { @Override public String toString() { return "X"; } }
// FILE: p/Y.java
package p;
import java.io.Serializable;
public class Y extends Base implements Serializable { @Override public String toString() { return "Y"; } }
// FILE: p/ItBase.java
package p;
abstract class ItBase {
    private int i = 0;
    public final boolean hasNext() { return i < 2; }
    public final int next() { return i++; }
}
// FILE: p/It.java
package p;
public class It extends ItBase {}
// FILE: p/Range.java
package p;
public class Range { public It iterator() { return new It(); } }
// FILE: P.kt
package p
import kotlin.coroutines.*
fun runS(b: suspend () -> String): String {
    var out = ""
    b.startCoroutine(object : Continuation<String> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(result: Result<String>) { out = result.getOrThrow() }
    })
    return out
}
inline fun objInP(b: Boolean): Any {
    val z = if (b) X() else Y()
    return object {
        override fun toString(): String {
            val t: Top = z
            return t.top() + z.toString()
        }
    }
}
inline fun suspInP(b: Boolean): String {
    val z = if (b) X() else Y()
    return runS { "s$z" }
}
internal inline fun readFldInP(x: X): String = x.fld
internal inline fun writeFldInP(x: X, v: String) { x.fld = v }
open class K : X() {
    internal inline fun rd(): String = fld
    internal inline fun lam(): String = listOf(1).map { fld }.toString()
    internal inline fun supRd(): String = super.fld
    internal inline fun supWr(v: String) { super.fld = v }
}
open class ShadowX : X() {
    val fld: String = "ownX"
    internal inline fun supRd(): String = super.fld
    internal inline fun supWr(v: String) { super.fld = v }
}
private class ShadowBase : Base() {
    val fld: String = "ownB"
    fun read(): String = super.fld
    fun write() { super.fld = "setB" }
}
fun shadowBaseTest(): String {
    val s = ShadowBase()
    val before = "${s.read()}:${s.fld}"
    s.write()
    return "$before:${s.read()}:${s.fld}"
}
internal inline fun loopRange(r: Range): String {
    var s = ""
    for (x in r) s += x
    return s
}
// FILE: R.kt
package r
import p.*
inline fun objInR(b: Boolean): Any {
    val z = if (b) X() else Y()
    return object { override fun toString() = "o$z" }
}
inline fun suspInR(b: Boolean): String {
    val z = if (b) X() else Y()
    return runS { "s$z" }
}
// FILE: CallFromP.kt
package p
import r.*
fun fromP(): String = "${objInR(true)}${objInR(false)}:${suspInR(true)}${suspInR(false)}"
// FILE: Main.kt
package r
import p.*
fun main() {
    val x = X()
    val before = readFldInP(x)
    writeFldInP(x, "after")
    val k = K()
    val k1 = "${k.rd()}:${k.lam()}:${k.supRd()}"
    k.supWr("sup")
    val sx = ShadowX()
    val sx1 = "${sx.supRd()}:${sx.fld}"
    sx.supWr("setX")
    println("${objInP(true)}${objInP(false)}:${suspInP(true)}${suspInP(false)}:${fromP()}:$before:${readFldInP(x)}:$k1:${k.rd()}:$sx1:${sx.supRd()}:${sx.fld}:${shadowBaseTest()}:${loopRange(Range())}")
}
// CASE: internal inline calling package-private superclass method
// REJECT: contains 'public/*package*/' type 'Base', but is accessed from 'internal' inline declaration
// FILE: q/Top.java
package q;
public class Top {
    public String f = "tf";
    public String top() { return "top"; }
}
// FILE: q/Base.java
package q;
import java.util.*;
import kotlin.reflect.KProperty;
abstract class Base extends Top implements Comparable<Base> {
    public String fld = "bf";
    private String nm = "bn";
    public static String st() { return "st"; }
    public String hi() { return "hi"; }
    public String getName() { return nm; }
    public void setName(String s) { nm = s; }
    public int get(int i) { return i; }
    public void set(int i, int v) {}
    public Iterator<Integer> iterator() { return Collections.singletonList(1).iterator(); }
    public boolean contains(int i) { return i == 0; }
    public String getValue(Object o, KProperty<?> p) { return "gv"; }
    @Override public int compareTo(Base o) { return 0; }
}
// FILE: q/X.java
package q;
import java.io.Serializable;
public class X extends Base implements Serializable {}
// FILE: q/Y.java
package q;
import java.io.Serializable;
public class Y extends Base implements Serializable {}
// FILE: Main.kt
package q
internal inline fun hiInl(b: Boolean) = (if (b) X() else Y()).hi()
internal inline fun topInl(b: Boolean) = (if (b) X() else Y()).top()
internal inline fun fldInl(b: Boolean) = (if (b) X() else Y()).fld
internal inline fun topFldInl(b: Boolean) = (if (b) X() else Y()).f
internal inline fun propInl(b: Boolean) = (if (b) X() else Y()).name
internal inline fun setPropInl(b: Boolean) { (if (b) X() else Y()).name = "a" }
internal inline fun setFldInl(b: Boolean) { (if (b) X() else Y()).fld = "a" }
internal inline fun hashInl(b: Boolean) = (if (b) X() else Y()).hashCode()
internal inline fun strInl(b: Boolean) = (if (b) X() else Y()).toString()
internal inline fun getInl(b: Boolean) = (if (b) X() else Y())[0]
internal inline fun setIdxInl(b: Boolean) { (if (b) X() else Y())[0] = 1 }
internal inline fun forInl(b: Boolean) { for (x in (if (b) X() else Y())) { println(x) } }
internal inline fun whenInl(b: Boolean) = when (0) { in (if (b) X() else Y()) -> 1; else -> 0 }
internal inline fun cmpInl(b: Boolean) = (if (b) X() else Y()) < X()
internal inline fun stInl() = Base.st()
internal inline fun stRefInl() = Base::st
internal inline fun delegateInl(b: Boolean): String { val z = if (b) X() else Y(); val q by z; return q }
