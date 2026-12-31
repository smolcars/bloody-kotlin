// `x is T` takes a null `x: T?` if one bound of `T` is nullable. What then has the type `T` can be null too: tests, casts, parameters and generated members take it, as with Kotlin.

// CASE: a second test in the branch agrees with the first
// FILE: Main.kt
fun <T> twice(x: T?) where T : CharSequence?, T : Comparable<*> = x is T && x !is T
fun <T> whens(x: T?) where T : CharSequence?, T : Comparable<*> = when (x) { is T -> when (x) { is T -> "ok"; else -> "bad" }; else -> "ok" }
fun <T> local(x: T?): String where T : CharSequence?, T : Comparable<*> { if (x is T) { val y = x; if (y !is T) return "bad"; val z: T = x; if (z !is T) return "bad" }; return "ok" }
fun <T> g(x: T) where T : CharSequence?, T : Comparable<*> = x !is T
fun <T> passed(x: T?) where T : CharSequence?, T : Comparable<*> = x is T && g<T>(x)
class B<T>(val v: T) where T : CharSequence?, T : Comparable<*> { fun bad() = v !is T }
fun <T> stored(x: T?) where T : CharSequence?, T : Comparable<*> = x is T && B<T>(x).bad()
fun <T> lam(x: T?) where T : CharSequence?, T : Comparable<*> = x is T && { x !is T }()
fun <T> list(x: T?) where T : CharSequence?, T : Comparable<*> = x is T && listOf<T>(x)[0] !is T
fun main() { println(twice<String>(null)); println(whens<String>(null)); println(local<String>(null)); println(passed<String>(null)); println(stored<String>(null)); println(lam<String>(null)); println(list<String>(null)) }

// CASE: every use of the value
// FILE: Main.kt
fun t(n: String, f: () -> Any?) { println("$n " + try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }) }
interface P
data class D<T>(val v: T) where T : CharSequence?, T : Comparable<*>
class B<T>(var v: T) where T : CharSequence?, T : Comparable<*> { lateinit var s: String; constructor(v: T, i: Int) : this(v); fun set(x: T) { v = x }; 
 fun T.e() = 1
 val T.q get() = 2
 fun u(x: T) = x.e() + x.q
 infix fun T.i(o: T) = 3
 operator fun T.plus(o: T) = 4
 fun w(x: T) = (x i x) + (x + x)
 fun d(x: T, y: T = x) = y == null }
open class O<T> where T : CharSequence?, T : Comparable<*> { open fun f(x: T): Any? = "O$x" }
class OO<T> : O<T>() where T : CharSequence?, T : Comparable<*> { override fun f(x: T): Any? = "OO" + super.f(x) }
fun <T> a(x: T) where T : CharSequence?, T : Comparable<*> = "a$x"
fun <T> T.b() where T : CharSequence?, T : Comparable<*> = "b$this"
fun <T> dflt(x: T, y: T = x) where T : CharSequence?, T : Comparable<*> = "$y"
inline fun <T> inl(x: T, f: (T) -> Any?) where T : CharSequence?, T : Comparable<*> = f(x)
fun <T> hof(x: T, f: (T) -> Any?) where T : CharSequence?, T : Comparable<*> = f(x)
fun <T> va(vararg x: T) where T : CharSequence?, T : Comparable<*> = x.size
suspend fun <T> sus(x: T): Any? where T : CharSequence?, T : Comparable<*> = "s$x"
fun <A> any(x: A): Any? = x
fun <T> ret(x: T?): T? where T : CharSequence?, T : Comparable<*> { if (x is T) { val r: T = x; return r }; throw IllegalStateException() }
fun <T> uses(x: T?) where T : CharSequence?, T : Comparable<*> {
    if (x is T) {
        t("a") { a<T>(x) }; t("b") { x.b() }; t("default") { dflt<T>(x) }; t("inl") { inl<T>(x) { "$it" } }; t("hof") { hof<T>(x) { "$it" } }
        t("vararg") { va<T>(x) }; t("any") { any<T>(x) }; t("data") { D<T>(x) }; t("data hash") { D<T>(x).hashCode() }; t("data eq") { D<T>(x) == D<T>(x) }; t("copy") { D<T>(x).copy() }; t("component") { val (q) = D<T>(x); q }
        t("class") { val b = B<T>(x); b.v = x; b.set(x); listOf(b.v, b.u(x), b.w(x), b.d(x), B<T>(x, 1).v) }; t("override") { OO<T>().f(x) }
        t("null") { listOf(x == null, x != null, null == x) }; t("equals") { val y: T = x; listOf(x == y, y == x, x != y, x === y, x == "s") }; t("elvis") { x ?: "e" }; t("safe") { x?.length }; t("string") { "$x" + x }; t("toString") { x.toString() }; t("hashCode") { x.hashCode() }
        t("when null") { when (x) { null -> "null"; else -> "else" } }; t("when is") { when (x) { is T -> "T"; else -> "else" } }; t("list") { listOf<T>(x) }; t("pair") { x to x }; t("ref") { val f: (T) -> Any? = ::a; f(x) }; t("anon") { (fun(q: T): Any? { return q })(x) }
        t("local fun") { fun l(q: T): String { return "$q" }; l(x) }; t("object") { object { var p: T = x; fun l(q: T): String { return "$q" } }.let { it.p = x; it.l(x) } }; t("as T") { (x as T) is T }; t("as? T") { (x as? T) is T }; t("nullable is") { x is CharSequence? }; t("is") { x is CharSequence }
        t("if") { (if (x == null) x else x) is T }; t("T?") { val y: T? = x; y is T }; t("var") { var y = x; y = x; y is T }; t("P?") { if (x is P?) x is T else "no" }; t("not") { x !is T }; t("sam") { Comparator<T> { p, q -> 0 }.compare(x, x) }
    } else println("else")
}
fun main() { uses<String>(null); uses("s"); t("ret") { ret<String>(null) } }

