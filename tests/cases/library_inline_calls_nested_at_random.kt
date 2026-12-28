// FILE: lib/Lib1.kt
package lib1
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun f0(crossinline b0: (Int, String) -> Int = { v1, x -> 7 }): () -> Int { var w0 = 7; return { b0((b0(w0, "a${w0}") * w0), "a${7}") } }
class K(val k: Int) {
}
// FILE: lib/Lib2.kt
package lib2
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun f0(crossinline b0: () -> Int): String { var w0 = object : Op { val a1 = (9 + 2); var c1 = 2; override fun op(y: Int): Int { c1 += y; return b0() } }.op(1); var w1 = w0; return "a${(w0 xor b0())}" }
class K(val k: Int) {
}
// FILE: lib/Lib3.kt
package lib3
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun <T> Int.f0(t: T, n0: Int = this@f0, crossinline b0: (T) -> Int = { v1 -> 1 }): (Int) -> Int { return { x -> b0(t) } }
class K(val k: Int) {
}
// FILE: lib/Lib4.kt
package lib4
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun f0(crossinline b0: (Int, Long) -> Long): () -> Int { val w0 = run { val v2 = h(b0(1, (9).toLong())); v2 }; var w1 = w0; return { (h(b0(w0, (w1).toLong())) - w1) } }
class K(val k: Int) {
}
// FILE: lib/Lib5.kt
package lib5
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
class K(val k: Int) {
    inline fun f0(n0: Int, crossinline b0: (Int) -> Int): Op { return object : Op { val a1 = ((b0(k) - n0) - k); var c1 = 8; override fun op(v2: Int): Int { c1 += v2; return b0(6) } } }
}
// FILE: lib/Lib6.kt
package lib6
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun <T> Int.f0(t: T, crossinline b0: () -> Long): () -> String { var w0 = { v1: Int -> (this@f0 * h(t)) }(8); return { "a${(w0 + h(b0()))}" } }
class K(val k: Int) {
}
// FILE: lib/Lib7.kt
package lib7
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun f1(crossinline b0: (Int, Int) -> Int): () -> String { return { "a${(b0(K(3).f0(b0 = { v2 -> (v2 * v2) })(4), 5) xor 1)}" } }
class K(val k: Int) {
    inline fun f0(noinline b0: (Int) -> Int): (Int) -> Int { return { x -> b0(b0(run { val v1 = k; k })) } }
}
// FILE: lib/Lib8.kt
package lib8
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun f0(crossinline b0: (Int) -> Int): Op { val w0 = (b0(4) - 8); var w1 = w0; return object : Op { val a1 = w1; var c1 = w1; override fun op(v2: Int): Int { c1 += v2; return (b0.invoke(w0) + w1) } } }
class K(val k: Int) {
}
// FILE: lib/Lib9.kt
package lib9
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun f0(n0: String = "a${7}", n1: Long = (h(n0)).toLong(), crossinline b0: (Long) -> Int): (Int) -> Int { return { x -> b0(((try { (try { x } catch (e: ArithmeticException) { x }) } catch (e: ArithmeticException) { 5 })).toLong()) } }
class K(val k: Int) {
}
// FILE: lib/Lib10.kt
package lib10
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
class K(val k: Int) {
    inline fun <reified T : Any> f0(t: T, n0: Int = k, crossinline b0: (T) -> Int): () -> Int { return { (b0(t) - object : Op { val a1 = b0(t); var c1 = k; override fun op(v2: Int): Int { c1 += v2; return b0(t) } }.op(k)) } }
}
// FILE: lib/Lib11.kt
package lib11
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun <reified T : Any> f0(t: T, n0: Long = (h(t)).toLong(), n1: Int, crossinline b0: (T) -> Int): Op { val w0 = (b0(t) + b0(t)); var w1 = h(t); return object : Op { val a1 = w0; var c1 = w0; override fun op(v2: Int): Int { c1 += v2; return (a1 * b0.invoke(t)) } } }
class K(val k: Int) {
}
// FILE: lib/Lib12.kt
package lib12
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun <reified T : Any> f0(t: T, n0: Long = (h(t)).toLong(), crossinline b0: (Long) -> String): (Int) -> Int { val w0 = (try { h(b0((h(n0)).toLong())) } catch (e: ArithmeticException) { h(n0) }); val w1 = h(n0); return { x -> (x * h(b0((h(n0)).toLong()))) } }
class K(val k: Int) {
}
// FILE: lib/Lib13.kt
package lib13
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun <T> f0(t: T, n0: Int, n1: String, crossinline b0: (T) -> Int): Op { val w0 = b0(t); return object : Op { val a1 = 8; var c1 = n0; override fun op(v2: Int): Int { c1 += v2; return b0.invoke(t) } } }
class K(val k: Int) {
}
// FILE: lib/Lib14.kt
package lib14
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
class K(val k: Int) {
    inline fun f0(noinline b0: (Int) -> Int, crossinline b1: (Long) -> Int): (Int) -> Int { return { x -> ((b1((k).toLong()) * b0.invoke((try { (if (x > k) x else 7) } catch (e: ArithmeticException) { x } finally { note(x) }))) * x) } }
}
// FILE: lib/Lib15.kt
package lib15
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun <reified T : Any> Int.f0(t: T, crossinline b0: (T, String) -> String): (Int) -> Int { return { x -> h(b0(t, "a${listOf(h(t), h(t)).map { v1 -> (try { v1 } catch (e: ArithmeticException) { h(t) } finally { note(v1) }) }.sum()}")) } }
class K(val k: Int) {
}
// FILE: lib/Lib16.kt
package lib16
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun <T> Int.f0(t: T, crossinline b0: (String) -> Int, noinline b1: (Int, Int) -> Int): () -> Int { return { ((b0("a${this@f0}") * 6) xor b1((b1.invoke(h(t), 6) * h(t)), h(t))) } }
class K(val k: Int) {
}
// FILE: lib/Lib17.kt
package lib17
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun f0(n0: Int = 6, noinline b0: (Int) -> Int, crossinline b1: (Int) -> Long): () -> Int { return { ((7 - h(b1(n0))) xor b0(b0.invoke((n0 xor n0)))) } }
class K(val k: Int) {
}
// FILE: lib/Lib18.kt
package lib18
interface Op { fun op(x: Int): Int }
val notes = StringBuilder()
fun note(n: Int) { notes.append(n).append(' ') }
fun h(x: Any?): Int = x.toString().hashCode() % 1000
fun plus3(x: Int): Int = x + 3
inline fun f0(noinline b0: () -> Int, crossinline b1: (Int) -> Int): (Int) -> Int { return { x -> ((7 * b0.invoke()) + b1.invoke(({ x: Int -> x }(3) xor x))) } }
class K(val k: Int) {
}
// FILE: Main.kt
package app

