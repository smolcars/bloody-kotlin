// Java and unchecked casts can give null for a type that isn't nullable. `is String?` is false for such a null, and true for one of a nullable or platform type.
// FILE: J.java
import java.util.*; public class J<T> { public T f; public static String s; public List<T> list() { return Collections.singletonList(null); } public static String platform() { return null; } }

// CASE: elements of a list, in every form of the test
// FILE: Main.kt
fun t(n: String, f: () -> Any?) { println("$n " + try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }) }
fun main() {
    val l: List<String> = J<String>().list()
    t("is") { listOf(l[0] is Any?, l[0] is String?, l[0] is CharSequence?) }
    t("not") { listOf(l[0] !is Any?, l[0] !is String?, !(l[0] is String?)) }
    t("if") { if (l[0] is String?) "y" else "n" }
    t("if not") { if (l[0] !is String?) "y" else "n" }
    t("and, or") { listOf(l[0] is String? && l.size == 1, l[0] !is String? || l.size == 2) }
    t("while") { var n = 0; while (l[0] is String? && n < 3) n++; n }
    t("when") { when (l[0]) { is String? -> "y"; else -> "n" } }
    t("when not") { when (l[0]) { !is String? -> "y"; else -> "n" } }
    t("when of several") { when (l[0]) { "a", is String? -> "y"; else -> "n" } }
    t("when after another") { when (l[0]) { !is String -> "x"; is String? -> "y" } }
    t("when variable") { when (val s = l[0]) { is Any? -> "y$s"; else -> "n$s" } }
    t("when without subject") { when { l[0] is String? -> "y"; else -> "n" } }
    t("exhaustive") { when (l[0]) { is String? -> "y" } }
    t("exhaustive Any") { when (l[0]) { is Any? -> "y" } }
    t("exhaustive variable") { when (val s = l[0]) { is String? -> "y$s" } }
    t("exhaustive statement") { when (l[0]) { is String? -> println("y") } }
}

// CASE: other values of a non-null type
// FILE: Main.kt
fun t(n: String, f: () -> Any?) { println("$n " + try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }) }
abstract class Early { init { println("early ${read()}") }; abstract val s: String; fun read() = listOf(s is String?, when (s) { is String? -> "y"; else -> "n" }) }
class Late : Early() { override val s: String = "s" }
class Holder(val any: Any, l: List<String>) { val own = l[0] }
@JvmInline value class Text(val s: String)
enum class E { A }
sealed interface S { class A : S; class B : S }
fun <T> cast(x: Any?): T = x as T
fun parameter(x: String) = x is String?
inline fun copied(x: Any) = when (x) { is String? -> "y"; else -> "n" }
fun main() {
    val l: List<String> = J<String>().list()
    val ints: List<Int> = J<Int>().list()
    val texts: List<Text> = J<Text>().list()
    val entries: List<E> = J<E>().list()
    val sealed: List<S> = J<S>().list()
    val lists: List<MutableList<String>> = J<MutableList<String>>().list()
    val functions: List<() -> Unit> = J<() -> Unit>().list()
    Late()
    t("local") { val x = l[0]; listOf(x is String?, x is Any?) }
    t("wider local") { val x: Any = l[0]; listOf(x is String?, when (x) { is Any? -> "y"; else -> "n" }) }
    t("property") { Holder("a", l).own is String? }
    t("calls") { listOf(l.first() is String?, l.map { it }[0] is String?, cast<String>(null) is String?) }
    t("lambda parameter") { l.map { it is String? } }
    t("lambda receiver") { l[0].run { this is String? } }
    t("loop") { val r = ArrayList<Any?>(); for (x in l) r.add(x is String?); r }
    t("branches") { (if (l.size == 1) l[0] else "a") is String? }
    t("elvis") { (J.s ?: l[0]) is String? }
    t("array") { val a = arrayOf(l[0]); listOf(a[0] is String?, when (a[0]) { is String? -> "y"; else -> "n" }) }
    t("boxed number") { listOf(ints[0] is Int?, ints[0] is Any?) }
    t("value class") { listOf(texts[0] is Text?, texts[0] is Any?) }
    t("enum") { when (entries[0]) { is E? -> "y"; else -> "n" } }
    t("sealed") { when (sealed[0]) { is S.A? -> "a"; is S.B? -> "b" } }
    t("mutable list") { listOf(lists[0] is MutableList<*>?, lists[0] is List<*>?) }
    t("function") { listOf(functions[0] is Function0<*>?, functions[0] is Any?) }
    t("copied") { copied(l[0]) }
    // These throw before the test.
    t("parameter") { parameter(l[0]) }
    t("sequence") { l.asSequence().map { it }.first() is String? }
    t("lambda") { val f: (String) -> Any? = { it is String? }; (f as (Any?) -> Any?)(null) }
    t("anonymous function") { val f = fun(x: Any): Any? { return x is Any? }; (f as (Any?) -> Any?)(null) }
}

