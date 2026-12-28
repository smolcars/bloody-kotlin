// CASE: constants and arguments of annotations with a part that isn't constant
// NAMES:
val v = 1
val b = true
fun num() = 1
const val A1 = -v
const val A2 = !b
const val A3 = -(v + 1)
const val A4 = "x${-v}"
const val A5 = "x${-num()}"
const val A6 = -"abc".length + v
annotation class An(val i: Int, vararg val s: String)
@An(-v) fun g() {}
@An(1, "${-v}", "${1 - num()}") fun h() {}
@An(if (b) 1 else 2) fun i() {}
@An(-(if (b) 1 else 2)) fun j() {}
const val A9 = -(if (b) 1 else 2)
const val B1 = num().inv()
const val B2 = num() + 1
const val B3 = 1 + -num()
const val B4 = -(-num())
const val B5 = !(num() > 1)
const val B6 = "a".length + -num()
@An(1 - -num()) fun k() {}
@An(-(num() + 1)) fun l() {}
fun main() {}
// CASE: operands that kotlinc's evaluator doesn't take
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// ONLY JETBRAINS: Main.kt:11:5: warning: DEPRECATED_IDENTITY_EQUALS
// ONLY JETBRAINS: Main.kt:12:5: warning: SENSELESS_COMPARISON
// ONLY JETBRAINS: Main.kt:14:5: warning: USELESS_ELVIS_LEFT_IS_NULL
// ONLY JETBRAINS: Main.kt:15:5: warning: SENSELESS_COMPARISON
// ONLY JETBRAINS: Main.kt:20:13: warning: SENSELESS_COMPARISON
// ONLY JETBRAINS: Main.kt:21:15: warning: SENSELESS_COMPARISON
// ONLY JETBRAINS: Main.kt:36:5: warning: USELESS_IS_CHECK
// ONLY JETBRAINS: Main.kt:4:5: warning: SENSELESS_COMPARISON
// ONLY JETBRAINS: Main.kt:5:5: warning: SENSELESS_COMPARISON
// ONLY JETBRAINS: Main.kt:6:5: warning: SENSELESS_COMPARISON
// ONLY JETBRAINS: Main.kt:7:5: warning: SENSELESS_COMPARISON
annotation class An(val b: Boolean)
annotation class As(val s: String)
annotation class Ai(val i: Int)
@An(1 == null) fun a() {}
@An(null == 1) fun b() {}
@An(null == null) fun c() {}
@An("" != null) fun d() {}
@As("a" + null) fun e() {}
@As("a" + 1 + null) fun f() {}
@As("a${null}") fun g() {}
@An(1 === 1) fun h() {}
@An(1 === null) fun i() {}
@Ai(1 / 0) fun j() {}
@Ai(null ?: 1) fun k() {}
@An(listOf(1) == null) fun l() {}
@An(1 == null as Int?) fun m() {}
const val n = 1 == null
const val o = "a" + null
@An(1.equals(null)) fun p() {}
@An(true && null == 1) fun q() {}
@An(true and (1 == null)) fun r() {}
@An("a" > null!!) fun s() {}
@An(Unit in listOf(Unit)) fun t() {}
@An(1 !in 1 until 2) fun u() {}
@An("a" in "abc") fun v() {}
@An('a' in "abc") fun w() {}
class P(val x: Int) { operator fun contains(y: Int) = true; operator fun compareTo(y: Int) = 1; operator fun plus(y: Int) = 1 }
const val p0 = P(1)
@An(1 in P(1)) fun x() {}
@An(P(1) > 1) fun y() {}
@Ai(P(1) + 1) fun z() {}
operator fun Int.compareTo(y: P) = 1
operator fun Int.plus(y: P) = 1
@An(1 > P(1)) fun a1() {}
@Ai(1 + P(1)) fun a2() {}
@An(1 is Int) fun a3() {}
@An(!(1 in 1..2)) fun a4() {}
@An(!(1 > P(1))) fun a5() {}

// CASE: ranges and comparisons with a variable
// NAMES:
// ONLY JETBRAINS: Main.kt:8:5: warning: SENSELESS_COMPARISON
var nc = 1
const val a = nc in 1..2
const val b = 1 !in 1..2
annotation class An(val b: Boolean)
@An(nc in 1..2) fun f() {}
@An(1 in 1..2) fun g() {}
@An(1 < nc) fun h() {}
@An(1 == null) fun i() {}
const val c = 1 < nc
const val d = "a" in "abc"
const val e = true && nc == 1
