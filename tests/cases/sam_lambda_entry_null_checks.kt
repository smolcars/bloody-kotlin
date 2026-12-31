// A lambda or an anonymous function that is converted to an interface throws if it gets null for a parameter that isn't nullable, before its code runs.
// FILE: J.java
import org.jetbrains.annotations.NotNull;
public class J {
    public interface G<A> { Object f(A a); }
    public interface S { Object f(String a); }
    public interface N { Object f(@NotNull String a); }
    public interface Two { Object f(@NotNull Object a, @NotNull String b); }
    public static <T> java.util.List<T> nullList() { return java.util.Collections.singletonList(null); }
    public static Object g(G<String> f, String x) { return f.f(x); }
    public static Object s(S f, String x) { return f.f(x); }
    public static Object n(N f, String x) { return f.f(x); }
    @SuppressWarnings({"unchecked", "rawtypes"}) public static Object raw(Object f, Object x) { return f instanceof G ? ((G) f).f(x) : ((K) f).f(x); }
    public static Object two(Two f) { return f.f(null, "b"); }
}
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: K.kt
var ran = false
fun interface K<T> { fun f(x: T): Any? }
fun interface KS { fun f(x: String): Any? }
fun interface KQ { fun f(x: String?): Any? }
fun interface KD { fun f(x: String): Any?; fun other(): Int = 1 }
fun interface KR { fun String.f(x: Any): Any? }
// FILE: Main.kt
fun nullStr(): String { val l: List<String> = J.nullList(); return l[0] }
private fun ks(f: KS, x: String): Any? = f.f(x)
private inline fun inl(f: KS, x: String): Any? = f.f(x)
private inline fun inlDefault(x: String, f: KS = KS { ran = true; "d" }): Any? = f.f(x)
fun t(name: String, block: () -> Any?) {
    ran = false
    val out = try { "OK:${block()}" } catch (e: Throwable) { e.javaClass.simpleName + " " + (e.message ?: "").substringAfter(", parameter ", "") }
    println("$name ran=$ran $out")
}
fun main() {
    for (x in listOf("a", nullStr())) {
        t("ks") { ks({ ran = true; "b:$it" }, x) }
        t("ks named") { ks({ s -> ran = true; "b:$s" }, x) }
        t("ks unused") { ks({ _ -> ran = true; "b" }, x) }
        t("ks constructor") { KS { ran = true; "b:$it" }.f(x) }
        t("ks function") { KS(fun(s: String): Any? { ran = true; return "b:$s" }).f(x) }
        t("ks wider") { KS(fun(s: String?): Any? { ran = true; return "b:$s" }).f(x) }
        t("ks of a value") { val v: (String) -> Any? = { ran = true; "b:$it" }; KS(v).f(x) }
        t("ks in inline") { inl({ ran = true; "b:$it" }, x) }
        t("ks default") { inlDefault(x) }
        t("kq") { KQ { ran = true; "b:$it" }.f(x) }
        t("kd") { KD { ran = true; "b:$it" }.f(x) }
        t("kr") { with(KR { ran = true; "b:$this:$it" }) { x.f(1) } }
        t("k") { K<String> { ran = true; "b:$it" }.f(x) }
        t("k nullable") { K<String?> { ran = true; "b:$it" }.f(x) }
        t("g") { J.g({ ran = true; "b:$it" }, x) }
        t("g typed") { J.g({ s: String -> ran = true; "b:$s" }, x) }
        t("g typed nullable") { J.g({ s: String? -> ran = true; "b:$s" }, x) }
        t("g constructor") { J.G<String> { ran = true; "b:$it" }.f(x) }
        t("g function") { J.g(fun(s: String): Any? { ran = true; return "b:$s" }, x) }
        t("s") { J.s({ ran = true; "b:$it" }, x) }
        t("s typed") { J.s({ s: String -> ran = true; "b:$s" }, x) }
        t("n") { J.n({ ran = true; "b:$it" }, x) }
        t("n named") { J.n({ s -> ran = true; "b:$s" }, x) }
        t("comparator") { Comparator<String> { a, b -> ran = true; 1 }.compare(x, "b") }
    }
    t("raw k wrong") { J.raw(K<String> { ran = true; "b" }, 1) }
    t("two") { J.two { a, b -> ran = true; "b:$a" } }
}
