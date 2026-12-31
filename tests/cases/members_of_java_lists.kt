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
// CASE: branches whose value nothing takes tell the element of a list
inline fun <reified T> show(name: String, list: List<T>) = println("$name ${T::class.simpleName} ${null is T} $list")
fun valS(b: Boolean) = buildList { val x = if (b) removeFirst() else "s"; println() }
fun valSuse(b: Boolean) = buildList { val x = if (b) removeFirst() else "s"; println(x) }
fun valNull(b: Boolean) = buildList { val x = if (b) removeFirst() else null; println(x) }
fun three(b: Boolean) = buildList { when { b -> removeFirst(); size > 3 -> 1; else -> "s" }; println() }
fun nullS(b: Boolean) = buildList { when { b -> removeFirst(); size > 3 -> null; else -> "s" }; println() }
fun nested(b: Boolean) = buildList { if (b) { if (size > 1) removeFirst() else 1 } else "s"; println() }
fun twice(b: Boolean) = buildList { if (b) removeFirst() else "s"; if (b) removeAt(0) else 1; println() }
fun twiceN(b: Boolean) = buildList { if (b) removeFirst() else null; if (b) removeAt(0) else 1; println() }
fun elvisR(b: Boolean) = buildList { if (b) { removeFirst() ?: "s" }; println() }
fun trys(b: Boolean) = buildList { try { removeFirst() } catch (e: Exception) { "s" }; println() }
fun call(b: Boolean) = buildList { if (b) removeFirst() else listOf(1); println() }
fun any(b: Boolean) = buildList { val x: Any? = if (b) removeFirst() else "s"; println() }
fun random(b: Boolean) = buildList { if (b) random() else "s"; println() }
fun memberAny(b: Boolean) = buildList { if (b) removeFirst() else "s"; if (b) println(get(0) == "s") }
fun member(b: Boolean) = buildList { if (b) removeFirst() else "s"; if (b) { val q: String = get(0) } }
fun later(b: Boolean) = buildList { if (b) removeFirst() else "s"; if (b) { val q: Int = get(0) } }
fun laterAny(b: Boolean) = buildList { if (b) removeFirst() else "s"; if (b) { val q: CharSequence = get(0) } }
fun addAny(b: Boolean) = buildList { if (b) removeFirst() else "s"; addAll(listOf(1)) }
fun addStr(b: Boolean) = buildList { if (b) removeFirst() else 1L; add(1) }
fun inNested(b: Boolean) = buildList { run { if (b) removeFirst() else "s"; println() } }
fun inLet(b: Boolean) = buildList { listOf(1).forEach { if (b) removeFirst() else "s"; println() } }
fun lastLet(b: Boolean) = buildList { listOf(1).forEach { if (b) removeFirst() else "s" } }
fun whenN(b: Boolean) = buildList { when (1) { 2 -> removeLast(); else -> "s" }; println() }
fun lit(b: Boolean) = buildList { if (b) removeFirst() else 1; add(2L) }
fun cmpNull(b: Boolean) = buildList { add(null); val x = removeAt(0); if (x == null) 3 else x }
fun cmpNull2(b: Boolean) = buildList { add(null); if (removeAt(0) == null) add(3) }
fun smart(b: Boolean) = buildList { val x = if (b) removeAt(0) else null; if (x != null) x else add(42) }
fun whenNull(b: Boolean) = buildList { val x = when { b -> removeFirst(); else -> null }; println(x) }
fun whenNull2(b: Boolean) = buildList { val x = when { b -> removeFirst(); size > 1 -> null; else -> 3 }; println(x) }
fun tryNull(b: Boolean) = buildList { val x = if (b) removeFirst() else null; add(x) }
fun elvisIf(b: Boolean) = buildList { val x = (if (b) removeFirst() else null) ?: 3; add(x) }
fun argNull(b: Boolean) = buildList { add(if (b) removeFirst() else null) }
fun argNull2(b: Boolean) = buildList { add(if (b) removeFirst() else null); add(2) }
fun firstThen(b: Boolean) = buildList { val x = firstOrNull(); add(x); add("a") }
fun listOfE(b: Boolean) = buildList { if (b) subList(0, 1) else listOf("s"); println() }
fun lambda(b: Boolean) = buildList { if (b) removeFirst() else { { 1 } }; println() }
fun gen(b: Boolean) = buildList { if (b) removeFirst() else emptyList<Int>(); println() }
fun elseif(b: Boolean) = buildList { if (b) removeFirst() else if (size > 2) 1 else "s"; println() }
fun elseifN(b: Boolean) = buildList { if (b) removeFirst() else if (size > 2) 1; println() }
fun blk(b: Boolean) = buildList { if (b) removeFirst() else { println(); 3L }; println() }
fun asg(b: Boolean) = buildList { var q = 1; if (b) removeFirst() else { q = 2 }; println() }
fun long(b: Boolean) = buildList { if (b) removeFirst() else 1; addAll(listOf("s")) }
fun elvN(b: Boolean) = buildList { if (b) { val x = removeLast() ?: null; add(x) } }
fun elvN2(b: Boolean) = buildList { if (b) { val x = removeLast() ?: null }; add(1) }
fun elvN3(b: Boolean) = buildList { if (b) { removeLast() ?: null; println() } }
fun elseif3(b: Boolean) = buildList { if (b) 1 else if (size > 2) removeFirst() else "s"; println() }
fun elseif4(b: Boolean) = buildList { if (b) null else if (size > 2) removeFirst() else 3; println() }
fun whenIf(b: Boolean) = buildList { when { b -> if (size > 1) removeFirst() else 1; else -> println() }; println() }
fun elseifV(b: Boolean) = buildList { val x = if (b) removeFirst() else if (size > 2) null else 3; add(x) }
fun atThree(b: Boolean) = buildList { when { b -> removeAt(0); size > 3 -> 1; else -> "s" }; println() }
fun atNullS(b: Boolean) = buildList { when { b -> removeAt(0); size > 3 -> null; else -> "s" }; println() }
fun atTwiceN(b: Boolean) = buildList { if (b) removeAt(0) else null; if (b) removeAt(0) else 1; println() }
fun atTrys(b: Boolean) = buildList { try { removeAt(0) } catch (e: Exception) { "s" }; println() }
fun atAddStr(b: Boolean) = buildList { if (b) removeAt(0) else 1L; add(1) }
fun atWhenNull(b: Boolean) = buildList { val x = when { b -> removeAt(0); else -> null }; println(x) }
fun atElseif(b: Boolean) = buildList { if (b) removeAt(0) else if (size > 2) 1 else "s"; println() }
fun tryInt(b: Boolean) = buildList { if (b) try { removeFirst() } catch (e: Exception) { 1 } }
fun tryLast(b: Boolean) = buildList { try { removeFirst() } catch (e: Exception) { 1 } }
fun tryMid(b: Boolean) = buildList { try { removeFirst() } catch (e: Exception) { 1 }; println() }
fun tryStr(b: Boolean) = buildList { try { removeAt(0) } catch (e: Exception) { "s" }; println() }
fun tryNullable(b: Boolean) = buildList { val x = try { removeAt(0) } catch (e: Exception) { null }; add(x); add(1) }
fun function(b: Boolean) = buildList { if (b) removeAt(0) else { { 1 } }; println() }
fun functions(b: Boolean) = buildList { when { b -> removeAt(0); size > 3 -> null; else -> { { 1 } } }; println() }
fun function1(b: Boolean) = buildList { if (b) removeFirst() else { fun(x: Int) = x }; println() }
fun listOfOther(b: Boolean) = buildList { if (b) removeAt(0) else emptyList<Int>(); println() }
fun tryBoth(b: Boolean) = buildList { try { removeAt(0) } catch (e: Exception) { if (b) removeLast() } }
fun tryLasts(b: Boolean) = buildList { if (b) try { removeAt(0) } catch (e: Exception) { removeLast() } }
fun tryReturn(b: Boolean) = buildList { try { removeFirst() } catch (_: Exception) { return@buildList } }
fun tryBothAdd(b: Boolean) = buildList { if (b) try { removeFirst() } catch (e: Exception) { removeLast() }; add(1) }
fun whenOnly(b: Boolean) = buildList { when { b -> removeFirst(); size > 3 -> 2L }; println() }
fun whenSize(b: Boolean) = buildList { when (size) { 7 -> removeFirst(); 8 -> "s" }; println() }
fun whenTry(b: Boolean) = buildList { when { b -> try { removeFirst() } catch (e: Exception) { removeLast() } } }
fun tryWhen(b: Boolean) = buildList { if (b) { try { when { b -> removeAt(0); size > 3 -> removeLast() } } catch (e: Exception) { removeFirst() } }; println() }
fun tryBeside(b: Boolean) = buildList { if (b) { try { removeFirst() } catch (e: Exception) { removeLast() } } else "s" }
fun boundWhen(b: Boolean) = buildList { if (b) { val s: String = removeAt(0) }; when { b -> removeFirst() } }
fun boundIf(b: Boolean) = buildList { if (b) { val s: String = removeAt(0) }; if (b) { if (size > 1) removeFirst() else removeLast() } }
fun boundTry(b: Boolean) = buildList { if (b) { val s: String = removeAt(0) }; try { if (b) removeFirst() } catch (e: Exception) { removeLast() } }
fun boundFunction(b: Boolean) = buildList { if (b) { val s: String = removeAt(0) }; if (b) removeFirst() else { { 1 } }; println() }
fun boundLong(b: Boolean) = buildList { if (b) { val s: CharSequence = removeAt(0) }; if (b) removeFirst() else 1L; println() }
fun boundString(b: Boolean) = buildList { if (b) { val s: CharSequence = removeAt(0) }; if (b) removeFirst() else "s"; println() }
fun tryThrow(b: Boolean) = buildList { if (b) return@buildList; try { removeFirst() } catch (e: Exception) { throw e }; println() }
fun ifThrow(b: Boolean) = buildList { if (b) return@buildList; if (size > 1) removeAt(0) else throw Exception(); println() }
fun valThrow(b: Boolean) = buildList { if (b) return@buildList; val x = if (size > 1) removeFirst() else throw Exception(); println() }
fun valReturn(b: Boolean) = buildList { val x = if (b) return@buildList else removeFirst(); add(x) }
fun valElvis(b: Boolean) = buildList { if (b) return@buildList; val x = removeFirst() ?: throw Exception(); println() }
fun whenThrow(b: Boolean) = buildList { when { size > 1 -> removeFirst(); size > 3 -> throw Exception() }; println() }
fun valAdd(b: Boolean) = buildList { add(1); val x = if (b) removeFirst() else return@buildList; add(x) }
fun main() {
    show("valS", valS(false))
    show("tryInt", tryInt(false))
    show("tryLast", tryLast(false))
    show("tryMid", tryMid(false))
    show("tryStr", tryStr(false))
    show("tryNullable", tryNullable(false))
    show("function", function(false))
    show("functions", functions(false))
    show("function1", function1(false))
    show("listOfOther", listOfOther(false))
    show("tryBoth", tryBoth(false))
    show("tryLasts", tryLasts(false))
    show("tryReturn", tryReturn(false))
    show("tryBothAdd", tryBothAdd(false))
    show("boundWhen", boundWhen(false))
    show("boundIf", boundIf(false))
    show("boundTry", boundTry(false))
    show("boundFunction", boundFunction(false))
    show("boundLong", boundLong(false))
    show("boundString", boundString(false))
    show("whenOnly", whenOnly(false))
    show("whenSize", whenSize(false))
    show("whenTry", whenTry(false))
    show("tryWhen", tryWhen(false))
    show("tryBeside", tryBeside(false))
    show("valAdd", valAdd(false))
    println(valAdd(true))
    val none: List<List<Nothing>> = listOf(tryThrow(true), ifThrow(true), valThrow(true), valReturn(true), whenThrow(true))
    val nulls: List<Nothing?> = valElvis(true)
    println("$none $nulls")
    show("valSuse", valSuse(false))
    show("valNull", valNull(false))
    show("three", three(false))
    show("nullS", nullS(false))
    show("nested", nested(false))
    show("twice", twice(false))
    show("twiceN", twiceN(false))
    show("elvisR", elvisR(false))
    show("trys", trys(false))
    show("call", call(false))
    show("any", any(false))
    show("random", random(false))
    show("memberAny", memberAny(false))
    show("member", member(false))
    show("later", later(false))
    show("laterAny", laterAny(false))
    show("addAny", addAny(false))
    show("addStr", addStr(false))
    show("inNested", inNested(false))
    show("inLet", inLet(false))
    show("lastLet", lastLet(false))
    show("whenN", whenN(false))
    show("lit", lit(false))
    show("cmpNull", cmpNull(false))
    show("cmpNull2", cmpNull2(false))
    show("smart", smart(false))
    show("whenNull", whenNull(false))
    show("whenNull2", whenNull2(false))
    show("tryNull", tryNull(false))
    show("elvisIf", elvisIf(false))
    show("argNull", argNull(false))
    show("argNull2", argNull2(false))
    show("firstThen", firstThen(false))
    show("listOfE", listOfE(false))
    show("lambda", lambda(false))
    show("gen", gen(false))
    show("elseif", elseif(false))
    show("elseifN", elseifN(false))
    show("blk", blk(false))
    show("asg", asg(false))
    show("long", long(false))
    show("elvN", elvN(false))
    show("elvN2", elvN2(false))
    show("elvN3", elvN3(false))
    show("elseif3", elseif3(false))
    show("elseif4", elseif4(false))
    show("whenIf", whenIf(false))
    show("elseifV", elseifV(false))
    show("atThree", atThree(false))
    show("atNullS", atNullS(false))
    show("atTwiceN", atTwiceN(false))
    show("atTrys", atTrys(false))
    show("atAddStr", atAddStr(false))
    show("atWhenNull", atWhenNull(false))
    show("atElseif", atElseif(false))
}
// CASE: an elvis around a box in every type
fun a(l: MutableList<Int>): Int? = l.removeLast() ?: null
fun b(l: MutableList<Long>): Long? = l.removeLast() ?: null
fun c(l: MutableList<Int>): Number = l.removeLast() ?: 5L
fun d(l: MutableList<Int>): Number? = l.removeLast() ?: 5.0
fun e(l: MutableList<Int>, n: Int?): Int? = l.removeLast() ?: n
fun f(l: MutableList<Char>): Any = l.removeLast() ?: "s"
fun g(l: MutableList<Int>): Comparable<*> = l.removeLast() ?: 'c'
fun h(l: MutableList<Int>): Long = l.removeLast()?.toLong() ?: 5L
fun i(l: MutableList<Boolean>): Boolean? = l.removeLast() ?: null
fun j(l: MutableList<UInt>): UInt? = l.removeLast() ?: null
fun k(l: MutableList<Int>): Any? = l.removeLast()?.let { it + 1 }
fun m(l: MutableList<Int>): Int = l.removeLast() ?: throw IllegalStateException()
fun n(l: MutableList<Int>): Int { return l.removeLast() ?: return 3 }
inline fun <T> id(f: () -> T): T = f()
fun o(l: MutableList<Int>): Int? = id { l.removeLast() } ?: null
fun p(l: MutableList<Int>): Int? = id { l.removeLast() ?: 3 }
@Suppress("UNCHECKED_CAST") fun <T> nl() = arrayListOf<Any?>(null) as MutableList<T>
fun t(n: String, f: () -> Any?) = println("$n " + try { f() } catch (e: Throwable) { e.javaClass.simpleName })
fun main() {
    t("a") { a(mutableListOf(123)) }; t("b") { b(mutableListOf(123)) }; t("c") { c(mutableListOf(123)) }; t("d") { d(mutableListOf(123)) }; t("e") { e(mutableListOf(123), 1) }
    t("f") { f(mutableListOf('a')) }; t("g") { g(mutableListOf(1)) }; t("h") { h(mutableListOf(1)) }; t("i") { i(mutableListOf(true)) }; t("j") { j(mutableListOf(1u)) }; t("k") { k(mutableListOf(1)) }
    t("m") { m(mutableListOf(1)) }; t("n") { n(mutableListOf(1)) }; t("o") { o(mutableListOf(1)) }; t("p") { p(mutableListOf(1)) }
    t("aN") { a(nl()) }; t("bN") { b(nl()) }; t("cN") { c(nl()) }; t("dN") { d(nl()) }; t("eN") { e(nl(), 1) }; t("fN") { f(nl()) }; t("gN") { g(nl()) }; t("hN") { h(nl()) }; t("iN") { i(nl()) }; t("jN") { j(nl()) }
    t("kN") { k(nl()) }; t("mN") { m(nl()) }; t("nN") { n(nl()) }; t("pN") { p(nl()) }
}
// CASE: a box is compared as it is
@Suppress("UNCHECKED_CAST") fun <T> of(x: Any?) = arrayListOf<Any?>(x, x) as MutableList<T>
fun t(n: String, f: () -> Any?) = println("$n " + try { f() } catch (e: Throwable) { e.javaClass.simpleName })
fun main() {
    val n: Int? = null; val i: Int? = 1; val ln: Long? = null; val cn: Char? = null; val a: Any? = null; val d: Double? = null; val u: UInt? = null
    for (x in listOf(null, "wrong", 1)) {
        println(x)
        t("eq1") { of<Int>(x).removeFirst() == 1 }; t("1eq") { 1 == of<Int>(x).removeFirst() }; t("both") { of<Int>(x).removeFirst() == of<Int>(x).removeLast() }
        t("eqN") { of<Int>(x).removeFirst() == n }; t("Neq") { n == of<Int>(x).removeFirst() }; t("eqI") { of<Int>(x).removeFirst() == i }; t("Ieq") { i == of<Int>(x).removeFirst() }
        t("neN") { of<Int>(x).removeFirst() != n }; t("Nne") { n != of<Int>(x).removeFirst() }
        t("Leq") { ln == of<Long>(x).removeFirst() }; t("eqL") { of<Long>(x).removeFirst() == ln }; t("Ceq") { cn == of<Char>(x).removeFirst() }; t("eqC") { of<Char>(x).removeFirst() == cn }
        t("Deq") { d == of<Double>(x).removeFirst() }; t("eqD") { of<Double>(x).removeFirst() == d }; t("eqD1") { of<Double>(x).removeFirst() == 1.0 }; t("D1eq") { 1.0 == of<Double>(x).removeFirst() }
        t("Aeq") { a == of<Int>(x).removeFirst() }; t("eqA") { of<Int>(x).removeFirst() == a }; t("eqNull") { of<Int>(x).removeFirst() == null }; t("Nulleq") { null == of<Int>(x).removeFirst() }
        t("Ueq") { u == of<UInt>(x).removeFirst() }; t("eqU") { of<UInt>(x).removeFirst() == u }; t("eqU1") { of<UInt>(x).removeFirst() == 1u }
        t("idN") { of<Int>(x).removeFirst() === n }; t("Nid") { n === of<Int>(x).removeFirst() }
        t("eqS") { of<Short>(x).removeFirst() == 1.toShort() }; t("Seq") { 1.toShort() == of<Short>(x).removeFirst() }
        t("if") { if (of<Int>(x).removeFirst() == 1) "y" else "n" }; t("bang") { of<Int>(x).removeFirst()!! == 1 }; t("bool") { of<Boolean>(x).removeFirst() == true }
        t("str") { of<String>(x).removeFirst() == "wrong" }; t("strR") { "wrong" == of<String>(x).removeFirst() }; t("safe") { of<Int>(x).removeFirst()?.plus(1) }; t("safeEq") { of<Int>(x).removeFirst()?.plus(1) == 2 }
        t("elvis") { of<Int>(x).removeFirst() ?: 5 }; t("elvisA") { of<Int>(x).removeFirst() ?: "s" }; t("elvisS") { of<String>(x).removeFirst() ?: "s" }
    }
}
// CASE: a box at the end of a branch
@Suppress("UNCHECKED_CAST") fun <T> of(x: Any?) = arrayListOf<Any?>(x, x) as MutableList<T>
fun t(n: String, f: () -> Any?) = println("$n " + try { f() } catch (e: Throwable) { e.javaClass.simpleName })
fun take(x: Any?) = x
fun takeA(x: Any) = x
fun takeN(x: Int?) = x
fun main() {
    val b = true
    for (x in listOf(null, "wrong", 1)) {
        println(x)
        t("any?") { val y: Any? = if (b) of<Int>(x).removeFirst() else 1; y }; t("any") { val y: Any = if (b) of<Int>(x).removeFirst() else 1; y }; t("int?") { val y: Int? = if (b) of<Int>(x).removeFirst() else 1; y }
        t("num") { val y: Number? = if (b) of<Int>(x).removeFirst() else 1; y }; t("cmp") { val y: Comparable<Int>? = if (b) of<Int>(x).removeFirst() else 1; y }
        t("when") { val y: Any? = when { b -> of<Int>(x).removeFirst(); else -> 1 }; y }; t("try") { val y: Any? = try { of<Int>(x).removeFirst() } catch (e: IllegalStateException) { 1 }; y }
        t("take") { take(if (b) of<Int>(x).removeFirst() else 1) }; t("takeA") { takeA(if (b) of<Int>(x).removeFirst() else 1) }; t("takeN") { takeN(if (b) of<Int>(x).removeFirst() else 1) }
        t("uint") { val y: Any? = if (b) of<UInt>(x).removeFirst() else 1u; y }; t("uint?") { val y: UInt? = if (b) of<UInt>(x).removeFirst() else 1u; y }
        t("lam") { if (b) of<Int>(x).removeFirst() else 1 }; t("nest") { val y: Any? = if (b) { if (b) of<Int>(x).removeFirst() else 2 } else 1; y }; t("mixed") { val y: Any? = if (b) of<Int>(x).removeFirst() else "z"; y }
        t("long") { val y: Any? = if (b) of<Long>(x).removeFirst() else 1L; y }; t("bool") { val y: Any? = if (b) of<Boolean>(x).removeFirst() else false; y }; t("str") { "${if (b) of<Int>(x).removeFirst() else 1}" }
        t("one") { val y: Any? = of<Int>(x).removeFirst(); y }; t("oneA") { val y: Any = of<Int>(x).removeFirst(); y }; t("oneT") { take(of<Int>(x).removeFirst()) }; t("list") { listOf(if (b) of<Int>(x).removeFirst() else 1) }
        t("elvis") { val y: Any? = null as Int? ?: of<Int>(x).removeFirst(); y }; t("thr") { val y: Any? = if (b) of<Int>(x).removeFirst() else throw Error(); y }
    }
}
// CASE: a box that nothing takes is checked where kotlinc checks it
@Suppress("UNCHECKED_CAST") fun <T> of(x: Any?) = arrayListOf<Any?>(x, x) as MutableList<T>
fun t(n: String, f: () -> Unit) = println("$n " + try { f(); "ok" } catch (e: Throwable) { e.javaClass.simpleName })
fun main() {
    val b = true
    for (x in listOf(null, listOf(1), 7)) {
        println(x)
        t("Int alone") { of<Int>(x).removeLast() }; t("Int if") { if (b) of<Int>(x).removeLast() else println() }; t("Int same") { if (b) of<Int>(x).removeLast() else 7 }; t("Int long") { if (b) of<Int>(x).removeLast() else 5L }
        t("Int nestU") { if (b) { if (b) of<Int>(x).removeLast() else println() } else println() }; t("Int nest") { if (b) { if (b) of<Int>(x).removeLast() else 7 } else 7 }; t("Int mix") { if (b) { if (b) of<Int>(x).removeLast() else 7 } else listOf(1) }; t("Int try") { if (b) try { of<Int>(x).removeLast() } finally { } else 7 }
        t("UInt alone") { of<UInt>(x).removeLast() }; t("UInt if") { if (b) of<UInt>(x).removeLast() else println() }; t("UInt same") { if (b) of<UInt>(x).removeLast() else 7u }; t("UInt long") { if (b) of<UInt>(x).removeLast() else 5L }
        t("UInt nestU") { if (b) { if (b) of<UInt>(x).removeLast() else println() } else println() }; t("UInt nest") { if (b) { if (b) of<UInt>(x).removeLast() else 7u } else 7u }; t("UInt mix") { if (b) { if (b) of<UInt>(x).removeLast() else 7u } else listOf(1) }; t("UInt try") { if (b) try { of<UInt>(x).removeLast() } finally { } else 7u }; t("UInt nestL") { if (b) { if (b) of<UInt>(x).removeLast() else 5L } else 5L }; t("UInt right") { if (!b) 5L else of<UInt>(x).removeLast() }
        t("Double alone") { of<Double>(x).removeLast() }; t("Double if") { if (b) of<Double>(x).removeLast() else println() }; t("Double same") { if (b) of<Double>(x).removeLast() else 7.0 }; t("Double long") { if (b) of<Double>(x).removeLast() else 5L }
        t("Double nestU") { if (b) { if (b) of<Double>(x).removeLast() else println() } else println() }; t("Double nest") { if (b) { if (b) of<Double>(x).removeLast() else 7.0 } else 7.0 }; t("Double mix") { if (b) { if (b) of<Double>(x).removeLast() else 7.0 } else listOf(1) }; t("Double try") { if (b) try { of<Double>(x).removeLast() } finally { } else 7.0 }
        t("Boolean alone") { of<Boolean>(x).removeLast() }; t("Boolean if") { if (b) of<Boolean>(x).removeLast() else println() }; t("Boolean same") { if (b) of<Boolean>(x).removeLast() else true }; t("Boolean long") { if (b) of<Boolean>(x).removeLast() else 5L }
        t("Boolean nestU") { if (b) { if (b) of<Boolean>(x).removeLast() else println() } else println() }; t("Boolean nest") { if (b) { if (b) of<Boolean>(x).removeLast() else true } else true }; t("Boolean mix") { if (b) { if (b) of<Boolean>(x).removeLast() else true } else listOf(1) }; t("Boolean try") { if (b) try { of<Boolean>(x).removeLast() } finally { } else true }
    }
}
// CASE: the box of a value class over an object is opened beside values of other types
@JvmInline value class S(val s: String)
@JvmInline value class C(val s: String) : Comparable<C> { override fun compareTo(other: C) = 0 }
@JvmInline value class N(val s: String?)
@Suppress("UNCHECKED_CAST") fun <T> of(x: Any?) = arrayListOf<Any?>(x, x) as MutableList<T>
fun t(n: String, f: () -> Unit) = println("$n " + try { f(); "ok" } catch (e: Throwable) { e.javaClass.simpleName })
fun main() {
    val b = true
    for (x in listOf(null, listOf(1), S("s"), C("c"), N("n"))) {
        println(x)
        t("S alone") { of<S>(x).removeLast() }; t("S int") { if (b) of<S>(x).removeLast() else 1 }; t("S same") { if (b) of<S>(x).removeLast() else S("s") }; t("S nest") { if (b) { if (b) of<S>(x).removeLast() else S("s") } else 1 }; t("S nestU") { if (b) { if (b) of<S>(x).removeLast() else S("s") } else println() }; t("S nestI") { if (b) { if (b) of<S>(x).removeLast() else 1 } else 1 }; t("S right") { if (!b) 1 else { if (!b) S("s") else of<S>(x).removeLast() } }; t("S try") { if (b) try { of<S>(x).removeLast() } finally { } else S("s") }
        t("C alone") { of<C>(x).removeLast() }; t("C int") { if (b) of<C>(x).removeLast() else 1 }; t("C same") { if (b) of<C>(x).removeLast() else C("s") }; t("C nest") { if (b) { if (b) of<C>(x).removeLast() else C("s") } else 1 }; t("C nestU") { if (b) { if (b) of<C>(x).removeLast() else C("s") } else println() }; t("C nestI") { if (b) { if (b) of<C>(x).removeLast() else 1 } else 1 }; t("C right") { if (!b) 1 else { if (!b) C("s") else of<C>(x).removeLast() } }; t("C try") { if (b) try { of<C>(x).removeLast() } finally { } else C("s") }
        t("N alone") { of<N>(x).removeLast() }; t("N int") { if (b) of<N>(x).removeLast() else 1 }; t("N same") { if (b) of<N>(x).removeLast() else N("s") }; t("N nest") { if (b) { if (b) of<N>(x).removeLast() else N("s") } else 1 }; t("N nestU") { if (b) { if (b) of<N>(x).removeLast() else N("s") } else println() }; t("N nestI") { if (b) { if (b) of<N>(x).removeLast() else 1 } else 1 }; t("N right") { if (!b) 1 else { if (!b) N("s") else of<N>(x).removeLast() } }; t("N try") { if (b) try { of<N>(x).removeLast() } finally { } else N("s") }
    }
}

// CASE: a lambda beside the element of a list in a last try
// REJECT: cannot infer type for type parameter 'E'
fun f() = buildList { try { removeAt(0) } catch (e: Exception) { { 1 } } }

// CASE: the element of a list with a literal in a try compares as what it is
// REJECT: error
// OTHER LINES: a `try` whose value is used isn't inferred with the list yet (#675)
fun f() = buildList {
    val x = try { removeAt(0) } catch (e: Exception) { 1 }
    val s: String = removeAt(0)
    if (removeAt(0) == 3) println()
}
