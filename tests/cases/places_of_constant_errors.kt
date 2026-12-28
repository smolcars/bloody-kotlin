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
