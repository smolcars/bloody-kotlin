// kotlinc has most errors about a reference at the name after `::`, and a few at the start of the expression, as that of a function's
// wrong result.
// CASE: references that find nothing, several functions or one that doesn't fit
// NAMES:
import kotlin.reflect.*
fun over() = 1
fun over(x: Int) = 2
fun one(x: Int) = "a"
fun <T> bound(x: T) where T : Comparable<T> {}
class C { fun m() = 1; fun m(x: Int) = 2; fun s(x: Int) = 3; val p = 1 }
enum class E { X }
fun String.two() = 1
fun Long.two() = 1
class K1(val a: Int)
class K2(val a: Int) { constructor() : this(1) }
fun takeF(f: (String) -> Int) = 1
fun takeS(x: String) = 1
fun takeI(x: Int) = 1
fun two(x: Int, f: () -> Unit) = 1
val a01: (String) -> String = ::one
val a02: (String) -> Int = C::s
val a03: () -> Int = C()::s
val a04: String = ::one
val a05: String = C()::s
val a07 = takeF(C()::s)
val a08 = takeS(::one)
val a09 = takeS(::over)
val a14 = E::X
val a17 = Int::missing
val a19 = ::Runnable
val a20 = ::K2
val a21: (String) -> K1 = ::K1
val a22: (String) -> K2 = ::K2
val a23 = takeF(::over)
val a24 = takeF(::missing)
val a25: KFunction1<String, String> = ::one
val a27: KProperty1<C, String> = C::p
val a28: () -> String = C()::p
val a29 = listOf(::missing, ::one)
val a31 = two(::one, ::one)
fun f1(): (String) -> String = ::one
fun f2(): (String) -> String { return ::one }
fun f3(x: Int) { val g = ::x; var h: (String) -> String; h = ::one }
val a37 = C?::s
val a38 = C?::p
fun f4(c: C?) { val r = c::s; val q = c::p }
val a39 = unknown::foo
val a40 = unknown()::foo
val a41 = Unknown.Foo::foo
val a43 = Int::compareTo
val a44 = ::bound
val a45: suspend () -> Unit = ::missing
val a50 by ::missing
val a51 by ::over
val a53 = 1 to ::over
val a54 = takeI(::one)
val a55 = takeI(E::X)

// CASE: the name of a reference
// NAMES:
fun over(x: Int) = 1
fun over(x: String) = 1
fun one(x: Int) = "a"
class Priv private constructor() { private val p = 1 }
abstract class Abs
@Deprecated("", level = DeprecationLevel.ERROR) fun gone() = 1
fun f1() { println(::missing.name) }
fun f2() = ::missing.name
val a1 = String::missing.name
val a2 = ::over.name
val a3 = Priv::p.name
val a4 = ::Priv.name
val a5 = ::Abs.name
val a6 = ::gone.name
val a7 = ::missing.name.length
val a8: Int = ::missing.name
val a9: Int = ::one.name
val a10: Int = (::one).name
val a11 = (::missing).name
val a12 = ::missing.foo()
val a13 = ::missing?.name
val a14 = ::one.foo

// CASE: references and other values in parentheses
// NAMES:
fun one(x: Int) = "a"
val n1 = 1
class C { val p = 1; fun f() = 1 }
val a1: String = (::one)
val a2: String = ((::one))
val a3: String = (n1)
val a4: String = (one(1).length)
val a5: String = (one(1))
val a6: Int = (one(1))
val a7: String = (C().p)
val a8: String = (C().f())
val a9: String = (C()::p)
val a10: String = (1)
val a11 = (::missing)
val a12 = one((C()::p))
val a13 = one((::one))
fun f2() { val x: String = (::one); val y: String = (n1); val z: String = (C()::p); val w: String = C()::p }
fun f3() { var s = ""; s = (n1); s = (C().p); s = (C()::p); s = C()::p; s = (C().f()); s = (::one) }
fun f4(): String = (C()::p)
fun f5(): String { return (::one) }
fun f6() { val f: (Int) -> String = (::one); val g: (Int) -> Int = (::one) }
class D(x: String) { val s: String; init { s = (::one) } }
val a14: String = null
val a15: String = (null)
fun f7() { var s = ""; s = null; s = (null); s = 1; s = if (n1 == 1) 2 else 3; val t: String = null }

// CASE: a reference to a composable property
// PLUGIN: compose
// NAMES:
import androidx.compose.runtime.Composable
val x: Int @Composable get() = 1
class C { val y: Int @Composable get() = 1 }
val a1 = ::x
val a2 = C::y
val a3 = C()::y
// CASE: inline functions that name what their callers can't see
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
private fun hidden() = 1
internal fun inner() = 1
private class Hidden
private val String.prop get() = this
inline fun f() = ::hidden.name
inline fun g() = (::hidden).name
inline fun h() = ::inner.name
inline fun i() = ::Hidden.name
internal inline fun j() = ::hidden.name
inline fun k() = object { val x = ::hidden.name }.x
inline fun n() = String::prop
internal inline fun o() = String::prop.name
open class P { protected fun p() = 1; protected val String.q get() = this }
open class Q : P() {
    inline fun l() = this::p.name
    protected inline fun m() = this::p.name
}
fun main() {}

