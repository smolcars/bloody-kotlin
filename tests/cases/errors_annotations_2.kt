// CASE: use-site targets before the package directive
// NAMES:
@get:Deprecated("x")
@param:Deprecated("x")
@field:Deprecated("x")
package p
class A
// CASE: annotation class property without a value
// NAMES:
annotation class A() {
    val bar: Nothing?
    val baz get() = Unit
}
// CASE: single value for a named vararg
// NAMES:
annotation class Ann(vararg val xs: String)
annotation class Outer(val a: Ann)
@Ann(xs = 123) fun a() {}
@Outer(Ann(xs = 123)) fun d() {}
@Deprecated("", ReplaceWith("newFun()", imports = "a")) fun f() {}
// CASE: lambda result for a @NoInfer result
// NAMES:
// OTHER COLUMNS: Main.kt:12:23 Main.kt:6:21
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun <T> f(fn: () -> T): @kotlin.internal.NoInfer T = fn()
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun <T> h(x: T, fn: () -> T): @kotlin.internal.NoInfer T = fn()
fun bar() {
    val x: Unit = f { 42 }
    val y: String = f { "" }
    val z: Number = f { 42 }
    val a: String = h("") { 42 }
    val b: String = h(1) { 42 }
}
fun foo(): String = f { 42 }
// CASE: initializer of a @NoInfer result
// NAMES:
class In<in T>
class Out<out T>
class Inv<T>
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun <E> i1(e: E): In<@kotlin.internal.NoInfer E> = TODO()
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun <E> o1(e: E): Out<@kotlin.internal.NoInfer E> = TODO()
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun <E> v1(e: E): Inv<@kotlin.internal.NoInfer E> = TODO()
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
fun <E> b1(e: E): @kotlin.internal.NoInfer E = TODO()
fun usage(y: Int) {
    val a: In<String> = i1(y)
    val b: Out<String> = o1(y)
    val c: Inv<String> = v1(y)
    val d: String = b1(y)
}
// CASE: suspend test
// NAMES: -Xallow-kotlin-package
package kotlin.test
annotation class Test
class A {
    @Test suspend fun a() {}
    @Test fun b() {}
}
@Test suspend fun c() {}
suspend fun d() {}
// CASE: numeric class
// NAMES: -Xallow-kotlin-package
package kotlin
import kotlin.reflect.KClass
annotation class NumericClass(vararg val actualizations: KClass<*>)
annotation class Other(vararg val actualizations: KClass<*>)
open class Base { class Int; class N }
class Top { class In }
class Derived : Base() {
    @NumericClass(Int::class) class A
    @Other(Int::class) class B
    @NumericClass(N::class) class C
    @NumericClass(kotlin.Int::class, String::class, Top::class, kotlin.Top::class) class D
    @NumericClass(Top.In::class) class E
}
// CASE: DeprecatedSinceKotlin
// NAMES: -Xallow-kotlin-package
package kotlin
@DeprecatedSinceKotlin(warningSince = "1.0") fun a() {}
@Deprecated("") @DeprecatedSinceKotlin fun b() {}
@Deprecated("") @DeprecatedSinceKotlin(warningSince = "1.2", errorSince = "1.1") fun c() {}
@Deprecated("", level = DeprecationLevel.ERROR) @DeprecatedSinceKotlin(warningSince = "1.0") fun d() {}
@Deprecated("") @DeprecatedSinceKotlin(warningSince = "1.0", errorSince = "1.1") fun e() {}
fun use() { e() }
// CASE: JvmInline without value
// NAMES: -Xallow-kotlin-package
package kotlin
@JvmInline class C(val x: Int)
@JvmInline value class V(val x: Int)
// CASE: arrayOf of mismatched elements in an annotation
// NAMES: -XXLanguage:+CollectionLiteralsBasedAnnotationResolution
// OTHER COLUMNS: Main.kt:2:12 Main.kt:2:13
annotation class B(vararg val args: String)
@B(*arrayOf(1, "b")) fun t1() {}
@B(*arrayOf("a")) fun t2() {}
// CASE: arrayOf of mismatched elements in an annotation, without collection literals
// NAMES:
// OTHER COLUMNS: Main.kt:2:13
annotation class B(vararg val args: String)
@B(*arrayOf(1, "b")) fun t1() {}
// CASE: annotation defaults that aren't arrays
// NAMES: -XXLanguage:+CollectionLiteralsBasedAnnotationResolution
import kotlin.reflect.KClass
enum class E { ENTRY }
annotation class A1(val x: Int = [])
annotation class A2(val x: E = [])
annotation class A3(val x: KClass<Int> = [1])
annotation class A4(val x: IntArray = [])
annotation class A5(val x: Array<String> = ["a"])
// CASE: annotation literals of elements that aren't arrays
// NAMES: -XXLanguage:+CollectionLiteralsBasedAnnotationResolution
annotation class IntAnno(vararg val args: Int)
@Repeatable
annotation class SAnno(vararg val args: Array<String>)
annotation class D1(vararg val args: String = [[]])
annotation class D2(val arg: Array<String> = [[]])
annotation class D3(val arg: Array<String> = [])
@IntAnno([1, 2])
@SAnno([1], ["a"], [])
@SAnno([[]])
@SAnno(*[[[]]])
fun f() = Unit
// CASE: java annotation arg
// NAMES:
// ONLY OURS: Main.kt:4:1: warning: DEPRECATED_JAVA_ANNOTATION
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
import java.lang.annotation.RetentionPolicy
@java.lang.annotation.Retention(value = RetentionPolicy.RUNTIME, RetentionPolicy.CLASS) annotation class Q
@java.lang.annotation.Retention(RetentionPolicy.RUNTIME, RetentionPolicy.CLASS) annotation class R
@java.lang.Deprecated(x) fun a() {}
// CASE: calls
// NAMES:
// OTHER COLUMNS: Main.kt:10:23 Main.kt:11:7 Main.kt:5:6 Main.kt:6:6 Main.kt:7:6 Main.kt:8:10 Main.kt:9:10
package p1.p2.p3
fun foo() { }
fun test() {
    p1.p2.p3.foo()
    (p1).p2.p3.foo()          // PARENTHESIZED_PACKAGE_QUALIFIER_ERROR
    (p1.p2).p3.foo()          // PARENTHESIZED_PACKAGE_QUALIFIER_ERROR
    (p1.p2.p3).foo()          // PARENTHESIZED_PACKAGE_QUALIFIER_ERROR
    (lbl@p1.p2).p3.foo()      // PARENTHESIZED_PACKAGE_QUALIFIER_ERROR
    lbl@(p1.p2.p3).foo()      // PARENTHESIZED_PACKAGE_QUALIFIER_ERROR
    (lbl3@(lbl2@(lbl1@p1.p2).p3)).foo() // PARENTHESIZED_PACKAGE_QUALIFIER_ERROR
    ((p1.p2.p3).foo())        // PARENTHESIZED_PACKAGE_QUALIFIER_ERROR
    lbl@p1.p2.p3.foo()
}
// CASE: annotated qualifiers
// NAMES:
// ONLY OURS: Main.kt:14:20: warning: UNUSED_EXPRESSION
// OTHER COLUMNS: Main.kt:11:20 Main.kt:12:6 Main.kt:13:18 Main.kt:13:6
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
package p1.p2.p3
@Retention(AnnotationRetention.SOURCE)
@Target(AnnotationTarget.EXPRESSION)
annotation class Resolved(val int: Int)
fun foo() { }
class Foo {
    object Bar
}
fun test() {
    (@Resolved(42) p1).p2.p3.foo()    // UNRESOLVED_REFERENCE p1
    (@Resolved(42) p1.p2.p3.Foo).Bar
    (@Unresolved p1).p2.p3.foo()      // UNRESOLVED_REFERENCE Unresolved, p1
    (@Unresolved p1.p2.p3.Foo).Bar    // UNRESOLVED_REFERENCE Unresolved
    (@Resolved(42) p1.p2).p3.Foo.Bar  // UNRESOLVED_REFERENCE p2
    @Resolved(42) p1.p2.p3            // UNRESOLVED_REFERENCE p3
    @Resolved(42) p1.p2.p3.Foo.Bar
}
// CASE: ambiguous @Target
// NAMES:
// OTHER COLUMNS: Main.kt:6:30 Main.kt:6:5
abstract class Base {
    annotation class Target(val target: AnnotationTarget)
    enum class AnnotationTarget { TYPE }
}
class Derived : Base() {
    @Target(AnnotationTarget.TYPE)
    annotation class Ann
    fun foo(x: @Ann String) {}
}
// CASE: EqualityBound needs StrictEquals
// NAMES:
abstract class A {
    override fun equals(@EqualityBound(A::class) other: Any?): Boolean = true
    open class B {
        override fun equals(@EqualityBound(B::class) other: Any?): Boolean = true
    }
    inner class C : B() {
        override operator fun equals(@EqualityBound(B::class) other: Any?): Boolean = true
    }
}
fun local() {
    val d = object : A() {
        override fun equals(@EqualityBound(A::class) other: Any?): Boolean = true
    }
    class E {
        override operator fun equals(@EqualityBound(E::class) other: Any?): Boolean = true
    }
}
// CASE: EqualityBound elsewhere than on equals
// NAMES:
fun f(@EqualityBound(G::class) x: Any?) {}
class G {
    fun equals(@EqualityBound(G::class) other: G?): Boolean = true
    fun other(@EqualityBound(G::class) other: Any?): Boolean = true
}
// CASE: wrapped LHS, with -XXLanguage:+ForbidParenthesizedLhsInAssignments
// NAMES: -XXLanguage:+ForbidParenthesizedLhsInAssignments
// OTHER COLUMNS: Main.kt:10:6 Main.kt:13:6 Main.kt:13:8 Main.kt:14:18 Main.kt:16:6 Main.kt:19:6 Main.kt:8:6
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
@Target(AnnotationTarget.EXPRESSION) @Retention(AnnotationRetention.SOURCE) annotation class A

