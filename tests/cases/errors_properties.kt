// CASE: block property initialization order
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
class C {
    companion {
        val a = b
        val b = 1
        val c = d
        const val d = 1
        const val e = f
        const val f = 1
        val g = 1
        const val h = g
    }
}

enum class E(val s: String) {
    A(x),
    B(y);

    companion {
        val x: String = B.name
        val y: String get() = A.name
    }
}
// CASE: block extension members
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
class C1
class E

class A {
    companion {
        context(c1: C1)
        val E.a: Int = 42
    }
}
// CASE: property whose type doesn't fit
// NAMES:
// OTHER COLUMNS: Main.kt:3:27
val p: Int = 1
fun test() {
    val t: () -> String = ::p
}
// CASE: overloads with an argument of the error type
// NAMES:
fun g(x: Int, y: Int) = 1
fun g(x: String, y: Int) = 1
fun h(x: Int, y: Int) = 1
val a = g(c)
val b = g(c, 1, 2)
val d = g(1)
val e = h(c)
// CASE: properties called in their own initializers
// NAMES:
class C {
    val h = C().h()
    val i = i()
}
// CASE: lateinit extension properties
// NAMES:
lateinit var Any.x: String
class B { lateinit var Any.y: String }
lateinit val Any.z: String
lateinit var Any.w: String
    get() = ""
    set(v) {}
// CASE: nullable array spread for a Kotlin vararg
// NAMES:
// OTHER COLUMNS: Main.kt:4:12 Main.kt:5:16
val args: Array<String>? = null
fun bar(x: Int, vararg s: String) {}
fun f() {
    bar(2, *args)
    bar(2, s = *args)
}
// CASE: captured member val initialization
// NAMES:
fun later(f: () -> Unit) {}
class A {
    val x: Int
    init {
        later { x = 1 }
    }
    fun f() {
        val y: Int
        later { y = 2 }
    }
}
// CASE: a cast to an unresolved type
// NAMES:
fun bar(i: Any) {
    val v = i as Unresolved
    v.prop
    (i as? Unresolved)?.prop
}
// CASE: val or var on a loop parameter
// NAMES:
fun f(m: Map<Int, Int>) {
    for (val i in 1..4) {}
    for (var (k, v) in m) {}
}
// CASE: returns in expression bodies without a return type
// NAMES:
// OTHER COLUMNS: Main.kt:17:1 Main.kt:18:1 Main.kt:19:1
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun foo(s: String): String = s
fun test1() = fun() = return 1
fun test3() = fun(): Int = return 1
fun test4() = fun() { return }
fun test5(a: String?) = foo((fun() = return "")())
var a3 = 1
    get() = return field
    set(value) = return Unit
val a1: Int
    get() = return 1
val a2
    get(): Int = return 1
fun foo2(): Int = return 42
fun foo5(b: Boolean) = when (1) { else -> { val foo = if (b) return "" else ""; foo } }
fun foo4(): Int = run { return 42 }
fun foo6() = fun() = run { return@run 1 }
fun foo7() = return 1
fun foo8() = run { return }
val Int.ext get() = return 1
open class B { open fun f() = 1 }
class D : B() { override fun f() = return 1 }
// CASE: provideDelegate property invoked
// NAMES:
// ONLY OURS: Main.kt:6:5: NOT_FUNCTION_AS_OPERATOR
// ONLY OURS: Main.kt:8:12: NOT_FUNCTION_AS_OPERATOR
// ONLY JETBRAINS: Main.kt:6:12: DELEGATE_SPECIAL_FUNCTION_MISSING
// ONLY JETBRAINS: Main.kt:8:9: DELEGATE_SPECIAL_FUNCTION_MISSING
interface A<T1>
interface B<T2>
val <X1> A<X1>.provideDelegate: B<X1> get() = TODO()
operator fun <X2> B<X2>.invoke(x: Any?, y: Any?): String = TODO()
fun foo(a: A<String>) {
    val x1 by a
}
val top by object : A<Int> {}
// CASE: Nothing as a value
// NAMES:
val a: String = Nothing
// CASE: extension property initializer
// NAMES:
val String.a: Int = 1
val String.b: Int = 2
    get() = 3
// CASE: lateinit property without a type
// NAMES:
class A { lateinit var x }
// CASE: const val initializer with errors
// NAMES:
const val a: Int = undeclared
const val b: Int = 60 * undeclared
const val c: String = "abc".foo()
const val d: Int = -undeclared
// CASE: inline member property with a backing field
// NAMES:
class A {
    inline val z1 = 1
    inline lateinit var z2: String
}
inline val t = 1
// CASE: read of a redeclared property
// NAMES:
// OTHER COLUMNS: Main.kt:1:1 Main.kt:2:1
val a: String = ""
val a: String = ""
fun f() = a
// CASE: conflicting private properties
// NAMES:
// ONLY OURS: Main.kt:8:9: warning: RETURN_VALUE_NOT_USED
// OTHER COLUMNS: Main.kt:2:13 Main.kt:3:13
object Foo {
    private val x = { 0 }
    private val x = ""
    private val w = { 0 }
}
fun main() {
    Foo.x()
    Foo.w()
    Foo.x
}
// CASE: local extension levels
// NAMES:
fun test() {
    fun Int.foo(): Int = 1
    if (true) {
        fun Long.foo(): String = "2"
        val x: Int = 2.foo()
        val y: String = 2L.foo()
    }
}
// CASE: a backing field of the property's type, written as an extension function type, isn't invoked as one
// NAMES:
class Test {
    val a: (Int) -> Unit
        field: Int.() -> Unit = {}
    fun usage() {
        with(1) { a() }
        a(1)
    }
}
// CASE: local declarations in inline default values and extension accessors
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
inline fun a(r: Int = run {
    fun h() = 3
    h()
}): Int = r
inline fun b(r: Int = run {
    class L(val n: Int)
    L(3).n
}): Int = r
inline val String.c: Int get() {
    fun h() = length
    return h()
}
fun plain(r: Int = run {
    fun h() = 3
    h()
}): Int = r
inline fun d(r: Int = object { fun go(): Int { fun k() = 3
    return k() } }.go()): Int = r
class P {
    lateinit var s: String
    inline val String.e: Boolean get() = ::s.isInitialized
}
