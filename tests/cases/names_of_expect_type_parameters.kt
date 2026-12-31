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
// CASE: typealiases
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class List1<T>()
expect class List2<E>()
expect class List3<T>
expect class Own1<T>()
expect class Own2<T> { fun <Q> f(x: Q) }
expect class Own3<T>(x: T) { constructor(x: T, y: Int) }
expect class Array2<E>() { fun <T> toArray(a: Array<T>): Array<T> }
// FILE: Main.kt
class K<U> { fun <Q> f(x: Q) {} }
class H<U>(x: U) { constructor(x: U, y: Int) : this(x) }
actual typealias List1<T> = java.util.ArrayList<T>
actual typealias List2<Q> = java.util.ArrayList<Q>
actual typealias List3<Q> = java.util.ArrayList<Q>
actual typealias Own1<T> = K<T>
actual typealias Own2<T> = K<T>
actual typealias Own3<T> = H<T>
actual typealias Array2<E> = java.util.LinkedList<E>
// CASE: typealiases for classes of a library
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: lib/Lib.kt
package lib
class Box<U>(val x: U) { fun <Q> f(x: Q) {} }
class Same<T>(val x: T) { fun <R> f(x: R) {} }
// FILE: common.kt
expect class A<T>(x: T)
expect class B<T> { fun <Q> f(x: Q) }
expect class C<T>(x: T) { fun <R> f(x: R) }
// FILE: Main.kt
actual typealias A<T> = lib.Box<T>
actual typealias B<T> = lib.Box<T>
actual typealias C<T> = lib.Same<T>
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
// CASE: overloads that only the types of the expect function tell apart
// OPTIONS: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,common:$SRC/other.kt,jvm:$SRC/Main.kt,jvm:$SRC/OtherMain.kt
// FILE: common.kt
class K
class N
expect class Raw() { fun <T> f(x: List<*>): String }
expect class Bound() { fun <T : Number> f(x: T): String }
expect class Outer<K> { inner class C() { fun <T> f(x: K, y: T): String } }
open class Parent { class N }
expect class Nested() : Parent { fun <T> f(x: N, y: T): String }
// FILE: other.kt
package other
expect class Text() { fun <T> f(x: String, y: T): String }
// FILE: Main.kt
actual class Raw : J()
open class B { fun <T : Number> f(x: T): String = "number" }
open class D : B() { fun <U : CharSequence> f(x: U): String = "text" }
actual class Bound : D()
open class G<P> { fun <T> f(x: P, y: T): String = "outer" }
actual class Outer<V> { actual inner class C : G<V>() { fun <U> f(x: K, y: U): String = "class" } }
typealias Other = N
open class M : Parent() { fun <T> f(x: N, y: T): String = "inherited" }
open class O : M() { fun <U> f(x: Other, y: U): String = "top" }
actual class Nested : O()
fun main() = println(Raw().f<Int>(listOf(1)) + Bound().f(1) + Outer<Int>().C().f(1, 2) + Nested().f(Parent.N(), 1) + other.Text().f("", 1))
// FILE: OtherMain.kt
package other
class String
open class B { fun <T> f(x: kotlin.String, y: T): kotlin.String = "kotlin" }
open class D : B() { fun <U> f(x: String, y: U): kotlin.String = "own" }
actual class Text : D()
// FILE: J.java
public class J { public <T> String f(java.util.List x) { return "raw"; } }
// CASE: overloads that only their bounds tell apart
// OPTIONS: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class First() {
    fun <T : Number> f(x: T): String
    fun <U : CharSequence> f(x: U): String
}
expect class Last() {
    fun <U : CharSequence> f(x: U): String
    fun <T : Number> f(x: T): String
}
expect class Property() {
    val <T : Number> T.p: String
    val <U : CharSequence> U.p: String
}
fun common() = First().f(1) + First().f("") + Last().f(1) + Last().f("") + with(Property()) { 1.p + "".p }
// FILE: Main.kt
open class B {
    fun <U : CharSequence> f(x: U): String = "text"
    val <U : CharSequence> U.p: String get() = "text"
}
actual class First : B() { actual fun <T : Number> f(x: T): String = "number" }
actual class Last : B() { actual fun <T : Number> f(x: T): String = "number" }
actual class Property : B() { actual val <T : Number> T.p: String get() = "number" }
fun main() = println(common())
// CASE: other names than those of all overloads
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class C {
    fun <T : Number> f(x: T)
    fun <U : CharSequence> f(x: U)
}
// FILE: Main.kt
open class B { fun <U : CharSequence> f(x: U) {} }
actual class C : B() { actual fun <V : Number> f(x: V) {} }
// CASE: an overload whose parameter has the name of another class in the file
// OPTIONS: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
package p
class N
class M
expect class C() {
    fun <T> f(x: N, y: T): String
    fun <U> f(x: M, y: U): String
}
fun common() = C().f(N(), 1) + C().f(M(), 1)
// FILE: Main.kt
package p
import p.N as M
open class B { fun <U> f(x: p.M, y: U): String = "inherited" }
actual class C : B() { actual fun <T> f(x: M, y: T): String = "own" }
fun main() = println(common())
// CASE: one error for a function that two overloads can be for
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class C {
    fun <T : Number> f(x: T): String
    fun <U : CharSequence> f(x: U): String
}
// FILE: Main.kt
open class B { fun <U : CharSequence> f(x: U): String = "" }
actual class C : B() { actual fun <T : Number> f(x: T): Int = 1 }
// CASE: a typealias for a class without the constructor and a function
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class C<T> { constructor(x: Long); fun f() }
// FILE: Main.kt
class B<U>(val y: String)
actual typealias C<T> = B<T>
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
expect class After<T>(x: T)
expect class Free<T> { fun <R> with(x: T, y: R): Pair<T, R> }
fun common() = "${Box(1).get()} ${Ref("r").get()}"
// FILE: Main.kt
actual class Box<U> @Suppress("EXPECT_ACTUAL_INCOMPATIBLE_TYPE_PARAMETER_NAMES") actual constructor(private val x: U) { actual fun get(): U = x }
@Suppress("EXPECT_ACTUAL_INCOMPATIBLE_CLASS_SCOPE") actual typealias Ref<T> = java.util.concurrent.atomic.AtomicReference<T>
actual class After<U> actual @Suppress("EXPECT_ACTUAL_INCOMPATIBLE_TYPE_PARAMETER_NAMES") constructor(x: U)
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