class B { var a: Int = 0 }

fun test(list: MutableList<MutableList<Int>>, m: MutableMap<Int, Int>, b: B?) {
    var x = ""
    var i = 1
    (x) = ""
    (x) += ""
    (i)++
    l@ i = 2
    @A i = 3
    (i as Int) = 4
    B().apply { (a) = 1 }
    (list[0]) += 20
    (m[1]) = 3
    i = 5
    i += 1
    (b?.a) = 6
}
// CASE: wrapped LHS
// NAMES:
// ONLY JETBRAINS: Main.kt:13:5: warning: WRAPPED_LHS_IN_ASSIGNMENT_WARNING
// ONLY JETBRAINS: Main.kt:19:5: warning: WRAPPED_LHS_IN_ASSIGNMENT_WARNING
// OTHER COLUMNS: Main.kt:10:6 Main.kt:13:8 Main.kt:14:18 Main.kt:16:6 Main.kt:8:6 Main.kt:9:6
@Target(AnnotationTarget.EXPRESSION) @Retention(AnnotationRetention.SOURCE) annotation class A

class B { var a: Int = 0 }

fun test(list: MutableList<MutableList<Int>>, m: MutableMap<Int, Int>, b: B?) {
    var x = ""
    var i = 1
    (x) = ""
    (x) += ""
    (i)++
    l@ i = 2
    @A i = 3
    (i as Int) = 4
    B().apply { (a) = 1 }
    (list[0]) += 20
    (m[1]) = 3
    i = 5
    i += 1
    (b?.a) = 6
}
// CASE: written any, with -jvm-target 17
// NAMES: -jvm-target 17
// OTHER COLUMNS: Main.kt:13:6 Main.kt:15:6 Main.kt:17:7
class X : Any
class X2(val a: Int) : Any
class X3 : Any()
class Y : Any { constructor() : super() }
enum class E : Any { A }
annotation class An : Any
class Z(val o: Any) : Any by o
class W : Any, Comparable<W> { override fun compareTo(other: W) = 0 }
object O : Any
fun f() { val o = object : Any {} }
interface I : Any
@JvmRecord
data class R(val x: Int) : Any
@JvmRecord
data class R2(val x: Int) : Any()
@JvmInline
value class V(val x: Int) : Any
// CASE: written any, with -jvm-target 17 -XXLanguage:+FullValueClasses
// NAMES: -jvm-target 17 -XXLanguage:+FullValueClasses
// OTHER COLUMNS: Main.kt:13:6 Main.kt:15:6 Main.kt:17:7
class X : Any
class X2(val a: Int) : Any
class X3 : Any()
class Y : Any { constructor() : super() }
enum class E : Any { A }
annotation class An : Any
class Z(val o: Any) : Any by o
class W : Any, Comparable<W> { override fun compareTo(other: W) = 0 }
object O : Any
fun f() { val o = object : Any {} }
interface I : Any
@JvmRecord
data class R(val x: Int) : Any
@JvmRecord
data class R2(val x: Int) : Any()
@JvmInline
value class V(val x: Int) : Any
