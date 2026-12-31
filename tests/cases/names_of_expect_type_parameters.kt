// Kotlin wants an `actual` declaration to call its type parameters what its `expect` one does.
// CASE: functions and properties
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect fun <T> over(a: T): T
expect fun <A, B> swapped(a: A, b: B)
expect fun <A, B> second(a: A, b: B)
expect fun <A> List<A>.overload(a: A)
expect fun <A> overload(a: List<A>)
expect val <T> List<T>.first: T
expect inline fun <reified T> name(a: T): String
expect fun <T> same(a: T): T
expect val <T> List<T>.last: T
// FILE: Main.kt
actual fun <U> over(a: U): U = a
actual fun <B, A> swapped(a: B, b: A) {}
actual fun <A, C> second(a: A, b: C) {}
actual fun <A> List<A>.overload(a: A) {}
actual fun <B> overload(a: List<B>) {}
actual val <U> List<U>.first: U get() = this[0]
actual inline fun <reified U> name(a: U): String = U::class.toString()
actual fun <T> same(a: T): T = a
actual val <T> List<T>.last: T get() = this[size - 1]
// CASE: with -Xcommon-sources
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/common.kt
// FILE: common.kt
expect fun <T> over(a: T): T
// FILE: Main.kt
actual fun <U> over(a: U): U = a
// CASE: beside other differences
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect fun <T> result(a: T): T
context(x: Int) expect fun <T> contexts(a: T): Int
expect val <T> List<T>.kind: Int
// FILE: Main.kt
actual fun <U> result(a: U): Any? = a
context(y: Int) actual fun <U> contexts(a: U): String = ""
actual var <U> List<U>.kind: Int
    get() = 1
    set(v) {}
// CASE: members
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class C<T> {
    fun <R> own(x: R, y: T): R
    fun <R> shadowed(x: R, y: T)
    fun outer(x: T): T
    val <R> List<R>.size2: Int
    companion object { fun <R> of(x: R) }
}
// FILE: Main.kt
actual class C<R> {
    actual fun <Q> own(x: Q, y: R): Q = x
    actual fun <T> shadowed(x: T, y: R) {}
    actual fun outer(x: R): R = x
    actual val <Q> List<Q>.size2: Int get() = 2
    actual companion object { actual fun <Q> of(x: Q) {} }
}
// CASE: constructors
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class Primary<T>(x: T) { constructor(x: T, y: Int) }
expect class Private<T> private constructor()
expect class Annotated<T>(x: Int)
expect class Secondary<T> { constructor(x: T) }
expect class Unwritten<T>()
expect open class UnwrittenWithBody<T>()
expect annotation class Note<T>(val x: Int)
expect annotation class EmptyNote<T>()
expect value class Value<T>(val x: T)
expect class Outer<T> {
    inner class SameInside<R>(x: R)
    inner class Inner<R>(x: R)
    class Nested<R>(x: R)
}
// FILE: Main.kt
annotation class A
actual class Primary<U> actual constructor(x: U) { actual constructor(x: U, y: Int) : this(x) }
actual class Private<U> private actual constructor()
actual class Annotated<U>
    @A
    actual constructor(x: Int)