// CASE: values of nullable and platform types, and smart casts
// FILE: Main.kt
fun t(n: String, f: () -> Any?) { println("$n " + try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }) }
interface P
interface Q
interface R
fun equal(x: String?): Any? { val a = J<String>().list() as List<String>; return if (x == a[0]) x is String? else "other" }
fun main() {
    val l: List<String> = J<String>().list()
    val nullable: List<String?> = l
    t("nullable") { listOf(nullable[0] is String?, nullable[0] !is Any?, when (nullable[0]) { is String? -> "y" }) }
    t("platform") { listOf(J.platform() is String?, J.s !is Any?, J<String>().f is String?, J<String>().list()[0] is String?, when (J.platform()) { is String? -> "y" }) }
    t("platform local") { val x = J.platform(); listOf(x is String?, when (x) { is Any? -> "y"; else -> "n" }) }
    t("platform inferred") { listOf(listOf(J.s)[0] is String?, J.s.let { it } is String?, (if (l.size == 1) l[0] else J.s) is String?) }
    t("nullable branch") { (if (l.size == 1) l[0] else null) is String? }
    t("nullable local") { val x: String? = l[0]; listOf(x is String?, when (x) { is String? -> "y"; else -> "n" }) }
    t("safe call") { val x: String? = null; listOf(x?.trim() is String?, x?.length is Int?) }
    t("known to be null") { val x: String? = l[0]; if (x == null) listOf(x is String?, when (x) { is String? -> "y"; else -> "n" }) else "other" }
    t("is nullable") { val x: Any? = l[0]; if (x is String?) x is CharSequence? else "other" }
    t("assigned") { var x: Any? = 1; x = l[0]; listOf(x is String?, when (x) { is String? -> "y"; else -> "n" }) }
    t("assigned platform") { var x: Any? = 1; x = J.platform(); listOf(x is String?, when (x) { is String? -> "y"; else -> "n" }) }
    t("equal") { equal(null) }
    t("smart cast to two") { var x: P? = null; x = (J<P>().list() as List<P>)[0]; x as Q?; listOf(x is R?, x !is R?) }
}

// CASE: values of a type parameter
// FILE: Main.kt
fun t(n: String, f: () -> Any?) { println("$n " + try { "${f()}" } catch (e: Throwable) { e.javaClass.simpleName }) }
class C<T>(val l: List<T>) where T : CharSequence?, T : Comparable<*> {
    fun own(o: C<T>) = listOf(o.l[0] is String?, when (o.l[0]) { is String? -> "y"; else -> "n" })
    fun captured(o: C<out T>) = listOf(o.l[0] is String?, when (o.l[0]) { is String? -> "y"; else -> "n" })
}
fun <T> open(l: List<T>) = listOf(l[0] is String?, l[0] is Any?)
fun <T> mixed(l: List<T>) where T : CharSequence?, T : Comparable<*> = listOf(l[0] is String?, l[0] is Any?)
fun projected(o: C<out String>) = o.l[0] is String?
fun chosen(o: C<String>) = o.l[0] is String?
fun main() {
    val l: List<String> = J<String>().list()
    t("own") { C(l).own(C(l)) }
    t("captured") { C(l).captured(C(l)) }
    t("open") { open(l) }
    t("mixed") { mixed(l) }
    t("projected") { projected(C(l)) }
    t("chosen") { chosen(C(l)) }
}

// CASE: a reified target takes the null that the class itself doesn't
// FILE: lib/Lib.kt
package lib
fun direct(a: Array<Any>) = listOf(a[0] is String?, a[0] !is String?, when (a[0]) { is String? -> "y"; else -> "n" })
inline fun <reified T> reified(a: Array<Any>) = listOf(a[0] is T, a[0] !is T, when (a[0]) { is T -> "y"; else -> "n" })
inline fun <reified T> both(a: Array<Any>) = listOf(a[0] is T, a[0] is T?, a[0] is String?)
inline fun <reified T> later(a: Array<Any>): () -> Any? = { listOf(a[0] is T, a[0] is String?) }
inline fun <reified T> passed(a: Array<Any>) = reified<T>(a)
inline fun <T : Any> tested(x: T, test: (T) -> Any?) = test(x)
// FILE: Main.kt
import lib.*
inline fun <reified T> own(a: Array<Any>) = listOf(a[0] is T, a[0] !is T, a[0] is String?)
fun main() {
    val a = arrayOfNulls<Any>(1) as Array<Any>
    println(listOf(a[0] is String?, a[0] is Any?))
    println(direct(a))
    println(listOf(own<String?>(a), own<String>(a)))
    println(listOf(reified<String?>(a), reified<String>(a), reified<Any?>(a)))
    println(listOf(both<String?>(a), both<String>(a)))
    println(listOf(later<String?>(a)(), later<String>(a)()))
    println(listOf(passed<String?>(a), passed<String>(a)))
    println(tested(a[0]) { it is String? })
}
