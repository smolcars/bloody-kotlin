// A lambda whose result another argument has already given a type, as a map
// gives getOrPut's, may not return a Java null: it is checked before it is used.
fun <T> put(to: MutableList<T>, f: () -> T) { to.add(f()) }
inline fun <T> late(f: () -> T, to: MutableList<T>) { to.add(f()) }
fun <T> free(f: () -> T): Any? = f()

fun row(name: String, f: () -> Any?) {
    println(name + " " + try { f() } catch (e: NullPointerException) { "null refused" })
}

fun main() {
    row("getOrPut") { HashMap<String, String>().apply { getOrPut("k") { J.plain() } } }
    row("getOrPut never") { HashMap<String, String>().apply { getOrPut("k") { J.never() } } }
    row("getOrPut nullable") { HashMap<String, String?>().apply { getOrPut("k") { J.plain() } } }
    row("getOrPut value") { HashMap<String, String>().apply { getOrPut("k") { J.value() } } }
    val kept = HashMap<String, String>()
    row("kept") { kept.getOrPut("k") { J.plain() }.length }
    println(kept)
    row("list") { ArrayList<String>().also { put(it) { J.never() } } }
    row("late") { ArrayList<String>().also { late({ J.plain() }, it) } }
    row("free") { free { J.never() } }
}
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: J.java
import org.jetbrains.annotations.NotNull;
public class J {
    public static String plain() { return null; }
    @NotNull public static String never() { return null; }
    @NotNull public static String value() { return "v"; }
}