// CASE: the name of a reference that doesn't fit its receiver
// NAMES:
fun String.ext() = 1
fun String.two() = 1
fun Long.two() = 1
class C { fun String.member() = 1 }
val a = Int::ext.name
val b = Int::ext.name.length
val c = C::member.name
val d: String = Int::ext.name
val e = Int::two.name
val f = 1::ext.name
val g = 1::two.name
fun main() {}

// CASE: references that find nothing where a type is expected
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// ONLY OURS: Main.kt:22:22: INAPPLICABLE_CANDIDATE
// ONLY OURS: Main.kt:23:36: INAPPLICABLE_CANDIDATE
fun String.one() = 1
val h1: String = ::missing
val h2: String = Int::one
val h3: String = if (h1 == "") ::missing else Int::one
val h4: (Int) -> Int = ::missing
val h5: String get() = ::missing
fun takeS(x: String) {}
fun takeI(x: Int, y: String) {}
fun r1(): String = ::missing
fun r2(): String { return Int::one }
class D(x: String = ::missing) { var p: String = ""; val q: String by ::missing }
fun f(d: D) {
    var s = ""
    s = ::missing
    s = Int::one
    d.p = ::missing
    takeS(::missing)
    takeS(Int::one)
    takeI(1, ::missing)
    listOf<String>(::missing)
    val l: List<String> = listOf(::missing)
    val u: String = (::missing)
}
fun main() {}

// CASE: references that find nothing as values of other expressions
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// ONLY JETBRAINS: Main.kt:14:5: UNRESOLVED_REFERENCE
// OTHER COLUMNS: Main.kt:9:9
fun over(x: String) {}
fun over(x: Int) {}
fun <T> single(x: T): T = x
fun <T> setOf(vararg x: T): Set<T> = null!!
val a = ::missing in setOf(::absent)
fun f() {
    over(::missing)
    single(::missing)
    single(::missing).foo()
    val x = ::missing
    x.foo()
    x()
}
class C<U> {
    fun <T> g() {
        class L
        val z = L<Int, Long>::toString
        z(L())
    }
}
fun main() {}

// CASE: calls of references that aren't known
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// ONLY OURS: Main.kt:5:5: TOO_MANY_ARGUMENTS
// ONLY JETBRAINS: Main.kt:5:7: CANNOT_INFER_PARAMETER_TYPE
// OTHER COLUMNS: Main.kt:5:12
fun <T> T.b(): Int = 10
fun f() {
    5.(::b)().inv()
}
fun main() {}

// CASE: assigned values that don't fit
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class A(val b: Int) { fun f() = 1 }
fun f(a: A?, l: List<Int>, n: Int?, m: Map<String, Int>) {
    var s = ""
    s = a?.b
    s = a?.f()
    s = n!!
    s = l[0]
    s = m["a"]
    s = (n!!)
    s = -l[0]
    s = l[0] + 1
    s = n ?: 1
    s = a!!.b
    s = if (n == null) 1 else 2
}
fun g() {
    var b: Byte = 1
    b += 1
    b = b + 1
    var i = 1
    i += 1L
    i = i++ + 1L
    val l = mutableListOf<Byte>(1)
    l[0] += 1
}
fun main() {}

// CASE: members of values that may be null, and assignment operators, that don't fit
// NAMES:
class A(val b: Int, val n: A?) { fun f() = 1 }
class V { operator fun plus(i: Int) = i }
fun f(a: A, b: A?, x: Byte) {
    val p: String = b?.b
    val q: String = b?.n?.b
    val r: String = (b?.b)
    var s = ""
    s = b?.n?.b
    s = (b?.b)
    var t: Byte = 1
    t += x
    t -= 1
    t += (x)
    t += x.toInt()
    var i = 1
    i += i * 2L
    i *= 1.5
    var c = 'a'
    c += 1
    var v = V()
    val one = 1
    v += one
    v += 1
    v += a.b
}
class B { var m: Byte = 1; fun g(b: B?, x: Byte) { m += 1; this.m += x; b?.m += 1; b!!.m += x } }
fun main() {}

// CASE: references to extension functions of other receivers
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun String.ext() = 1
val String.ext get() = 1
fun String.one() = 1
val String.p get() = 1
fun <T : CharSequence> T.gen() = 1
val a = Int::ext
val b = 1::ext
val d = Int::p
val e = 1::p
val f = Int::gen
val g: (Int) -> Int = Int::one
val h: String = Int::one
val i = Int?::one
val j = List<Int>::one
val k = Int::first
val m = ::one
class C { val x = ::one; val y = this::one; fun String.mem() = 1; val z = Int::mem; val w = ::mem }
fun use(f: (Int) -> Int) {}
fun use2(f: Any) {}
fun nullable(i: Int?) { i.p; i.one(); i.ext; val s: String = i.p; val t: String = i.one(); with(1) { val u: String = p } }
fun main() { use(Int::one); use2(Int::one); use(Int::p); a.name; h.length }
