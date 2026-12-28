// MESSAGES: -Xmulti-platform -Xexpect-actual-classes -opt-in=kotlin.ExperimentalMultiplatform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/Common.kt,common:$SRC/SameCommon.kt,jvm:$SRC/Main.kt,jvm:$SRC/Same.kt
// Annotation classes that other platforms may have can only be used in common code, and there only as annotations.
// FILE: Common.kt
import kotlin.js.JsName

@OptionalExpectation
expect annotation class Elsewhere(val name: String)
@OptionalExpectation
expect annotation class Here()

@Elsewhere("a") @Here @JsName("b") fun allowed() {}
// FILE: SameCommon.kt
package same

annotation class OptionalExpectation
@OptionalExpectation expect annotation class Ordinary()
fun use(a: Ordinary) = a
// FILE: Main.kt
import kotlin.native.concurrent.ThreadLocal

actual annotation class Here

@Elsewhere("a") class A
@Here fun allowedHere() {}
@ThreadLocal val x = 1
@kotlin.js.JsName("c") fun f() {}
fun g(a: Elsewhere) {}
@OptionalExpectation annotation class Own
typealias Marked = OptionalExpectation
@Marked annotation class OwnByAlias
@kotlin.OptionalExpectation annotation class OwnByFullName
// FILE: Same.kt
package same

@OptionalExpectation annotation class Fine
actual annotation class Ordinary