// CASE: generated members and delegates
// FILE: Main.kt
fun t(n: String, f: () -> Any?) { println("$n " + try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }) }
data class D<T>(val v: T, val w: List<T>, var z: T) where T : CharSequence?, T : Comparable<*>
data class D1<T>(val v: T) where T : Any?, T : CharSequence
@JvmInline value class W<T>(val v: T) where T : CharSequence?, T : Comparable<*> { fun f() = v is T; init { println("init $v") } }
class ML<T>(val a: ArrayList<T>) : AbstractMutableList<T>() where T : CharSequence?, T : Comparable<*> { override val size get() = a.size; override fun get(index: Int) = a[index]; override fun add(index: Int, element: T) = a.add(index, element); override fun set(index: Int, element: T): T = a.set(index, element); override fun removeAt(index: Int): T = a.removeAt(index); override fun remove(element: T) = a.remove(element) }
class C<T>(val a: List<T>) : Collection<T> where T : CharSequence?, T : Comparable<*> { override val size get() = a.size; override fun isEmpty() = a.isEmpty(); override fun iterator() = a.iterator(); override fun containsAll(elements: Collection<T>) = a.containsAll(elements); override fun contains(element: T) = a.contains(element) }
interface I<T> where T : CharSequence?, T : Comparable<*> { fun f(x: T): String = "I$x"; var p: T; fun T.e() = "e$this" }
class II<T>(override var p: T) : I<T> where T : CharSequence?, T : Comparable<*> { fun q(x: T) = x.e() + f(x) }
fun <T> ID(i: I<T>): I<T> where T : CharSequence?, T : Comparable<*> = object : I<T> by i { }
fun interface S<T> { fun s(x: T): Any? }
class Del<T>(var v: T) where T : CharSequence?, T : Comparable<*> { operator fun getValue(o: Any?, p: Any?): T = v; operator fun setValue(o: Any?, p: Any?, x: T) { v = x } }
class P<T>(x: T) where T : CharSequence?, T : Comparable<*> { var d: T by Del<T>(x); val z by lazy { x }; var g: T = x }
open class Sup<T>(val s: T) where T : CharSequence?, T : Comparable<*>
class Sub<T>(x: T) : Sup<T>(x) where T : CharSequence?, T : Comparable<*>
class Arr<T>(val x: T) where T : CharSequence?, T : Comparable<*> { operator fun get(i: T) = i; operator fun set(i: T, v: T) { println("set $i $v") }; operator fun contains(i: T) = i == null; operator fun invoke(i: T) = "inv$i" }
inline fun <T> cross(x: T, crossinline f: (T) -> Any?) where T : CharSequence?, T : Comparable<*> = object { fun g(y: T) = f(y) }.g(x)
class Cx<T>(val v: T) where T : CharSequence?, T : Comparable<*> { companion object { @JvmStatic fun <T> make(x: T) where T : CharSequence?, T : Comparable<*> = Cx<T>(x) }; @JvmOverloads fun o(x: T, y: T = v, z: Int = 1) = "$x$y$z"; @Synchronized fun sy(x: T) = "$x"; protected fun pr(x: T) = "$x"; fun ca() = { pr(v) }(); override fun toString() = "Cx$v"; override fun hashCode() = v.hashCode(); override fun equals(other: Any?) = other is Cx<*> && other.v == v }
tailrec fun <T> tr(x: T, n: Int): T where T : CharSequence?, T : Comparable<*> = if (n == 0) x else tr<T>(x, n - 1)
fun <T> uses(x: T?) where T : CharSequence?, T : Comparable<*> { if (x is T) {
    t("D") { val d = D<T>(x, listOf<T>(x), x); listOf(d.hashCode(), d, d == d.copy(), d.copy(v = x) == d, d.component3()) }; t("W") { val w = W<T>(x); listOf(w.hashCode(), w, w == W<T>(x), w.f(), w.v) }
    val a = arrayListOf<T>(x); t("ML") { val l = ML<T>(ArrayList<T>()); l.add(x); l.add(0, x); l[0] = x; l.remove(x); listOf(l, l.size, x in l) }; t("C") { val c = C<T>(a); listOf(x in c, (c as Collection<Any?>).contains(null), c.contains(x)) }
    t("I") { val i = II<T>(x); i.p = x; listOf(i.q(x), i.f(x), i.p, ID<T>(i).f(x), ID<T>(i).p) }; t("P") { val p = P<T>(x); p.d = x; p.g = x; listOf(p.d, p.z, p.g) }; t("Sub") { Sub<T>(x).s }
    t("Arr") { val r = Arr<T>(x); r[x] = x; listOf(r[x], x in r, r(x)) }; t("Cx") { val c = Cx.make<T>(x); listOf(c.o(x), c.o(x, x), c.sy(x), c.ca(), c) }; t("Cx hash") { Cx<T>(x).hashCode() }; t("Cx eq") { Cx<T>(x) == Cx<T>(x) }; t("tailrec") { tr<T>(x, 2) }
    t("map") { val m = hashMapOf<T, T>(x to x); listOf(m[x], m.containsKey(x), m.containsValue(x), m.getValue(x)) }; t("set") { setOf<T>(x).contains(x) }; t("sequence") { sequence<T> { yield(x) }.toList() }; t("array") { val q = arrayOf<Any?>(x); q[0] == x }; t("ctor ref") { val f: (T) -> Cx<T> = ::Cx; f(x) }; t("bound ref") { val f: (T) -> Any? = Cx<T>(x)::sy; f(x) }
    t("return is") { fun r(): T { return x }; r() is T }; t("try") { val y: T = try { x } finally { }; y is T }; t("when value") { val y: T = when { x is T -> x; else -> throw Exception() }; y is T }; t("for") { var c = 0; for (y in listOf<T>(x)) if (y is T) c++; c }; t("captured var") { var y: T = x; val f = { y = x; y is T }; f() }
    } else println("else") }
fun <T> usesAny(x: T?) where T : Any?, T : CharSequence { if (x is T) { t("D1") { val d = D1<T>(x); listOf(d.hashCode(), d, d == d.copy()) } } else println("else") }
fun main() { uses<String>(null); usesAny<String>(null) }

// CASE: a null of a declared `T & Any` is none of `T` until a variable, a parameter or a branch gives it
// FILE: J.java
import java.util.*; public class J<T> { public List<T> list() { return Collections.singletonList(null); } }
// FILE: Main.kt
fun t(n: String, f: () -> Any?) { println("$n " + try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }) }
fun <A> nn(l: List<A & Any>): A & Any = l[0]
fun <A> nl(l: List<A & Any>): List<A & Any> = l
fun <A> nll(l: List<A & Any>): List<List<A & Any>> = listOf(l)
fun <A> List<A & Any>.ex(): A & Any = this[0]
val <A> List<A & Any>.ep: A & Any get() = this[0]
fun <X> id(x: X): X = x
class N<A>(val l: List<A & Any>) { val v: A & Any get() = l[0]; fun f(): A & Any = l[0]; operator fun get(i: Int): A & Any = l[0]; operator fun invoke(): A & Any = l[0]; operator fun plus(i: Int): A & Any = l[0]; fun g() = l }
class G<A>(val v: A)
class H<T>(val l: List<T>) where T : CharSequence?, T : Comparable<*> { val n = N<T>(l); fun f() = listOf(n.v is T, n.f() is T, n[0] is T, n.l[0] is T); val z get() = nn<T>(l); val w = nn<T>(l); fun g() = listOf(z is T, w is T, this.z is T, h() is T, i() is T); fun h() = nn<T>(l); fun i(): T = nn<T>(l) }
fun <T> d(l: List<T>): Any? where T : CharSequence?, T : Comparable<*> {
    val n = N<T>(l)
    t("nested list") { nll<T>(l)[0][0] is T }; t("ex") { l.ex<T>() is T }; t("ep") { l.ep is T }; t("id T") { id<T>(nn<T>(l)) is T }; t("index") { n[0] is T }; t("invoke") { n() is T }; t("plus") { (n + 1) is T }
    t("prop list") { n.l[0] is T }; t("method list") { n.g()[0] is T }; t("iterator") { nl<T>(l).iterator().next() is T }; t("G T") { val g = G<T>(nn<T>(l)); g.v is T }
    t("if") { (if (l.size == 1) nn<T>(l) else nn<T>(l)) is T }; t("when") { (when (l.size) { 1 -> nn<T>(l); else -> nn<T>(l) }) is T }; t("elvis") { (null ?: nn<T>(l)) is T }; t("run T") { run<T> { nn<T>(l) } is T }; t("try") { (try { nn<T>(l) } finally { }) is T }
    t("when subject") { when (nn<T>(l)) { is T -> "y"; else -> "n" } }; t("when list") { when (nl<T>(l)[0]) { is T -> "y"; else -> "n" } }; t("when variable") { when (val z = nn<T>(l)) { is T -> "y"; else -> "n" } }; t("when if") { when (if (l.size == 1) nn<T>(l) else nn<T>(l)) { is T -> "y"; else -> "n" } }; t("when plain") { when (l[0]) { is T -> "y"; else -> "n" } }
    t("when not") { when (nn<T>(l)) { !is T -> "y"; else -> "n" } }; t("cast") { (nn<T>(l) as T) is T }; t("safe") { n?.f() is T }; t("not") { nn<T>(l) !is T }; t("if cond") { if (nn<T>(l) is T) "y" else "n" }; t("bang") { l[0]!! is T }
    t("map") { mapOf(1 to nn<T>(l))[1] is T }; t("getOrNull") { nl<T>(l).getOrNull(0) is T }; t("arrayList") { ArrayList<T>(l)[0] is T }
    return H<T>(l).let { h -> t("H.f") { h.f() }; t("H.g") { h.g() } }
}
fun main() { d<String>(J<String>().list() as List<String>) }

