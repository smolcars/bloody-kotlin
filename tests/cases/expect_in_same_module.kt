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
// CASE: an implicit nullable bound with the missing expect suppressed
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect val <T> T.x: Int
actual val <T : Any?> T.x: Int get() = 1
// CASE: an implicit nullable bound
// NAMES: -Xmulti-platform
expect val <T> T.x: Int
actual val <T : Any?> T.x: Int get() = 1
// CASE: nullable and unconstrained receivers
// NAMES: -Xmulti-platform
expect val <T> T.x: Int
actual val <T> T?.x: Int get() = 1
// CASE: an implicit nullable bound on ordinary properties
// NAMES: -Xmulti-platform
val <T> T.x: Int get() = 0
val <T : Any?> T.x: Int get() = 1
// CASE: a property pair beside a classifier
// NAMES: -Xmulti-platform
expect val x: Int
actual val x: Int = 1
class x
// CASE: both kinds of pair beside another declaration
// NAMES: -Xmulti-platform -Xexpect-actual-classes
expect val x: Int
actual val x: Int = 1
class x
expect class C
actual class C
val C: Int = 1
// CASE: an ordinary extension beside an expect
// NAMES: -Xmulti-platform
expect val Int.y: Int
val Int.y: Int get() = 1
// CASE: ordinary counterparts without the actual modifier
// NAMES: -Xmulti-platform -Xexpect-actual-classes
expect val x: Int
val x: Int = 1
expect class C
class C
expect val Int.y: Int
val Int.y: Int get() = 1
// CASE: property overloads compared by their receiver bounds
// NAMES: -Xmulti-platform
class A { interface Bound }
class B { interface Bound }
interface Box<T>
expect val <T : A.Bound> T.x: Int
actual val <T : B.Bound> T.x: Int get() = 1
expect val <T : Box<out Number>> T.y: Int
actual val <T : Box<in Number>> T.y: Int get() = 1
expect val <T : Box<out A.Bound>> T.z: Int
actual val <U : Box<out A.Bound>> U.z: Int get() = 1
expect val <T : Number> T.n: Int
actual val <T : kotlin.Number> T.n: Int get() = 1
expect val <T> T.p: Int
actual val <T> T?.p: Int get() = 1
expect val <T> T.r: Int
actual val <T : Any?> T.r: Int get() = 1
expect val <T> T.s: Int
actual val <T> T.s: Int get() = 1
// CASE: reading an ambiguous extension with the missing expect suppressed
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect val <T> T.x: Int
actual val <T : Any?> T.x: Int get() = 1
fun main() = println(1.x)
// CASE: an ordinary typealias beside an expect class
// NAMES: -Xmulti-platform -Xexpect-actual-classes
expect class C
typealias C = String
// CASE: an ordinary class and property before their expects
// NAMES: -Xmulti-platform -Xexpect-actual-classes
val x: Int = 1
expect val x: Int
class C
expect class C
// CASE: a classifier and a property in a pair
// NAMES: -Xmulti-platform -Xexpect-actual-classes
expect val x: Int
class x
expect class C
val C: Int = 1
// CASE: suppressing a mixed property and classifier conflict
// OPTIONS: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
expect val x: Int
actual val x: Int = 1
class x
fun main() = println("ok")
// CASE: a property beside a classifier without an expect
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
val x: Int = 1
class x
fun main() = println("ok")
// CASE: a read still sees both suppressed extensions
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
expect val Int.foo: Int
actual val Int.foo: Int get() = 123
fun main() = println(1.foo)
// CASE: two unused suppressed extensions
// OPTIONS: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
expect val Int.foo: Int
actual val Int.foo: Int get() = 123
fun main() = println("ok")
// CASE: an unused hidden extension getter
// OPTIONS: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect val Int.foo: Int
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual val Int.foo: Int get() = 123
fun main() = println("ok")
// CASE: a hidden extension getter has no emitted target for a read
// OPTIONS: -Xmulti-platform
// UNSUPPORTED: no JVM implementation
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect val Int.foo: Int
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual val Int.foo: Int get() = 123
fun main() = println(1.foo)
// CASE: a hidden extension getter has no emitted target for a reference
// OPTIONS: -Xmulti-platform
// UNSUPPORTED: no JVM implementation
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect val Int.foo: Int
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
@Deprecated("old", level = DeprecationLevel.HIDDEN)
actual val Int.foo: Int get() = 123
fun main() = println((Int::foo).get(1))
// CASE: a private extension cannot implement a public expect
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
expect val Int.foo: Int
fun main() = println(1.foo)
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
private actual val Int.foo: Int get() = 123
// CASE: a read still sees equivalent bounds with both conflicts suppressed
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
expect val <T> T.x: Int
actual val <T : Any?> T.x: Int get() = 1
fun main() = println(1.x)
// CASE: a read of ordinary extensions with equivalent bounds
// NAMES: -Xmulti-platform
val <T> T.x: Int get() = 2
val <T : Any?> T.x: Int get() = 1
fun main() = println(1.x)
// CASE: a read of two extensions in one module
// NAMES: -Xmulti-platform
expect val Int.foo: Int
actual val Int.foo: Int get() = 2
fun main() = println(1.foo)
// CASE: an extension pair does not conflict with a classifier
// NAMES: -Xmulti-platform
expect val Int.foo: Int
actual val Int.foo: Int get() = 2
class foo
// CASE: distinct property receivers in one module
// NAMES: -Xmulti-platform
expect val Int.foo: Int
actual val String.foo: Int get() = 2
// CASE: a typealias before an ordinary expect class
// NAMES: -Xmulti-platform -Xexpect-actual-classes
typealias C = String
expect class C
// CASE: a bad initializer without the suppressed mixed group
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
val bad: String = 3
// CASE: a read of a suppressed property pair beside a classifier
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
expect val x: Int
actual val x: Int = 1
class x
fun main() = println(x)
// CASE: a bad initializer and a read beside a classifier
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
expect val x: Int
actual val x: Int = 1
class x
val bad: String = 3
fun main() = println(x)
// CASE: a suppressed mixed group across files with a read
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
expect val x: Int
class x
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
actual val x: Int = 1
fun main() = println(x)
// CASE: a read beside an ordinary property and an expect
// NAMES: -Xmulti-platform
expect val x: Int
val x: Int = 1
fun main() = println(x)
// CASE: a read beside an ordinary property and a classifier
// NAMES: -Xmulti-platform
val x: Int = 1
class x
fun main() = println(x)
// CASE: a second classifier beside a suppressed property pair
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
expect val x: Int
actual val x: Int = 1
class x
class x
fun main() = println(x)
// CASE: inferring the result of a read of a suppressed property pair
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
expect val x: Int
actual val x: Int = 1
class x
val inferred = x
// CASE: reading a property with only the two module errors suppressed
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
expect val x: Int
actual val x: Int = 1
fun main() = println(x)
// CASE: an assignment after the actual file beside a classifier
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
expect var x: Int
fun main() { x = 42 }
class x
// CASE: an assignment after the actual file with suppressed conflicts
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
expect var x: Int
fun main() { x = 42 }
// CASE: a qualified read after the actual file
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual val x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect val x: Int
fun main() = println(p.x)
class x
// CASE: a qualified read beside a classifier
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect val x: Int
actual val x: Int = 1
class x
fun main() = println(p.x)
// CASE: an assignment beside a classifier
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
expect var x: Int
actual var x: Int = 1
fun main() { x = 42 }
class x
// CASE: an assignment with suppressed conflicts
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
expect var x: Int
actual var x: Int = 1
fun main() { x = 42 }
// CASE: an assignment to a property pair
// NAMES: -Xmulti-platform
expect var x: Int
actual var x: Int = 1
fun main() { x = 42 }
// CASE: a hidden actual property still conflicts with a classifier
// NAMES: -Xmulti-platform
expect val x: Int
@Deprecated("old", level=DeprecationLevel.HIDDEN)
actual val x = 1
class x
// CASE: a hidden expect property beside a classifier
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
@Deprecated("old", level=DeprecationLevel.HIDDEN)
expect val x: Int
actual val x: Int = 1
class x
// CASE: a hidden property beside a class pair
// NAMES: -Xmulti-platform -Xexpect-actual-classes
expect class C
actual class C
@Deprecated("old", level=DeprecationLevel.HIDDEN)
val C = 1
// CASE: a hidden property beside a suppressed class pair
// NAMES: -Xmulti-platform -Xexpect-actual-classes
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "REDECLARATION")
expect class C
actual class C
@Deprecated("old", level=DeprecationLevel.HIDDEN)
val C = 1
// CASE: a hidden actual property with only the missing expect suppressed
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect val x: Int
@Deprecated("old", level=DeprecationLevel.HIDDEN)
actual val x = 1
class x
// CASE: a hidden property with both module diagnostics suppressed
// NAMES: -Xmulti-platform -Xexpect-actual-classes
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
expect class C
actual class C
@Deprecated("old", level=DeprecationLevel.HIDDEN)
val C = 1
// CASE: hidden ordinary and expect properties with classifiers
// NAMES: -Xmulti-platform -Xexpect-actual-classes
expect val x: Int
@Deprecated("old", level=DeprecationLevel.HIDDEN)
val x = 1
fun use() = x
expect class C
@Deprecated("old", level=DeprecationLevel.HIDDEN)
val C = 2
@Deprecated("old", level=DeprecationLevel.HIDDEN)
expect val y: Int
class y
// CASE: uses of ambiguous properties and extensions
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
expect var x: Int
actual var x: Int = 1
fun assign() { x = 42 }
fun ref() = ::x
fun update() { x++ }
fun read() = x
expect var Int.y: Int
actual var Int.y: Int get() = 2
    set(value) {}
