// Nulls from Java and from unchecked casts: checks, casts, and conversions matching kotlinc.
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
import java.lang.annotation.*;
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD, ElementType.PARAMETER, ElementType.FIELD, ElementType.TYPE_USE})
public @interface NotNull {}

// FILE: J.java
import java.util.*;
import java.util.stream.*;
import org.jetbrains.annotations.NotNull;
public class J<T> {
    public interface F<T> { void run(T t); }
    public interface I { String toString(); }
    public interface INotNull { @NotNull String toString(); }
    public static class S { @Override public String toString() { return null; } }
    public static class IImpl implements I { @Override public String toString() { return null; } }
    public static class INotNullImpl implements INotNull { @Override public String toString() { return null; } }
    public static class NullList extends AbstractList<String> {
        @Override public String get(int i) { return "a"; }
        @Override public int size() { return 1; }
        @Override public Stream<String> stream() { return null; }
        @Override public Stream<String> parallelStream() { return null; }
        @Override public Spliterator<String> spliterator() { return null; }
    }
    public static Object value = null;
    public static <T> T get() { return (T) value; }
    public static <T> T id(T t) { return t; }
    public List<T> list() { return Collections.singletonList(null); }
    public T getInst() { return null; }
    public static <T> void callF(F<T> f) { f.run(null); }
    @NotNull public static String nn() { return null; }
    @NotNull public static String nnOk() { return "ok"; }
    @NotNull public static Integer nnInt() { return null; }
    @NotNull public static Integer nnIntOk() { return 7; }
    @NotNull public static Long nnLong() { return null; }
    @NotNull public static Boolean nnBool() { return null; }
    @NotNull public static Character nnChar() { return null; }
    @NotNull public static Double nnDouble() { return null; }
    public static I makeI() { return new IImpl(); }
    public static INotNull makeINotNull() { return new INotNullImpl(); }
    public static S makeS() { return new S(); }
    public static List<String> nullStreamList() { return new NullList(); }
}

// CASE: Java null for type argument Unit
// FILE: Main.kt
fun main() {
    J.value = null
    val j = J<Unit>()
    println("list0: ${j.list()[0]}")
    val l0 = j.list()[0]
    println("l0: $l0")
    J.callF(J.F<Unit> { x -> println("F: $x") })
    val u: Unit = j.getInst()
    println("u: $u")
    val u2: Unit = J.get()
    println("u2: $u2")
    println("direct: ${j.getInst()}")
}

// CASE: unused branches keep null checks and erased casts
// FILE: Main.kt
fun <T> kget(): T = J.get()
fun fIfIf(c: Boolean, d: Boolean) { if (c) { if (d) J.get() else "a" } else "b" }
fun fIfWhen(c: Boolean, n: Int) { if (c) { when (n) { 1 -> J.get(); else -> "a" } } else "b" }
fun fIfTry(c: Boolean) { if (c) { try { J.get() } catch (e: IllegalStateException) { "a" } } else "b" }
fun fIfTryFinally(c: Boolean) { if (c) { try { J.get() } finally {} } else "b" }
fun fWhenIf(c: Boolean, n: Int) { when (n) { 1 -> if (c) J.get() else "a"; else -> "b" } }
fun fWhenTryFinally(n: Int) { when (n) { 1 -> try { J.get() } finally {}; else -> "b" } }
fun fTryIf(c: Boolean) { try { if (c) J.get() else "a" } catch (e: IllegalStateException) { "b" } }
fun fKgetNonNull(c: Boolean) { if (c) kget() else "b" }
fun fKgetNullable(c: Boolean) { if (c) kget() else null as String? }
fun fJgetNullable(c: Boolean) { if (c) J.get() else null as String? }
fun fJgetNonNull(c: Boolean) { if (c) J.get() else "b" }
fun fJgetNull(c: Boolean) { if (c) J.get() else null }
fun fKgetNull(c: Boolean) { if (c) kget() else null }
fun fWhenJgetNullable(n: Int) { when (n) { 1 -> J.get(); else -> null as String? } }
fun fTryJgetNullable() { try { J.get() } catch (e: IllegalStateException) { null as String? } }
fun runSafe(name: String, f: () -> Unit) {
    val r = try { f(); "ok" } catch (e: Throwable) { e.javaClass.simpleName }
    println("$name: $r")
}
fun main() {
    for (v in listOf<Any?>(null, 123)) {
        J.value = v
        val tag = if (v == null) "null" else "int"
        runSafe("$tag if-if") { fIfIf(true, true) }
        runSafe("$tag if-when") { fIfWhen(true, 1) }
        runSafe("$tag if-try") { fIfTry(true) }
        runSafe("$tag if-try-fin") { fIfTryFinally(true) }
        runSafe("$tag when-if") { fWhenIf(true, 1) }
        runSafe("$tag when-try-fin") { fWhenTryFinally(1) }
        runSafe("$tag try-if") { fTryIf(true) }
        runSafe("$tag kget-nonnull") { fKgetNonNull(true) }
        runSafe("$tag kget-nullable") { fKgetNullable(true) }
        runSafe("$tag jget-nullable") { fJgetNullable(true) }
        runSafe("$tag jget-nonnull") { fJgetNonNull(true) }
        runSafe("$tag jget-null") { fJgetNull(true) }
        runSafe("$tag kget-null") { fKgetNull(true) }
        runSafe("$tag when-jget-nullable") { fWhenJgetNullable(1) }
        runSafe("$tag try-jget-nullable") { fTryJgetNullable() }
    }
}