// CASE: parameters, fields and locals
// FILE: J.java
import java.util.*; public class J<T> { public List<T> list() { return Collections.singletonList(null); } }
// FILE: Main.kt
fun t(n: String, f: () -> Any?) { println("$n " + try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }) }
fun <A> nn(l: List<A & Any>): A & Any = l[0]
fun <A> nl(l: List<A & Any>): List<A & Any> = l
class N<A>(val l: List<A & Any>) { val v: A & Any get() = l[0]; fun f(): A & Any = l[0] }
fun <A, R> app(a: A & Any, f: (A & Any) -> R): R = f(a)
fun <T> direct(l: List<T>): Any? where T : CharSequence?, T : Comparable<*> = listOf(nn<T>(l) is T, nl<T>(l)[0] is T, N<T>(l).v is T, N<T>(l).f() is T, N<T>(l).l[0] is T, nn(l) is T)
fun <T> locals(l: List<T>): Any? where T : CharSequence?, T : Comparable<*> { val a = nn<T>(l); val b = nl<T>(l)[0]; val c: T = nn<T>(l); val d = nl<T>(l); return listOf(a is T, b is T, c is T, d[0] is T) }
fun <T> whens(l: List<T>): Any? where T : CharSequence?, T : Comparable<*> { val a = nn<T>(l); val c: T = nn<T>(l); return listOf(when (a) { is T -> "y"; else -> "n" }, when (c) { is T -> "y"; else -> "n" }, when (val z = nn<T>(l)) { is T -> "y"; else -> "n" }) }
fun <T> loops(l: List<T>): Any? where T : CharSequence?, T : Comparable<*> { val r = ArrayList<Any?>(); for (a in nl<T>(l)) r += a is T; for (a in l) r += a is T; return r }
fun <T> std(l: List<T>): Any? where T : CharSequence?, T : Comparable<*> = listOf(l.first() is T, l.single() is T, l.toList()[0] is T, l.filter { true }[0] is T, l.asSequence().first() is T, l.requireNoNulls().size)
fun <T> branches(l: List<T>, x: T?): Any? where T : CharSequence?, T : Comparable<*> = listOf((x ?: nn<T>(l)) is T, (if (l.size == 1) nn<T>(l) else l[0]) is T, (x ?: l[0]) is T)
fun <T> par(x: T): Any? where T : CharSequence?, T : Comparable<*> = listOf(x is T, x !is T, when (x) { is T -> "y"; else -> "n" })
fun <T> T.ext(): Any? where T : CharSequence?, T : Comparable<*> = this is T
class M<T>(val v: T, var w: T) where T : CharSequence?, T : Comparable<*> {
    fun f() = listOf(v is T, w is T)
    fun set(x: T) { w = x }
    fun T.m() = this is T
    fun g() = v.m()
    val T.p get() = this is T
    fun h() = v.p
    fun ret(): T = v
    fun i() = ret() is T
    inner class I(val q: T) { fun f() = q is T }
    fun j() = I(v).f()
}
fun <T> defs(x: T, y: T = x): Any? where T : CharSequence?, T : Comparable<*> = y is T
fun <T> lam(x: T): Any? where T : CharSequence?, T : Comparable<*> { val g = fun(a: T): Any? { return a is T }; val o = object { fun f(a: T) = a is T }; fun loc(a: T): Any? { return a is T }; return listOf(g(x), o.f(x), loc(x)) }
fun <T> cast(x: Any?): Any? where T : CharSequence?, T : Comparable<*> = (x as T) is T
fun main() {
    val l = J<String>().list() as List<String>; val u = (l as List<Any?>)
    t("direct") { direct<String>(l) }; t("locals") { locals<String>(l) }; t("whens") { whens<String>(l) }; t("loops") { loops<String>(l) }; t("std") { std<String>(l) }; t("branches") { branches<String>(l, null) }
    t("par") { par<String>(l[0]) }; t("ext") { l[0].ext() }; val m = M<String>(l[0], l[0])
    t("class") { listOf(m.f(), m.i(), m.j()) }; t("ext member") { m.g() }; t("ext property") { m.h() }; t("set") { m.set(l[0]) }; t("defs") { defs<String>(l[0]) }; t("lam") { lam<String>(l[0]) }; t("cast") { cast<String>(null) }
}

// CASE: a null from Java is refused where Kotlin does, as the parameters don't check it
// FILE: J.java
import java.util.*; public class J<T> { public T f; public ArrayList<T> list() { return new ArrayList<T>(Collections.singletonList(null)); } }
// FILE: Main.kt
fun t(n: String, f: () -> Any?) { println("$n " + try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }) }
class ML<T>(val a: ArrayList<T>) : AbstractMutableList<T>() where T : CharSequence?, T : Comparable<*> { override val size get() = a.size; override fun get(index: Int): T = a.get(index); override fun add(index: Int, element: T) = a.add(index, element); override fun set(index: Int, element: T): T = a.set(index, element); override fun removeAt(index: Int): T = a.removeAt(index) }
class L<T>(val a: List<T>) : AbstractList<T>() where T : CharSequence?, T : Comparable<*> { override val size get() = a.size; override fun get(index: Int): T = a.get(index) ; override fun contains(element: T) = a.contains(element) }
class B<T>(var v: T) where T : CharSequence?, T : Comparable<*> { fun m(x: T) = "$x"; operator fun plus(x: T) = "+$x"; operator fun get(x: T) = "[$x]"; fun two(x: T, y: T) = "$x$y"; fun va(vararg x: T) = x.size; fun d(x: T = v) = "$x"; private fun p(x: T) = "p$x"; fun q(j: J<T>) = p(j.f) }
class A<T : Any>(var v: T) { fun m(x: T) = "$x" }
fun <T> plain(l: List<T>, x: T?) where T : CharSequence?, T : Comparable<*> { if (x is T) { val a = L<T>(listOf<T>(x)); t("contains") { a.contains(x) }; t("containsAll") { a.containsAll(listOf<T>(x)) }; t("L of L") { L<T>(a).containsAll(a) }; t("indexOf") { a.indexOf(x) }; t("minus") { a - x }; t("plus") { a + x }; t("toSet") { a.toSet() } } else println("else") }
fun <T> f(j: J<T>, l: ArrayList<T>, w: T) where T : CharSequence?, T : Comparable<*> {
    val n = ML<T>(ArrayList<T>()); t("add") { n.add(j.f) }; t("add list") { n.add(l[0]) }; t("add at") { n.add(0, j.f) }; t("+=") { n += j.f; n.size }; t("set") { n.add(w); n[0] = j.f; n.size }
    val b = B<T>(w); t("m") { b.m(j.f) }; t("m list") { b.m(l[0]) }; t("plus") { b + j.f }; t("get") { b[j.f] }; t("two") { b.two(w, j.f) }; t("va") { b.va(j.f) }; t("d") { b.d(j.f) }; t("v") { b.v = j.f; b.v }; t("private") { b.q(j) }; t("safe") { (b as B<T>?)?.m(j.f) }; t("run") { b.run { m(j.f) } }
}
fun <T : Any> g(j: J<T>, w: T) { val b = A<T>(w); t("A") { b.m(j.f) } }
fun main() { plain<String>(listOf(), null); f<String>(J<String>(), J<String>().list(), "w"); g<String>(J<String>(), "w") }

