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
expect fun result(): String
actual fun result(): Int = 1
// CASE: a private expected function
// NAMES: -Xmulti-platform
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
// CASE: a private expect in another file
// OPTIONS: -Xmulti-platform
// FILE: A.kt
@file:Suppress("EXPECTED_PRIVATE_DECLARATION", "EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE")
private expect fun f(): Int
// FILE: Main.kt
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
actual fun f(): Int = 1
fun main() = println("ok")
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
// CASE: an implicit nullable bound on ordinary properties
// NAMES: -Xmulti-platform
val <T> T.x: Int get() = 0
val <T : Any?> T.x: Int get() = 1
// CASE: a property beside a classifier without an expect
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
val x: Int = 1
class x
fun main() = println("ok")
// CASE: a read of ordinary extensions with equivalent bounds
// NAMES: -Xmulti-platform
val <T> T.x: Int get() = 2
val <T : Any?> T.x: Int get() = 1
fun main() = println(1.x)
// CASE: a bad initializer without the suppressed mixed group
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT", "REDECLARATION")
val bad: String = 3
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
// CASE: a single common fragment needs no implementation
// OPTIONS: -Xmulti-platform -Xfragments=common -Xfragment-sources=common:$SRC/Main.kt -Xexpect-actual-classes
expect class Base
expect fun name(): String
fun main() = println("ok")
// CASE: different contexts in different fragments do not shadow
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/A.kt,jvm:$SRC/Main.kt
// FILE: A.kt
class A
expect fun f()
// FILE: Main.kt
context(a: A)
actual fun f() {}
// CASE: only the expect has a default in the same module
// NAMES: -Xmulti-platform
expect fun f(x: Int = 1): Int
actual fun f(x: Int) = x
fun g(): String = f()
// CASE: the default after suppressing the declaration errors
// NAMES: -Xmulti-platform
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
expect fun f(x: Int = 1): Int
actual fun f(x: Int) = x
fun g(): String = f()
// CASE: no conflict on the call with an omitted argument
// NAMES: -Xmulti-platform
expect fun f(x: Int = 1): Int
actual fun f(x: Int) = x
fun main() = println(f())
// CASE: a default cannot supply a missing JVM target
// OPTIONS: -Xmulti-platform
// UNSUPPORTED: no JVM implementation
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
expect fun f(x: Int = 1): Int
actual fun f(x: Int) = x
fun main() = println(f())
// CASE: a suppressed default without a call
// OPTIONS: -Xmulti-platform
@file:Suppress("EXPECT_AND_ACTUAL_IN_THE_SAME_MODULE", "ACTUAL_WITHOUT_EXPECT")
expect fun f(x: Int = 1): Int
actual fun f(x: Int) = x
fun main() = println("ok")
// CASE: a default on a common function
// OPTIONS: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
expect fun f(x: Int = 1): Int
// FILE: Main.kt
actual fun f(x: Int) = x
fun main() = println(f())
// CASE: a default across fragments
// OPTIONS: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/A.kt,jvm:$SRC/Main.kt
// FILE: A.kt
expect fun f(x: Int = 1): Int
// FILE: Main.kt
actual fun f(x: Int) = x
fun main() = println(f())
// CASE: two expects beside an actual in common
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
expect fun f()
expect fun f()
actual fun f() {}
// FILE: Main.kt
fun main() = println("ok")
// CASE: three declarations in a common fragment
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/A.kt,jvm:$SRC/Main.kt
// FILE: A.kt
expect fun f()
expect fun f()
actual fun f() {}
// FILE: Main.kt
fun main() = println("ok")
// CASE: two actuals beside an expect in common
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
expect fun f()
actual fun f() {}
actual fun f() {}
// FILE: Main.kt
fun main() = println("ok")
// CASE: a default supplied through an intermediate fragment
// OPTIONS: -Xmulti-platform -Xfragments=common,mid,jvm -Xfragment-refines=mid:common,jvm:mid -Xfragment-sources=common:$SRC/A.kt,mid:$SRC/B.kt,jvm:$SRC/Main.kt
// FILE: A.kt
expect fun f(x:Int = 1): Int
fun g() = f()
// FILE: B.kt
actual fun f(x:Int) = x
// FILE: Main.kt
fun main() = println(g())
// CASE: duplicate common expects for a platform actual
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
expect fun f()
expect fun f()
// FILE: Main.kt
actual fun f() {}
// CASE: duplicate expects in an explicit common fragment
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/A.kt,jvm:$SRC/Main.kt
// FILE: A.kt
expect fun f()
expect fun f()
// FILE: Main.kt
actual fun f() {}
// CASE: ambiguous expects even without a reported conflict
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
@file:Suppress("CONFLICTING_OVERLOADS")
expect fun f()
expect fun f()
// FILE: Main.kt
actual fun f() {}
// CASE: duplicate expects for a platform actual beside a main
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
expect fun f()
expect fun f()
// FILE: Main.kt
actual fun f() {}
fun main() = println("ok")
// CASE: duplicate common declarations with a different result
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
expect fun f(): String
expect fun f(): Int
// FILE: Main.kt
actual fun f(): Int = 1
// CASE: a duplicate beside a distinct overload
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
expect fun f(a: Int)
expect fun f(a: Int)
expect fun f(a: String)
// FILE: Main.kt
actual fun f(a: String) {}
public actual fun f(a: Int) {}
// CASE: duplicate expects in two common files
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt,$SRC/B.kt
// FILE: A.kt
expect fun f()
// FILE: B.kt
expect fun f()
// FILE: Main.kt
actual fun f() {}
// CASE: distinct common overloads both implemented
// OPTIONS: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
expect fun f(x: Int): Int
expect fun f(x: String): Int
// FILE: Main.kt
actual fun f(x: Int) = x
actual fun f(x: String) = x.length
fun main() = println(f(1) + f("ab"))
// CASE: two expects and an actual in one module with the missing expect suppressed
// NAMES: -Xmulti-platform
@file:Suppress("ACTUAL_WITHOUT_EXPECT")
expect fun f()
expect fun f()
actual fun f() {}
// CASE: two common expects and a non-matching actual
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
expect fun f()
expect fun f()
// FILE: Main.kt
actual fun f(x: Int) {}
// CASE: two generic expects for one platform actual
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
expect fun <T> f(x: T): Int
expect fun <U> f(x: U): Int
// FILE: Main.kt
actual fun <V> f(x: V): Int = 1
// CASE: a type error independent of matching the qualified overloads
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/A.kt
// FILE: A.kt
class A { class X }
class B { class X }
expect fun f(x: A.X): Int
expect fun f(x: B.X): Int
// FILE: Main.kt
actual fun f(x: A.X) = 1
actual fun f(x: B.X) = 2
val bad: String = 1
