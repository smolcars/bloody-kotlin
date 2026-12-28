// Kotlin's own classes that stand for Java's don't have the members of Java's that they have under another name.
// CASE: names that Kotlin doesn't have
// NAMES:
// OTHER COLUMNS: Main.kt:13:28 Main.kt:19:35 Main.kt:20:35 Main.kt:21:28 Main.kt:32:31 Main.kt:37:38 Main.kt:38:34 Main.kt:39:42 Main.kt:41:28 Main.kt:42:64
// FILE: J.java
public class J { public Throwable t; public java.util.List<String> l; public CharSequence c; }
// FILE: JE.java
public class JE extends RuntimeException { public String getMessage() { return "j"; } public Throwable getCause() { return null; } }
// FILE: JM.java
public interface JM { String getMessage(); }
// FILE: Both.java
public class Both extends Exception implements JM { }
// FILE: AC.java
public abstract class AC implements java.util.Collection<String> { public Object[] toArray() { return null; } }
// FILE: JS.java
public class JS implements CharSequence {
    public int length() { return 1; }
    public char charAt(int i) { return 'a'; }
    public CharSequence subSequence(int a, int b) { return this; }
}
// FILE: Main.kt
open class Own : Exception()
class Kept(override val message: String) : Exception()
class Given(l: List<String>) : List<String> by l
fun a1(e: Throwable) = e.getMessage()
fun a2(e: Throwable?) = e?.getCause()
fun a3(e: java.io.IOException) = e.getMessage()
fun a4(j: J) = j.t.getMessage()
fun a5() = JE().getMessage()
fun a6() = JE().getCause()
fun a7() = Own().getMessage()
fun a8() = Kept("").getMessage()
fun a9(e: Throwable) = with(e) { getMessage() }
val b1 = Throwable::getMessage
fun b2(e: Throwable) = e::getCause
class B3 : Exception() { fun f() = getMessage() }
class B4 : Exception() { fun f() = super.getMessage() }
class B5 : JE() { fun f() = super.getCause() }
class B6 : Exception() { override fun getMessage() = "x" }
class B7 : Exception() { override fun getCause(): Throwable? = null }
class B8 : JE() { override fun getMessage() = "x" }
fun c1(c: CharSequence) = c.charAt(0)
fun c2(c: StringBuilder) = c.charAt(0)
fun c3(c: java.nio.CharBuffer) = c.charAt(0)
fun c4(j: J) = j.c.charAt(0)
fun c5(s: String) = s.charAt(0)
fun d1(l: List<String>) = l.toArray()
fun d2(l: MutableCollection<String>) = l.toArray(arrayOf(""))
fun d3(m: HashMap<String, Int>) = m.values.toArray()
fun d4(m: HashMap<String, Int>) = m.keys.toArray(arrayOf(""))
fun d5(j: J) = j.l.toArray()
fun d6(l: List<String>) = with(l) { toArray() }
fun d7(l: List<String>) = Given(l).toArray()
fun e1(a: Annotation) = a.annotationType()
fun e2(a: Annotation) = a::annotationType
class Listed(l: List<String>) : List<String> by l { fun toArray(): Array<Any?> = arrayOf("own") }
fun f1(l: Listed) = l.toArray(arrayOf(""))
fun f2(l: AC) = l.toArray(arrayOf(""))
fun f3(l: ArrayList<String>) = l.toArray { arrayOfNulls<String>(it) }
fun f4(e: Both) = e.getMessage()
class G1 : JS() { override fun charAt(i: Int) = 'x' }
class G2(l: List<String>) : Collection<String> by l { override fun toArray(): Array<Any?> = arrayOf() }
// CASE: what Kotlin has instead
// FILE: JE.java
public class JE extends RuntimeException { public String getMessage() { return "j"; } public Throwable getCause() { return new Error("c"); } }
// FILE: JM.java
public interface JM { String getMessage(); }
// FILE: JK.java
public class JK extends Exception implements Shown { public JK() { super("jk"); } }
// FILE: JS.java
public class JS implements CharSequence {
    public int length() { return 2; }
    public char charAt(int i) { return (char) ('a' + i); }
    public char charAt(String s) { return s.charAt(0); }
    public CharSequence subSequence(int a, int b) { return this; }
}
// FILE: Main.kt
interface Shown { val message: String? }
class Own(m: String, c: Throwable?) : Exception(m, c) { fun both() = message + cause?.message + super.message + super.cause?.message }
class Kept(override val message: String) : JE() { override val cause: Throwable? get() = super.cause }
class Has(val m: String) { fun getMessage() = m; fun getCause() = m }
class Sup(l: List<String>) : ArrayList<String>(l) { fun arrays() = super.toArray().size + super.toArray(arrayOf("")).size }
@Retention annotation class Mark
@Mark class Marked
fun Throwable.getMessage() = "extension of $message"
fun CharSequence.charAt(i: Int) = "extension at $i"
fun <T> Collection<T>.toArray() = "extension of $size"
fun <T> Collection<T>.toArray(a: Array<T>) = "extension with ${a.size}"
fun <T> Collection<T>.toArray(make: (Int) -> Array<T?>) = "extension with a function"
class Listed(l: List<String>) : List<String> by l { fun toArray(): Array<Any?> = arrayOf("own") }
fun JM.shown() = getMessage() + message