// CASE: `add` of an `AbstractMutableList` refuses it, and other members of Java don't
// FILE: J.java
import java.util.*; public class J<T> { public T f; public T got; public void put(T x) { got = x; } public static class K<T> extends J<T> {} }
// FILE: Main.kt
fun t(n: String, f: () -> Any?) { println("$n " + try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }) }
class ML<T>(val a: ArrayList<T>) : AbstractMutableList<T>() where T : CharSequence?, T : Comparable<*> { override val size get() = a.size; override fun get(index: Int): T = a.get(index); override fun add(index: Int, element: T) = a.add(index, element); override fun set(index: Int, element: T): T = a.set(index, element); override fun removeAt(index: Int): T = a.removeAt(index) }
class MS<T>(val a: HashSet<T>) : AbstractMutableSet<T>() where T : CharSequence?, T : Comparable<*> { override val size get() = a.size; override fun iterator() = a.iterator(); override fun add(element: T) = a.add(element) }
class MC<T>(val a: ArrayList<T>) : AbstractMutableCollection<T>() where T : CharSequence?, T : Comparable<*> { override val size get() = a.size; override fun iterator() = a.iterator(); override fun add(element: T) = a.add(element) }
class MM<T>(val a: HashMap<T, T>) : AbstractMutableMap<T, T>() where T : CharSequence?, T : Comparable<*> { override val entries get() = a.entries; override fun put(key: T, value: T): T? = a.put(key, value) }
class AL<T> : ArrayList<T>() where T : CharSequence?, T : Comparable<*>
class AO<T> : ArrayList<T>() where T : CharSequence?, T : Comparable<*> { override fun add(element: T) = super.add(element); override fun set(index: Int, element: T): T = super.set(index, element) }
class JK<T> : J<T>() where T : CharSequence?, T : Comparable<*> { override fun put(x: T) { super.put(x) } }
class DQ<T> : java.util.AbstractQueue<T>() where T : CharSequence?, T : Comparable<*> { val a = ArrayList<T>(); override val size get() = a.size; override fun iterator() = a.iterator(); override fun offer(e: T) = a.add(e); override fun poll(): T? = null; override fun peek(): T? = null }
fun <T> f(j: J<T>) where T : CharSequence?, T : Comparable<*> {
    val n = ML<T>(ArrayList<T>()); t("ML.add") { n.add(j.f) }; t("ML +=") { n += j.f }; t("ML.addAt") { n.add(0, j.f) }; t("ML as list") { (n as MutableList<T>).add(j.f) }; t("ML.addFirst") { n.addFirst(j.f) }; t("ML run") { n.run { add(j.f) } }; t("ML apply") { n.apply { add(j.f) }.size }; t("ML safe") { (n as ML<T>?)?.add(j.f) }
    t("MS.add") { MS<T>(HashSet<T>()).add(j.f) }; t("MC.add") { MC<T>(ArrayList<T>()).add(j.f) }; t("MM.put") { MM<T>(HashMap<T, T>()).put(j.f, j.f) }; t("MM.set") { val m = MM<T>(HashMap<T, T>()); m[j.f] = j.f; m.size }; t("AL.add") { AL<T>().add(j.f) }; t("AO.add") { AO<T>().add(j.f) }; t("AO.addAt") { AO<T>().add(0, j.f) }
    t("ArrayList.add") { ArrayList<T>().add(j.f) }; t("HashSet.add") { HashSet<T>().add(j.f) }; t("HashMap.put") { HashMap<T, T>().put(j.f, j.f) }; t("J.put") { J<T>().put(j.f) }; t("JK.put") { JK<T>().put(j.f) }; t("JK as J") { (JK<T>() as J<T>).put(j.f) }; t("DQ.offer") { DQ<T>().offer(j.f) }; t("DQ.add") { DQ<T>().add(j.f) }; t("Queue.add") { (DQ<T>() as java.util.Queue<T>).add(j.f) }
    t("ArrayDeque") { kotlin.collections.ArrayDeque<T>().add(j.f) }; t("mutableListOf") { mutableListOf<T>().add(j.f) }; t("addAll") { n.addAll(listOf<T>(j.f)) }
}
fun main() { f<String>(J<String>()) }

// CASE: casts and values from Java
// FILE: J.java
import java.util.*; public class J<T> { public T f; public T get() { return null; } public List<T> list() { return Collections.singletonList(null); } public static <T> T id(T x) { return x; } }
// FILE: Main.kt
fun t(n: String, f: () -> Any?) { println("$n " + try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }) }
class B<T>(var v: T) where T : CharSequence?, T : Comparable<*>
fun <T> p(x: T) where T : CharSequence?, T : Comparable<*> = "p$x"
fun <T> ret(j: J<T>): T where T : CharSequence?, T : Comparable<*> = j.get()
fun <T> ret2(j: J<T>): T where T : CharSequence?, T : Comparable<*> { return j.f }
fun <T> d(j: J<T>, n: T?) where T : CharSequence?, T : Comparable<*> {
    t("val") { val y: T = j.f; y }; t("call") { p<T>(j.f) }; t("call get") { p<T>(j.get()) }; t("ret") { ret<T>(j) }; t("ret2") { ret2<T>(j) }; t("ctor") { B<T>(j.f).v }; t("set") { val b = B<T>(j.f); b.v = j.get(); b.v }
    t("lambda") { val f: () -> T = { j.f }; f() }; t("assign") { var y: T = j.f; y = j.get(); y }; t("elvis") { val y: T = n ?: j.f; y }; t("if") { val y: T = if (n == null) j.f else n; y }; t("arg id") { J.id<T>(j.f) }; t("as T") { j.f as T }; t("null as T") { n as T }; t("as? T") { n as? T }; t("cast then is") { (n as T) is T }
    t("Any") { val a: Any = j.f; a }; t("bang") { j.f!! }; t("length") { j.f.length }; t("inferred") { val y = j.f; y is T }; t("vararg") { listOf<T>(j.f) }; t("object") { object { val q: T = j.f }.q }; t("let") { j.f.let { it is T } }; t("fun") { val f = fun(): T { return j.f }; f() }
}
fun main() { d<String>(J<String>(), null) }

// CASE: numbers with a nullable bound
// FILE: Main.kt
fun <T> plus(x: T?) where T : Int, T : Comparable<Int>? = if (x is T) x?.inc() ?: 0 else 0
fun <T> last(x: T?) where T : Int?, T : Comparable<Int> = if (x is T) x?.inc() ?: 0 else 0
fun <T> elvis(x: T?): Int where T : Int, T : Comparable<Int>? = if (x is T) x ?: 0 else 0
fun <T> branches(x: T?) where T : Long, T : Comparable<Long>? = when (x) { is T -> x?.toString() ?: "empty"; else -> "empty" }
fun <T> impossible(x: T?) where T : Int, T : Comparable<Int>? = x is T && x !is T
fun main() { println(listOf(plus<Int>(12), plus<Int>(null), last<Int>(12), last<Int>(null), elvis<Int>(12), elvis<Int>(null), branches<Long>(12L), branches<Long>(null), impossible<Int>(null))) }