// CASE: Java generic call beside Unit branch
// FILE: Main.kt
fun f(c: Boolean) {
    val x = if (c) J.get() else Unit
    println("x($c)=$x")
    val y: Any? = if (c) J.get() else Unit
    println("y($c)=$y")
    println("direct($c)=${if (c) J.get() else Unit}")
    val z = if (c) J.get<Unit>() else Unit
    println("z($c)=$z")
}
fun main() {
    J.value = null
    f(true); f(false)
    J.value = "hi"
    try { f(true) } catch (e: ClassCastException) { println("CCE") }
    f(false)
}

// CASE: unchecked cast to Nothing nullable toString
// FILE: Main.kt
class Box<T>(val v: T)
@Suppress("UNCHECKED_CAST")
fun <T> cast(a: Any?): T = a as T
fun runSafe(name: String, f: () -> Any?) {
    val r = try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }
    println("$name: $r")
}
@Suppress("UNCHECKED_CAST")
fun main() {
    val b = Box("hi") as Box<Nothing?>
    runSafe("box-toString") { b.v.toString() }
    runSafe("list-toString") { (listOf("hi") as List<Nothing?>)[0].toString() }
    runSafe("cast-toString") { cast<Nothing?>("hi").toString() }
    J.value = "hi"
    runSafe("jget-toString") { J.get<Nothing?>().toString() }
}

// CASE: Java non-null results through generics, boxed primitives and getOrPut
// FILE: Main.kt
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
fun <T> id(x: T): T = x
fun runSafe(name: String, f: () -> Any?) {
    val r = try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }
    println("$name: $r")
}
fun main() {
    runSafe("id-str") { val s: String = id(J.nn()); s }
    runSafe("id-any") { val a: Any? = id(J.nn()); a }
    runSafe("list0-str") { val s: String = listOf(J.nn())[0]; s }
    runSafe("list0-any") { val a: Any? = listOf(J.nn())[0]; a }
    runSafe("also-str") { val s: String = J.nn().also { }; s }
    runSafe("also-any") { val a: Any? = J.nn().also { }; a }
    val lock = ReentrantLock()
    runSafe("withLock-str") { val s: String = lock.withLock { J.nn() }; s }
    runSafe("withLock-any") { val a: Any? = lock.withLock { J.nn() }; a }
    runSafe("returnRun-str") { val s: String = run { return@run J.nn() }; s }
    runSafe("returnRun-any") { val a: Any? = run { return@run J.nn() }; a }
    runSafe("elvis-null") { J.nnInt() ?: 3 }
    runSafe("elvis-ok") { J.nnIntOk() ?: 3 }
    runSafe("eq-null-1") { J.nnInt() == 1 }
    runSafe("eq-1-null") { 1 == J.nnInt() }
    runSafe("neq-null-1") { J.nnInt() != 1 }
    runSafe("eq-null-null") { J.nnInt() == J.nnInt() }
    runSafe("eq-ok-7") { J.nnIntOk() == 7 }
    runSafe("eq-long-null") { J.nnLong() == 1L }
    runSafe("eq-bool-null") { J.nnBool() == true }
    runSafe("eq-char-null") { J.nnChar() == 'a' }
    runSafe("eq-double-null") { J.nnDouble() == 1.0 }
    runSafe("let-any") { val a: Any? = J.nnInt().let { it }; a }
    runSafe("let-int") { val n: Int = J.nnInt().let { it }; n }
    runSafe("let-plus") { J.nnInt().let { it + 1 } }
    runSafe("let-elvis") { J.nnInt().let { it ?: 3 } }
    runSafe("with-any") { val a: Any? = with(J.nnInt()) { this }; a }
    runSafe("with-int") { val n: Int = with(J.nnInt()) { this }; n }
    runSafe("getOrPut-inferred-unused") {
        val m = mutableMapOf("a" to J.nnOk())
        m.getOrPut("k") { J.nn() }
        "done"
    }
    runSafe("getOrPut-inferred-any") {
        val m = mutableMapOf("a" to J.nnOk())
        val v: Any? = m.getOrPut("k") { J.nn() }
        v
    }
    runSafe("getOrPut-inferred-str") {
        val m = mutableMapOf("a" to J.nnOk())
        val v: String = m.getOrPut("k") { J.nn() }
        v
    }
    runSafe("getOrPut-explicit-unused") {
        val m = mutableMapOf<String, String>()
        m.getOrPut("k") { J.nn() }
        "done"
    }
    runSafe("getOrPut-explicit-any") {
        val m = mutableMapOf<String, String>()
        val v: Any? = m.getOrPut("k") { J.nn() }
        v
    }
}