fun assignExt() { 1.y = 42 }
fun refExt() = Int::y
fun updateExt() { 1.y++ }
fun readExt() = 1.y
// CASE: private declarations and classifiers across files
// NAMES: -Xmulti-platform -Xexpect-actual-classes
// FILE: A.kt
expect val x: Int
expect class C
expect val w: Int
actual val w: Int = 1
expect class D
actual class D
// FILE: B.kt
private class x
private val C: Int = 1
private class w
private val D: Int = 1
// CASE: generic properties beside ordinary counterparts
// NAMES: -Xmulti-platform
expect val <T> T.x: Int
actual val <T : Any?> T.x: Int get() = 1
expect val <T> T?.z: Int
actual val <T> T.z: Int get() = 2
expect val y: Int
actual val y: Int = 1
class y
expect val Int.w: Int
val Int.w: Int get() = 1
// CASE: paired and unmatched functions with an invalid parameter name
// NAMES: -Xmulti-platform
expect fun f(): Int
actual fun f(): Int = 42
expect fun missing(): Int
actual fun extra(): Int = 0
expect fun h(k: (`n>`: Int) -> Unit)
actual fun h(k: (Int) -> Unit) {}
// CASE: a common assignment and a platform extension getter
// OPTIONS: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
expect var x: Int
fun write() { x = 42 }
expect val Int.foo: Int
fun read() = 1.foo
// FILE: Main.kt
actual var x: Int = 0
actual val Int.foo: Int get() = x
fun main() { write(); println(read()) }
// CASE: a common assignment and an extension getter in explicit fragments
// OPTIONS: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/A.kt,jvm:$SRC/Main.kt
// FILE: A.kt
expect var x: Int
fun write() { x = 42 }
expect val Int.foo: Int
fun read() = 1.foo
// FILE: Main.kt
actual var x: Int = 0
actual val Int.foo: Int get() = x
fun main() { write(); println(read()) }
// CASE: a qualified write
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { p.x = 9 }
// CASE: a compound assignment
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { x += 1 }
// CASE: a qualified compound assignment
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { p.x += 2 }
// CASE: a prefix increment
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { ++x }
// CASE: a qualified postfix increment
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { p.x++ }
// CASE: calling get on a property reference
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { println(::x.get()) }
// CASE: an unqualified read after the actual file
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { println(x) }
// CASE: an assignment with the wrong type
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { x = "bad" }
// CASE: a local shadows the property pair
// OPTIONS: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { var x = 1; x = 42; println(x) }
// CASE: an unused mutable pair
// OPTIONS: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { println("ok") }
// CASE: an assignment to an ambiguous val
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual val x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect val x: Int
class x
fun main() { x = 1 }
// CASE: ordinary ambiguous reads and writes
// NAMES: -Xmulti-platform
package p
var x = 0
var x = 1
fun main() { x = 0; p.x = 42; x++; println(p.x) }
// CASE: a written pair without suppression
// NAMES: -Xmulti-platform
package p
actual var x = 1
expect var x: Int
fun main() { p.x = 0; x += 1; ++x; x++ }
// CASE: a callable reference beside a classifier
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { val r = ::x }
// CASE: a parenthesized property reference beside a classifier
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { println((::x).get()) }
// CASE: an unknown call on an ambiguous reference
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { println(::x.foo()) }
// CASE: an ill typed qualified assignment
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { p.x = "bad" }
// CASE: a qualified prefix increment
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { ++p.x }
// CASE: a qualified compound subtraction
// NAMES: -Xmulti-platform
// FILE: A.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
actual var x: Int = 1
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
package p
expect var x: Int
class x
fun main() { p.x -= 1 }
// CASE: a reference to ordinary ambiguous properties
// NAMES: -Xmulti-platform
package p
var x = 1
var x = 2
fun main(){ println(::x.get()) }
// CASE: a reference to a missing property
// NAMES: -Xmulti-platform
package p
fun main() { println(::z.get()) }
// CASE: a qualified compound assignment to ordinary properties
// NAMES: -Xmulti-platform
package p
var x = 1
var x = 2
fun main() { p.x += 1 }