// CASE: a null of Java as a receiver, where something else tells the type argument
// FILE: J.java
public class J<E> { public E f; public static String str() { return null; } }
// FILE: Main.kt
class Box<T>
fun <T> T.e(): Any? where T : CharSequence?, T : Comparable<T> = "e$this"
fun <T> T.l(y: List<T>): Any? where T : CharSequence?, T : Comparable<T> = "$this$y"
fun <T> T.box(): Box<T> where T : CharSequence?, T : Comparable<T> = Box()
context(b: Box<T>) fun <T> T.c(): Any? where T : CharSequence?, T : Comparable<T> = "c$this"
context(b: Box<T>) val <T> T.p: Any? where T : CharSequence?, T : Comparable<T> get() = "p$this"
operator fun <T> T.plus(y: T): Any? where T : CharSequence?, T : Comparable<T> = "$this$y"

inline fun <T> T.i(): Any? where T : CharSequence?, T : Comparable<T> = "i$this"
private fun <T> T.y(y: T?): Any? where T : CharSequence?, T : Comparable<T> = "$this$y"
private fun <T, U> T.w(y: U): Any? where T : CharSequence?, T : Comparable<T> = "$this$y"
private operator fun <T> T.not(): Any? where T : CharSequence?, T : Comparable<T> = "!$this"

class C<T>(val c: T) where T : CharSequence?, T : Comparable<T> {
    fun T.e() = "e$this"
    val T.p get() = "p$this"
}

inline fun t(n: String, f: () -> Any?) = println(n + try { f() } catch (e: NullPointerException) { "NPE" })

fun main() {
    t("written ") { J.str().e<String>() }
    t("list ") { J.str().l(listOf("a")) }
    t("result ") { val b: Box<String> = J.str().box(); b === b }
    t("context ") { with(Box<String>()) { J.str().c() } }
    t("property with a context ") { with(Box<String>()) { J.str().p } }
    t("operator ") { J.str() + "a" }
    t("inline ") { J.str().i() }
    t("written inline ") { J<String>().f.i<String>() }
    t("private and null ") { J.str().y(null) }
    t("other argument ") { J.str().w("a") }
    t("private operator ") { !J.str() }
    t("member ") { C("c").run { J.str().e() } }
    t("member property ") { C("c").run { J.str().p } }
}

// CASE: a null of a declared `T & Any` through classes, functions and arguments
// FILE: Main.kt
@Suppress("UNCHECKED_CAST")
open class P<B> {
    val v: B get() = null as B
    val l: List<B> get() = listOf(v)
    val f: () -> B get() = { v }
    fun m(): B = v
    inner class In { val v: B = this@P.v }
}
open class N<A> : P<A & Any>() { val ps: List<P<A & Any>> get() = listOf(this) }
class C<T> : N<T>() where T : CharSequence?, T : Comparable<T> {
    fun test() = listOf(v is T, l[0] is T, m() is T, f() is T, this.v is T, super.v is T)
}
class W<B>(p: P<B>) { val v: B = p.v }
fun <B> P<B>.x(): B = v
fun <B> P<B>.first(p: P<B>): B = v
fun <B> of(p: P<B>): B = p.v
fun <B> ofFirst(p: P<B>, q: P<B>): B = p.v
fun <B> ofAll(vararg p: P<B>): B = p[0].v
fun <B> ofNested(l: List<P<B>>): B = l[0].v
fun <B, Q : P<B>> ofBound(q: Q): B = q.v
fun <X> id(x: X): X = x

fun <T> f(n: N<T>, c: C<T>, p: P<T>, a: Array<N<T>>): Any? where T : CharSequence?, T : Comparable<T> {
    val w = W(n)
    val v = n.v
    return listOf(
        listOf(n.v is T, n.v !is T, when (n.v) { is T -> "y"; else -> "n" }),
        listOf(n.f() is T, n.m() is T, n.l[0] is T, n.In().v is T, N<T>().v is T, c.v is T),
        listOf(n.x() is T, of(n) is T, W(n).v is T, id(n).v is T, a[0].v is T, listOf(n)[0].v is T, Pair(n, 1).first.v is T),
        listOf(ofFirst(n, p) is T, n.first(p) is T, ofAll(n) is T, ofNested(n.ps) is T, ofBound(n) is T),
        listOf(p.v is T, w.v is T, v is T),
    )
}

fun main() = println(listOf(f<String>(N(), C(), P(), arrayOf(N())), C<String>().test()))

// CASE: `add` through a class of Java that extends `AbstractMutableList`
// FILE: J.java
public class J<E> extends kotlin.collections.AbstractMutableList<E> {
    public static String str() { return null; }
    public E get(int i) { return null; }
    public E set(int i, E x) { return null; }
    public void add(int i, E x) { System.out.println("added " + x); }
    public E removeAt(int i) { return null; }
    public int getSize() { return 0; }
}
// FILE: Main.kt
class K<T> : J<T>()

inline fun t(n: String, f: () -> Any?) = println(n + try { f() } catch (e: NullPointerException) { "NPE" })

fun main() {
    val a: AbstractMutableList<String> = K<String>()
    t("Java ") { J<String>().add(J.str()) }
    t("Kotlin below Java ") { K<String>().add(J.str()) }
    t("AbstractMutableList ") { a.add(J.str()) }
}

// CASE: a null of a declared `T & Any` through bounds, lambdas, contexts and references
// FILE: Main.kt
@Suppress("UNCHECKED_CAST")
open class P<B> {
    val v: B get() = null as B
    fun String.own(): B = v
    inner class In { val v: B = this@P.v }
    operator fun component1(): B = v
}
class N<A> : P<A & Any>() {
    fun p(): P<A & Any> = this
    fun taken(f: (P<A & Any>) -> Any?): Any? = f(this)
    fun with(f: P<A & Any>.() -> Any?): Any? = f()
}
class W<B, X>(p: P<B>, x: X) { val v: B = p.v }
fun <B, Q : P<B>, R : Q> ofBound(r: R): B = r.v
fun <B> ofLambda(f: () -> P<B>): B = f().v
fun <B, X> ofBoth(p: P<B>, x: X): B = p.v
context(p: P<B>) val <B> Any.context: B get() = p.v

fun <T> f(n: N<T>): Any? where T : CharSequence?, T : Comparable<T> = listOf(
    listOf(ofBound(n) is T, ofLambda { n } is T, ofLambda(n::p) is T, ofBoth<_, Int>(n, 1) is T, W<_, Int>(n, 1).v is T),
    with(n) { listOf("x".context is T, "x".own() is T) },
    listOf((n::v).get() is T, N<T>::v.get(n) is T, (n::v)() is T, n.In().v is T),
    listOf(n.taken { it.v is T }, n.taken { p -> p.v is T }, n.with { v is T }, n.taken { (a) -> a is T }),
)

fun main() = println(f<String>(N()))

// CASE: a `T` through variables, declared types and operators
// FILE: Main.kt
@Suppress("UNCHECKED_CAST")
open class P<B> {
    val v: B get() = null as B
    val self: P<B> get() = this
    operator fun get(i: Int): B = v
}
open class N<A> : P<A & Any>()
class C<T>(val p: P<T>, n: N<T>) where T : CharSequence?, T : Comparable<T> {
    val inferred = n.self
    fun returned() = p
    fun test() = listOf(p.v is T, this.p[0] is T, inferred.v is T, returned().v is T)
}
operator fun <B> P<B>.unaryMinus(): B = v
fun <B> P<B>.ext(): B = v
fun <X> id(x: X): X = x