// CASE: variable of type parameter T after Java id calls
// FILE: Main.kt
fun <T> fDirect(t: T): Any { var p: T = t; p = J.id(J.id(t)); return p }
fun <T> fTry(t: T): Any { var p: T = t; p = J.id(J.id(t)); return try { p } finally { } }
fun <T> fRun(t: T): Any { var p: T = t; p = J.id(J.id(t)); return run { p } }
fun <T> fLet(t: T): Any { var p: T = t; p = J.id(J.id(t)); return p.let { it } }
fun <T> fJid(t: T): Any { var p: T = t; p = J.id(J.id(t)); return J.id(p) }
fun <T> fJid2(t: T): Any { var p: T = t; p = J.id(J.id(t)); return J.id(J.id(p)) }
fun <T> fVarQ(t: T): Any { var p: T = t; p = J.id(J.id(t)); var q = p; return q }
fun <T> fDirectCall(t: T): Any = J.id(J.id(t))
fun <T> fNullableTry(t: T): Any { var p: T? = t; p = J.id(J.id(t)); return try { p } finally { } }
fun <T> fNullableJid(t: T): Any { var p: T? = t; p = J.id(J.id(t)); return J.id(p) }
fun runSafe(name: String, f: () -> Any?) {
    val r = try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }
    println("$name: $r")
}
fun main() {
    runSafe("direct") { fDirect<String?>(null) }
    runSafe("try") { fTry<String?>(null) }
    runSafe("run") { fRun<String?>(null) }
    runSafe("let") { fLet<String?>(null) }
    runSafe("jid") { fJid<String?>(null) }
    runSafe("jid2") { fJid2<String?>(null) }
    runSafe("varq") { fVarQ<String?>(null) }
    runSafe("directCall") { fDirectCall<String?>(null) }
    runSafe("nullableTry") { fNullableTry<String?>(null) }
    runSafe("nullableJid") { fNullableJid<String?>(null) }
}

// CASE: Java collection stream/spliterator and toString checks
// FILE: Main.kt
fun runSafe(name: String, f: () -> Any?) {
    val r = try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }
    println("$name: $r")
}
fun main() {
    val l: List<String> = J.nullStreamList()
    runSafe("stream-val") { val s = l.stream(); s }
    runSafe("stream-any") { val a: Any? = l.stream(); a }
    runSafe("pstream-val") { val s = l.parallelStream(); s }
    runSafe("pstream-any") { val a: Any? = l.parallelStream(); a }
    runSafe("split-val") { val s = l.spliterator(); s }
    runSafe("split-any") { val a: Any? = l.spliterator(); a }
    val i: J.I = J.makeI()
    runSafe("iface-toString-val") { val s: String = i.toString(); s }
    runSafe("iface-toString-any") { val a: Any? = i.toString(); a }
    val inn: J.INotNull = J.makeINotNull()
    runSafe("ifaceNN-toString-val") { val s: String = inn.toString(); s }
    val sObj: J.S = J.makeS()
    runSafe("class-toString-val") { val s: String = sObj.toString(); s }
    runSafe("class-toString-any") { val a: Any? = sObj.toString(); a }
    val f = J.S::toString
    runSafe("ref-toString-val") { val s: String = f(sObj); s }
    runSafe("ref-toString-any") { val a: Any? = f(sObj); a }
    val fBound = sObj::toString
    runSafe("bound-toString-val") { val s: String = fBound(); s }
    runSafe("bound-toString-any") { val a: Any? = fBound(); a }
    val fTyped: (J.S) -> String = J.S::toString
    runSafe("typed-ref-val") { val s: String = fTyped(sObj); s }
    val fLam = { J.nn() }
    runSafe("lam-nn-val") { val s: String = fLam(); s }
    runSafe("lam-nn-any") { val a: Any? = fLam(); a }
}

