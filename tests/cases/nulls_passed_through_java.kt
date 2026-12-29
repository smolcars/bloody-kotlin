// What generic functions of Java are given can be null, and then so is what they give back
// FILE: lib/J.java
import java.util.*;
public class J {
    public static Object seen;
    public static <T> T id(T t) { return t; }
    public static <T, U extends T> T up(U u) { return u; }
    public static <T> T pick(T a, T b) { return b; }
    public static <T> T last(T... all) { return all[all.length - 1]; }
    public static <T> List<T> list(T a, T b) { return Arrays.asList(a, b); }
    public static <T> T first(List<T> l) { return l.get(0); }
    public static <T> T any(List<? extends T> l) { return l.get(0); }
    public static <B> B below(List<? super B> l) { return (B) l.get(0); }
    public static <B> List<B> allBelow(List<? super B> l) { return (List<B>) l; }
    public static <V> V value(Map<String, ? super V> m) { return (V) m.get("a"); }
    public static void take(Object o) { seen = o; }
    public <T> T same(T t) { return t; }
    public static String text() { return "text"; }
}
// CASE: null isn't a String after two calls
// NAMES:
// FILE: Main.kt
fun str(s: String) {}
fun <T> id(t: T) = t
fun f(s: String?, i: Int?, b: Boolean) {
    val a1: String = J.up(s)
    val a2: String = J.id(J.pick("a", null))
    val a3: String = J.id(J.pick("a", s))
    val a4: String = J.id(J.last("a", null))
    val a5: String = J.id(J.id(s))
    val a6: String = J.id(J.first(J.list("a", s)))
    val a7: String = J.any(listOf("a", s))
    val a8: String = J.first(listOf("a", s))
    val a9: String = J().same(J.pick("a", null))
    val b1: String = J.up(J.up(s))
    val b2: Int = J.up(i)
    val b3: Int = J.id(J.pick(i, 1))
}
fun g(s: String?, b: Boolean) {
    str(J.up(s))
    str(J.pick("a", null))
    str(J.pick("a", s))
    str(J.id(J.id(s)))
    str(J.first(J.list("a", null)))
    str(J.any(J.list("a", s)))
    str(J.pick("a", if (b) s else "b"))
    str(id(J.pick("a", null)))
    str(J.pick(id(s), "a"))
    str(J.pick(J.id(s), "a"))
    str(J.pick(J.up(s), J.up("a")))
    listOf<String>(J.id(J.id(s)))
}
fun h1(s: String?): String = J.up(s)
fun h2(s: String?): String { return J.id(J.id(s)) }
fun h3(s: String?): String = J.id(J.pick("a", s))
// CASE: values that aren't null after two calls
// FILE: Main.kt
fun str(s: String) = println(s)
fun <T> id(t: T) = t
fun f(s: String, i: Int) {
    val a1: String = J.up(s)
    val a2: String = J.id(J.pick("a", s))
    val a3: String = J.id(J.id(J.text()))
    val a4: String = J.first(J.list("a", s))
    val a5: Int = J.up(J.id(i))
    val a6: String = J.pick(J.text(), J.id(s))
    println("$a1 $a2 $a3 $a4 $a5 $a6")
    str(J.up(s))
    str(J.id(J.pick("a", s)))
    str(J.id(J.text()))
    str(id(J.pick(J.text(), "a")))
    str(J.any(J.list(J.text(), s)))
}
fun main() {
    f("s", 1)
    val n: String? = J.id(J.pick("a", null))
    println(n)
}
// CASE: a variable stays what it is declared as
// NAMES:
// FILE: Main.kt
fun <T> f(t: T): Any { var p: T = t; p = J.id(t); return p }
fun <T> g(t: T): Any { val p: T; p = J.id(t); return p }
class C<T>(t: T) { val a: T; val b: Any; init { a = J.id(t); b = a } }
fun <T> h(t: T): Any { var p: T? = t; p = J.id(t); return p }
fun <T> k(t: T & Any): Any { var p: T = t; p = J.id(t); return p }
// CASE: warnings about a variable that can't be null
// MESSAGES
// FILE: Main.kt
fun f() {
    var a: String = ""
    a = J.text()
    println(a?.length)
    var b: CharSequence = ""
    b = J.text()
    println(b ?: "none")
    println(b.uppercase())
    var c: String? = ""
    c = J.text()
    println(c?.length)
    val d: Any
    d = J.text()
    if (d == null) println("null")
}
fun main() = f()
// CASE: a mutable collection for what takes elements
// FILE: Main.kt
fun any(a: Any?) = println(a)
fun main() {
    val m = mutableListOf("a")
    val a1: Any? = J.below(m)
    val a2: Any = J.below(m)
    val a3: CharSequence = J.below(m)
    val a4: List<Any?> = J.allBelow(m)
    val a5: Any? = J.value(mutableMapOf("a" to 1))
    val a6: Comparable<*>? = J.below(m)
    println("$a1 $a2 $a3 $a4 $a5 $a6")
    any(J.below(m))
    J.take(J.below(m))
    println(J.seen)
}
// CASE: a read-only collection for what takes elements
// NAMES:
// FILE: Main.kt
fun f(l: List<String>, m: Map<String, String>) {
    val a: Any? = J.below(l)
    val b: Any? = J.value(m)
    J.below<String>(l)
}
// CASE: a reified type argument of an argument for Java
// FILE: Main.kt
inline fun <reified T, A : T, U : List<T>> first(u: U): A { println(T::class.simpleName); return u[0] as A }
inline fun <reified T : CharSequence, A : T, U : List<T>> firstText(u: U): A { println(T::class.simpleName); return u[0] as A }
fun main() {
    J.take(first(listOf("a")))
    J.take(firstText(listOf("b")))
    J.seen = first(listOf("c"))
    println(J.id(first(listOf("d"))) as Any)
    println(J.seen)
}