fun <T> f(n: N<T>, p: P<T>, l: List<T>, c: C<T>): Any? where T : CharSequence?, T : Comparable<T> {
    val self = n.self
    val lambda = { n.v }
    val made = P<T>()
    fun local() = p
    return listOf(
        listOf(p.v is T, p[0] is T, p.self.self.v is T, (-p) is T, p.ext() is T, id(p.v) is T),
        listOf(self.v is T, lambda() is T, local().v is T, (n.self as P<T>).v is T, made.v is T),
        listOf(l[0] is T, l.first() is T, listOf<T>(n.v)[0] is T, c.p.v is T, c.inferred[0] is T),
        c.test(),
    )
}

fun main() {
    val n = N<String>()
    println(f<String>(n, n, listOf(n.v), C(n, n)))
}

// CASE: when a null of Java as a receiver is refused
// FILE: J.java
public class J { public static String str() { return null; } }
// FILE: Main.kt
var calls = 0
fun <T> T.e(i: Int = ++calls) where T : CharSequence?, T : Comparable<T> = "$this"
fun <T> T.same(i: Int): T where T : CharSequence?, T : Comparable<T> = this
var <T> T.p: Int where T : CharSequence?, T : Comparable<T>
    get() = 1
    set(i) { println("$this $i") }

inline fun t(n: String, f: () -> Any?) {
    calls = 0
    println(n + try { f() } catch (e: Exception) { e.javaClass.simpleName } + " " + calls)
}

fun main() {
    t("default ") { J.str().e() }
    t("argument ") { J.str().e(++calls) }
    t("written ") { J.str().e<String>(++calls) }
    t("throws ") { J.str().e(throw IllegalStateException()) }
    t("result ") { val s: String? = J.str().same(++calls); s }
    t("not null ") { val s: String = J.str().same(++calls); s }
    t("property ") { J.str().p }
    t("set ") { J.str().p = ++calls }
}

// CASE: a null of a declared `T & Any` through an alias's constructor and through bounds of bounds
// FILE: Main.kt
@Suppress("UNCHECKED_CAST")
open class P<B> {
    val v: B get() = null as B
    val self: P<B> get() = this
}
typealias DP<A> = P<A & Any>
class N<A> : P<A & Any>()
class Box<X>(val x: X)
fun <B> read(p: P<B>): B = p.v
fun <B> readBox(b: Box<out P<B>>): B = b.x.v

fun <T> made(): Any? where T : CharSequence?, T : Comparable<T> = listOf(DP<T>().v is T, DP<T>().self.v is T, read(DP<T>()) is T)
fun <T, U : N<T>, V : U> bounds(x: V, b: Box<V>): Any? where T : CharSequence?, T : Comparable<T> = listOf(read(x) is T, readBox(b) is T, x.v is T)

fun main() {
    println(made<String>())
    println(bounds<String, N<String>, N<String>>(N(), Box(N())))
}

// CASE: a receiver from Java that is unboxed, or refused after default values
// FILE: J.java
public class J {
    public static Long number() { return 5L; }
    public static String str() { return null; }
}
// FILE: Main.kt
class Box<A>
fun <T> T.e(x: T) where T : Number?, T : Comparable<T> = this
fun <T> T.d(x: T, i: Int = throw IllegalStateException()) where T : Any?, T : CharSequence = "d$this"
fun <T> T.b(i: Int = throw IllegalStateException()): Box<T> where T : Any?, T : CharSequence = Box()

inline fun t(f: () -> Any?) = println(try { f() } catch (e: Exception) { e.javaClass.simpleName })

fun main() {
    t { J.number().e(2L) }
    t { J.str().d("") }
    t { J.str().b() }
    t { val b: Box<String> = J.str().b(); "ok" }
}

// CASE: a null of Java as a receiver is refused where the call fixes the type argument to one without null
// FILE: lib/L.kt
class Box<A>
class In<in A>
class Inv<A : CharSequence?>
fun <X> mk(b: Box<X>): Box<X> = b
fun <X> mkx(x: X): Box<X> = Box()
fun <X> none(): Box<X> = Box()
fun <T> T.e(x: T) where T : Any?, T : CharSequence = "e$this"
fun <T> T.v(vararg x: T) where T : Any?, T : CharSequence = "v$this"
fun <T> T.l(x: List<T>) where T : Any?, T : CharSequence = "l$this"
fun <T> T.lb(x: List<Box<T>>) where T : Any?, T : CharSequence = "lb$this"
fun <T> T.bl(x: Box<List<T>>) where T : Any?, T : CharSequence = "bl$this"
fun <T> T.bx(x: Box<T>) where T : Any?, T : CharSequence = "bx$this"
fun <T> T.bo(x: Box<out T>) where T : Any?, T : CharSequence = "bo$this"
fun <T> T.i(x: In<T>) where T : Any?, T : CharSequence = "i$this"
fun <T> T.f(x: (T) -> Unit) where T : Any?, T : CharSequence = "f$this"
fun <T> T.fr(x: () -> T) where T : Any?, T : CharSequence = "fr$this"
fun <T> T.fb(x: () -> Box<T>) where T : Any?, T : CharSequence = "fb$this"
fun <T> T.a(x: Array<T>) where T : Any?, T : CharSequence = "a$this"
fun <T> T.r(): Box<T> where T : Any?, T : CharSequence = Box()
fun <T, U : T> T.u(x: U) where T : Any?, T : CharSequence = "u$this"
fun <T, U : Box<T>> T.ub(x: U) where T : Any?, T : CharSequence = "ub$this"
context(c: Box<T>) fun <T> T.c() where T : Any?, T : CharSequence = "c$this"
class M<T> where T : Any?, T : CharSequence { fun T.m() = "m$this" }
infix fun <T> T.inf(x: T) where T : Any?, T : CharSequence = "inf$this"
operator fun <T> T.get(x: T) where T : Any?, T : CharSequence = "get$this"
operator fun <T> T.contains(x: Box<T>): Boolean where T : Any?, T : CharSequence = this == null
val <T> T.p: String where T : Any?, T : CharSequence get() = "p$this"
inline fun <T> T.inl(x: Box<T>) where T : Any?, T : CharSequence = "inl$this"
fun <T> T.same(): T where T : Any?, T : CharSequence = this
fun <T> T.d(x: Box<T>, i: Int = throw IllegalStateException()) where T : Any?, T : CharSequence = "d$this"
// FILE: J.java
public class J {
    public static String str() { return null; }
    public static Box<String> box() { return new Box<>(); }
}
// FILE: Main.kt
inline fun t(n: String, f: () -> Any?) { println(n + " " + try { f() } catch (e: Throwable) { e.javaClass.simpleName }) }
fun box(b: Box<String>) = b
fun main() {
    val s: String = "s"; val sn: String? = "s"; val b = Box<String>()
    t("e1") { J.str().e("") }
    t("e2") { J.str().e(s) }
    t("e3") { J.str().e(J.str()) }
    t("v") { J.str().v(s, "") }
    t("v0") { J.str().v() }
    t("l1") { J.str().l(listOf(s)) }
    t("l2") { val l: List<String> = listOf(s); J.str().l(l) }
    t("lb1") { J.str().lb(listOf(b)) }
    t("lb2") { J.str().lb(listOf(Box())) }
    t("lb3") { J.str().lb(listOf()) }
    t("bl1") { J.str().bl(Box<List<String>>()) }
    t("bl2") { J.str().bl(Box()) }
    t("bx1") { J.str().bx(b) }
    t("bx2") { J.str().bx(Box()) }
    t("bx3") { J.str().bx(Box<String>()) }
    t("bx4") { J.str().bx(mk(b)) }
    t("bx5") { J.str().bx(mkx("")) }
    t("bx6") { J.str().bx(none()) }
    t("bx7") { J.str().bx(J.box()) }
    t("bx8") { J.str().bx(if (s == "") b else Box()) }
    t("bo1") { J.str().bo(b) }
    t("bo2") { J.str().bo(Box()) }
    t("i1") { J.str().i(In<String>()) }
    t("i2") { J.str().i(In<Any?>()) }
    t("i3") { J.str().i(In()) }
    t("f1") { J.str().f { } }
    t("f2") { J.str().f { x: String -> } }
    t("fr1") { J.str().fr { "" } }
    t("fb1") { J.str().fb { b } }
    t("fb2") { J.str().fb { Box() } }
    t("a1") { J.str().a(arrayOf("")) }
    t("a2") { val a: Array<String> = arrayOf(""); J.str().a(a) }
    t("r1") { J.str().r(); 1 }
    t("r2") { val r: Box<String> = J.str().r(); 1 }
    t("r3") { box(J.str().r()); 1 }
    t("r4") { val r = J.str().r(); 1 }
    t("r5") { mk(J.str().r()); 1 }
    t("u1") { J.str().u("") }
    t("ub1") { J.str().ub(b) }
    t("ub2") { J.str().ub(Box<String>()) }
    t("c1") { with(b) { J.str().c() } }
    t("m1") { with(M<String>()) { J.str().m() } }
    t("inf1") { J.str() inf "" }
    t("get1") { J.str()[""] }
    t("in1") { b in J.str() }
    t("p1") { J.str().p }
    t("inl1") { J.str().inl(b) }
    t("inl2") { J.str().inl(Box()) }
    t("same1") { val x: String = J.str().same(); x }
    t("same2") { J.str().same<String>() }
    t("same3") { J.str().same().length }
    t("d1") { J.str().d(b) }
    t("d2") { J.str().d(Box()) }
    t("d3") { J.str().d(throw IllegalArgumentException()) }
    t("w1") { J.str().bx<String>(Box()) }
    t("w2") { J.str().bx<_>(Box()) }
    t("w3") { J.str().bx<_>(b) }
}

