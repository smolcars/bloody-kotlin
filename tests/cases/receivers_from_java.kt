// FILE: J.java
import java.util.*;
import org.jetbrains.annotations.NotNull;
public class J {
    public static <T> T same(T t) { return t; }
    public static <T> T nul() { return null; }
    public static C none() { return null; }
    public static @NotNull C notNull() { return null; }
    public static String text() { return null; }
    public static Integer number() { return null; }
    public static List<String> texts() { return null; }
    public static List<C> list() { return Arrays.asList(null, null); }
    public static C field;
    public static class Box<T> { public T v; public Box(T v) { this.v = v; } public T getP() { return v; } public void setP(T t) { v = t; } }
}
// FILE: NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: C.kt
class C(val n: Int) { override fun toString() = "C" }
// CASE: operators on the boxes that Java returns
// FILE: Main.kt
import kotlin.time.Duration.Companion.seconds
@JvmInline value class V(val n: Int) { fun f() = n * 2; operator fun plus(o: V) = V(n + o.n); operator fun component1() = n; operator fun get(i: Int) = n + i; operator fun invoke(i: Int) = n * i; fun V.member() = n * 10 + this@V.n; val V.property get() = n * 10 + this@V.n; inline fun V.copied() = n * 10 + this@V.n; operator fun V.minus(i: Int) = n * 10 + this@V.n - i }
fun V.ext() = n + 100
fun main() {
    println("${J.same(7u) / 2u} ${J.same(7u) + 2u} ${J.same(7u) - 2u} ${J.same(7u) * 2u} ${J.same(7u) % 2u} ${7u / J.same(2u)}")
    println("${J.same(7u) < 8u} ${J.same(7u) == 7u} ${7u == J.same(7u)} ${J.same(7u) in 1u..9u} ${J.same(7u).compareTo(3u)} ${J.same(7u)..J.same(9u)}")
    println("${J.same(7u) shl 1} ${J.same(7u) and 3u} ${J.same(7u).inv()} ${J.same(7uL) / 2uL} ${J.same(7.toUByte()) + 2u} ${J.same(7.toUShort()) / 2u}")
    val x = J.same(7u)
    println(x / 2u)
    var y = J.same(7u)
    y++
    y += 2u
    println("${++y} ${{ y = y / 2u; y }()}")
    println("${J.same(V(3)).n} ${J.same(V(3)).f()} ${J.same(V(3)) + V(4)} ${J.same(V(3)).ext()} ${J.same(V(3))[4]} ${J.same(V(3))(4)}")
    val (a) = J.same(V(3))
    println(a)
    val b = J.Box(7u)
    b.v = 8u
    b.p += 1u
    b.v++
    println("${b.v / 2u} ${b.p + 1u}")
    println("${J.same(3.seconds) / 2} ${J.same(1.seconds) + 2.seconds}")
    println(java.util.concurrent.atomic.AtomicReference(7u).updateAndGet { it + 1u } + 1u)
    println(java.util.Optional.of(7u).get() / 2u)
    var sum = 0u
    for (u in J.same(uintArrayOf(1u, 2u))) sum += u
    for (u in J.same(1u)..J.same(3u)) sum += u
    println("$sum ${J.same(uintArrayOf(1u, 2u))[1] + 1u}")
    println("${J.same('a') + 1} ${J.same('a') - 'A'} ${J.same('a')..'c'} ${J.same('a') < 'b'} ${J.same('a').code + 1} ${J.same('a').plus(1)}")
    with(J.same(V(4))) { println("${V(3).member()} ${V(3).property} ${V(3).copied()} ${V(3) - 1} ${J.same(V(3)).member()}") }
    val v = J.same(V(4))
    println(v.run { V(3).member() })
    println("${J.same(5) + 1L} ${J.same(5L) + 1} ${J.same(5) + 1.5} ${J.same(5.toByte()) + 1L} ${J.same(5.toShort()) * J.same(2f)} ${-J.same(1.5)} ${!J.same(true)}")
}
// CASE: null of Java as the receiver of an extension
// FILE: Main.kt
private fun C.own() = "own"
private inline fun C.copied() = "copied"
private val C.property get() = "property"
private var C.written: Int
    get() = 1
    set(v) {}
