// CASE: branches of an if, a when and an elvis
class Num<T : Number>(val value: T)
fun <T> same(c: Class<T>): Class<T> = c
fun <T> a(c: Class<out T>): Class<out T & Any> { val same = same(c); return if (same == c) c else same }
fun <T> b(c: Class<out T>, d: Class<out T & Any>, b: Boolean): Class<out T & Any> = if (b) c else d
fun <T> c(c: Class<out T>, b: Boolean): Class<out T & Any> = if (b) c else c
fun <T> d(c: Class<out T>, b: Class<out T>?): Class<out T & Any> = b ?: c
fun <T> e(c: Class<out T>, b: Boolean): Class<out T & Any> { return when { b -> c; else -> throw Error() } }
fun f(c: Class<*>, b: Boolean): Class<out Any> = if (b) c else c
fun <T : CharSequence?> g(c: Class<out T>, b: Class<out CharSequence>?): Class<out CharSequence> = b ?: c
fun h(c: Class<in String>, b: Boolean): Class<out Any> = if (b) c else c
fun <T : Any> named(c: Class<T>): String = c.name
fun <T : Any> out(c: Class<out T>): String = c.name
fun <T> i(c: Class<out T>, b: Boolean): String = named(if (b) c else c)
fun <T> j(c: Class<out T>, d: Class<out T>?): String = named(d ?: c)
fun k(c: Class<in String>): Class<out Any> = c
fun l(c: Class<in String>): String = out(c)
fun m(x: Num<in Int>): Num<out Number> = x
fun n(x: Num<in Int>, b: Boolean): Num<out Number> = if (b) x else x
fun main() {
    println("${a(Int::class.java)} ${b(Int::class.java, Int::class.java, true)} ${c(Int::class.java, true)} ${d(Int::class.java, null)} ${e(Int::class.java, true)}")
    println("${f(Int::class.java, true)} ${g(String::class.java, null)} ${h(Any::class.java, false)} ${i(Int::class.java, true)} ${j(Int::class.java, null)}")
    println("${k(Any::class.java)} ${l(Any::class.java)} ${m(Num(1)).value} ${n(Num(2), true).value}")
}
// CASE: what Kotlin's own classes capture may be null
class Plus<K, V>(val m: MutableMap<K, V>)
operator fun <K, V> Plus<in K, in V>.plus(pair: Pair<K, V>): Plus<K, V> {
    m[pair.first] = pair.second
    @Suppress("UNCHECKED_CAST")
    return this as Plus<K, V>
}
fun <T> add(to: MutableList<in T>, t: T) { to += t; to.add(0, t) }
fun <K, V> put(to: MutableMap<in K, in V>, k: K, v: V) { to[k] = v; to += k to v }
fun main() {
    val all = Plus(mutableMapOf<Any?, Any?>())
    println((all + (null to "a")).m)
    println((all + ("b" to null)).m)
    println(mutableListOf<Any?>(1).also { add<String?>(it, null) })
    println(mutableMapOf<Any?, Any?>().also { put(it, null, 1); put(it, 2, null) })
}
// CASE: bounds that Java says are nullable
// NAMES:
fun <T : Any> loose(x: Loose<T>): T? = null
fun <T : Any> marked(x: Marked<T>): T? = null
fun <T : Any> tight(x: Tight<T>): T? = null
fun <T : Any> plain(x: Plain<T>): T? = null
fun <T : Any> Loose<T>.ext(): T? = null
fun <T : Any> Marked<T>.ext(): T? = null
fun <T : Any> Plain<T>.ext(): T? = null
fun <T> a(x: Loose<out T>) = loose(x)
fun <T> b(x: Marked<out T>) = marked(x)
fun <T> c(x: Plain<out T>) = plain(x)
fun <T> d(x: Loose<out T>): Loose<out T & Any> = x
fun <T> e(x: Marked<out T>): Marked<out T & Any> = x
fun <T> f(x: Plain<out T>): Plain<out T & Any> = x
fun g(x: Loose<*>) = loose(x)
fun h(x: Marked<*>) = marked(x)
fun i(x: Tight<*>) = tight(x)
fun j(x: Plain<*>) = plain(x)
fun k(x: Loose<*>): Loose<out Any> = x
fun l(x: Marked<*>): Marked<out Any> = x
fun m(x: Plain<*>): Plain<out Any> = x
fun <T> n(x: Loose<out T>, b: Boolean): Loose<out T & Any> = if (b) x else x
fun <T> o(x: Marked<out T>, b: Boolean): Marked<out T & Any> = if (b) x else x
fun <T> p(x: Plain<out T>, b: Boolean): Plain<out T & Any> = if (b) x else x
fun q(x: Loose<out String?>) = x.ext()
fun r(x: Marked<out String?>) = x.ext()
fun s(x: Plain<out String?>) = x.ext()
fun main() {}
// FILE: org/jspecify/annotations/Nullable.java
package org.jspecify.annotations;
import java.lang.annotation.*;
@Target(ElementType.TYPE_USE) @Retention(RetentionPolicy.RUNTIME) public @interface Nullable {}
// FILE: org/jspecify/annotations/NullMarked.java
package org.jspecify.annotations;
public @interface NullMarked {}
// FILE: Loose.java
import org.jspecify.annotations.*;
public class Loose<T extends @Nullable Object> {}
// FILE: Marked.java
import org.jspecify.annotations.*;
@NullMarked public class Marked<T extends @Nullable Object> {}
// FILE: Tight.java
import org.jspecify.annotations.*;
@NullMarked public class Tight<T> {}
// FILE: Plain.java
public class Plain<T> {}
// CASE: projections of a type that may be null
import java.util.concurrent.atomic.AtomicReference
fun <T> put(r: AtomicReference<T>, v: T) = r.set(v)
fun <T : Any> putPresent(r: AtomicReference<T>, v: T) = r.set(v)
fun <T> read(r: AtomicReference<T>): T = r.get()
fun <T> inT(r: AtomicReference<in T>, t: T) = put(r, t)
fun <T> inPresent(r: AtomicReference<in T>, t: T & Any) = putPresent(r, t)
fun inNull(r: AtomicReference<in String?>, s: String?) { put(r, s); put(r, null) }
fun out(r: AtomicReference<out String?>) = read(r)
fun outRead(r: AtomicReference<out String?>) {
    val x = read(r)
    if (x == null) println("null")
    val y: String? = x
    println(y)
}
fun outLength(r: AtomicReference<out String?>): Int = read(r).length
fun main() {
    val r = AtomicReference<String?>("a")
    inT(r, "b"); println(r.get())
    inPresent(r, "c"); println(r.get())
    inT<String?>(r, null); println(r.get())
    inNull(r, "d"); println(r.get())
    outRead(AtomicReference<String?>(null))
    println(out(AtomicReference<String?>(null)))
    println(outLength(AtomicReference("abc")))
}
