// An `actual` typealias has to name a class. Kotlin's and other libraries' own typealiases are none, also where the class has the same name.
// CASE: typealiases of the standard library
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class Text
expect class Text2
expect class List1<T>
expect class List2<T>
expect class Map1<K, V>
expect open class Failure
expect interface Order<T>
expect annotation class Shared
expect class JavaText
expect class JavaList<T>
expect class JavaFailure
expect class Whole
expect class Pattern
// FILE: Main.kt
actual typealias Text = StringBuilder
actual typealias Text2 = kotlin.text.StringBuilder
actual typealias List1<T> = ArrayList<T>
actual typealias List2<T> = kotlin.collections.ArrayList<T>
actual typealias Map1<K, V> = HashMap<K, V>
actual typealias Failure = IllegalStateException
actual typealias Order<T> = Comparator<T>
actual typealias Shared = kotlin.concurrent.Volatile
actual typealias JavaText = java.lang.StringBuilder
actual typealias JavaList<T> = java.util.ArrayList<T>
actual typealias JavaFailure = java.lang.Exception
actual typealias Whole = Int
actual typealias Pattern = Regex
// CASE: other errors beside it
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class Text
expect class List1<T>
expect class List2<T>
expect class Map1<K, V>
expect class Missing { fun missing() }
// FILE: Main.kt
actual typealias Text = StringBuilder?
actual typealias List1<T> = ArrayList<*>
actual typealias List2<T> = ArrayList<ArrayList<T>>
actual typealias Map1<K, V> = HashMap<V, K>
actual typealias Missing = StringBuilder
// CASE: type arguments that aren't just its type parameters
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class A<X, Y>
expect class B<X, Y>
expect class C<X, Y>
expect class D<X, Y>
expect class E<X, Y>
// FILE: Main.kt
class Outer<T> { inner class Inner; class Nested }
actual typealias A<X, Y> = HashMap<X?, Y?>
actual typealias B<X, Y> = HashMap<Y?, X?>
actual typealias C<X, Y> = HashMap<Y & Any, X & Any>
actual typealias D<X, Y> = HashMap<Outer<X>.Inner, Y>
actual typealias E<X, Y> = HashMap<Outer.Nested, Y>
// CASE: such type arguments where the other error is suppressed
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class A<X, Y>
expect class B<X, Y>
expect class C<X, Y>
// FILE: Main.kt
@file:Suppress("ACTUAL_TYPE_ALIAS_NOT_TO_CLASS")
class Outer<T> { inner class Inner }
actual typealias A<X, Y> = HashMap<Y?, X?>
actual typealias B<X, Y> = HashMap<Outer<X>.Inner, Y>
actual typealias C<X, Y> = HashMap<Y & Any, X & Any>
// CASE: where the error is
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
package p
internal expect class A
internal expect class B
expect class C
expect class D
// FILE: Main.kt
package p
class K
typealias L = K
/** Text */
@Deprecated("d")
internal
actual typealias A =
    StringBuilder
