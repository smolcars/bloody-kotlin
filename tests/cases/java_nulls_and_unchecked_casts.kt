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
    public static <T> T pick(T a, T b) { return a; }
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
import kotlin.coroutines.*
fun runAny(f: () -> Any?): Any? = f()
inline fun runIn(f: () -> Any?): Any? = f()
fun runSuspendAny(block: suspend () -> Any?): Any? {
    var out: Any? = null
    block.startCoroutine(object : Continuation<Any?> {
        override val context: CoroutineContext = EmptyCoroutineContext
        override fun resumeWith(result: Result<Any?>) { out = result.getOrThrow() }
    })
    return out
}
fun retRunEarly(c: Boolean): Any? = run<Any?> { if (c) return@run 5; val u = listOf(Unit).first(); u }
fun retRunJavaUnit(c: Boolean): Any? = run<Any?> { if (c) return@run "early"; val u: Unit = J.get(); u }
fun retRunEarlyUnit(c: Boolean): Any? = run<Any?> { val u: Unit = J.get(); if (c) return@run u; "other" }
fun retRunAllUnit(c: Boolean): Any? = run<Any?> { val u: Unit = J.get(); if (c) return@run u; u }
fun side() {}
fun retRunUnitLit(c: Boolean): Any? = run<Any?> { val u: Unit = J.get(); if (c) return@run u; Unit }
fun retRunSide(c: Boolean): Any? = run<Any?> { val u: Unit = J.get(); if (c) return@run side(); u }
fun retRunIfUnit(c: Boolean, d: Boolean): Any? = run<Any?> { val u: Unit = J.get(); if (d) return@run (if (c) u else u); "s" }
fun retRunTryUnit(d: Boolean): Any? = run<Any?> { val u: Unit = J.get(); if (d) return@run null; try { u } finally { side() } }
fun retRunIfNoElse(c: Boolean, d: Boolean): Any? = run<Any?> { val u: Unit = J.get(); if (d) return@run u; if (c) side() }
fun retInUnitLit(c: Boolean): Any? = runIn { val u: Unit = J.get(); if (c) return@runIn u; Unit }
fun retRunFinally(c: Boolean): Any? = run<Any?> {
    try { if (c) return@run "fin" } finally {}
    val u: Unit = J.get()
    u
}
fun retLetSafe(s: String?, c: Boolean): Any? = s?.let<String, Any?> { if (c) return@let "empty"; val u: Unit = J.get(); u }
fun retMapEarly(a: Any): Any? = listOf(a).map<Any, Any?> { if (it !is Unit) return@map 1; it }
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
    // Lambdas returning Unit/Unit! produce Unit.INSTANCE (C-7, A-6, C-9, C-10)
    println("map: ${j.list().map { it }}")
    println("assoc: ${j.list().associateWith { it }}")
    println("runAny-u: ${runAny { val v: Unit = J.get(); v }}")
    println("runAny-lam: ${runAny { val v: Unit = J.get(); { v }() }}")
    println("runAny-obj: ${runAny { val v: Unit = J.get(); object { val q = v }.q }}")
    println("runAny-also: ${runAny { val v: Unit = J.get<Unit>().also { }; v }}")
    println("runAny-list0: ${runAny { j.list()[0] }}")
    val fn = { u2 }
    println("fn: ${fn()}")
    println("retRunEarly-t: ${retRunEarly(true)}")
    println("retRunEarly-f: ${retRunEarly(false)}")
    println("retRunJavaUnit-t: ${retRunJavaUnit(true)}")
    println("retRunJavaUnit-f: ${retRunJavaUnit(false)}")
    println("retRunEarlyUnit-t: ${retRunEarlyUnit(true)}")
    println("retRunEarlyUnit-f: ${retRunEarlyUnit(false)}")
    println("retRunAllUnit-t: ${retRunAllUnit(true)}")
    println("retRunAllUnit-f: ${retRunAllUnit(false)}")
    println("retRunUnitLit-t: ${retRunUnitLit(true)}")
    println("retRunUnitLit-f: ${retRunUnitLit(false)}")
    println("retRunSide-t: ${retRunSide(true)}")
    println("retRunSide-f: ${retRunSide(false)}")
    println("retRunIfUnit-t: ${retRunIfUnit(true, true)}")
    println("retRunIfUnit-f: ${retRunIfUnit(true, false)}")
    println("retRunTryUnit-t: ${retRunTryUnit(true)}")
    println("retRunTryUnit-f: ${retRunTryUnit(false)}")
    println("retRunIfNoElse-t: ${retRunIfNoElse(true, true)}")
    println("retRunIfNoElse-f: ${retRunIfNoElse(true, false)}")
    println("retInUnitLit-t: ${retInUnitLit(true)}")
    println("retInUnitLit-f: ${retInUnitLit(false)}")
    println("retRunFinally-t: ${retRunFinally(true)}")
    println("retRunFinally-f: ${retRunFinally(false)}")
    println("retLetSafe-t: ${retLetSafe("x", true)}")
    println("retLetSafe-f: ${retLetSafe("x", false)}")
    println("retMapEarly-u: ${retMapEarly(Unit)}")
    println("retMapEarly-s: ${retMapEarly("x")}")
    println("mapIdx-skip: ${j.list().mapIndexed { i, x -> if (i > 5) return@mapIndexed x; x }}")
    println("mapIdx-hit: ${j.list().mapIndexed { i, x -> if (i == 0) return@mapIndexed x; x }}")
    println("runIn-u: ${runIn { val v: Unit = J.get(); v }}")
    println("runIn-early-t: ${runIn { if (true) return@runIn 5; val v: Unit = J.get(); v }}")
    println("runIn-early-f: ${runIn { if (false) return@runIn 5; val v: Unit = J.get(); v }}")
    println("suspAny-u: ${runSuspendAny { val v: Unit = J.get(); v }}")
    // Unit local initialized from or assigned branches mixing J.get() and non-platform Unit (A-10, C-19, C-20, C-21)
    fun uBranch(c: Boolean): Any? { val v: Unit = Unit; val u: Unit = if (c) J.get() else v; return u }
    fun uAssignVar(c: Boolean): Any? { val v: Unit = Unit; var u: Unit = Unit; u = if (c) J.get() else v; return u }
    fun uAssignVal(c: Boolean): Any? { val v: Unit = Unit; val u: Unit; u = if (c) J.get() else v; return u }
    fun uAssignObjVar(): Any? { val v: Unit = java.util.concurrent.CompletableFuture.completedFuture(Unit).get(); var u: Unit = Unit; u = v; return u }
    fun uAssignObjVal(): Any? { val v: Unit = J.id(Unit); val u: Unit; u = v; return u }
    fun uAssignBreak(): Any? { var u: Unit = Unit; for (i in 0..1) { u = if (i == 0) J.get() else break }; return u }
    fun uAssignContinue(): Any? { var u: Unit = Unit; for (i in 0..1) { u = if (i == 0) J.get() else continue }; return u }
    class UnitProp { var w: Unit = Unit }
    fun uAssignProp(c: Boolean): Any? { val v: Unit = Unit; val p = UnitProp(); p.w = if (c) J.get() else v; return p.w }
    fun uWhen(c: Boolean): Any? { val u: Unit = when { c -> J.get(); else -> Unit }; return u }
    fun uTryUnit(): Any? { val v: Unit = J.get(); val u: Unit = try { v } finally {}; return u }
    fun uTryJava(): Any? { val u: Unit = try { J.get() } finally {}; return u }
    fun uBothJava(c: Boolean): Any? { val u: Unit = if (c) J.get<Unit>() else J.get<Unit>(); return u }
    for ((k, v) in listOf("null" to null, "str" to "s")) {
        J.value = v
        val r1 = try { "${uBranch(true)}" } catch (e: Throwable) { e.javaClass.simpleName }
        val r2 = try { "${uWhen(true)}" } catch (e: Throwable) { e.javaClass.simpleName }
        val r3 = try { "${uTryJava()}" } catch (e: Throwable) { e.javaClass.simpleName }
        val r4 = try { "${uBothJava(true)}" } catch (e: Throwable) { e.javaClass.simpleName }
        val r5 = try { "${uAssignVar(true)}" } catch (e: Throwable) { e.javaClass.simpleName }
        val r6 = try { "${uAssignVal(true)}" } catch (e: Throwable) { e.javaClass.simpleName }
        val r7 = try { "${uAssignProp(true)}" } catch (e: Throwable) { e.javaClass.simpleName }
        println("uBranch($k)=$r1 uWhen($k)=$r2 uTryJava($k)=$r3 uBothJava($k)=$r4 uVar=$r5 uVal=$r6 uProp=$r7")
    }
    println("uObjVar=${uAssignObjVar()} uObjVal=${uAssignObjVal()}")
    for ((k, v) in listOf("str" to "s", "unit" to Unit)) {
        J.value = v
        val rb = try { "${uAssignBreak()}" } catch (e: Throwable) { e.javaClass.simpleName }
        val rc = try { "${uAssignContinue()}" } catch (e: Throwable) { e.javaClass.simpleName }
        println("uBrk($k)=$rb uCont($k)=$rc")
    }
    J.value = null
    println("uTryUnit=${uTryUnit()}")
    val vj: Unit = J.get()
    J.value = "s"
    val uFromVj: Unit = if (true) J.get() else vj
    println("uFromVj=$uFromVj")
    val anyFromVj: Any? = if (true) J.get() else vj
    println("anyFromVj=$anyFromVj")
    J.value = null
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
class Own
fun fNestedNullIf(c: Boolean, d: Boolean) { if (c) { if (d) kget() else null } else "q" }
fun fNestedNullWhen(c: Boolean, d: Boolean) { when { c -> if (d) kget() else null; else -> Own() } }
fun fNestedNullTry(c: Boolean, d: Boolean) { if (c) { try { kget() } catch (e: IllegalStateException) { null } } else "q" }
fun fInterBranch(c: Boolean, d: Boolean) { if (c) kget() else if (d) "s" else 5 }
fun fLongBranch(c: Boolean) { if (c) kget() else 5L }
fun fTryFinLong(c: Boolean) { if (c) { try { kget() } finally {} } else 5L }
fun fTryFinInt(c: Boolean) { if (c) { try { kget() } finally {} } else 5 }
fun fTryFinChar(c: Boolean) { if (c) { try { kget() } finally {} } else 'c' }
fun fTryFinDouble(c: Boolean) { if (c) { try { kget() } finally {} } else 1.5 }
@JvmInline value class WI(val x: Int)
fun fTryFinUInt(c: Boolean) { if (c) { try { kget() } finally {} } else 5u }
fun fTryFinULong(c: Boolean) { if (c) { try { kget() } finally {} } else 5uL }
fun fTryFinWI(c: Boolean) { if (c) { try { kget() } finally {} } else WI(1) }
fun fWhenTryFinUnit(c: Boolean) { when { c -> { try { J.get() } finally {} } else -> Unit } }
fun fDirectIfLog(c: Boolean) { if (c) J.get() else print("") }
fun fDirectElseIfLog(c: Boolean) { if (c) J.get() else if (c) J.get() else print("") }
fun fDirectWhenElseIf(c: Boolean) { when { c -> J.get(); else -> if (c) J.get() else print("") } }
fun fDirectIfWhen(c: Boolean) { if (c) J.get() else when (1) { 1 -> J.get(); else -> print("") } }
fun fDirectWhenEmpty(c: Boolean) { when { c -> J.get(); else -> {} } }
fun fDirectTryCatchLog() { try { J.get() } catch (e: IllegalStateException) { print("") } }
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
    J.value = "s"; runSafe("str nested-null-if") { fNestedNullIf(true, true) }
    J.value = 123; runSafe("int nested-null-if") { fNestedNullIf(true, true) }
    J.value = Own(); runSafe("own nested-null-when") { fNestedNullWhen(true, true) }
    J.value = "s"; runSafe("str nested-null-try") { fNestedNullTry(true, true) }
    J.value = Own(); runSafe("own inter-branch") { fInterBranch(true, true) }
    J.value = 5; runSafe("int long-branch") { fLongBranch(true) }
    J.value = null; runSafe("null long-branch") { fLongBranch(true) }
    J.value = 5; runSafe("int try-fin-long") { fTryFinLong(true) }
    J.value = null; runSafe("null try-fin-long") { fTryFinLong(true) }
    J.value = "s"; runSafe("str try-fin-long") { fTryFinLong(true) }
    J.value = 5L; runSafe("long try-fin-int") { fTryFinInt(true) }
    J.value = null; runSafe("null try-fin-int") { fTryFinInt(true) }
    J.value = 'a'; runSafe("char try-fin-char") { fTryFinChar(true) }
    J.value = null; runSafe("null try-fin-char") { fTryFinChar(true) }
    J.value = 5; runSafe("int try-fin-double") { fTryFinDouble(true) }
    J.value = null; runSafe("null try-fin-double") { fTryFinDouble(true) }
    J.value = 3u; runSafe("uint try-fin-uint") { fTryFinUInt(true) }
    J.value = null; runSafe("null try-fin-uint") { fTryFinUInt(true) }
    J.value = 5; runSafe("int try-fin-uint") { fTryFinUInt(true) }
    J.value = null; runSafe("null try-fin-ulong") { fTryFinULong(true) }
    J.value = WI(4); runSafe("wi try-fin-wi") { fTryFinWI(true) }
    J.value = null; runSafe("null try-fin-wi") { fTryFinWI(true) }
    J.value = null; runSafe("null when-try-fin-unit") { fWhenTryFinUnit(true) }
    J.value = Unit; runSafe("unit when-try-fin-unit") { fWhenTryFinUnit(true) }
    J.value = 5; runSafe("int when-try-fin-unit") { fWhenTryFinUnit(true) }
    J.value = "s"; runSafe("str when-try-fin-unit") { fWhenTryFinUnit(true) }
    J.value = "s"; runSafe("str direct-if-log") { fDirectIfLog(true) }
    J.value = "s"; runSafe("str direct-elseif-log") { fDirectElseIfLog(true) }
    J.value = "s"; runSafe("str direct-when-elseif") { fDirectWhenElseIf(true) }
    J.value = "s"; runSafe("str direct-if-when") { fDirectIfWhen(true) }
    J.value = "s"; runSafe("str direct-when-empty") { fDirectWhenEmpty(true) }
    J.value = "s"; runSafe("str direct-try-catch-log") { fDirectTryCatchLog() }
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
fun <T> two(a: T, b: T): T = a
fun <T> pick(a: List<T>, b: List<T>): List<T> = a
fun <T> mk(a: T, b: T): List<T> = listOf(a)
fun runSafe(name: String, f: () -> Any?) {
    val r = try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }
    println("$name: $r")
}
fun main() {
    runSafe("id-str") { val s: String = id(J.nn()); s }
    runSafe("id-any") { val a: Any? = id(J.nn()); a }
    runSafe("two-nn-b") { val s: String = two(J.nn(), "b"); s }
    runSafe("list0-str") { val s: String = listOf(J.nn())[0]; s }
    runSafe("list0-any") { val a: Any? = listOf(J.nn())[0]; a }
    runSafe("list-b-nn-1") { val s: String = listOf("b", J.nn())[1]; s }
    runSafe("list-nn-b-0") { val s: String = listOf(J.nn(), "b")[0]; s }
    runSafe("also-str") { val s: String = J.nn().also { }; s }
    runSafe("also-any") { val a: Any? = J.nn().also { }; a }
    val lock = ReentrantLock()
    runSafe("withLock-str") { val s: String = lock.withLock { J.nn() }; s }
    runSafe("withLock-any") { val a: Any? = lock.withLock { J.nn() }; a }
    runSafe("returnRun-str") { val s: String = run { return@run J.nn() }; s }
    runSafe("returnRun-any") { val a: Any? = run { return@run J.nn() }; a }
    // Null-tested enhanced lambda parameter/receiver strips @EnhancedNullability (C-16)
    runSafe("let-eq-null-ret") { val s: String = J.nn().let l0@{ if (it == null) return@l0 it; it.trim() }; s }
    runSafe("let-eq-null-branch") { val s: String = J.nn().let { if (it == null) it else it.trim() }; s }
    runSafe("let-ne-null-ret") { val s: String = J.nn().let l0@{ if (it != null) return@l0 it; it }; s }
    runSafe("let-eq-null-else") { val s: String = J.nn().let l0@{ if (it == null) { print(""); return@l0 it } else print(""); it }; s }
    runSafe("let-when-guard") { val s: String = J.nn().let l0@{ when { it == null -> return@l0 it }; it }; s }
    runSafe("let-elvis-guard") { val s: String = J.nn().let l0@{ it ?: return@l0 it; it }; s }
    runSafe("let-and-test") { val c = System.nanoTime() > 0; val s: String = J.nn().let { if (c && it == null) it else "z" }; s }
    runSafe("with-eq-null-branch") { val s: String = with(J.nn()) { if (this == null) this else trim() }; s }
    runSafe("let-when-eq-null") { val s: String = J.nn().let { when { it == null -> it; else -> it.trim() } }; s }
    runSafe("let-is-any-branch") { val s: String = J.nn().let { if (it is Any) "d" else it }; s }
    runSafe("let-not-is-any") { val s: String = J.nn().let { if (it !is Any) it else "d" }; s }
    runSafe("let-is-str-branch") { val s: String = J.nn().let { x -> if (x is String) x else x }; s }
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
    // Generic null on other side of == must still unbox and throw NPE (C-6)
    val nullInts: List<Int> = J<Int>().list()
    runSafe("eq-nn-genericNull") { J.nnInt() == nullInts[0] }
    runSafe("eq-genericNull-nn") { nullInts[0] == J.nnInt() }
    runSafe("let-any") { val a: Any? = J.nnInt().let { it }; a }
    runSafe("let-int") { val n: Int = J.nnInt().let { it }; n }
    runSafe("let-plus") { J.nnInt().let { it + 1 } }
    runSafe("let-elvis") { J.nnInt().let { it ?: 3 } }
    // Boxed lambda param used as counted loop bound (C-1)
    runSafe("let-loop-until") { J.nnIntOk().let { n -> var t = 0; for (i in 0 until n) t += i; t } }
    runSafe("let-loop-range") { J.nnIntOk().let { var t = 0; for (i in 1..it) t += i; t } }
    runSafe("also-loop") { var s = ""; J.nnIntOk().also { for (i in 0 until it) s += i }; s }
    runSafe("with-any") { val a: Any? = with(J.nnInt()) { this }; a }
    runSafe("with-int") { val n: Int = with(J.nnInt()) { this }; n }
    // Explicit primitive lambda return types must still check (C-4)
    runSafe("getOrPut-int-explicit") { val m = mutableMapOf<String, Int>(); m.getOrPut("k") { J.nnInt() } }
    runSafe("map-int-explicit") { listOf(1).map<Int, Int> { J.nnInt() } }
    runSafe("getOrElse-int") { listOf<Int>().getOrElse(1) { J.nnInt() } }
    runSafe("fold-int") { listOf(1).fold(0) { _, _ -> J.nnInt() } }
    // Multi-entry map inference order (C-5)
    runSafe("getOrPut-b-then-nn") {
        val m = mutableMapOf("a" to "b", "c" to J.nnOk())
        m.getOrPut("k") { J.nn() }
        "done"
    }
    runSafe("getOrPut-nn-then-b") {
        val m = mutableMapOf("a" to J.nnOk(), "c" to "b")
        m.getOrPut("k") { J.nn() }
        "done"
    }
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
    // Diamond memoization: preserves enhanced nullability (A-8, C-12) and stays linear (A-5, C-13, A-9)
    runSafe("pick-same-nn") {
        val xs = listOf(J.nn())
        val s: String = pick(xs, xs)[0]
        s
    }
    val x0 = listOf("a")
    val x1 = pick(x0, x0); val x2 = pick(x1, x1); val x3 = pick(x2, x2); val x4 = pick(x3, x3); val x5 = pick(x4, x4)
    val x6 = pick(x5, x5); val x7 = pick(x6, x6); val x8 = pick(x7, x7); val x9 = pick(x8, x8); val x10 = pick(x9, x9)
    val x11 = pick(x10, x10); val x12 = pick(x11, x11); val x13 = pick(x12, x12); val x14 = pick(x13, x13); val x15 = pick(x14, x14)
    val x16 = pick(x15, x15); val x17 = pick(x16, x16); val x18 = pick(x17, x17); val x19 = pick(x18, x18); val x20 = pick(x19, x19)
    val dagS: String = x20[0]
    println("dag: $dagS")
    val m0 = listOf("m")
    val m1 = mk(m0[0], m0[0]); val m2 = mk(m1[0], m1[0]); val m3 = mk(m2[0], m2[0]); val m4 = mk(m3[0], m3[0]); val m5 = mk(m4[0], m4[0])
    val m6 = mk(m5[0], m5[0]); val m7 = mk(m6[0], m6[0]); val m8 = mk(m7[0], m7[0]); val m9 = mk(m8[0], m8[0]); val m10 = mk(m9[0], m9[0])
    val m11 = mk(m10[0], m10[0]); val m12 = mk(m11[0], m11[0]); val m13 = mk(m12[0], m12[0]); val m14 = mk(m13[0], m13[0]); val m15 = mk(m14[0], m14[0])
    val m16 = mk(m15[0], m15[0]); val m17 = mk(m16[0], m16[0]); val m18 = mk(m17[0], m17[0]); val m19 = mk(m18[0], m18[0]); val m20 = mk(m19[0], m19[0])
    val m21 = mk(m20[0], m20[0]); val m22 = mk(m21[0], m21[0]); val m23 = mk(m22[0], m22[0]); val m24 = mk(m23[0], m23[0])
    val mkS: String = m24[0]
    println("mk-dag: $mkS")
    runSafe("jpick-dag") {
        val p0 = System.getProperty("bk.absent.prop")
        val p1 = J.pick<String>(p0, p0); val p2 = J.pick<String>(p1, p1); val p3 = J.pick<String>(p2, p2); val p4 = J.pick<String>(p3, p3)
        val p5 = J.pick<String>(p4, p4); val p6 = J.pick<String>(p5, p5); val p7 = J.pick<String>(p6, p6); val p8 = J.pick<String>(p7, p7)
        val p9 = J.pick<String>(p8, p8); val p10 = J.pick<String>(p9, p9); val p11 = J.pick<String>(p10, p10); val p12 = J.pick<String>(p11, p11)
        val p13 = J.pick<String>(p12, p12); val p14 = J.pick<String>(p13, p13); val p15 = J.pick<String>(p14, p14); val p16 = J.pick<String>(p15, p15)
        val p17 = J.pick<String>(p16, p16); val p18 = J.pick<String>(p17, p17); val p19 = J.pick<String>(p18, p18); val p20 = J.pick<String>(p19, p19)
        val p21 = J.pick<String>(p20, p20); val p22 = J.pick<String>(p21, p21); val p23 = J.pick<String>(p22, p22); val p24 = J.pick<String>(p23, p23)
        val s: String = p24
        s
    }
}