// Programs from a random generator: nested calls of inline functions, some generic, reified, members or with
// default values, with inlined, crossinline and noinline lambdas and objects. main prints what each returns.
fun main() {
    println(p1.test())
    println(p2.test())
    println(p3.test())
    println(p4.test())
    println(p5.test())
    println(p6.test())
    println(p7.test())
    println(p8.test())
    println(p9.test())
    println(p10.test())
    println(p11.test())
    println(p12.test())
    println(p13.test())
    println(p14.test())
    println(p15.test())
    println(p16.test())
    println(p17.test())
    println(p18.test())
}
// FILE: P1.kt
package p1
import lib1.*
fun t0(p: Int, q: String): Int { var m = p; val r = f0(b0 = { v2, y -> f0(b0 = { y, v3 -> f0()() })() })(); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P2.kt
package p2
import lib2.*
fun t0(p: Int, q: String): Int { var m = p; val r = h(f0(b0 = { h(f0(b0 = { p })) })); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P3.kt
package p3
import lib3.*
fun t0(p: Int, q: String): Int { var m = p; val r = (m).f0<String>(t = "a${(p).f0<Int>(t = m)(m)}", n0 = (m).f0<Int>(t = m, n0 = p)(3), b0 = { y -> (m).f0<String>(t = "a${h(y)}", n0 = p)(m) })(p); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P4.kt
package p4
import lib4.*
fun t0(p: Int, q: String): Int { var m = p; val r = f0(b0 = { v3, v4 -> (f0(b0 = { y, v5 -> (f0(b0 = { v6, v7 -> (h(v7)).toLong() })()).toLong() })()).toLong() })(); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P5.kt
package p5
import lib5.*
fun t0(p: Int, q: String): Int { var m = p; val r = K(h(q)).f0(n0 = K(1).f0(n0 = m, b0 = ::plus3).op(p), b0 = { y -> K(m).f0(n0 = 2, b0 = ::plus3).op(y) }).op(h(q)); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P6.kt
package p6
import lib6.*
fun t0(p: Int, q: String): Int { var m = p; val r = h((h(q)).f0<String>(t = "a${h((m).f0<Int>(b0 = { (m).toLong() }, t = 8)())}", b0 = { (h((m).f0<Int>(t = h(q), b0 = { ((p - p)).toLong() })())).toLong() })()); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P7.kt
package p7
import lib7.*
fun t0(p: Int, q: String): Int { var m = p; val r = h(f1(b0 = { v3, v4 -> h(f1(b0 = { v5, v6 -> run { val v7 = v4; p } })()) })()); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P8.kt
package p8
import lib8.*
fun t0(p: Int, q: String): Int { var m = p; val r = f0(b0 = { y -> if (m > m) return@f0 m; f0(b0 = { x -> f0(b0 = { v3 -> var x = 7; if (4 > y) return@f0 h(q); y }).op(p) }).op(m) }).op(p); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P9.kt
package p9
import lib9.*
fun t0(p: Int, q: String): Int { var m = p; val r = f0(b0 = { v1 -> f0(b0 = { v2 -> f0(n1 = (p).toLong(), b0 = { y -> var y = h(y); h(v2) })(h(v1)) }, n0 = "a${h(q)}")(7) })(p); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P10.kt
package p10
import lib10.*
fun t0(p: Int, q: String): Int { var m = p; val r = K(p).f0<Long>(t = (K(m).f0<Int>(b0 = { v3 -> p }, n0 = m, t = h(q))()).toLong(), b0 = { v4 -> var v5 = K(4).f0<String>(t = "a${7}", n0 = 3, b0 = { v6 -> var y = p; m })(); h(q) })(); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P11.kt
package p11
import lib11.*
fun t0(p: Int, q: String): Int { var m = p; val r = f0<Long>(t = (h(q)).toLong(), n1 = f0<Long>(n1 = 4, t = (h(q)).toLong(), b0 = { v3 -> h(q) }, n0 = (m).toLong()).op(3), b0 = { v4 -> var x = run { val y = h(v4); p }; p }).op(p); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P12.kt
package p12
import lib12.*
fun t0(p: Int, q: String): Int { var m = p; val r = f0<Int>(t = { v2: Int -> v2 }(h(q)), b0 = { v3 -> "a${f0<String>(t = "a${h(q)}", b0 = { v4 -> var v5 = h(q); if (h(v3) > v5) return@f0 "a${p}"; "a${f0<Long>(t = (m).toLong(), b0 = { v6 -> "a${h(v3)}" })(2)}" })(7)}" })(p); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P13.kt
package p13
import lib13.*
fun t0(p: Int, q: String): Int { var m = p; val r = f0<Int>(t = f0<Int>(t = m, n0 = h(q), n1 = "a${3}", b0 = { v3 -> if (m > m) return@f0 m; m }).op(9), n0 = f0<Int>(b0 = { v4 -> var v5 = 5; v4 }, t = 7, n0 = m, n1 = "a${p}").op(h(q)), n1 = "a${p}", b0 = { v6 -> var y = h(q); if (2 > y) return@f0 p; 6 }).op(h(q)); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P14.kt
package p14
import lib14.*
fun t0(p: Int, q: String): Int { var m = p; val r = K(h(q)).f0(b0 = { y -> K(3).f0(b0 = { v1 -> K(m).f0(b0 = { v2 -> h(q) }, b1 = { x -> h(q) })(m) }, b1 = { v3 -> K(y).f0(b0 = ::plus3, b1 = { v4 -> 2 })(y) })(y) }, b1 = { v5 -> (m * m) })(m); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P15.kt
package p15
import lib15.*
fun t0(p: Int, q: String): Int { var m = p; val r = (m).f0<Int>(t = (m).f0<Int>(t = 2, b0 = { y, v2 -> var v3 = y; "a${p}" })(p), b0 = { v4, v5 -> "a${(p).f0<Int>(t = 1, b0 = { v6, v7 -> "a${object : Op { val a8 = v6; var c8 = v4; override fun op(v9: Int): Int { c8 += v9; return 3 } }.op(h(v7))}" })(h(q))}" })(m); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P16.kt
package p16
import lib16.*
fun t0(p: Int, q: String): Int { var m = p; val r = (m).f0<Long>(t = ((4).f0<Long>(b0 = { x -> p }, b1 = { v1, v2 -> var y = 9; v1 }, t = (p).toLong())()).toLong(), b0 = { v3 -> (m).f0<Int>(t = h(q), b0 = { v4 -> 5 }, b1 = { v5, v6 -> if (h(q) > v6) return@f0 v5; h(q) })() }, b1 = { v7, v8 -> v8 })(); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P17.kt
package p17
import lib17.*
fun t0(p: Int, q: String): Int { var m = p; val r = f0(n0 = f0(b0 = { v1 -> var v2 = p; p }, b1 = { y -> var v3 = m; (v3).toLong() })(), b0 = { y -> f0(n0 = h(q), b0 = { x -> var v4 = y; p }, b1 = { v5 -> (y).toLong() })() }, b1 = { v6 -> var y = m; (h(q)).toLong() })(); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
// FILE: P18.kt
package p18
import lib18.*
fun t0(p: Int, q: String): Int { var m = p; val r = f0(b0 = { f0(b0 = { f0(b1 = { x -> if (h(q) > m) return@f0 4; h(q) }, b0 = { var v1 = p; if (v1 > h(q)) return@f0 h(q); h(q) })(p) }, b1 = { v2 -> v2 })(h(q)) }, b1 = { v3 -> p })(h(q)); return r + m }
fun attempt(b: () -> Int): String = try { b().toString() } catch (e: Exception) { e.javaClass.name }
fun test(): String = attempt { t0(0, "z") } + " " + attempt { t0(3, "z") } + " " + attempt { t0(8, "z") } + " " + notes