fun main() {
    val e: Throwable = Own("o", Error("c"))
    println(e.message + e.cause?.message + e.localizedMessage + e.getLocalizedMessage() + e.getStackTrace().isEmpty() + e.suppressed.size)
    println(Own("p", e).both()); println(e.getMessage()); println(with(e) { message + getMessage() })
    println(JE().message + JE().cause?.message + JE().getMessage()); println(Kept("k").message + Kept("k").cause?.message)
    val length: Int = e.message?.length ?: -1; println(length)
    println((e as java.lang.Throwable).getMessage() + (e as java.lang.Throwable).getCause()?.message)
    println(JK().message); val shown: Shown = JK(); println(shown.message)
    println(Has("h").getMessage() + Has("h").getCause()); println(JM { "jm" }.shown())
    println((Throwable::message)(e)); println((e::cause)()?.message)
    val c: CharSequence = StringBuilder("text")
    println(c[1]); println(c.get(2)); println(c.charAt(3)); println((c as java.lang.CharSequence).charAt(0)); println(c.length)
    println(JS()[1]); println(JS().charAt("z")); println("abc".charAt(1)); println(java.nio.CharBuffer.wrap("buffer")[2])
    val l = listOf("a", "b")
    println(l.toArray()); println(l.toTypedArray().size); println((l as java.util.Collection<String>).toArray().size)
    println((l as java.util.List<String>).toArray(arrayOf<String>()).size)
    println(ArrayList(l).toArray().size); println(java.util.LinkedList(l).toArray(arrayOf("")).size)
    println(with(l) { toArray() }.size); println(Sup(l).arrays())
    println(ArrayList(l).toArray { arrayOfNulls<String>(it) }); println(l.toArray { arrayOfNulls<String>(it) }.size)
    println(Listed(l).toArray().size); println(Listed(l).toArray(arrayOf(""))); println(l.toArray(arrayOf("")).size)
    val a: Annotation = Marked::class.java.annotations.first { it is Mark }
    println(a.annotationClass.simpleName); println((a as java.lang.annotation.Annotation).annotationType().simpleName)
}
// CASE: properties over the methods of a Java class
// FILE: JE.java
public class JE extends RuntimeException { public String getMessage() { return "j"; } public Throwable getCause() { return null; } }
// FILE: JS.java
public class JS implements CharSequence {
    public int length() { return 2; }
    public char charAt(int i) { return 'a'; }
    public CharSequence subSequence(int a, int b) { return this; }
}
// FILE: JL.java
public class JL extends java.util.ArrayList<String> { public int size() { return 7; } }
// FILE: JX.java
public class JX extends N { }
// FILE: Main.kt
class E(override val message: String, override val cause: Throwable?) : JE()
class S : JS() { override val length: Int get() = super.length + 1 }
class L : JL() { override val size: Int get() = 9 }
open class N : Exception("n") { open fun getMessage() = 5 }
class M : N() { override fun getMessage() = 6 }
class Q : JX()
interface I { fun getMessage(): Int; fun getCause(): String }
class X : Exception("x"), I { override fun getMessage() = 7; override fun getCause() = "c" }
open class V : JE() { override var message: String? = "1" }
class W : V()
class Y : V() { override var message: String? = "2" }
interface H { var message: String? }
class Z : JE(), H { override var message: String? = null }
open class P(m: MutableMap<String, Int>) : MutableMap<String, Int> by m { open fun values() = listOf(8) }
class R : P(HashMap()) { override fun values() = listOf(9) }