actual class Secondary<U> {
    actual constructor(x: U)
}
actual class Unwritten<U>
actual open class UnwrittenWithBody<U> { fun f() {} }
actual annotation class Note<U>(actual val x: Int)
actual annotation class EmptyNote<U>
@JvmInline actual value class Value<U>(actual val x: U)
actual class Outer<A> {
    actual inner class SameInside<R> actual constructor(x: R)
    actual inner class Inner<S> actual constructor(x: S)
    actual class Nested<S> actual constructor(x: S)
}
// CASE: members that a class inherits
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class OfKotlin { fun <T> f(x: T) }
expect class OfJava { fun <T> f(x: T) }
expect class Same { fun <U> f(x: U) }
expect class Overridden { fun <T> f(x: T) }
expect class OfCompanion { companion object { fun <T> f(x: T) } }
// FILE: Main.kt
open class B { open fun <U> f(x: U) {} }
open class D : B() { override fun <T> f(x: T) {} }
actual class OfKotlin : B()
actual class OfJava : J()
actual class Same : B()
actual class Overridden : D()
actual class OfCompanion { actual companion object : B() }
// FILE: J.java
public class J { public <U> void f(U x) {} }
// CASE: typealiases
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class List1<T>()
expect class List2<E>()
expect class List3<T>
expect class Own1<T>()
expect class Own2<T> { fun <R> f(x: R) }
expect class Own3<T> { fun <Q> f(x: Q) }
expect class Array2<E>() { fun <Q> toArray(a: Array<Q>): Array<Q> }
// FILE: Main.kt
class K<U> { fun <Q> f(x: Q) {} }
actual typealias List1<T> = java.util.ArrayList<T>
actual typealias List2<Q> = java.util.ArrayList<Q>
actual typealias List3<Q> = java.util.ArrayList<Q>
actual typealias Own1<T> = K<T>
actual typealias Own2<T> = K<T>
actual typealias Own3<T> = K<T>
actual typealias Array2<E> = java.util.LinkedList<E>
// CASE: typealiases for classes of a library
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: lib/Lib.kt
package lib
class Box<U>(val x: U) { fun <Q> f(x: Q) {} }
class Same<T>(val x: T) { fun <R> f(x: R) {} }
open class Base { fun <Q> f(x: Q) {} }
// FILE: common.kt
expect class A<T>(x: T)
expect class B<T> { fun <R> f(x: R) }
expect class C<T>(x: T) { fun <R> f(x: R) }
expect class D { fun <R> f(x: R) }
// FILE: Main.kt
actual typealias A<T> = lib.Box<T>
actual typealias B<T> = lib.Box<T>
actual typealias C<T> = lib.Same<T>
actual class D : lib.Base()
// CASE: overloads beside the member that a class inherits
// OPTIONS: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class Beside() { fun <T> f(x: T): String }
expect class Above() { fun <T> f(x: T): String }
expect class Generic() { fun <T> f(x: List<T>): String }
expect class Alias() { fun <T> f(x: T): String }
expect class OfJava() { fun <T> f(x: T) }
expect class Bound<K>() { fun <T> f(x: T, y: List<K>): String }
expect class First() { fun <U> f(x: U): String }
expect class Last() { fun <T> f(x: T): String }
expect class Hidden() { fun <T> f(x: Foo, y: T): String }
expect class Foo()
expect class Inside() { class N(); fun <T> f(x: N, y: T): String }
fun common() = Beside().f("") + Above().f("") + Generic().f(listOf(1)) + Alias().f("") + Bound<Int>().f(1, listOf(2)) + First().f(1) + Last().f(1) + Inside().f(Inside.N(), 1) + Hidden().f(Foo(), 1)
// FILE: Main.kt
open class B { fun <T> f(x: T): String = "b" }
open class L { fun <T> f(x: List<T>): String = "l" }
open class G<P> { fun <T> f(x: T, y: P): String = "g" }
open class D : B() { fun <U> f(x: Int): String = "d" }
interface I { fun <U> f(x: U): String }
open class O : I { final override fun <T> f(x: T): String = "o" }
actual class Beside : B() { fun <U> f(x: Int): String = "beside" }
actual class Above : D()
actual class Generic : L() { fun <U> f(x: U): String = "generic" }
actual typealias Alias = D
actual class OfJava : J() { fun <U> f(x: Int) {} }
actual class Bound<K> : G<List<K>>()
actual class First : I, O()
actual class Last : O(), I
open class F { fun <T> f(x: Foo, y: T): String = "f" }
open class E : F() { class Foo; fun <U> f(x: Foo, y: U): String = "e" }
actual class Hidden : E()
actual class Foo
open class M { fun <T> f(x: Inside.N, y: T): String = "m" }
open class S : M() { fun <U> f(x: Int, y: U): String = "s" }
actual class Inside : S() { actual class N }
fun main() = println(common())
// FILE: J.java
public class J { public <T> void f(T x) {} }
// CASE: other names for members with type arguments of a supertype
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class One { fun <T> f(x: T, y: List<Int>) }
expect class Two { fun <X> f(x: X, y: Int); fun <Y> g(x: Y) }
expect class Three<K>(x: K) { constructor(x: K, y: Int); fun <X> f(x: X, y: K) }
// FILE: Main.kt
open class G<P> { fun <U> f(x: U, y: P) {}; fun <V> g(x: V) {} }
class H<P>(x: P) { constructor(x: P, y: Int) : this(x); fun <U> f(x: U, y: P) {} }
actual class One : G<List<Int>>()
actual class Two : G<Int>()
actual typealias Three<K> = H<K>
// CASE: a missing constructor
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class None(x: Int)
expect class Other(x: Int)
expect class Secondary { constructor(x: Int) }
expect class Generic<T>(x: T)
// FILE: Main.kt
actual class None
actual class Other actual constructor(x: String)
actual class Secondary
actual class Generic<U>
// CASE: nested classes without an expect constructor
// OPTIONS: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class C {
    class Unwritten<T>
    class Written<T>
    inner class Inner<T>
    interface Interface<T>
}
fun common(x: C.Written<Int>) = x
// FILE: Main.kt
actual class C {
    actual class Unwritten<U>
    actual class Written<U>(val x: U)
    actual inner class Inner<U>(val x: U)
    actual interface Interface<U>
}
fun main() = println(common(C.Written(1)).x)
// CASE: a nested class with a constructor that its expect class doesn't have
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class C { class N<T>; class Same<T>() }
// FILE: Main.kt
actual class C {
    actual class N<U> actual constructor()
    actual class Same<U> actual constructor()
}
// CASE: constructors without an expect one
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class P<T>
expect class S<T>
// FILE: Main.kt
actual class P<T> private actual constructor(x: Int)
actual class S<T> {
    private actual constructor(x: Int)
}
// CASE: constructors with the error suppressed
// OPTIONS: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class Box<T>(x: T) { fun get(): T }
expect class Ref<T>(x: T) { fun get(): T }
expect class Free<T> { fun <R> with(x: T, y: R): Pair<T, R> }
fun common() = "${Box(1).get()} ${Ref("r").get()}"
// FILE: Main.kt
actual class Box<U> @Suppress("EXPECT_ACTUAL_INCOMPATIBLE_TYPE_PARAMETER_NAMES") actual constructor(private val x: U) { actual fun get(): U = x }
@Suppress("EXPECT_ACTUAL_INCOMPATIBLE_CLASS_SCOPE") actual typealias Ref<T> = java.util.concurrent.atomic.AtomicReference<T>
actual class Free<U> { actual fun <R> with(x: U, y: R): Pair<U, R> = x to y }
fun main() = println("${common()} ${Free<Int>().with(1, "b")}")
// CASE: a function with the error suppressed
// REJECT: the type parameter names of actual function 'f' are different
// OTHER LINES: kotlinc's backend reports the expect function
// OPTIONS: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect fun <T> f(a: T)
// FILE: Main.kt
@Suppress("EXPECT_ACTUAL_INCOMPATIBLE_TYPE_PARAMETER_NAMES") actual fun <U> f(a: U) {}
