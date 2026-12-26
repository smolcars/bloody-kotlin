// A Kotlin class overrides members of a generic Kotlin class or interface
// that a Java class extends without type arguments: every type of theirs is
// erased, T to its bound and a generic one to a raw one. Java may override a
// generic method with its erasure too.
// FILE: lib/k.kt
package k
interface I<T> {
    fun put(x: T): T
    fun list(l: List<T>): List<T>
    fun map(m: Map<String, T>): T?
    fun plain(x: Int): String
    fun strings(l: List<String>): List<String>
    fun array(a: Array<T>, b: Array<List<T>>): Array<String>
    fun notNull(x: T & Any): T & Any
    fun many(vararg x: T): Int
    fun <U> gen(u: U, t: T, l: List<U>): U
    fun fn(f: (T) -> Unit)
    val v: T
    var w: List<T>
    fun T.ext(y: T): T
    val T.tag: T
}
interface Text<T : CharSequence, N : Number?> { fun text(x: T, n: N): T; fun both(l: Map<T, N>): List<N> }
abstract class Abs<T : Comparable<T>>(val first: T) {
    open fun same(t: T): T = t
    abstract fun more(l: Map<String, T>): List<T>
    open val last: T? get() = null
    open fun <U : List<T>> bound(u: U): U = u
    protected open fun hidden(t: T): String = "abs$t"
    fun show(t: T) = hidden(t)
}
interface Generic<T> { fun <U> gen(u: U, t: T): U; fun <U : CharSequence> text(l: List<U>): U }
// FILE: lib/j/Raw.java
package j;
public abstract class Raw implements k.I { public String own() { return "own"; } }
// FILE: lib/j/RawText.java
package j;
public interface RawText extends k.Text { }
// FILE: lib/j/RawAbs.java
package j;
import java.util.*;
public class RawAbs extends k.Abs {
    public RawAbs() { super("first"); }
    public List more(Map l) { return Arrays.asList(l.size()); }
}
// FILE: lib/j/Erased.java
package j;
import java.util.*;
public class Erased implements k.Generic<String> {
    public static k.Generic raw() { return new Erased(); }
    public Object gen(Object u, String t) { return u; }
    public CharSequence text(List l) { return (CharSequence) l.get(0); }
}
// FILE: Main.kt
import k.*

class A : j.Raw() {
    override fun put(x: Any?): Any? = "A$x"
    override fun list(l: List<Any?>): List<Any?> = l + "A"
    override fun map(m: Map<Any?, Any?>): Any? = m.size
    override fun plain(x: Int) = "A$x"
    override fun strings(l: List<*>): List<*> = l
    override fun array(a: Array<Any?>, b: Array<List<*>>): Array<String> = arrayOf("${a.size}${b.size}")
    override fun notNull(x: Any): Any = x
    override fun many(vararg x: Any?): Int = x.size
    override fun <U> gen(u: Any?, t: Any?, l: List<Any?>): Any? = "$u$t$l"
    override fun fn(f: (Any?) -> Any?) { println(f("A")) }
    override val v: Any? get() = null
    override var w: List<Any?> = listOf()
    override fun Any?.ext(y: Any?): Any? = "$this$y"
    override val Any?.tag: Any? get() = "<$this>"
}

class B : j.Raw() {
    override fun put(x: Any?): String = "B$x"
    override fun list(l: List<*>): List<String> = l.map { "B$it" }
    override fun map(m: Map<*, *>): Int = -m.size
    override fun plain(x: Int) = "B$x"
    override fun strings(l: List<Any?>): MutableList<Any?> = l.toMutableList()
    override fun array(a: Array<Any?>, b: Array<List<Any?>>): Array<String> = arrayOf("B")
    override fun notNull(x: Any): String = "B$x"
    override fun many(vararg x: Any?): Int = -x.size
    override fun <U> gen(u: Any?, t: Any?, l: List<*>): String = "B$u"
    override fun fn(f: Function1<*, *>) { println("B") }
    override val v: String get() = "v"
    override var w: List<*> = listOf(1)
    override fun Any?.ext(y: Any?): String = "B$this$y"
    override val Any?.tag: String get() = "B<$this>"
}

class T : j.RawText {
    override fun text(x: CharSequence, n: Number?): String = "$x$n"
    override fun both(l: Map<*, *>): List<Any?> = l.values.toList()
}

class D : j.RawAbs() {
    override fun same(t: Comparable<*>): Comparable<*> = "D$t"
    override fun more(l: Map<*, *>): List<*> = super.more(l) + "D"
    override val last: Comparable<*>? get() = "D${super.last}"
    override fun <U : List<*>> bound(u: List<*>): List<*> = u + "D"
    override fun hidden(t: Comparable<*>) = "D" + super.hidden(t)
}

class E : j.Erased()
class F : j.Erased() {
    override fun gen(u: Any, t: String?): Any = "F$u$t"
    override fun text(l: List<*>): CharSequence = "F" + super.text(l)
}

class ByRaw(t: j.RawText) : j.RawText by t

fun raw(r: j.Raw) {
    println("${r.put(1)} ${r.put(null)} ${r.list(listOf(1))} ${r.map(mapOf(1 to 2))} ${r.plain(1)} ${r.strings(listOf(1))} ${r.v} ${r.own()}")
    println("${r.array(arrayOf(1), arrayOf(listOf(2)))[0]} ${r.notNull(1)} ${r.many(1, null)} ${r.gen<Int>("u", null, listOf(2))}")
    r.w = listOf(null, 2)
    println(r.w)
    with(r) { println("${1.ext(null)} ${null.tag}") }
}

fun typed(i: I<String>) {
    println("${i.put("s").length} ${i.list(listOf("l"))[0].length} ${i.map(mapOf("a" to "b"))} ${i.strings(listOf("q"))[0].length}")
    println("${i.array(arrayOf("a"), arrayOf())[0]} ${i.notNull("n").length} ${i.many("a", "b")} ${i.gen("u", "t", listOf())}")
    i.w = listOf("w")
    println(i.w[0].length)
    i.fn { println(it.length) }
    with(i) { println("${"a".ext("b").length} ${"a".tag.length}") }
}

@Suppress("UNCHECKED_CAST")
fun main() {
    for (r in listOf(A(), B())) {
        raw(r)
        typed(r as I<String>)
    }
    println(B().put(1).length + B().v.length + B().list(listOf(1))[0].length)
    for (t in listOf(T(), ByRaw(T()))) {
        println("${t.text("a", null)} ${t.both(mapOf(1 to 2))} ${(t as Text<String, Int>).text("a", 1).length}")
    }
    for (a in listOf(j.RawAbs(), D())) {
        println("${a.first} ${a.same("s")} ${a.more(mapOf(1 to 2))} ${a.last} ${a.bound<List<Int>>(listOf(1))} ${a.show("t")}")
    }
    val any: Any? = j.Erased.raw().gen("a", "b")
    println("$any ${j.Erased.raw().gen<Int>("a", "b")} ${j.Erased.raw().text(listOf("c")).length}")
    for (g in listOf<Generic<String>>(j.Erased(), E(), F())) println("${g.gen("a", "b").length} ${g.text(listOf("c")).length}")
}
