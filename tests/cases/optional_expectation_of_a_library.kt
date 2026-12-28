// CASE: used
// LIBRARY OPTIONS: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/lib/expected.kt,jvm:$SRC/lib/library.kt -opt-in=kotlin.ExperimentalMultiplatform -module-name library
// OPTIONS: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: lib/expected.kt
package a

@OptionalExpectation
expect annotation class A(val x: Int)

@OptionalExpectation
expect annotation class B(val s: String) {
    @OptionalExpectation
    annotation class C(val a: Boolean)
}
// FILE: lib/library.kt
package a

actual annotation class A(actual val x: Int)
// FILE: common.kt
package usage

import a.B

@B("OK")
@B.C(true)
fun ok() = "OK"
// FILE: Main.kt
package usage

import a.A

@A(42)
fun box(): String = ok()
fun main() {
    println(box())
    // An expectation that nothing fulfils has no class.
    println(runCatching { Class.forName("a.B") }.isFailure)
}
// CASE: unknown
// LIBRARY OPTIONS: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/lib/expected.kt,jvm:$SRC/lib/library.kt -opt-in=kotlin.ExperimentalMultiplatform -module-name library
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY OURS: common.kt:5:1: UNRESOLVED_REFERENCE
// ONLY JETBRAINS: common.kt:5:2: UNRESOLVED_REFERENCE
// FILE: lib/expected.kt
package a

@OptionalExpectation
expect annotation class A(val x: Int)

@OptionalExpectation
expect annotation class B(val s: String) {
    @OptionalExpectation
    annotation class C(val a: Boolean)
}
// FILE: lib/library.kt
package a

actual annotation class A(actual val x: Int)
// FILE: common.kt
package usage

import a.B

@Unknown("OK")
fun ok() = "OK"
// FILE: Main.kt
package usage

import a.A

@A(42)
fun box(): String = ok()