// CASE: a null of Java as the operand of an operator
// FILE: lib/L.kt
class Box<A>
operator fun <T> T.not() where T : Any?, T : CharSequence = "not$this"
operator fun <T> T.unaryMinus() where T : Any?, T : CharSequence = "neg$this"
operator fun <T> T.inc(): T where T : Any?, T : CharSequence { println("inc$this"); return this }
operator fun <T> T.minus(x: T) where T : Any?, T : CharSequence = "minus$this"
operator fun <T> T.times(x: Box<T>) where T : Any?, T : CharSequence = "times$this"
operator fun <T> T.rangeTo(x: T) where T : Any?, T : CharSequence = "to$this"
operator fun <T> T.compareTo(x: Box<T>): Int where T : Any?, T : CharSequence { println("cmp$this"); return 0 }
operator fun <T> T.compareTo(x: Int): Int where T : Any?, T : CharSequence { println("cmp$this"); return 0 }
operator fun <T> T.get(x: Int) where T : Any?, T : CharSequence = "get$this"
operator fun <T> T.get(x: Box<T>) where T : Any?, T : CharSequence = "getb$this"
operator fun <T> T.set(x: Int, y: T) where T : Any?, T : CharSequence { println("set$this") }
operator fun <T> T.set(x: Int, y: Box<T>) where T : Any?, T : CharSequence { println("setb$this") }
operator fun <T> T.contains(x: Int): Boolean where T : Any?, T : CharSequence { println("in$this"); return true }
operator fun <T> T.contains(x: Box<T>): Boolean where T : Any?, T : CharSequence { println("inb$this"); return true }
operator fun <T> T.component1() where T : Any?, T : CharSequence = "c1$this"
operator fun <T> T.iterator(): Iterator<T> where T : Any?, T : CharSequence { println("it$this"); return listOf<T>().iterator() }
operator fun <T> T.invoke() where T : Any?, T : CharSequence = "invoke$this"
operator fun <T> T.invoke(x: Box<T>) where T : Any?, T : CharSequence = "invokeb$this"
operator fun <T> T.plusAssign(x: Int) where T : Any?, T : CharSequence { println("pa$this") }
operator fun <T> T.divAssign(x: Box<T>) where T : Any?, T : CharSequence { println("da$this") }
operator fun <T> T.getValue(a: Any?, b: Any?): String where T : Any?, T : CharSequence = "gv$this"
var <T> T.p: String where T : Any?, T : CharSequence
    get() = "p$this"
    set(v) { println("ps$this") }
// FILE: J.java
public class J { public static String str() { return null; } }
// FILE: Main.kt
inline fun t(n: String, f: () -> Any?) { println(n + " " + try { f() } catch (e: Throwable) { e.javaClass.simpleName }) }
class H { val j = J.str() }
fun main() {
    val b = Box<String>(); val s = "s"
    t("not") { !J.str() }
    t("neg") { -J.str() }
    t("inc") { var x = J.str(); x++; 1 }
    t("inc2") { var x = J.str(); ++x; 1 }
    t("minus") { J.str() - "" }
    t("minus2") { J.str() - s }
    t("times") { J.str() * b }
    t("times2") { J.str() * Box() }
    t("to") { J.str()..s }
    t("cmp") { J.str() < 1 }
    t("cmp2") { J.str() < b }
    t("get") { J.str()[1] }
    t("getb") { J.str()[b] }
    t("set") { J.str()[1] = "" }
    t("setb") { J.str()[1] = b }
    t("in") { 1 in J.str() }
    t("notin") { 1 !in J.str() }
    t("inb") { b in J.str() }
    t("c1") { val (a) = J.str(); a }
    t("for") { for (x in J.str()) { }; 1 }
    t("inv") { J.str()() }
    t("inv2") { val x = J.str(); x() }
    t("invb") { J.str()(b) }
    t("pa") { val x = J.str(); x += 1; 1 }
    t("da") { val x = J.str(); x /= b; 1 }
    t("da2") { H().j /= b; 1 }
    t("gv") { val x by J.str(); x }
    t("p") { J.str().p }
    t("p2") { J.str().p = ""; 1 }
    t("p3") { J.str().p += ""; 1 }
    t("dot not") { J.str().not() }
    t("dot minus") { J.str().minus("") }
    t("run") { J.str().run { not() } }
    t("run2") { J.str().run { times(b) } }
    t("with") { with(J.str()) { p } }
}

// CASE: a null of Java as the receiver of a property, and in a `vararg`
// FILE: J.java
public class J { public static String str() { return null; } }
// FILE: L.kt
class Box<A>
class Out<out A>
val <T> T.b: Box<T> where T : Any?, T : CharSequence get() = Box()
val <T> T.o: Out<T> where T : Any?, T : CharSequence get() = Out()
val <T> T.lb: List<Box<T>> where T : Any?, T : CharSequence get() = listOf()
val <T> T.s: T where T : Any?, T : CharSequence get() = this
var <T> T.w: Box<T> where T : Any?, T : CharSequence
    get() = Box()
    set(v) { println("w$this") }
