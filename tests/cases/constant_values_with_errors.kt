// NAMES:
// ONLY OURS: Main.kt:10:15: warning: DIVISION_BY_ZERO
// ONLY OURS: Main.kt:11:15: warning: DIVISION_BY_ZERO
// ONLY OURS: Main.kt:14:15: warning: TRIM_MARGIN_BLANK_PREFIX
// ONLY OURS: Main.kt:16:15: warning: DIVISION_BY_ZERO
// ONLY OURS: Main.kt:20:15: warning: DIVISION_BY_ZERO
// ONLY OURS: Main.kt:27:24: warning: TRIM_MARGIN_BLANK_PREFIX
package e

// With IntrinsicConstEvaluation, as kotlinc 2.5 reports them: what the
// evaluation of a call throws isn't constant, nor a call of a function it
// doesn't evaluate, nor a val's value.

annotation class A(val s: String)

val i = 1
const val a = 1 / 0
const val b = 1u / 0u
const val c = "abc"[5]
const val d = Char(70000)
const val e = "".trimMargin(" ")
const val f = Char(i)
const val g = 5.mod(0)
const val h = "x".repeat(2)
const val j = "abc".substring(1)
const val k = 1.0.toUInt() + i.toUInt()
const val l = 7.floorDiv(0L)
const val m = "abc".get(-1)
const val n = 'a'.uppercaseChar()

@A("abc".substring(1))
fun f1() {}

@A("abc".uppercase() + "x".trimMargin(""))
fun f2() {}

// x::m.name: of a member m, x must be a constant, as of an extension it needn't.
class K(val p: Int) { fun m() {} }
val kv = K(1)
var sv = "x"
const val o = K(1)::p.name
const val p = kv::m.name
const val q = sv::length.name
const val r = sv.length::toString.name