fun main() {
    val e: RuntimeException = E("e", Error("c")); println(e.message + e.cause?.message)
    val s: CharSequence = S(); println(s.length)
    val l: List<String> = L(); println(l.size)
    println(N().getMessage()); println(N().message); println(M().getMessage()); println(M().message)
    println(JX().message); println(Q().message); val x = X(); println(x.message + x.getMessage() + x.getCause() + x.cause)
    println(W().message + Y().message + Z().message); println(R().values()); println(R().values)
}
// CASE: accidental overrides of getters
// NAMES:
// OTHER COLUMNS: Main.kt:7:1
// FILE: JM.java
public interface JM { String getMessage(); }
// FILE: JVar.java
public class JVar extends KVar { @Override public String getMessage() { return "2"; } }
// FILE: Main.kt
class A1 : Exception(), JM { override fun getMessage() = "x" }
class A2 : Exception() { fun getMessage() = "x" }
class A3 : Exception() { fun getCause(): Throwable? = null }
val a4 = object : Exception() { fun getMessage() = "x" }
open class KVar : Exception() { override var message: String? = "1" }
class B1 : JVar()
class B2 : JVar() { override var message: String? = "x" }
// CASE: overrides of an exception's own function
// NAMES:
// OTHER COLUMNS: Main.kt:3:18 Main.kt:4:27
open class N : Exception() { open fun getMessage() = 5 }
class M1 : N() { fun getMessage() = 6 }
class M2 : N() { override fun getMessage() = "x" }
// CASE: a Kotlin class's own toArray
// FILE: lib/lib.kt
package lib
class Vec { fun toArray() = arrayOf("vec"); fun toArray(size: Int) = arrayOfNulls<String>(size) }
open class Items : AbstractList<String>() {
    override val size get() = 1
    override fun get(index: Int) = "item"
    override fun toArray(): Array<Any?> = arrayOf("library's")
}
// FILE: Main.kt
import lib.*
open class Base : AbstractList<String>() { override val size get() = 1; override fun get(index: Int) = "e" }
class Plain : Base() { fun arrays() = toArray().size + toArray(arrayOf("", "")).size }
class Inherits : Base() { override fun toArray(): Array<Any?> = arrayOf("inherits"); fun own() = toArray()[0] }
class Says : Base() {
    protected override fun toArray(): Array<Any?> = arrayOf("says")
    @Suppress("UNCHECKED_CAST") protected override fun <T> toArray(array: Array<T>): Array<T> = arrayOf<Any?>("generic") as Array<T>
}
class Declares(l: List<String>) : List<String> by l { protected fun toArray(): Array<Any?> = arrayOf("declares") }
class Below : Items() { override fun toArray(): Array<Any?> = arrayOf(super.toArray()[0], "below") }
fun main() {
    println(Vec().toArray()[0] + Vec().toArray(2).size)
    println(Plain().arrays())
    println(Inherits().own())
    for (l in listOf(Plain(), Inherits(), Says(), Declares(listOf("")), Items(), Below())) {
        println(ArrayList<Any?>(l)); println((l as java.util.Collection<*>).toArray().size)
    }
    println((Says() as java.util.Collection<*>).toArray(arrayOf<Any?>())[0])
}
