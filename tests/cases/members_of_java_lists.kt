// The JDK's members of Kotlin's collections come before the standard library's extensions of the same name, and those of which kotlinc knows that they return no null are checked for one where the value is used as such.
// CASE: removeFirst and removeLast call the list's own
class L : ArrayList<Int>() { override fun removeFirst(): Int { println("own"); return 7 } }
fun main() {
    val l: MutableList<Int> = L(); l.add(1); println(l.removeFirst()); println(l.removeLast()); println(l)
    try { l.removeLast() } catch (e: NoSuchElementException) { println(e.message) }
    val f: () -> Int = l::removeFirst; println(f())
    println(with(l) { removeFirst() }); val n: MutableList<Int>? = l; println(n?.removeFirst())
}
// CASE: removeFirst and removeLast in builders
class Own<T> : ArrayList<T>() { override fun removeLast(): T { println("own"); return super.removeLast() } }
fun <T> build(l: MutableList<T>, f: MutableList<T>.() -> Unit): MutableList<T> { l.f(); return l }
fun main() {
    println(build(Own<Int>().also { it.add(4) }) { removeLast() })
    println(buildList { add(1); add(2); val last = this::removeLast; println(last() + 1); println(removeFirst() + 1) })
    println(buildList { add(1); if (size > 0) removeLast() else add(2) })
    println(buildList { val x = if (size > 0) removeLast() else 3; add(x) })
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
// CASE: a null at the end of a lambda that returns Unit isn't checked
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: J.java
import java.util.*;
import org.jetbrains.annotations.NotNull;
public class J {
    public static List<String> nulls() { return new ArrayList<>(Arrays.asList(null, null)); }
    @NotNull public static String nn() { return null; }
}
// FILE: Main.kt
fun t(name: String, f: () -> Unit) { try { f(); println("$name ok") } catch (e: NullPointerException) { println("$name ${e.message}") } }
inline fun inlined(f: () -> Unit) { f() }
fun main() {
    val b = true; val l: () -> MutableList<String> = { J.nulls() }
    t("if") { if (b) l().removeLast() else println() }
    t("else") { if (!b) "s" else l().removeFirst() }
    t("when") { when { b -> l().removeLast(); else -> 3 } }
    t("nested") { if (b) { if (b) l().removeLast() else "s" } else 3 }
    t("inlined") { inlined { if (b) l().removeLast() else "s" } }
    t("elvis") { null as Int? ?: l().removeLast() }
    t("annotated") { if (b) J.nn() else println() }
    t("used") { val s = if (b) l().removeLast() else "s"; println(s) }
}
// CASE: a null at the right of an elvis is checked where the whole is needed as another type, or as one that isn't null
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: J.java
import java.util.*;
import org.jetbrains.annotations.NotNull;
public class J {
    public static <T> List<T> nulls() { return new ArrayList<>(Arrays.asList(null, null)); }
    @NotNull public static Object any() { return null; }
}
// FILE: Main.kt
class Own : ArrayList<Any>() { override fun removeLast(): Any { print("own "); return super.removeLast() } }
fun t(name: String, f: () -> Unit) { try { f(); println("$name ok") } catch (e: NullPointerException) { println("$name null") } }
fun take(x: Any?) { print("$x ") }
fun needs(x: Any) { print("$x ") }
var field: Any? = 1
fun returned(i: Int?, l: MutableList<Any>): Any? = i ?: l.removeLast()
fun main() {
    val i: Int? = null; val s: String? = null; val o: Any? = null; val b = true
    val anys: MutableList<Any> = J.nulls(); val chars: MutableList<CharSequence> = J.nulls()
    fun full() { anys.clear(); anys.addAll(J.nulls()); chars.clear(); chars.addAll(J.nulls()) }
    fun u(name: String, f: () -> Unit) { full(); t(name, f); println("${anys.size} ${chars.size}") }
    // Nothing needs another type than the right side's.
    u("statement") { i ?: anys.removeLast(); println() }
    u("end") { i ?: anys.removeFirst() }
    u("argument") { take(i ?: anys.removeLast()) }
    u("text") { println("${i ?: anys.removeFirst()}") }
    u("equals") { println((i ?: anys.removeLast()) == null) }
    u("annotated") { take(i ?: J.any()) }
    u("subclass") { take(s ?: chars.removeLast()) }
    u("twice") { take(i ?: s ?: anys.removeLast()) }
    // A type is written, the left side has the type too, or it isn't that of both.
    u("variable") { val q: Any? = i ?: anys.removeLast(); take(q) }
    u("first") { val q: Any? = i ?: anys.removeFirst(); take(q) }
    u("assigned") { field = i ?: anys.removeLast() }
    u("returned") { take(returned(i, anys)) }
    u("lambda") { val f: () -> Any? = { i ?: anys.removeLast() }; take(f()) }
    u("same") { take(o ?: anys.removeLast()) }
    u("common") { take(i ?: chars.removeLast()) }
    u("branch") { take(if (b) (s ?: chars.removeLast()) else 3) }
    // The whole can't be null.
    u("inferred") { val q = i ?: anys.removeLast(); take(q) }
    u("needed") { needs(i ?: anys.removeFirst()) }
    val own: MutableList<Any> = Own(); own.add(1); own.add(2)
    println(i ?: own.removeLast()); println(5 as Int? ?: own.removeLast()); println(own)
}
// CASE: the subject of a when isn't checked for null, unless it has a name or its hash code is read
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: J.java
import java.util.*;
import org.jetbrains.annotations.NotNull;
public class J {
    public static <T> List<T> nulls() { return new ArrayList<>(Arrays.asList(null, null)); }
    @NotNull public static Object any() { return null; }
    @NotNull public static String text() { return null; }
}
// FILE: Main.kt
fun t(name: String, f: () -> Unit) { try { f(); println("$name ok") } catch (e: NullPointerException) { println("$name null") } }
fun main() {
    fun anys(): MutableList<Any> = J.nulls()
    fun texts(): MutableList<String> = J.nulls()
    t("equals") { when (anys().removeLast()) { 1 -> println(); else -> println("else") } }
    t("is") { println(when (anys().removeFirst()) { is String -> 1; else -> 2 }) }
    t("only else") { when (texts().removeLast()) { else -> println("else") } }
    t("annotated") { when (J.any()) { 1 -> println(); else -> println("else") } }
    t("named") { when (val x = anys().removeLast()) { 1 -> println(); else -> println("$x") } }
    t("one text") { when (texts().removeLast()) { "a" -> println(); else -> println("else") } }
    t("two texts") { when (texts().removeFirst()) { "a" -> println(1); "b" -> println(2); else -> println("else") } }
    t("annotated text") { when (J.text()) { "a" -> println(); else -> println("else") } }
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
// CASE: every kind of list calls its own removeFirst and removeLast
import java.util.*
class L : ArrayList<Int>() { override fun removeFirst(): Int { print("own "); return 7 }; override fun removeLast(): Int { print("ownL "); return super.removeLast() } }
class Linked : LinkedList<String>() { override fun removeFirst(): String { print("linked "); return super.removeFirst() } }
open class Gen<T> : ArrayList<T>() { override fun removeFirst(): T { print("gen "); return super.removeFirst() } }
class Sub : Gen<Long>() { override fun removeFirst(): Long { print("sub "); return super.removeFirst() } }
class Del(val d: MutableList<Int>) : MutableList<Int> by d { override fun removeFirst(): Int { print("del "); return d.removeFirst() } }
class Plain(val d: MutableList<Int>) : MutableList<Int> by d
class Abs : AbstractMutableList<Int>() {
    val d = ArrayList<Int>(); override val size get() = d.size; override fun get(index: Int) = d[index]; override fun set(index: Int, element: Int) = d.set(index, element)
    override fun removeAt(index: Int): Int { print("removeAt$index "); return d.removeAt(index) }; override fun add(index: Int, element: Int) { d.add(index, element) }
}
interface Named : MutableList<Int> { fun more() = removeFirst() }
class NamedL(d: MutableList<Int> = ArrayList()) : Named, MutableList<Int> by d { override fun removeFirst(): Int { print("named "); return 9 } }
fun <T> any(l: MutableList<T>) = l.removeFirst()
fun <L : MutableList<Int>> bounded(l: L): Int = l.removeLast()
fun <T> both(l: T): Int where T : MutableList<Int>, T : RandomAccess = l.removeFirst()
fun MutableList<Int>.ext() = removeFirst() + this.removeLast()
fun star(l: MutableList<*>): Any? = l.removeFirst()
fun out(l: MutableList<out Number>): Number = l.removeLast()
fun inn(l: MutableList<in Int>): Any? = l.removeLast()
fun t(n: String, f: () -> Any?) = println("$n " + try { f() } catch (e: Throwable) { e.javaClass.simpleName + " " + e.message })
fun main() {
    fun l(): MutableList<Int> = L().also { it.add(1); it.add(2); it.add(3) }
    t("m") { l().removeFirst() }; t("ml") { l().removeLast() }
    t("class") { L().removeFirst() }
    t("linked") { val x: MutableList<String> = Linked(); x.add("a"); x.removeFirst() }
    t("linkedD") { val x: Deque<String> = Linked(); x.add("a"); x.removeFirst() }
    t("gen") { val x: MutableList<Int> = Gen<Int>(); x.add(3); x.removeFirst() + 1 }
    t("sub") { val x: MutableList<Long> = Sub(); x.add(3); x.removeFirst() + 1 }
    t("del") { val x: MutableList<Int> = Del(mutableListOf(1, 2)); x.removeFirst() }
    t("delL") { val x: MutableList<Int> = Del(mutableListOf(1, 2)); x.removeLast() }
    t("plain") { Plain(l()).removeFirst() }
    t("abs") { val x = Abs(); x.add(4); x.add(5); x.removeLast() + x.removeFirst() }
    t("absEmpty") { Abs().removeLast() }
    t("named") { NamedL().more() }
    t("namedI") { val x: Named = NamedL(); x.removeFirst() }
    t("any") { any(l()) }; t("bounded") { bounded(l()) }; t("both") { both(L()) }; t("ext") { l().ext() }; t("star") { star(l()) }; t("out") { out(l()) }; t("inn") { inn(l()) }
    t("empty") { mutableListOf<Int>().removeFirst() }; t("emptyL") { mutableListOf<Int>().removeLast() }; t("emptyA") { ArrayList<Int>().removeLast() }
    t("fixed") { java.util.Arrays.asList(1, 2).removeFirst() }
    t("unmod") { Collections.unmodifiableList(listOf(1)).removeFirst() }
    t("kdeque") { kotlin.collections.ArrayDeque(listOf(1, 2)).removeFirst() }
    t("kdequeM") { val x: MutableList<Int> = kotlin.collections.ArrayDeque(listOf(1, 2)); x.removeLast() }
    t("jdeque") { java.util.ArrayDeque(listOf(1, 2)).removeLast() }
    t("set") { LinkedHashSet(listOf(1, 2)).removeLast() }
    t("safe") { val x: MutableList<Int>? = l(); x?.removeFirst() }; t("safeN") { val x: MutableList<Int>? = null; x?.removeFirst() }
    t("ref") { val f = l()::removeFirst; f() }; t("refU") { val f: (MutableList<Int>) -> Int = MutableList<Int>::removeFirst; f(l()) }
    t("refL") { val f = L::removeLast; f(L().also { it.add(8) }) }
    t("refN") { (l()::removeFirst).name }
    t("orNull") { l().removeFirstOrNull() }; t("orNullL") { l().removeLastOrNull() }
    t("smart") { val x: Any = l(); if (x is MutableList<*>) x.removeFirst() else 0 }
    t("inner") { l().run { removeFirst() + removeLast() } }
    t("plusOp") { val x = l(); var s = 0; s += x.removeFirst(); s }
    t("bool") { val x: MutableList<Boolean> = mutableListOf(true); if (x.removeFirst()) 1 else 2 }
    t("char") { val x = mutableListOf('a'); x.removeLast() + 1 }
    t("uint") { val x = mutableListOf(3u); x.removeLast() + 1u }
    t("uintAny") { val x = mutableListOf(3u); val a: Any = x.removeLast(); a }
    t("inlineClass") { val x = mutableListOf(V("q")); x.removeLast() }
    t("inlineProp") { val x = mutableListOf(V("q")); x.removeFirst().s }
    t("unit") { val x = mutableListOf(Unit); x.removeFirst() }
    t("funs") { val x = mutableListOf({ 5 }); x.removeFirst()() }
    t("nullable") { val x = mutableListOf<Int?>(null, 3); println(x.removeFirst()); x.removeFirst()!! + 1 }
}
@JvmInline value class V(val s: String)
// CASE: a program's own extension comes after the member unless the arguments differ
class L : ArrayList<Int>()
fun <T> MutableList<T>.removeFirst(): String = "ext"
fun MutableList<Int>.removeLast(n: Int): String = "extL$n"
fun main() { val l = L(); l.add(1); l.add(2); println(l.removeFirst()); println(l.removeLast(3)); println(l.removeLast()) }
// CASE: the extension by its full name
import kotlin.collections.removeFirst
import kotlin.collections.removeLast as dropEnd
class L : ArrayList<Int>() { override fun removeFirst(): Int { print("own "); return 7 }; override fun removeLast(): Int { print("ownL "); return 8 } }
fun main() { val l: MutableList<Int> = L(); l.add(1); l.add(2); println(l.removeFirst()); println(l.dropEnd()); println(l) }
// CASE: the extensions where the JDK lacks the members
// OPTIONS: -Xjdk-release=17
class L : ArrayList<Int>() { fun removeFirst(): Int { print("own "); return 7 } }
fun last(b: Boolean) = buildList { add(1); if (b) removeLast() else add(2) }
fun main() { val l: MutableList<Int> = L(); l.add(1); l.add(2); println(l.removeFirst()); println(l.removeLast()); println(L().removeFirst()); println(last(true)); println(last(false)); println(l::removeFirst.name) }
// CASE: overrides and inline functions of a library
// FILE: lib/Lib.kt
package lib
open class Own<T> : ArrayList<T>() { override fun removeFirst(): T { print("own "); return super.removeFirst() } }
interface Stack<T> : MutableList<T>
class Impl<T>(val d: MutableList<T>) : Stack<T>, MutableList<T> by d { override fun removeLast(): T { print("impl "); return d.removeLast() } }
inline fun <reified T> MutableList<T>.pop(): T = removeLast()
inline fun <T> MutableList<T>.shift(): T = removeFirst()
fun <T> build(f: MutableList<T>.() -> Unit): Stack<T> = Impl<T>(Own<T>()).apply(f)
// FILE: Main.kt
import lib.*
fun main() {
    val s: Stack<Int> = Impl(Own()); s.add(1); s.add(2); s.add(3); println(s.removeFirst()); println(s.removeLast())
    val m: MutableList<Int> = s; println(m.removeLast()); m.add(5); m.add(6); println(m.pop()); println(m.shift())
    println(build { add(1); add(2); removeLast(); if (size > 0) removeFirst() else add(3) }.size)
    val o = Own<String>(); o.add("a"); println(o.removeFirst().length); val oo: MutableList<String> = o; oo.add("b"); println(oo.shift())
}
// CASE: the last branches of a builder that add(42) follows
// REJECT: inferred type is Int but Unit was expected
fun ifElse(b: Boolean) = buildList { if (b) removeLast() else add(42) }
fun ifFirst(b: Boolean) = buildList { if (b) removeFirst() else add(42) }
fun whenElse(b: Boolean) = buildList { when { b -> removeLast(); else -> add(42) } }
fun nested(b: Boolean) = buildList { if (b) { if (!b) removeLast() } else add(42) }
fun main() {}
// CASE: the element that a builder's branches give
inline fun <reified T> show(name: String, f: (Boolean) -> List<T>) {
    for (b in listOf(true, false)) println("$name $b ${T::class.simpleName} ${null is T} " + try { f(b) } catch (e: NoSuchElementException) { "none" })
}
fun explicit(b: Boolean) = buildList<Int> { if (b) removeLast() else add(42) }
fun returned(b: Boolean): List<Int> = buildList { if (b) removeFirst() else add(42) }
fun before(b: Boolean) = buildList { add(1); if (b) removeLast() else add(42) }
fun whenBefore(b: Boolean) = buildList { add(1); when { b -> removeFirst(); else -> add(42) } }
fun swapped(b: Boolean) = buildList { if (!b) add(42) else removeLast() }
fun after(b: Boolean) = buildList { if (b) removeLast() else add(42); add(1) }
fun used(b: Boolean) = buildList { val x = if (b) removeLast() else 3; add(x) }
fun nullUsed(b: Boolean) = buildList { val x = if (b) removeLast() else null; add(x) }
fun main() {
    show("explicit") { explicit(it) }; show("returned") { returned(it) }; show("before") { before(it) }
    show("whenBefore") { whenBefore(it) }; show("swapped") { swapped(it) }; show("after") { after(it) }
    show("used") { used(it) }; show("nullUsed") { nullUsed(it) }
}
// CASE: what a builder adds after its branches
inline fun <reified T> show(name: String, list: List<T>) = println("$name ${T::class.simpleName} ${null is T} $list")
fun text(b: Boolean) = buildList { if (b) removeLast() else "s" }
fun textFirst(b: Boolean) = buildList { if (b) removeFirst() else "s" }
fun afterText(b: Boolean) = buildList { if (b) removeLast() else "s"; add(1) }
fun afterNull(b: Boolean) = buildList { if (b) removeLast() else null; add(1) }
fun afterUnit(b: Boolean) = buildList { if (b) removeFirst() else Unit; add(1) }
fun afterCall(b: Boolean) = buildList { if (b) removeFirst() else println(); add(1) }
fun afterAdd(b: Boolean) = buildList { if (b) removeFirst() else add(null); add(1) }
fun withoutBranch(b: Boolean) = buildList { add(null); add(1) }
fun main() {
    show("text", text(false)); show("textFirst", textFirst(false))
    show("afterText", afterText(false)); show("afterNull", afterNull(false)); show("afterUnit", afterUnit(false)); show("afterCall", afterCall(false))
    show("afterAdd", afterAdd(false)); show("withoutBranch", withoutBranch(false))
}
// CASE: a value of another type is cast where a branch has its type
@Suppress("UNCHECKED_CAST") fun l(): MutableList<String> = arrayListOf<Any?>(1, 2, 3) as MutableList<String>
fun t(name: String, f: () -> Unit) { println("$name " + try { f(); "ok" } catch (e: Throwable) { e.javaClass.simpleName }) }
fun main() {
    val b = true; val n: String? = null; val i: Int? = null
    t("if") { if (b) l().removeLast() else println() }
    t("ifS") { if (b) l().removeLast() else "s" }
    t("ifI") { if (b) l().removeLast() else 3 }
    t("ifU") { if (b) l().removeLast() else Unit }
    t("alone") { l().removeLast() }
    t("ifAlone") { if (b) l().removeLast() }
    t("when") { when { b -> l().removeLast(); else -> 3 } }
    t("nested") { if (b) { if (b) l().removeLast() else "s" } else 3 }
    t("nestedU") { if (b) { if (b) l().removeLast() else println() } else println() }
    t("elvis") { n ?: l().removeLast() }
    t("elvisI") { i ?: l().removeLast() }
    t("ifTry") { if (b) try { l().removeLast() } finally { } else "s" }
    t("ifElvis") { if (b) n ?: l().removeLast() else "s" }
    t("ifElvisI") { if (b) i ?: l().removeLast() else 3 }
    t("ifNull") { if (b) l().removeLast() else null }
    t("used") { val s = if (b) l().removeLast() else "s"; 1 }
    t("run") { run { if (b) l().removeLast() else "s" } }
    t("dot") { if (b) l().removeLast().length else 3 }
    t("ifParen") { if (b) (l().removeLast()) else "s" }
}
// CASE: the box of a number that nothing reads can be null
@Suppress("UNCHECKED_CAST") fun l(): MutableList<Int> = arrayListOf<Any?>(null, null) as MutableList<Int>
fun t(name: String, f: () -> Unit) { println("$name " + try { f(); "ok" } catch (e: Throwable) { e.javaClass.simpleName }) }
fun main() {
    val b = true; val n: String? = null; val i: Int? = null
    t("if") { if (b) l().removeLast() else println() }
    t("ifS") { if (b) l().removeLast() else 7 }
    t("ifI") { if (b) l().removeLast() else 3 }
    t("ifU") { if (b) l().removeLast() else Unit }
    t("alone") { l().removeLast() }
    t("ifAlone") { if (b) l().removeLast() }
    t("when") { when { b -> l().removeLast(); else -> 3 } }
    t("nested") { if (b) { if (b) l().removeLast() else 7 } else 3 }
    t("nestedU") { if (b) { if (b) l().removeLast() else println() } else println() }
    t("elvis") { n ?: l().removeLast() }
    t("elvisI") { i ?: l().removeLast() }
    t("try") { try { l().removeLast() } finally { } }
    t("ifTry") { if (b) try { l().removeLast() } finally { } else 7 }
    t("ifElvis") { if (b) n ?: l().removeLast() else 7 }
    t("ifElvisI") { if (b) i ?: l().removeLast() else 3 }
    t("ifNull") { if (b) l().removeLast() else null }
    t("used") { val s = if (b) l().removeLast() else 7; 1 }
    t("stmt") { if (b) l().removeLast() else 7; println() }
    t("run") { run { if (b) l().removeLast() else 7 } }
    t("dot") { if (b) l().removeLast().toLong() else 3 }
    t("ifParen") { if (b) (l().removeLast()) else 7 }
}
// CASE: the box of a number is checked where the number is read
@Suppress("UNCHECKED_CAST") fun <T> nulls() = arrayListOf<Any?>(null, null, null) as MutableList<T>
fun t(n: String, f: () -> Any?) = println("$n " + try { f() } catch (e: Throwable) { e.javaClass.simpleName })
fun main() {
    val i = mutableListOf(1, 2, 3, 4, 5, 6, 7, 8, 9); val n: Int? = null
    t("val") { val x = i.removeFirst() ?: 5; x + 1 }; t("null") { val x = nulls<Int>().removeFirst() ?: 5; x + 1 }; t("typed") { val x: Int = nulls<Int>().removeFirst() ?: 5; x }
    t("long") { val x: Long = nulls<Long>().removeFirst() ?: 5L; x }; t("char") { val x = nulls<Char>().removeLast() ?: 'c'; x + 1 }; t("bool") { if (nulls<Boolean>().removeLast() ?: true) 1 else 2 }
    t("double") { val x = nulls<Double>().removeLast() ?: 1.5; x * 2 }; t("doubleV") { val x = mutableListOf(2.5).removeLast() ?: 1.5; x * 2 }
    t("uint") { val x = nulls<UInt>().removeLast() ?: 3u; x + 1u }; t("uintV") { val x = mutableListOf(4u).removeLast() ?: 3u; x + 1u }
    t("right") { val x = n ?: i.removeFirst(); x + 1 }; t("rightN") { val x = n ?: nulls<Int>().removeFirst(); 1 }; t("rightT") { val x: Int? = n ?: nulls<Int>().removeFirst(); x }
    t("eq") { nulls<Int>().removeFirst() == 1 }; t("ne") { nulls<Int>().removeFirst() != 1 }; t("eqR") { 1 == nulls<Int>().removeFirst() }; t("eqLong") { nulls<Long>().removeLast() == 1L }; t("eqD") { nulls<Double>().removeLast() == 1.0 }; t("eqB") { nulls<Byte>().removeLast() == 1.toByte() }
    t("eqV") { i.removeFirst() == 3 }; t("eqBoth") { i.removeFirst() == i.removeLast() }; t("eqN") { nulls<Int>().removeFirst() == n }; t("id") { i.removeFirst() === 5 }; t("cmp") { i.removeFirst() < 7 }; t("cmpN") { nulls<Int>().removeFirst() < 7 }
    t("eqChar") { nulls<Char>().removeFirst() == 'c' }; t("eqBool") { nulls<Boolean>().removeFirst() == true }; t("not") { !nulls<Boolean>().removeFirst() }; t("cond") { if (nulls<Boolean>().removeFirst()) 1 else 2 }; t("and") { nulls<Boolean>().removeFirst() && true }
    t("eqU") { nulls<UInt>().removeFirst() == 1u }; t("eqStr") { nulls<String>().removeFirst() == "1" }; t("range") { nulls<Int>().removeFirst() in 1..2 }; t("minus") { -nulls<Int>().removeFirst() }; t("inc") { var x = nulls<Int>().removeFirst(); x++ }
    t("safe") { nulls<Int>().removeFirst()?.plus(1) }; t("bang") { nulls<Int>().removeFirst()!! }; t("toStr") { nulls<Int>().removeFirst().toString() }; t("hash") { nulls<Int>().removeFirst().hashCode() }; t("let") { nulls<Int>().removeFirst().let { it } }; t("letP") { nulls<Int>().removeFirst().let { it + 1 } }
    t("arr") { intArrayOf(nulls<Int>().removeFirst()).size }; t("vararg") { listOf(nulls<Int>().removeFirst(), 1) }; t("index") { intArrayOf(1)[nulls<Int>().removeFirst()] }; t("tryI") { val x = try { nulls<Int>().removeFirst() } catch (e: IllegalStateException) { 1 }; x }; t("ifI") { val x = if (n == null) nulls<Int>().removeFirst() else 1; x }
    t("asLong") { nulls<Int>().removeFirst() as Any }; t("is") { nulls<Int>().removeFirst() is Int }; t("asN") { nulls<Int>().removeFirst() as? Int }
}
