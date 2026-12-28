// MESSAGES: -Xmulti-platform -Xexpect-actual-classes -opt-in=kotlin.ExperimentalMultiplatform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/Common.kt,jvm:$SRC/Main.kt,jvm:$SRC/Same.kt
// Annotation classes that other platforms may have can only be used in common code, and there only as annotations.
// FILE: Common.kt
import kotlin.js.JsName

@OptionalExpectation
expect annotation class Elsewhere(val name: String)
@OptionalExpectation
expect annotation class Here()
@OptionalExpectation
expect annotation class Around(val name: String) {
    @OptionalExpectation
    annotation class Within(val flag: Boolean)
}

@Elsewhere("a") @Here @JsName("b") fun allowed() {}
@Around("a") @Around.Within(true) fun allowedWithin() {}
fun asType(a: Around.Within) {}
// FILE: Main.kt
import kotlin.native.concurrent.ThreadLocal

actual annotation class Here

@Elsewhere("a") class A
@Here fun allowedHere() {}
@ThreadLocal val x = 1
@kotlin.js.JsName("c") fun f() {}
fun g(a: Elsewhere) {}
@Around.Within(true) fun within() {}
@OptionalExpectation annotation class Own
typealias Marked = OptionalExpectation
@Marked annotation class OwnByAlias
@kotlin.OptionalExpectation annotation class OwnByFullName
// FILE: Same.kt
package same

annotation class OptionalExpectation
@OptionalExpectation annotation class Fine
