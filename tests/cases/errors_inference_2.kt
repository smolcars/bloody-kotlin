// CASE: a call's type arguments only inapplicable candidates take
// NAMES:
// ONLY JETBRAINS: Main.kt:6:33: INVISIBLE_REFERENCE
// OTHER COLUMNS: Main.kt:10:9 Main.kt:11:9 Main.kt:12:9 Main.kt:13:9
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun <T> foo(x: @kotlin.internal.NoInfer T) {}
fun foo(a: Any) {}
fun <T> bar(x: T) {}
fun bar(a: Any) {}
fun <T> baz(x: @kotlin.internal.NoInfer T) {}
fun baz(a: Int) {}
fun test() {
    foo<String>("")
    foo<Int>("")
    bar<Int>("")
    baz<Int>("")
    baz<String>(1)
}
// CASE: a call compared
// NAMES:
// OTHER COLUMNS: Main.kt:2:24 Main.kt:3:27 Main.kt:5:26
fun test(l: List<Int>, s: Set<String>?) {
    val b = l == listOf()
    val c = l == emptyList()
    val d = s == null
    val e = s == emptySet()
    val f = l == listOf(1)
}
// CASE: redeclared type param
// NAMES:
fun <T, T> f(x: T): T = x
class P<T, T>(val x: T)
val <T, T> T.foo : Int
    get() = 1
fun <T, T> List<T>.g() {}
fun <T, U> h(x: T, y: U) {}
// CASE: a left side with the wrong number of type arguments
// NAMES:
// OTHER COLUMNS: Main.kt:6:12 Main.kt:6:8 Main.kt:7:16 Main.kt:7:7 Main.kt:8:12 Main.kt:8:8
class G<A> { companion object { fun bar() { } } }
class NG { companion object { fun bar() { } } }
fun G.Companion.foo() { }
fun NG.Companion.foo() { }
fun test() {
    NG<Int>::foo
    G<Int, Int>::foo
    NG<Int>::bar
}
// CASE: InlineOnly type parameter bounds
// NAMES:
// OTHER COLUMNS: Main.kt:4:26
@Suppress("INVISIBLE_REFERENCE")
@kotlin.internal.InlineOnly
inline fun <C, R> C.ifEmpty2(f: () -> R): R where C : Collection<*>, C : R = if (isEmpty()) f() else this
fun <A, B> g() where A : B, A : Comparable<A> {}
// CASE: bare inner class of a generic outer class
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class A<T> {
    inner class B
    fun test(x: Any) = x is B
    fun test2(x: A<String>.B) = x is B
}
// CASE: forbid useless type arguments, with -XXLanguage:+ForbidUselessTypeArgumentsIn26
// NAMES: -XXLanguage:+ForbidUselessTypeArgumentsIn26
// ONLY JETBRAINS: Main.kt:4:5: warning: UNUSED_EXPRESSION
typealias MyUnit<T> = Unit
inline fun <reified T> r() = T<Int>::class
fun test() {
    MyUnit<Int>::class
}
// CASE: forbid useless type arguments
// NAMES:
typealias MyUnit<T> = Unit
inline fun <reified T> r() = T<Int>::class
fun test() {
    MyUnit<Int>::class
}
// CASE: bare generic class LHS
// NAMES:
// OTHER COLUMNS: Main.kt:11:6 Main.kt:12:6 Main.kt:13:6 Main.kt:14:6 Main.kt:15:9 Main.kt:16:24 Main.kt:17:15 Main.kt:20:9
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
open class Base { fun b() {} }
class G<T> {
    fun foo() {}
    fun m() = G::foo
    inner class In { fun x() {}; fun y() = In::x }
    inner class In2<U> { fun x() {}; fun y() = In2::x }
}
class D<T> : Base()
fun Any.anyExt() {}
fun test() {
    G::foo
    D::b
    G::anyExt
    G::hashCode
    List::size
    java.util.ArrayList::size
    Comparable::compareTo
    val f: (G<Int>) -> Int = G::hashCode
    G::class
    G<*>::foo
}
// CASE: value class recursive through type parameters
// NAMES:
@JvmInline
value class A<T : A<T>>(val x: T)
@JvmInline
value class B<T : B<T>>(val x: T?)
@JvmInline
value class C<T : S, S : R, R : C<T, S, R>?>(val x: R)
@JvmInline
value class D<T : Comparable<T>>(val x: T)
@JvmInline
value class E<T : E<T>>(val x: List<T>)
@JvmInline
value class F<T>(val x: T)
// CASE: value classes recursive through each other's type parameters
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
@JvmInline
value class A<T : B>(val x: T?)
@JvmInline
value class B(val y: C)
@JvmInline
value class C(val y: A<*>?)
@JvmInline
value class D<T : E>(val x: T)
@JvmInline
value class E(val x: List<D<*>>)
