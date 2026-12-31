// CASE: a name in the expected function type
// NAMES: -Xmulti-platform
expect fun h(k: (`n>`: Int) -> Unit)
actual fun h(k: (Int) -> Unit) {}
// CASE: unmatched expects alone are reported late
// NAMES: -Xmulti-platform -Xexpect-actual-classes
expect fun f(): Int
expect val x: Int
expect class A
// CASE: two files in one module
// NAMES: -Xmulti-platform
// FILE: A.kt
expect fun f(): Int
// FILE: Main.kt
actual fun f(): Int = 1
// CASE: only corresponding overloads conflict
// NAMES: -Xmulti-platform
expect fun f(x: String)
expect fun f(x: Int)
actual fun f(x: Int) {}
actual fun f(x: Double) {}
expect fun Int.g()
actual fun String.g() {}
expect fun <T> over(a: T): T
actual fun <U> over(a: U): U = a
expect val String.size: Int
actual val String.size: Int get() = length
expect fun result(): String
actual fun result(): Int = 1
// CASE: a class and a typealias in their own module
// NAMES: -Xmulti-platform -Xexpect-actual-classes
expect class C() { fun f(): Int }
actual class C actual constructor() { actual fun f() = 1 }
expect class Text
actual typealias Text = StringBuilder
private expect fun p(): Int
actual fun p() = 1
// CASE: both in common
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
expect fun f(): Int
actual fun f(): Int = 1
// FILE: Main.kt
fun g() = 1
// CASE: both on the platform
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
fun g() = 1
// FILE: Main.kt
expect fun f(): Int
actual fun f(): Int = 1
// CASE: the common file is its own module
// OPTIONS: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
expect fun f(): Int
fun g() = f()
// FILE: Main.kt
actual fun f(): Int = 1
fun main() = println(g())
// CASE: a name in a common signature
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/A.kt,jvm:$SRC/Main.kt
// FILE: A.kt
expect fun h(k: (`n>`: Int) -> Unit)
// FILE: Main.kt
actual fun h(k: (Int) -> Unit) {}
// CASE: the actual declaration cannot see a platform expect
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
actual fun f(): Int = 1
// FILE: Main.kt
expect fun f(): Int
// CASE: matching through an intermediate fragment
// OPTIONS: -Xmulti-platform -Xfragments=common,mid,jvm -Xfragment-refines=mid:common,jvm:mid -Xfragment-sources=common:$SRC/A.kt,mid:$SRC/B.kt,jvm:$SRC/Main.kt
// FILE: A.kt
expect fun f(): Int
// FILE: B.kt
actual fun f(): Int = 1
// FILE: Main.kt
fun main() = println(f())
// CASE: the call sees both declarations
// NAMES: -Xmulti-platform
expect fun f(): Int
actual fun f() = 1
fun g() = f()
// CASE: distinct bounds distinguish overloads
// NAMES: -Xmulti-platform
expect fun <T : Number> a(i: T)
actual fun <U : CharSequence> a(i: U) {}
// CASE: suppression does not make the declarations compatible
// NAMES: -Xmulti-platform
// ONLY JETBRAINS: Main.kt:2:1: EXPECT_ACTUAL_IR_INCOMPATIBILITY
// ONLY OURS: Main.kt:3:12: EXPECT_ACTUAL_INCOMPATIBLE_RETURN_TYPE
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
expect fun f(): Int
actual fun f(): String = ""
// CASE: three conflicting overloads are not a pair
// NAMES: -Xmulti-platform
expect fun f(): Int
actual fun f(): Int = 1
actual fun f(): Int = 2
// CASE: a hidden function is not a conflicting overload
// NAMES: -Xmulti-platform
expect fun f(): Int
@Deprecated("old", level = DeprecationLevel.HIDDEN) actual fun f(): Int = 1
// CASE: both signatures have an unresolved type
// NAMES: -Xmulti-platform
expect fun f(x: Missing)
actual fun f(x: Missing) {}
// CASE: an ordinary function conflicts too
// NAMES: -Xmulti-platform
expect fun f()
fun f() {}
// CASE: a compatible pair with both errors suppressed
// OPTIONS: -Xmulti-platform
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
expect fun f(): Int
actual fun f(): Int = 1
fun main() = println("ok")
// CASE: suppressing the pair leaves an independent error
// NAMES: -Xmulti-platform
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
expect fun f(): Int
actual fun f(): Int = 1
val bad: String = 2
// CASE: an unmatched expect on the platform
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
fun other() = 1
// FILE: Main.kt
expect fun f(): Int
// CASE: suppressing the reverse actual still leaves the expect unmatched
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
actual fun f(): Int = 1
// FILE: Main.kt
expect fun f(): Int
// CASE: a hidden implementation cannot be called through an expect
// OPTIONS: -Xmulti-platform
// UNSUPPORTED: unresolved reference
// FILE: A.kt
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
expect fun f(): Int
// FILE: Main.kt
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual fun f(): Int = 1
fun main() = println(f())
// CASE: a hidden implementation without a call
// OPTIONS: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect fun f(): Int
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual fun f(): Int = 1
fun main() = println("ok")
// CASE: a hidden actual property
// OPTIONS: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect val x: Int
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual val x: Int = 1
fun main() = println("ok")
// CASE: a hidden actual property without suppression
// NAMES: -Xmulti-platform
expect val x: Int
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual val x: Int = 1
// CASE: a private expect in another file
// OPTIONS: -Xmulti-platform
// FILE: A.kt
@file:Suppress("EXPECTED_PRIVATE_DECLARATION", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
private expect fun f(): Int
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
actual fun f(): Int = 1
fun main() = println("ok")
// CASE: three properties
// NAMES: -Xmulti-platform
expect val x: Int
actual val x: Int = 1
actual val x: Int = 2
// CASE: three classes
// NAMES: -Xmulti-platform -Xexpect-actual-classes
expect class X
actual class X
actual class X
// CASE: property receivers with distinct bounds
// NAMES: -Xmulti-platform
expect val <T : Number> T.x: Int
actual val <T : CharSequence> T.x: Int get() = 1
// CASE: an expect main is not a second entry point
// NAMES: -Xmulti-platform
// FILE: A.kt
expect fun main()
// FILE: Main.kt
actual fun main() {}
// CASE: two ordinary entry points
// OPTIONS: -Xmulti-platform
// FILE: A.kt
fun main() = println("other")
// FILE: Main.kt
fun main() = println("ok")
// CASE: a reference cannot target a discarded expect
// OPTIONS: -Xmulti-platform
// UNSUPPORTED: no JVM implementation
// FILE: A.kt
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
expect fun f(): Int
// FILE: Main.kt
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual fun f(): Int = 1
fun main() = println((::f)())
// CASE: calling an expect beside a private implementation
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
expect fun f(): Int
fun main() = println(f())
// FILE: Main.kt
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
private actual fun f(): Int = 1
// CASE: a visible expect does not hide an independent type error
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
expect fun f(): Int
// FILE: Main.kt
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual fun f(): Int = 1
fun main() = println("ok")
val bad: String = 2
// CASE: calling a hidden function alone
// NAMES: -Xmulti-platform
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual fun f(): Int = 1
fun main() = println(f())
// CASE: two expects for a property and a class
// NAMES: -Xmulti-platform -Xexpect-actual-classes
expect val x: Int
expect val x: Int
actual val x: Int = 2
expect class A
expect class A
actual class A
// CASE: a third declaration without an actual modifier
// NAMES: -Xmulti-platform -Xexpect-actual-classes
expect val x: Int
actual val x: Int = 1
val x: Int = 2
expect class X
actual class X
class X
// CASE: hidden classes and properties differ
// NAMES: -Xmulti-platform -Xexpect-actual-classes
expect class X
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual class X
// CASE: the private property conflicts in its own file
// NAMES: -Xmulti-platform
// FILE: A.kt
private expect val x: Int
// FILE: Main.kt
actual val x: Int = 1
// CASE: suppressing just the missing expect leaves both conflicts
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect fun f(): Int
actual fun f(): String = ""
// CASE: a private implementation without a call
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
expect fun f(): Int
// FILE: Main.kt
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
private actual fun f(): Int = 1
fun main() = println("ok")
// CASE: when cannot invoke an expect contains without a JVM target
// OPTIONS: -Xmulti-platform
// UNSUPPORTED: no JVM implementation
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect operator fun C.contains(i: Int): Boolean
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
class C
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual operator fun C.contains(i: Int): Boolean = true
fun main() = println(when (1) { in C() -> 1; else -> 0 })
// CASE: an explicit in test cannot invoke the discarded expect
// OPTIONS: -Xmulti-platform
// UNSUPPORTED: no JVM implementation
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect operator fun C.contains(i: Int): Boolean
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
class C
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual operator fun C.contains(i: Int): Boolean = true
fun main() = println(1 in C())
// CASE: a hidden contains without a use
// OPTIONS: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect operator fun C.contains(i: Int): Boolean
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
class C
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual operator fun C.contains(i: Int): Boolean = true
fun main() = println(1)
// CASE: an expect class conflicts on both sides even if private
// NAMES: -Xmulti-platform -Xexpect-actual-classes
// FILE: A.kt
private expect class X
// FILE: Main.kt
actual class X
// CASE: suppressing the private class leaves the public conflict
// NAMES: -Xmulti-platform -Xexpect-actual-classes
// FILE: A.kt
@file:Suppress("EXPECTED_PRIVATE_DECLARATION", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
private expect class X
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
actual class X
// CASE: equivalent receiver bounds
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect val <T : Number> T.x: Int
actual val <T : kotlin.Number> T.x: Int get() = 1
// CASE: equivalent receiver bounds with an alias
// NAMES: -Xmulti-platform
typealias Numeric = Number
expect val <T : Number> T.x: Int
actual val <T : Numeric> T.x: Int get() = 1
// CASE: a third private property cannot hide the public conflict
// NAMES: -Xmulti-platform
// FILE: A.kt
expect val x: Int
// FILE: B.kt
actual val x: Int = 1
// FILE: Main.kt
private val x: Int = 2
// CASE: conflicts precede an inferred type mismatch
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect fun f(): Int
actual fun f() = "str"
// CASE: conflicts precede type parameter compatibility
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect fun <T> f(v:T): T
actual fun <U> f(v:U): U = v
// CASE: a common overload with a differently qualified bound
// OPTIONS: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
class A { interface Bound }
class B { interface Bound }
expect val <T : A.Bound> T.x: Int
val <T : B.Bound> T.x: Int get() = 1
// FILE: Main.kt
actual val <T : A.Bound> T.x: Int get() = 2
fun main() = println("ok")
// CASE: a common overload with the opposite projection
// OPTIONS: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
interface Box<T>
expect val <T : Box<out Number>> T.x: Int
val <T : Box<in Number>> T.x: Int get() = 1
// FILE: Main.kt
actual val <T : Box<out Number>> T.x: Int get() = 2
fun main() = println("ok")
// CASE: qualified bounds across explicit fragments
// OPTIONS: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/A.kt,jvm:$SRC/Main.kt
// FILE: A.kt
class A { interface Bound }
class B { interface Bound }
expect val <T : A.Bound> T.x: Int
val <T : B.Bound> T.x: Int get() = 1
// FILE: Main.kt
actual val <T : A.Bound> T.x: Int get() = 2
fun main() = println("ok")
// CASE: projected bounds across explicit fragments
// OPTIONS: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/A.kt,jvm:$SRC/Main.kt
// FILE: A.kt
interface Box<T>
expect val <T : Box<out Number>> T.x: Int
val <T : Box<in Number>> T.x: Int get() = 1
// FILE: Main.kt
actual val <T : Box<out Number>> T.x: Int get() = 2
fun main() = println("ok")
// CASE: distinct nested bounds in one module
// NAMES: -Xmulti-platform
class A { interface Bound }
class B { interface Bound }
expect val <T : A.Bound> T.x: Int
actual val <T : B.Bound> T.x: Int get() = 1
// CASE: opposite projections in one module
// NAMES: -Xmulti-platform
interface Box<T>
expect val <T : Box<out Number>> T.x: Int
actual val <T : Box<in Number>> T.x: Int get() = 1
// CASE: the same nested bound and projection in one module
// NAMES: -Xmulti-platform
class A { interface Bound }
interface Box<T>
expect val <T : Box<out A.Bound>> T.x: Int
actual val <U : Box<out A.Bound>> U.x: Int get() = 2
// CASE: select a getter by the qualified receiver bound
// OPTIONS: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
class A { interface Bound }
class B { interface Bound }
expect val <T : A.Bound> T.x: Int
val <T : B.Bound> T.x: Int get() = 1
// FILE: Main.kt
actual val <T : A.Bound> T.x: Int get() = 2
class First : A.Bound
class Second : B.Bound
fun main() {
    println(First().x)
    println(Second().x)
}
// CASE: select a getter by the projection in its receiver bound
// OPTIONS: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/A.kt,jvm:$SRC/Main.kt
// FILE: A.kt
interface Box<T>
expect val <T : Box<out Number>> T.x: Int
val <T : Box<in Number>> T.x: Int get() = 1
// FILE: Main.kt
actual val <T : Box<out Number>> T.x: Int get() = 2
class First : Box<Int>
class Second : Box<Any>
fun main() {
    println(First().x)
    println(Second().x)
}
