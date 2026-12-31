// In Kotlin, an `expect` declaration can't be private, nor can a member of an `expect` class, but constructors and setters can.
// CASE: at the top level
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
annotation class Tag
private expect fun f(): Int
expect private val v: Int
private expect var Int.w: Int
private expect class C
private expect interface I
private expect object O
private expect enum class E { A }
private expect annotation class A()
@Tag
private
expect suspend fun <T> g(x: T): T
context(s: String) private expect fun h(): Int
expect fun visible(): Int
// FILE: Main.kt
private actual fun f(): Int = 1
private actual val v: Int = 1
private actual var Int.w: Int
    get() = this
    set(x) {}
private actual class C
private actual interface I
private actual object O
private actual enum class E { A }
private actual annotation class A actual constructor()
@Tag private actual suspend fun <T> g(x: T): T = x
context(s: String) private actual fun h(): Int = 1
actual fun visible(): Int = 1
// CASE: property of an interface
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY OURS: Main.kt:2:18: NO_ACTUAL_CLASS_MEMBER_FOR_EXPECTED_CLASS
// FILE: common.kt
expect interface I { private val x: Int }
// FILE: Main.kt
actual interface I
// CASE: members
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class C() {
    fun a(): Int; private fun b(): Int; val c: Int; private val d: Int
    private fun Int.e(): Int
    private class N {
        private var x: Int
        fun y()
    }
    class M { private interface P }
    companion object { private fun z(): Int }
}
expect open class D {
    private companion object
    protected fun p()
    internal fun q()
}
expect object O { private object P }
expect enum class E { A; private fun f(): Int }
// FILE: Main.kt
actual class C actual constructor() {
    actual fun a(): Int = 1
    private actual fun b(): Int = 1
    actual val c: Int = 1
    private actual val d: Int = 1
    private actual fun Int.e(): Int = 1
    private actual class N {
        private actual var x: Int = 1
        actual fun y() {}
    }
    actual class M { private actual interface P }
    actual companion object { private actual fun z(): Int = 1 }
}
actual open class D {
    private actual companion object
    protected actual fun p() {}
    internal actual fun q() {}
}
actual object O { private actual object P }
actual enum class E { A; private actual fun f(): Int = 1 }
// CASE: members marked as expect
// ONLY OURS: common.kt:4:30: NON_ABSTRACT_FUNCTION_WITH_NO_BODY
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect class C { private expect class N { private expect fun f(): Int } }
class D {
    private expect class N
    expect class M { private fun f(): Int }
    private fun own() = 1
}
// FILE: Main.kt
actual class C { private actual class N { private actual fun f(): Int = 1 } }
// CASE: members of enum entries
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place, and files by name
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY JETBRAINS: common.kt:2:5: EXPECTED_ENUM_ENTRY_WITH_BODY
// ONLY JETBRAINS: common.kt:3:47: EXPECTED_ENUM_ENTRY_WITH_BODY
// FILE: common.kt
expect enum class E {
    A { private fun f(): Int; private inner class N { private val x: Int } },
    @Suppress("EXPECTED_PRIVATE_DECLARATION") B { private fun f(): Int }
}
// FILE: Main.kt
actual enum class E { A, B }
// CASE: members in a companion block
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
// FILE: common.kt
expect class C { companion { private fun f(): Int; fun g(): Int } }
private expect companion fun C.h(): Int
// FILE: Main.kt
actual class C { companion { private actual fun f(): Int = 1; actual fun g(): Int = 1 } }
private actual companion fun C.h(): Int = 1
// CASE: beside other visibilities
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY JETBRAINS: common.kt:1:1: INCOMPATIBLE_MODIFIERS
// ONLY JETBRAINS: common.kt:1:9: INCOMPATIBLE_MODIFIERS
// ONLY JETBRAINS: common.kt:2:1: INCOMPATIBLE_MODIFIERS
// ONLY JETBRAINS: common.kt:2:17: INCOMPATIBLE_MODIFIERS
// FILE: common.kt
private public expect fun f(): Int
internal expect private val v: Int
// FILE: Main.kt
private actual fun f(): Int = 1
private actual val v: Int = 1
// CASE: beside other errors
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
private expect fun f(): Int
expect class C() { private fun g(): Int }
val x: Int = ""
fun common() = C().onlyPlatform()
// FILE: Main.kt
private actual fun f(): Int = 1
actual class C actual constructor() { private actual fun g(): Int = 1; fun onlyPlatform() = 1 }
val y: Int = ""
// CASE: without an actual declaration
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
private expect fun f(): Int
expect class C { private fun g(): Int }
// FILE: Main.kt
fun main() {}
// CASE: in the fragment between
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,mid,jvm -Xfragment-refines=mid:common,jvm:mid -Xfragment-sources=common:$SRC/common.kt,mid:$SRC/mid.kt,jvm:$SRC/Main.kt
// FILE: common.kt
private expect fun f(): Int
expect class C { private fun g(): Int }
// FILE: mid.kt
private actual fun f(): Int = 1
private expect val v: Int
// FILE: Main.kt
actual class C { private actual fun g(): Int = 1 }
private actual val v: Int = 1
// CASE: common sources without fragments
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xcommon-sources=$SRC/common.kt
// FILE: common.kt
@OptIn(ExperimentalMultiplatform::class)
@OptionalExpectation
private expect annotation class A()
private fun own() = 1
// FILE: Main.kt
private fun platform() = 1
// CASE: beside a syntax error of the platform
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY JETBRAINS: Main.kt:3:13: SYNTAX
// FILE: common.kt
private expect fun f(): Int
// FILE: Main.kt
private actual fun f(): Int = 1
actual clas X
// CASE: suppressed
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
@Suppress("EXPECTED_PRIVATE_DECLARATION") private expect fun f(): Int
@Suppress("expected_private_declaration") expect class C {
    private fun g(): Int
    private class N { private val x: Int }
}
expect class D {
    @Suppress("EXPECTED_" + "PRIVATE_DECLARATION") private fun g(): Int
}
@property:Suppress("EXPECTED_PRIVATE_DECLARATION") private expect val x: Int
// FILE: Main.kt
private actual fun f(): Int = 1
actual class C {
    private actual fun g(): Int = 1
    private actual class N { private actual val x: Int = 1 }
}
actual class D { private actual fun g(): Int = 1 }
private actual val x: Int = 1
// CASE: suppressed with all errors
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY JETBRAINS: common.kt:1:11: warning: ERROR_SUPPRESSION
// FILE: common.kt
@Suppress("errors") expect class C { private fun g(): Int }
// FILE: Main.kt
actual class C { private actual fun g(): Int = 1 }
// CASE: suppressed for others only
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place, and files by name
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
@Suppress("EXPECTED_PRIVATE_DECLARATION") private expect fun f(): Int
private expect fun g(): Int
@Suppress("ERRORS") private expect fun h(): Int
@Suppress("warnings") private expect fun i(): Int
expect class C {
    @Suppress("EXPECTED_PRIVATE_DECLARATION") private fun a(): Int
    private fun b(): Int
}
// FILE: Main.kt
private actual fun f(): Int = 1
@Suppress("EXPECTED_PRIVATE_DECLARATION") private actual fun g(): Int = 1
private actual fun h(): Int = 1
private actual fun i(): Int = 1
actual class C { private actual fun a(): Int = 1; private actual fun b(): Int = 1 }
// CASE: suppressed by another name of the annotation
// ONLY JETBRAINS: common.kt:5:8: warning: ERROR_SUPPRESSION
// ONLY JETBRAINS: common.kt:6:9: warning: ERROR_SUPPRESSION
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
import kotlin.Suppress as Hide
typealias Quiet = kotlin.Suppress
typealias Silent = Quiet
@Hide("EXPECTED_PRIVATE_DECLARATION") private expect fun a(): Int
@Quiet("EXPECTED_PRIVATE_DECLARATION") private expect fun b(): Int
@Silent("EXPECTED_PRIVATE_DECLARATION") expect class C { private fun f(): Int }
@kotlin.Suppress("EXPECTED_PRIVATE_DECLARATION") private expect val d: Int
// FILE: Main.kt
private actual fun a(): Int = 1
private actual fun b(): Int = 1
actual class C { private actual fun f(): Int = 1 }
private actual val d: Int = 1
// CASE: suppressed by a constant
// ONLY JETBRAINS: common.kt:5:12: warning: ERROR_SUPPRESSION
// ONLY JETBRAINS: common.kt:7:11: warning: ERROR_SUPPRESSION
// ONLY JETBRAINS: common.kt:8:11: warning: ERROR_SUPPRESSION
// ONLY JETBRAINS: common.kt:10:20: warning: ERROR_SUPPRESSION
// ONLY JETBRAINS: common.kt:11:35: warning: ERROR_SUPPRESSION
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
import Codes.IMPORTED
const val K = "EXPECTED_PRIVATE_DECLARATION"
object Codes { const val M = "expected_private_declaration"; const val IMPORTED = "errors" }
@Suppress(K) private expect fun a(): Int
@Suppress((K)) private expect fun b(): Int
@Suppress(Codes.M) private expect fun c(): Int
@Suppress(IMPORTED) private expect fun d(): Int
@Suppress("$K") private expect fun e(): Int
@Suppress("EXPECTED_" + "PRIVATE_DECLARATION") private expect fun f(): Int
@Suppress(names = [K]) private expect fun g(): Int
@Suppress(*arrayOf("DEPRECATION", K)) expect class C { private fun h(): Int }
// FILE: Main.kt
private actual fun a(): Int = 1
private actual fun b(): Int = 1
private actual fun c(): Int = 1
private actual fun d(): Int = 1
private actual fun e(): Int = 1
private actual fun f(): Int = 1
private actual fun g(): Int = 1
actual class C { private actual fun h(): Int = 1 }
// CASE: suppressed in the file
// ONLY JETBRAINS: common.kt:1:13: warning: ERROR_SUPPRESSION
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
@file:Hide((K))
import kotlin.Suppress as Hide
const val K = "EXPECTED_PRIVATE_DECLARATION"
private expect fun a(): Int
expect class C { private fun f(): Int }
// FILE: Main.kt
private actual fun a(): Int = 1
actual class C { private actual fun f(): Int = 1 }
// CASE: beside a suppressed one on the same line
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place, and files by name
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
@Suppress("EXPECTED_PRIVATE_DECLARATION") private expect class C; private expect fun f(): Int
expect class D @Suppress("EXPECTED_PRIVATE_DECLARATION") constructor() { private val x: Int }
expect class E { @Suppress("EXPECTED_PRIVATE_DECLARATION") private val a: Int; private val b: Int }
// FILE: Main.kt
private actual class C
private actual fun f(): Int = 1
actual class D actual constructor() { private actual val x: Int = 1 }
actual class E { private actual val a: Int = 1; private actual val b: Int = 1 }
// CASE: suppressed for the accessors only
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place, and files by name
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
@get:Suppress("EXPECTED_PRIVATE_DECLARATION") private expect val a: Int
@set:Suppress("EXPECTED_PRIVATE_DECLARATION") private expect var b: Int
// FILE: Main.kt
private actual val a: Int = 1
private actual var b: Int = 1
// CASE: suppressed beside a wrong argument
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place, and files by name
// FILE: common.kt
@Suppress(NOPE, "EXPECTED_PRIVATE_DECLARATION") private expect fun f(): Int
@param:Suppress("EXPECTED_PRIVATE_DECLARATION") private expect val x: Int
// FILE: Main.kt
private actual fun f(): Int = 1
private actual val x: Int = 1
// CASE: an annotation that is only called Suppress
// ONLY OURS: common.kt:2:11: warning: ERROR_SUPPRESSION
// ONLY OURS: Main.kt:2:11: warning: ERROR_SUPPRESSION
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
annotation class Suppress(vararg val names: String)
@Suppress("EXPECTED_PRIVATE_DECLARATION") private expect fun f(): Int
// FILE: Main.kt
@Suppress("EXPECTED_PRIVATE_DECLARATION") private actual fun f(): Int = 1
// CASE: a class of the platform called Suppress
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
@Suppress("EXPECTED_PRIVATE_DECLARATION") private expect fun f(): Int
// FILE: Main.kt
class Suppress
private actual fun f(): Int = 1
// CASE: a class of the platform called Suppress beside a syntax error
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place, and files by name
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
annotation class Tag
@Suppress("EXPECTED_PRIVATE_DECLARATION") private expect fun f(): Int
@Tag private expect fun g(): Int
// FILE: Main.kt
class Suppress
private actual fun f(): Int = 1
@Tag private actual fun g(): Int = 1
fun o( { }
// CASE: a class of the platform called Suppress and a missing actual
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
@Suppress("EXPECTED_PRIVATE_DECLARATION") private expect fun f(): Int
expect fun other()
// FILE: Main.kt
class Suppress
private actual fun f(): Int = 1
// CASE: beside an error of the JVM backend
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
private expect fun f(): Int
// FILE: Main.kt
private actual fun f(): Int = 1
fun g(x: List<Int>) {}
fun g(x: List<String>) {}
// CASE: another common error and a missing actual
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
private expect fun f(): Int
expect fun other()
// FILE: Main.kt
private actual fun f(): Int = 1
// CASE: suppressed by a constant through many others
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
const val K0 = "EXPECTED_PRIVATE_DECLARATION"
const val K1 = K0
const val K2 = K1
const val K3 = K2
const val K4 = K3
const val K5 = K4
const val K6 = K5
const val K7 = K6
const val K8 = K7
const val K9 = K8
const val K10 = K9
const val K11 = K10
const val K12 = K11
const val K13 = K12
const val K14 = K13
const val K15 = K14
const val K16 = K15
const val K17 = K16
const val K18 = K17
const val K19 = K18
const val K20 = K19
const val K21 = K20
const val K22 = K21
const val K23 = K22
const val K24 = K23
const val K25 = K24
const val K26 = K25
const val K27 = K26
const val K28 = K27
const val K29 = K28
const val K30 = K29
const val K31 = K30
const val K32 = K31
const val K33 = K32
@Suppress(K33) private expect fun f(): Int
// FILE: Main.kt
private actual fun f(): Int = 1
// CASE: suppressed by a name with a dotless i
// NAMES: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
@Suppress("expected_prıvate_declaration") private expect fun f(): Int
@Suppress("EXPECTED_PRİVATE_DECLARATION") private expect fun g(): Int
// FILE: Main.kt
private actual fun f(): Int = 1
private actual fun g(): Int = 1
// CASE: a typealias in an enum entry
// NAMES: -Xlocal-type-aliases -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY JETBRAINS: common.kt:1:23: EXPECTED_ENUM_ENTRY_WITH_BODY
// FILE: common.kt
expect enum class E { A { private typealias X = String } }
// FILE: Main.kt
actual enum class E { A }
// CASE: a typealias of Suppress called OptIn
// NAMES:
// FILE: Main.kt
typealias OptIn = kotlin.Suppress
@OptIn fun f() {}
// CASE: private and allowed
// OPTIONS: -Xmulti-platform -Xexpect-actual-classes -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
private fun own() = 1
private class Own(private val x: Int) { private fun f() = x; fun g() = f() + own() }
expect class C private constructor() {
    constructor(x: Int)
    var v: Int
        private set
    fun f(): Int
}
expect value class V private constructor(private val x: Int)
expect sealed class S private constructor()
expect var top: Int
    private set
fun common(): Int = Own(2).g() + C(3).f() + C(3).v + top
// FILE: Main.kt
private const val HIDDEN = 5
private class Hidden { private val x = HIDDEN; fun f() = x }
actual class C private actual constructor() {
    actual constructor(x: Int) : this() { v = x }
    actual var v: Int = 0
        private set
    private fun hidden() = Hidden().f()
    private class N { private val n = 1 }
    actual fun f(): Int = hidden()
}
@JvmInline
actual value class V private actual constructor(private actual val x: Int)
actual sealed class S private actual constructor()
actual var top: Int = 7
    private set
fun main() = println(common())