internal actual typealias B = L
@Suppress("UNUSED") actual typealias C = K?
actual typealias D = (StringBuilder)
// CASE: imports of a class and of its typealias
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt,jvm:$SRC/Java.kt,jvm:$SRC/Stars.kt,jvm:$SRC/Renamed.kt
// FILE: common.kt
expect class A
expect class A2
expect class B
expect class B2
expect class C
expect class C2<T>
expect class D
expect class D2
// FILE: Main.kt
import kotlin.text.StringBuilder
import kotlin.text.StringBuilder as Text
actual typealias A = StringBuilder
actual typealias A2 = Text
// FILE: Java.kt
import java.lang.StringBuilder
import java.lang.StringBuilder as Text
actual typealias B = StringBuilder
actual typealias B2 = Text
// FILE: Stars.kt
import java.util.*
import java.lang.*
actual typealias C = StringBuilder
actual typealias C2<T> = ArrayList<T>
// FILE: Renamed.kt
import java.lang.StringBuilder as J
import java.lang.Exception as E
actual typealias D = StringBuilder
actual typealias D2 = Exception
// CASE: a typealias that is renamed away leaves the class
// OPTIONS: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class A()
fun common() = "a${A()}"
// FILE: Main.kt
import kotlin.text.StringBuilder as Text
actual typealias A = StringBuilder
fun text(x: Text) = "$x${x.length}"
fun main() = println(common() + text(A().append("b")))
// CASE: classes and typealiases of the module with the names of Kotlin's
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class A
expect class B<T>
expect class C
// FILE: Main.kt
class StringBuilder
typealias ArrayList<T> = java.util.ArrayList<T>
typealias Own = java.util.Date
actual typealias A = StringBuilder
actual typealias B<T> = ArrayList<T>
actual typealias C = Own
// CASE: Throws is a class in kotlin.jvm and a typealias in kotlin
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt,jvm:$SRC/Star.kt,jvm:$SRC/Renamed.kt,jvm:$SRC/Other.kt
// FILE: common.kt
expect annotation class A
expect annotation class B
expect annotation class C
expect annotation class D
expect annotation class E
expect annotation class F
// FILE: Main.kt
actual typealias A = Throws
actual typealias B = kotlin.jvm.Throws
actual typealias C = kotlin.Throws
// FILE: Star.kt
import kotlin.*
actual typealias D = Throws
// FILE: Renamed.kt
import kotlin.jvm.Throws as T
actual typealias E = Throws
// FILE: Other.kt
import kotlin.Throws as T
actual typealias F = Throws
// CASE: a library's typealiases
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: lib/Lib.kt
@file:JvmName("Facade")
package lib
class C { class N; typealias Nested = N }
class G<T>
class P<A, B>
typealias Direct = C
typealias Again = Direct
typealias Facade = C
typealias Generic<Q> = G<Q>
typealias Swapped<A, B> = P<B, A>
typealias Number = Int
typealias Text = StringBuilder
typealias Date = java.util.Date
typealias InC = C.N
typealias Any = C
fun f() = 1
// FILE: common.kt
expect class Class1
expect class Class2
expect class Class3<T>
expect class A1
expect class A2
expect class A3
expect class A4<T>
expect class A5<A, B>
expect class A6
expect class A7
expect class A8
expect class A9
expect class A10
expect class A11
// FILE: Main.kt
import lib.Any
actual typealias Class1 = lib.C
actual typealias Class2 = lib.C.N
actual typealias Class3<T> = lib.G<T>
actual typealias A1 = lib.Direct
actual typealias A2 = lib.Again
actual typealias A3 = lib.Facade
actual typealias A4<T> = lib.Generic<T>
actual typealias A5<A, B> = lib.Swapped<A, B>
actual typealias A6 = lib.Number
actual typealias A7 = lib.Text
actual typealias A8 = lib.Date
actual typealias A9 = lib.InC
actual typealias A10 = lib.C.Nested
actual typealias A11 = Any
// CASE: a library's typealiases by imports
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt,jvm:$SRC/Star.kt,jvm:$SRC/Class.kt
// FILE: lib/Lib.kt
package lib
class C
class StringBuilder
typealias Direct = C
typealias Other = C
// FILE: common.kt
expect class A
expect class B
expect class C1
expect class C2
expect class D
expect class E
// FILE: Main.kt
import lib.Direct
import lib.Other as C
actual typealias A = Direct
actual typealias B = C
// FILE: Star.kt
import lib.*
actual typealias C1 = Direct
actual typealias C2 = StringBuilder
// FILE: Class.kt
import lib.*
import lib.C as Direct
import lib.C as D1
actual typealias D = Direct
actual typealias E = D1
// CASE: a library's typealiases with the names of built-in classes
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt,jvm:$SRC/Star.kt
// FILE: lib/Lib.kt
package lib
class C
typealias Any = C
typealias String = C
typealias Unit = C
typealias List = C
typealias Throwable = kotlin.Throwable
typealias Error = C
// FILE: common.kt
package lib
expect class A
expect class B
expect class C1
expect class D
expect open class E
expect class F
// FILE: Main.kt
package lib
actual typealias A = Any
actual typealias B = String
actual typealias C1 = Unit
actual typealias D = List
actual typealias E = Throwable
actual typealias F = kotlin.String
// FILE: Star.kt
package lib
import lib.C as Any
class Used(val x: Any)
// CASE: an imported typealias of Unit with its name
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt,jvm:$SRC/Star.kt,jvm:$SRC/Class.kt
// FILE: lib/Lib.kt
package lib
typealias Unit = kotlin.Unit
// FILE: common.kt
expect class A
expect class B
expect class C
expect class D
// FILE: Main.kt
import lib.Unit
actual typealias A = Unit
actual typealias B = Unit?
// FILE: Star.kt
import lib.*
actual typealias C = Unit
// FILE: Class.kt
import kotlin.Unit
actual typealias D = Unit
// CASE: a star import's typealias of a built-in class leaves the class
// OPTIONS: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: lib/Lib.kt
package lib
typealias Throwable = kotlin.Throwable
typealias Any = kotlin.Any
// FILE: common.kt
expect open class A()
expect open class B() { open val message: String? }
fun common() = B().message
// FILE: Main.kt
import lib.*
actual typealias A = Any
actual typealias B = Throwable
fun main() = println("${common()} ${A() is Throwable}")
// CASE: a library's typealiases in the root package
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt,jvm:$SRC/Renamed.kt,jvm:$SRC/Class.kt
// FILE: lib/Lib.kt
class C
typealias Direct = C
typealias String = C
// FILE: common.kt
package p
expect class A
expect class B
expect class D
expect class E
// FILE: Main.kt
package p
import Direct
actual typealias A = Direct
// FILE: Renamed.kt
package p
import Direct as D1
import String as D2
actual typealias B = D1
actual typealias D = D2
// FILE: Class.kt
package p
import C as Direct
actual typealias E = Direct
// CASE: with -Xcommon-sources
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xcommon-sources=$SRC/common.kt
// FILE: common.kt
expect class A
expect class B
// FILE: Main.kt
actual typealias A = StringBuilder
actual typealias B = java.lang.StringBuilder
// CASE: without an expect class
// NAMES: -Xmulti-platform -Xexpect-actual-classes
// FILE: Main.kt
actual typealias A = StringBuilder
actual typealias B = java.lang.StringBuilder
// CASE: suppressed
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class A
expect class B
expect class C<T>
expect class D
// FILE: Main.kt
@Suppress("ACTUAL_TYPE_ALIAS_NOT_TO_CLASS") actual typealias A = StringBuilder
@Suppress("ACTUAL_TYPE_ALIAS_NOT_TO_CLASS") actual typealias B = StringBuilder?
@Suppress("actual_type_alias_not_to_class") actual typealias C<T> = ArrayList<out T>
@Suppress("ACTUAL_WITHOUT_EXPECT") actual typealias D = StringBuilder
// CASE: a program with the error suppressed
// OPTIONS: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: lib/Lib.kt
package lib
class C(val p: Int) { fun f() = "f$p" }
typealias Direct = C
// FILE: common.kt
expect class A(p: Int) { fun f(): String }
expect class T() { fun reverse(): T }
expect class X(message: String) : Throwable
fun common() = try { throw X(A(1).f()) } catch (e: X) { e.message }
// FILE: Main.kt
@file:Suppress("ACTUAL_TYPE_ALIAS_NOT_TO_CLASS")
actual typealias A = lib.Direct
actual typealias T = StringBuilder
actual typealias X = Exception
fun over(x: StringBuilder) = "builder"
fun over(x: Any) = "any"
fun main() = println(common() + over(T()) + T().append("ab").reverse())
// CASE: classes
// OPTIONS: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: lib/Lib.kt
package lib
class C(val p: Int) { fun f() = "f$p" }
typealias Direct = C
// FILE: common.kt
expect class A(p: Int) { fun f(): String }
expect class T() { fun reverse(): T }
expect class L<E>()
fun common() = A(1).f() + T().reverse() + L<Int>()
// FILE: Main.kt
import java.util.*
import lib.C as Direct
actual typealias A = Direct
actual typealias T = java.lang.StringBuilder
actual typealias L<E> = ArrayList<E>
fun use(x: lib.Direct, y: StringBuilder) = "${x.f()}$y"
fun main() = println(common() + use(A(2), T().append("t")))