// CASE: variable of type parameter T after Java id calls
// FILE: Main.kt
fun <T> fDirect(t: T): Any { var p: T = t; p = J.id(J.id(t)); return p }
fun <T> fTry(t: T): Any { var p: T = t; p = J.id(J.id(t)); return try { p } finally { } }
fun <T> fRun(t: T): Any { var p: T = t; p = J.id(J.id(t)); return run { p } }
fun <T> fRunThis(t: T): Any { var p: T = t; p = J.id(J.id(t)); return p.run { this } }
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
    runSafe("runThis") { fRunThis<String?>(null) }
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
private fun privRelay(x: Nothing): String { val y: Nothing = x; return h(y) }
private fun failBranch(x: Nothing, c: Boolean) { throw (if (c) x else throw IllegalStateException()) }
private fun relayBranch(x: Nothing, c: Boolean): String { val y: Nothing = if (c) x else throw IllegalStateException(); return h(y) }
private fun absurdBranch(x: Nothing, c: Boolean): Nothing = if (c) x else throw IllegalStateException()
private fun tryBranch(x: Nothing) { throw (try { x } catch (e: IllegalStateException) { throw e }) }
fun absurd(x: Nothing): Nothing = x
fun throwNothing(x: Nothing): Any? { throw x }
fun pubRead(x: Nothing) = h(x)
fun pubUnread(x: Nothing) = "pubUnread"
suspend fun suspRead(x: Nothing) = h(x)
suspend fun suspUnread(x: Nothing) = "suspUnread"
suspend fun suspAbsurd(x: Nothing): Nothing = x
class Either<L, R>(val r: R) {
    fun <T> foldn(fl: (L) -> T, fr: (R) -> T): T = fr(r)
}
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
    val prelay = ::privRelay as (Any?) -> String
    val pfailB = ::failBranch as (Any?, Boolean) -> Unit
    val prelayB = ::relayBranch as (Any?, Boolean) -> String
    val pabsurdB = ::absurdBranch as (Any?, Boolean) -> Any?
    val ptryB = ::tryBranch as (Any?) -> Unit
    val pabsurd = ::absurd as (Any?) -> Any?
    val pthrow = ::throwNothing as (Any?) -> Any?
    val pubR = ::pubRead as (Any?) -> String
    val pubU = ::pubUnread as (Any?) -> String
    val sR = ::suspRead as suspend (Any?) -> String
    val sU = ::suspUnread as suspend (Any?) -> String
    val sA = ::suspAbsurd as suspend (Any?) -> Any?
    val lamR = { x: Nothing -> h(x) } as (Any?) -> String
    val lamU = { _: Nothing -> "lamU" } as (Any?) -> String
    val sLamR = (suspend { x: Nothing -> h(x) }) as suspend (Any?) -> String
    val sLamU = (suspend { _: Nothing -> "sLamU" }) as suspend (Any?) -> String
    val sExtR: suspend Nothing.() -> String = { h(this) }
    val sExtCall = sExtR as suspend (Any?) -> String
    for (arg in listOf<Any?>(null, "v")) {
        val tag = if (arg == null) "null" else "str"
        runSafe("privRead($tag)") { pr(arg) }
        runSafe("privUnread($tag)") { pu(arg) }
        runSafe("privRelay($tag)") { prelay(arg) }
        runSafe("failBranchT($tag)") { pfailB(arg, true) }
        runSafe("failBranchF($tag)") { pfailB(arg, false) }
        runSafe("relayBranchT($tag)") { prelayB(arg, true) }
        runSafe("absurdBranchT($tag)") { pabsurdB(arg, true) }
        runSafe("tryBranch($tag)") { ptryB(arg) }
        runSafe("absurd($tag)") { pabsurd(arg) }
        runSafe("throwNothing($tag)") { pthrow(arg) }
        runSafe("pubRead($tag)") { pubR(arg) }
        runSafe("pubUnread($tag)") { pubU(arg) }
        runSafe("suspRead($tag)") { runSuspend { sR(arg) } }
        runSafe("suspUnread($tag)") { runSuspend { sU(arg) } }
        runSafe("suspAbsurd($tag)") { runSuspend { "${sA(arg)}" } }
        runSafe("lamR($tag)") { lamR(arg) }
        runSafe("lamU($tag)") { lamU(arg) }
        runSafe("sLamR($tag)") { runSuspend { sLamR(arg) } }
        runSafe("sLamU($tag)") { runSuspend { sLamU(arg) } }
        runSafe("sExtR($tag)") { runSuspend { sExtCall(arg) } }
    }
    val right = Either<Nothing, Int>(5)
    println("foldn-throw: ${right.foldn({ e -> throw e }, { it })}")
    println("foldn-val: ${right.foldn({ e -> val q = e; q }, { it })}")
}