private operator fun C.plus(i: Int) = "plus"
private operator fun C.unaryMinus() = "minus"
private operator fun C.get(i: Int) = 1
private operator fun C.set(i: Int, v: Int) {}
private operator fun C.contains(i: Int) = true
private operator fun C.iterator() = listOf(1).iterator()
private operator fun C.component1() = 1
private fun C.withDefault(i: Int = 1) = "default"
private fun C?.nullable() = "nullable"
private fun <T> T.generic() = "generic"
private fun <T : Any> T.any() = "any"
private fun <T : C> T.bounded() = "bounded"
private val <T : Any> T.anyProperty get() = "any property"
private inline fun <T : Any> T.copiedAny() = "copied any"
private fun Int.number() = "number"
private fun Any.anyone() = if ((this as Any?) == null) "null got in" else "anyone"
private fun Number.numeric() = if ((this as Any?) == null) "null got in" else "numeric"
private inline fun Comparable<*>.compared() = if ((this as Any?) == null) "null got in" else "compared"
private val Any.anyValue get() = if ((this as Any?) == null) "null got in" else "any value"
private operator fun Any.plus(i: Int) = if ((this as Any?) == null) "null got in" else "plus"
private operator fun Any.get(i: Int) = if ((this as Any?) == null) "null got in" else "get"
private fun <T> (T & Any).definite() = "definite"
@JvmInline value class V(val n: Int)
@JvmInline value class Name(val s: String)
@JvmInline value class Maybe(val s: String?)
private fun text(x: Any?) = "$x"
private fun Name.own() = "own ${text(this)}"
private val Name.property get() = "property ${text(this)}"
private operator fun Name.plus(i: Int) = "plus ${text(this)}"
private fun Maybe.own() = "own ${text(this)}"
private fun String.text() = "text"
object O { private fun C.member() = "member"; private val C.value get() = "value"; fun f() = J.none().member(); fun g() = J.none().value }
fun shown(name: String, f: () -> Any?) = println("$name: ${try { f() } catch (e: Exception) { "${e.javaClass.simpleName} ${e.message?.takeIf { "must not be" in it }}" }}")
fun main() {
    shown("own") { J.none().own() }
    shown("copied") { J.none().copied() }
    shown("property") { J.none().property }
    shown("written") { J.none().written = 1 }
    shown("plus") { J.none() + 1 }
    shown("minus") { -J.none() }
    shown("get") { J.none()[1] }
    shown("set") { J.none()[1] = 1 }
    shown("contains") { 1 in J.none() }
    shown("for") { for (i in J.none()) println(i) }
    shown("component") { val (a) = J.none(); a }
    shown("default") { J.none().withDefault() }
    shown("member") { O.f() }
    shown("value") { O.g() }
    shown("field") { J.field.own() }
    shown("element") { J.list()[0].own() }
    shown("branch") { (if (J.field == null) J.none() else C(1)).own() }
    shown("variable") { val c = J.none(); c.own() }
    shown("nullable") { J.none().nullable() }
    shown("safe") { J.none()?.own() }
    shown("generic") { J.none().generic() }
    shown("any") { J.none().any() }
    shown("bounded") { J.none().bounded() }
    shown("any property") { J.none().anyProperty }
    shown("copied any") { J.none().copiedAny() }
    shown("any of a box") { J.number().any() }
    shown("number") { try { J.number().number() } catch (e: NullPointerException) { "thrown" } }
    shown("anyone") { J.number().anyone() }
    shown("numeric") { J.number().numeric() }
    shown("compared") { J.number().compared() }
    shown("any value") { J.number().anyValue }
    shown("plus of any") { J.nul<V>() + 1 }
    shown("get of any") { J.nul<V>()[1] }
    shown("anyone of a value class") { J.nul<V>().anyone() }
    shown("anyone of UInt") { J.nul<UInt>().anyone() }
    shown("anyone of Boolean") { J.nul<Boolean>().anyone() }
    shown("anyone of a variable") { val i = J.number(); i.anyone() }
    shown("definite") { J.none().definite() }
    val name = J.nul<Name>()
    shown("value class") { name.own() }
    shown("property of a value class") { name.property }
    shown("plus of a value class") { name + 1 }
    shown("value class of a local") { val own = J.nul<Name>(); own.own() }
    shown("value class with a value") { val own = J.same(Name("a")); own.own() + own.property + (own + 1) }
    shown("value class that can hold null") { val own = J.same(Maybe(null)); own.own() }
    shown("not null") { J.notNull().own() }
    shown("not null, copied") { J.notNull().copied() }
    println("${J.same(4).anyone()} ${J.same(V(4)).anyone()} ${J.same(4u) + 1} ${J.same(V(4))[1]} ${J.same(4).numeric()} ${J.same('a').compared()}")
    shown("text") { J.text().text() }
    shown("trim") { J.text().trim() }
    shown("toInt") { J.text().toInt() }
    shown("uppercase") { J.text().uppercase() }
    shown("isEmpty") { J.text().isEmpty() }
    shown("substring") { J.text().substring(1) }
    shown("isNullOrEmpty") { J.text().isNullOrEmpty() }
    shown("map") { J.texts().map { it } }
    shown("orEmpty") { J.texts().orEmpty() }
    shown("let") { J.none().let { 1 } }
    shown("with") { with(J.none()) { "with" } }
}
