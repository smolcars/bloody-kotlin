// The JDK's members of Kotlin's collections come before the standard library's extensions of the same name, and those of which kotlinc knows that they return no null are checked for one where the value is used as such.
// CASE: removeFirst and removeLast call the list's own
class L : ArrayList<Int>() { override fun removeFirst(): Int { println("own"); return 7 } }
fun main() {
    val l: MutableList<Int> = L(); l.add(1); println(l.removeFirst()); println(l.removeLast()); println(l)
    try { l.removeLast() } catch (e: NoSuchElementException) { println(e.message) }
    val f: () -> Int = l::removeFirst; println(f())
    println(with(l) { removeFirst() }); val n: MutableList<Int>? = l; println(n?.removeFirst())
}
// CASE: references to forEach that take a function are the standard library's
import java.util.function.Consumer
fun main() {
    val l = arrayListOf(1, 2); val each: ((Int) -> Unit) -> Unit = l::forEach; each { println(it) }
    val any: (List<Int>, (Int) -> Unit) -> Unit = List<Int>::forEach; any(l) { println(it) }
    val java: (Consumer<Int>) -> Unit = l::forEach; java(Consumer { println(it) })
    val own = l::forEach; own(Consumer { println(it) })
}
// CASE: a null from a list, a map or a stream that Java gives
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: J.java
import java.util.*;
import org.jetbrains.annotations.NotNull;
import java.util.stream.Stream;
public class J {
    public static <T> List<T> nulls() { return new ArrayList<>(Arrays.asList(null, null)); }
    public static <T> T none() { return null; }
    public static class Own extends ArrayList<String> {
        @Override public String removeFirst() { return null; }
        @Override public Stream<String> stream() { return null; }
    }
    public static class Map extends HashMap<String, Object> {
        @Override public @NotNull Object getOrDefault(Object k, Object d) { return null; }
    }
    public static class Each implements Iterable<String> {
        public Iterator<String> iterator() { return null; }
        public Spliterator<String> spliterator() { return null; }
    }
}
// FILE: Main.kt
fun t(name: String, f: () -> Any?) { try { println("$name ${f()}") } catch (e: Throwable) { println("$name $e") } }
class M : HashMap<String, String>()
fun <T> any(l: MutableList<T>): T = l.removeFirst()
fun <T : Any> some(l: MutableList<T>): T = l.removeFirst()
fun main() {
    fun l(): MutableList<String> = J.nulls()
    t("first") { val s: String = l().removeFirst(); 1 }
    t("last") { val s = l().removeLast(); 1 }
    t("object") { val s: Any = l().removeLast(); 1 }
    t("nullable") { val s: String? = l().removeFirst(); 1 }
    t("elvis") { l().removeFirst() ?: "e" }
    t("unused") { l().removeFirst(); 1 }
    t("branch") { val s = if (l().size == 2) l().removeFirst() else "z"; 1 }
    t("generic") { any(l()) }
    t("bounded") { some(l()) }
    t("nullable elements") { val s = J.nulls<String?>().removeFirst(); 1 }
    t("number") { val s: Any = J.nulls<Int>().removeFirst(); 1 }
    t("array list") { val s = ArrayList(l()).removeFirst(); 1 }
    t("linked list") { val s = java.util.LinkedList(l()).removeLast(); 1 }
    t("linked set") { val s = java.util.LinkedHashSet(l()).removeLast(); 1 }
    t("map") { val m: MutableMap<String, String> = HashMap(); val s = m.computeIfAbsent("a") { J.none() }; 1 }
    t("hash map") { val s = HashMap<String, String>().computeIfAbsent("a") { J.none() }; 1 }
    t("own map") { val s = M().computeIfAbsent("a") { J.none() }; 1 }
    t("default") { val m: MutableMap<String, String> = HashMap(); m["a"] = "b"; val s = m.getOrDefault("a", "c"); s }
    t("Java's own") { val s = J.Own().removeFirst(); 1 }
    t("Java's default") { val s: Any = J.Map().getOrDefault("a", "b"); 1 }
    t("Java's stream") { val s = J.Own().stream(); 1 }
    t("Java's spliterator") { val s = J.Each().spliterator(); 1 }
    t("spliterator") { val e: Iterable<String> = J.Each(); val s = e.spliterator(); 1 }
}
// CASE: what a Java class's own members return can be null as in the JDK's
// REJECT: String? but String
// REJECT: Throwable? but Throwable
// FILE: J.java
import java.util.HashMap;
import java.util.function.BiFunction;
public class J {
    public static class M extends HashMap<String, String> {
        @Override public String compute(String k, BiFunction<? super String, ? super String, ? extends String> f) { return null; }
        @Override public String putIfAbsent(String k, String v) { return null; }
    }
    public static class E extends Exception {
        @Override public String getMessage() { return null; }
        @Override public synchronized Throwable getCause() { return null; }
    }
}
// FILE: Main.kt
fun a(m: J.M) { val s: String = m.compute("a") { _, _ -> "b" } }
fun b(m: J.M) { val s: String = m.putIfAbsent("a", "b") }
fun c(e: J.E) { val s: String = e.message }
fun d(e: J.E) { val s: Throwable = e.cause }
fun e(m: java.util.Hashtable<String, String>) { val s: String = m.putIfAbsent("a", "b") }
fun main() {}
