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