context(c: Box<T>) val <T> T.c: String where T : Any?, T : CharSequence get() = "c$this"
fun <T> T.v(vararg x: T) where T : Any?, T : CharSequence = "v$this"
fun <T> va(vararg x: T) where T : Any?, T : CharSequence = "va${x[0]}"
fun <T> va2(vararg x: T) where T : Any?, T : CharSequence? = "va${x[0]}"
// FILE: Main.kt
inline fun t(n: String, f: () -> Any?) { println(n + " " + try { f() } catch (e: Throwable) { e.javaClass.simpleName }) }
fun box(b: Box<String>) = "ok"
fun <X> id(x: X) = x
fun <T> gen(x: T?, y: T?): Any? where T : Any?, T : CharSequence = if (x is T && y is T) va<T>(x, y) + x.v(y) else "no"
class M<T>(val x: T) where T : Any?, T : CharSequence { fun m() = va(x) + x.v(x) + va<T>(*arrayOf<Any?>(x) as Array<T>) }
class H<X>(val v: X) { fun take(x: X) = "ok" }
fun returned(): Box<String> = J.str().b
fun inferred() = J.str().b
fun main() {
    val b = Box<String>()
    t("b1") { val r: Box<String> = J.str().b; "ok" }
    t("b2") { val r = J.str().b; "ok" }
    t("b3") { box(J.str().b) }
    t("b6") { val r: Box<out String> = J.str().b; "ok" }
    t("b7") { val r: Any? = J.str().b; "ok" }
    t("b8") { val r: Box<String>? = J.str().b; "ok" }
    t("b11") { val r: Box<String> = if (b == b) J.str().b else b; "ok" }
    t("b13") { returned(); "ok" }
    t("b14") { listOf<Box<String>>(J.str().b); "ok" }
    t("b15") { val r: Iterable<Box<String>> = J.str().lb; "ok" }
    t("b16") { var r = b; r = J.str().b; "ok" }
    t("b17") { inferred(); "ok" }
    t("a1") { id<Box<String>>(J.str().b); "ok" }
    t("a3") { val r: Box<String> = id(J.str().b); "ok" }
    t("a8") { id<Any>(J.str().b); "ok" }
    t("a9") { id<Box<out String>>(J.str().b); "ok" }
    t("h1") { H(b).take(J.str().b) }
    t("h2") { H<Any>(1).take(J.str().b) }
    t("h3") { H<Box<String>>(J.str().b); "ok" }
    t("h4") { val h: H<Box<String>> = H(J.str().b); "ok" }
    t("l1") { mutableListOf(b).add(J.str().b); "ok" }
    t("e1") { val r: Box<String> = J.str().b ?: b; "ok" }
    t("w3") { val r: Box<String> = J.str().w; "ok" }
    t("o1") { val r: Out<String> = J.str().o; "ok" }
    t("o2") { J.str().o; "ok" }
    t("lb1") { val r: List<Box<String>> = J.str().lb; "ok" }
    t("s1") { J.str().s; "ok" }
    t("s2") { val r: String = J.str().s; "ok" }
    t("c1") { with(b) { J.str().c } }
    t("v1") { J.str().v(J.str()) }
    t("v2") { "a".v(J.str()) }
    t("v3") { va(J.str()) }
    t("v4") { va("a", J.str()) }
    t("v5") { va<String>(J.str()) }
    t("v6") { va2(J.str()) }
    t("v7") { va(*arrayOf(J.str())) }
    t("g1") { gen<String>(null, null) }
    t("g2") { gen("a", null) }
    t("m1") { M<String>("a").m() }
}

// CASE: the same with a library, whose declarations take the null where the type argument does
// FILE: J.java
public class J { public static String str() { return null; } }
// FILE: lib/L.kt
class Box<A>
class Out<out A>
val <T> T.b: Box<T> where T : Any?, T : CharSequence get() = Box()
val <T> T.o: Out<T> where T : Any?, T : CharSequence get() = Out()
val <T> T.lb: List<Box<T>> where T : Any?, T : CharSequence get() = listOf()
val <T> T.s: T where T : Any?, T : CharSequence get() = this
var <T> T.w: Box<T> where T : Any?, T : CharSequence
    get() = Box()
    set(v) { println("w$this") }
context(c: Box<T>) val <T> T.c: String where T : Any?, T : CharSequence get() = "c$this"
fun <T> T.v(vararg x: T) where T : Any?, T : CharSequence = "v$this"
fun <T> va(vararg x: T) where T : Any?, T : CharSequence = "va${x[0]}"
fun <T> va2(vararg x: T) where T : Any?, T : CharSequence? = "va${x[0]}"
// FILE: Main.kt
inline fun t(n: String, f: () -> Any?) { println(n + " " + try { f() } catch (e: Throwable) { e.javaClass.simpleName }) }
fun box(b: Box<String>) = "ok"
fun <X> id(x: X) = x
fun returned(): Box<String> = J.str().b
fun <T> gen(x: T?, y: T?): Any? where T : Any?, T : CharSequence = if (x is T && y is T) va<T>(x, y) + x.v(y) else "no"
class M<T>(val x: T) where T : Any?, T : CharSequence { fun m() = va(x) + x.v(x) + va<T>(*arrayOf<Any?>(x) as Array<T>) }
fun main() {
    val b = Box<String>()
    t("b1") { val r: Box<String> = J.str().b; "ok" }
    t("b2") { val r = J.str().b; "ok" }
    t("b3") { box(J.str().b) }
    t("b4") { id(J.str().b); "ok" }
    t("b5") { J.str().b; "ok" }
    t("b6") { val r: Box<out String> = J.str().b; "ok" }
    t("b7") { val r: Any? = J.str().b; "ok" }
    t("b8") { val r: Box<String>? = J.str().b; "ok" }
    t("b10") { if (b == b) J.str().b else b; "ok" }
    t("b12") { val r: Box<String> = J.str().b.also { }; "ok" }
    t("b13") { returned(); "ok" }
    t("b14") { listOf<Box<String>>(J.str().b); "ok" }
    t("b15") { val r: Iterable<Box<String>> = J.str().lb; "ok" }
    t("b16") { var r = b; r = J.str().b; "ok" }
    t("o1") { val r: Out<String> = J.str().o; "ok" }
    t("o2") { J.str().o; "ok" }
    t("lb1") { val r: List<Box<String>> = J.str().lb; "ok" }
    t("lb2") { J.str().lb; "ok" }
    t("s1") { J.str().s; "ok" }
    t("s2") { val r: String = J.str().s; "ok" }
    t("w1") { J.str().w = b; "ok" }
    t("w2") { J.str().w = Box(); "ok" }
    t("w3") { val r: Box<String> = J.str().w; "ok" }
    t("w4") { J.str().w; "ok" }
    t("c1") { with(b) { J.str().c } }
    t("v1") { J.str().v(J.str()) }
    t("v2") { "a".v(J.str()) }
    t("v3") { va(J.str()) }
    t("v4") { va("a", J.str()) }
    t("v5") { va<String>(J.str()) }
    t("v6") { va2(J.str()) }
    t("v7") { va(*arrayOf(J.str())) }
    t("g1") { gen<String>(null, null) }
    t("g2") { gen("a", null) }
    t("m1") { M<String>("a").m() }
}