// CASE: Java generic call beside non-null branch as nullable argument
// FILE: Main.kt
fun f(s: String?) = "f($s)"
fun runSafe(name: String, f: () -> Any?) {
    val r = try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }
    println("$name: $r")
}
fun main() {
    J.value = null
    runSafe("arg-true") { f(if (true) J.get() else "s") }
    runSafe("arg-false") { f(if (false) J.get() else "s") }
    runSafe("arg-when") { f(when (true) { true -> J.get(); false -> "s" }) }
    runSafe("arg-try") { f(try { J.get() } catch (e: IllegalStateException) { "s" }) }
    runSafe("arg-null") { f(if (true) J.get() else null) }
    runSafe("val-nullable") { val x: String? = if (true) J.get() else "s"; x }
}

// CASE: getOrDefault with generic branch literal
// FILE: Main.kt
fun <T> id(t: T): T = t
fun f(m: MutableMap<String, Long>, c: Boolean) {
    val v = m.getOrDefault("k", if (c) id(0) else 1)
    println("$c: $v ${v + 1} ${(v as Any).javaClass.simpleName}")
}
fun main() {
    val m: MutableMap<String, Long> = mutableMapOf()
    f(m, true); f(m, false)
}

// CASE: platform var assigned null
// FILE: Main.kt
fun main() {
    val list = java.util.Collections.singletonList<Int>(5)
    var p = list.get(0)
    p = null
    println(p)
}

// CASE: parameter of type Nothing
// FILE: Main.kt
import kotlin.coroutines.*
fun h(x: Any?) = "h($x)"
private fun privRead(x: Nothing) = h(x)
private fun privUnread(x: Nothing) = "privUnread"
fun pubRead(x: Nothing) = h(x)
fun pubUnread(x: Nothing) = "pubUnread"
suspend fun suspRead(x: Nothing) = h(x)
suspend fun suspUnread(x: Nothing) = "suspUnread"
fun runSuspend(block: suspend () -> String): String {
    var out: Any? = null
    block.startCoroutine(object : Continuation<String> {
        override val context: CoroutineContext = EmptyCoroutineContext
        override fun resumeWith(result: Result<String>) { out = result.getOrThrow() }
    })
    return out as String
}
fun runSafe(name: String, f: () -> Any?) {
    val r = try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }
    println("$name: $r")
}
@Suppress("UNCHECKED_CAST")
fun main() {
    val pr = ::privRead as (Any?) -> String
    val pu = ::privUnread as (Any?) -> String
    val pubR = ::pubRead as (Any?) -> String
    val pubU = ::pubUnread as (Any?) -> String
    val sR = ::suspRead as suspend (Any?) -> String
    val sU = ::suspUnread as suspend (Any?) -> String
    val lamR = { x: Nothing -> h(x) } as (Any?) -> String
    val lamU = { _: Nothing -> "lamU" } as (Any?) -> String
    val sLamR = (suspend { x: Nothing -> h(x) }) as suspend (Any?) -> String
    val sLamU = (suspend { _: Nothing -> "sLamU" }) as suspend (Any?) -> String
    for (arg in listOf<Any?>(null, "v")) {
        val tag = if (arg == null) "null" else "str"
        runSafe("privRead($tag)") { pr(arg) }
        runSafe("privUnread($tag)") { pu(arg) }
        runSafe("pubRead($tag)") { pubR(arg) }
        runSafe("pubUnread($tag)") { pubU(arg) }
        runSafe("suspRead($tag)") { runSuspend { sR(arg) } }
        runSafe("suspUnread($tag)") { runSuspend { sU(arg) } }
        runSafe("lamR($tag)") { lamR(arg) }
        runSafe("lamU($tag)") { lamU(arg) }
        runSafe("sLamR($tag)") { runSuspend { sLamR(arg) } }
        runSafe("sLamU($tag)") { runSuspend { sLamU(arg) } }
    }
}
