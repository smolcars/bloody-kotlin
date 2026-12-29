// A null from a Java method annotated as not null, in a lambda whose result type is inferred
// from it: checked where the call's result is used as not null, if anywhere.
class S(val e: String? = null, val n: Int? = null)
fun <T> call(f: () -> T): T = f()
fun <T> id(t: T): T = t
inline fun <T> inl(f: () -> T): T = f()
fun takes(s: String?) = "$s"
fun takesNN(s: String) = s
fun any(s: Any?) = "$s"
fun r1(x: Int?): String? = x?.let { J.nn() }
fun r2(x: Int): String? = x.let { J.nn() }
fun r3(x: Int): String? { return x.let { J.nn() } }
fun r4(x: Int): String? = if (x > 0) x.let { J.nn() } else null
fun r5(x: Int): String? = when { x > 0 -> run { J.nn() }; else -> null }
fun r6(x: Int): String? = try { run { J.nn() } } catch (e: IllegalStateException) { null }
fun r7(x: Int): String? = run { if (x > 0) J.nn() else "s" }
fun r8(x: Int): String? = run { if (x > 0) return@run J.nn(); "s" }
fun r9(x: Int): String? = run { run { J.nn() } }
fun str(s: Any?) = "$s"
fun rnn(x: Int): String = x.let { J.nn() }
fun t(n: String, f: () -> Any?) { println("$n " + try { f() } catch (e: NullPointerException) { "NPE " + e.message }) }
fun main() {
    val x: Int? = 1; val c = x == 1
    t("a1") { S(e = x?.takeIf { it > 0 }?.let { J.nn() }).e }
    t("a2") { S(e = 1.let { J.nn() }).e }
    t("a3") { S(e = call { J.nn() }).e }
    t("a4") { S(e = x?.let { J.plain() }).e }
    t("b1") { val a: String? = x?.let { J.nn() }; a }
    t("b2") { val a: String? = 1.let { J.nn() }; a }
    t("b3") { val a: String = 1.let { J.nn() }; a }
    t("b4") { val a = 1.let { J.nn() }; a }
    t("b5") { val a = 1.let { J.nn() }; a.length }
    t("b6") { val a: String? = call { J.nn() }; a }
    t("b7") { val a: String? = inl { J.nn() }; a }
    t("b8") { val a: String? = with(1) { J.nn() }; a }
    t("b9") { var a: String? = ""; a = 1.run { J.nn() }; a }
    t("c1") { r1(1) }
    t("c2") { r2(1) }
    t("c3") { r3(1) }
    t("c4") { r4(1) }
    t("c5") { r5(1) }
    t("c6") { r6(1) }
    t("c7") { r7(1) }
    t("c8") { r8(1) }
    t("c9") { r9(1) }
    t("d1") { takes(run { J.nn() }) }
    t("d2") { takes(x?.run { J.nn() }) }
    t("d3") { takesNN(run { J.nn() }) }
    t("d4") { any(run { J.nn() }) }
    t("d5") { any(x?.run { J.nn() }) }
    t("d6") { id<String?>(run { J.nn() }) }
    t("d7") { id(run { J.nn() }) }
    t("d8") { run { J.nn() } ?: "e" }
    t("d9") { x?.let { J.nn() } ?: "e" }
    t("e1") { listOf<String?>(run { J.nn() }) }
    t("e2") { listOf("", x?.let { J.nn() }) }
    t("e3") { mapOf<String, String?>("a" to run { J.nn() }) }
    t("e4") { "${run { J.nn() }}" }
    t("e5") { run<String?> { J.nn() } }
    t("e6") { run<String> { J.nn() } }
    t("e7") { listOf(1).map { J.nn() } }
    t("e8") { val l: List<String?> = listOf(1).map { J.nn() }; l }
    t("e9") { val l: List<String> = listOf(1).map { J.nn() }; l }
    t("f1") { val f: () -> String? = { J.nn() }; f() }
    t("f2") { val f: () -> String = { J.nn() }; f() }
    t("f3") { val f = { J.nn() }; f() }
    t("f4") { val l by lazy { J.nn() }; l }
    t("f5") { x?.let { it2 -> J.nn().also { } } }
    t("f6") { val a: String? = id(J.nn()); a }
    t("f7") { val a: String? = J.nn(); a }
    t("g5") { val a: String = with(1) { J.nn() }; a }
    t("g7") { val a: String = run { if (c) J.nn() else "s" }; a }
    t("g9") { val a: String = x?.let { J.nn() } ?: "e"; a }
    t("h5") { id(J.nn()).length }
    t("h9") { rnn(1) }
    t("i1") { val a = 1.let { J.nn() }; str(a) }
    t("i7") { val a = 1.let { J.plain() }; str(a) }
    t("i8") { val a: String = 1.let { J.plain() }; a }
    t("i9") { val a: String = run { run { J.nn() } }; a }
    t("j2") { val a: String = try { run { J.nn() } } finally { }; a }
    t("j3") { val a: String = if (c) run { J.nn() } else "s"; a }
    t("j4") { val a: String = 1.takeIf { true }.let { J.nn() }; a }
    t("j5") { val a: String = synchronized("k") { J.nn() }; a }
    // A type that the lambda takes is known before.
    t("k1") { listOf(1).fold("") { a, _ -> J.nn() } }
    t("k2") { listOf("a").reduce { a, _ -> J.nn() } }
    t("k3") { listOf("a", "b").reduce { a, _ -> J.nn() } }
}
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: J.java
import org.jetbrains.annotations.NotNull;
public class J {
    @NotNull public static String nn() { return null; }
    @NotNull public static Integer nnInt() { return null; }
    public static String plain() { return null; }
}
