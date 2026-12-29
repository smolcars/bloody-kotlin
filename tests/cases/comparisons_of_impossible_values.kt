// A value that is null and can't be, as in the `null ->` of a `when` over a Boolean, may equal anything that its declared type may equal.
sealed interface S
class A : S
object C : S
enum class E { X, Y }
class P(val b: Boolean, val s: String)
@Suppress("UNCHECKED_CAST") fun <T> nothing(): T = null as T

fun ifBoolean(x: Boolean): Int { if (x == null) { if (x == true) return 1; if (true != x) return 2 }; return 0 }
fun afterReturn(x: Boolean?): Int { if (x == null) return 0; if (x == null) { return when (x) { true -> 1; else -> 2 } }; return 3 }
fun exhaustive(x: Boolean?): Int { if (x == null) return 0; return when (x) { null -> when (x) { true -> 1 }; else -> 7 } }
fun inBranch(x: Boolean): Int = when (x) { null -> when (x) { true -> 1; else -> 2 }; else -> 7 }
fun identity(x: Boolean): Int { if (x == null) { if (x === true) return 1 }; return 0 }
fun int(x: Int): Int { if (x == null) { if (x == 1) return 1; if (1 == x) return 2; if (x != 1) return 3 }; return 0 }
fun intInBranch(x: Int): Int = when (x) { null -> when (x) { 1 -> 1; in 2..3 -> 2; is Int -> 4; else -> 2 }; else -> 7 }
fun double(x: Double): Int { if (x == null) { if (x == 1.0) return 1 }; return when (x) { null -> when (x) { 1.0 -> 1; else -> 2 }; else -> 7 } }
fun char(x: Char): Int = when (x) { null -> when (x) { 'a' -> 1; else -> 2 }; else -> 7 }
fun two(x: Int, y: Int): Int { if (x == null && y == null) { if (x == y) return 1 }; return 0 }
private fun string(x: String): Int { if (x == null) { if (x == "") return 1; return when (x) { "" -> 2; "a" -> 3; else -> 4 } }; return 0 }
private fun enum(x: E): Int { if (x == null) { if (x == E.X) return 1; return when (x) { E.X -> 2; else -> 3 } }; return 0 }
private fun enumInBranch(x: E): Int = when (x) { null -> when (x) { E.X -> 1; else -> 2 }; else -> 7 }
private fun any(x: Any): Int { if (x == null) { if (x == true) return 1; if (x == "") return 2; if (x == 1) return 3 }; return 0 }
private fun anyInBranch(x: Any): Int = when (x) { null -> when (x) { true -> 1; "" -> 2; 1 -> 3; E.X -> 4; C -> 5; else -> 6 }; else -> 7 }
private fun sealed(x: S): Int { if (x == null) { if (x == C) return 1; if (x === C) return 2; return when (x) { C -> 3; else -> 4 } }; return 0 }
private fun <T : Any> parameter(x: T): Int { if (x == null) { if (x == 1) return 1; if (x == "") return 2; return when (x) { 1 -> 3; "" -> 4; else -> 5 } }; return 0 }
fun checked(x: Any): Int { if (x !is String) return 0; if (x == null) { if (x == 1) return 1 }; return when (x) { null -> when (x) { 1 -> 1; else -> 2 }; else -> 3 } }
fun checkedBoolean(x: Any): Int { if (x !is Boolean) return 0; return when (x) { null -> when (x) { true -> 1; false -> 2 }; else -> 3 } }
fun ofAny(x: Any?): Int = when (x) { !is Boolean, false -> 0; null -> when (x) { true -> 1 }; else -> 7 }
fun checkedEnum(x: Any): Int { if (x !is E) return 0; return when (x) { null -> when (x) { C -> 1; E.X -> 2; else -> 3 }; else -> 4 } }
fun property(p: P): Int { if (p.b == null) { if (p.b == true) return 1 }; return when (p.b) { null -> when (p.b) { true -> 2; else -> 3 }; else -> 4 } }
fun ofVal(p: P): Int = when (val y = p.b) { null -> when (y) { true -> 1; else -> 2 }; else -> 3 }
private fun ofString(p: P): Int = when (p.s) { null -> when (p.s) { "" -> 1; else -> 2 }; else -> 3 }

fun main() {
    println(listOf(ifBoolean(true), afterReturn(true), exhaustive(true), inBranch(true), identity(true), int(1), intInBranch(1), double(1.0), char('a'), two(1, 1)))
    println(listOf(string(""), enum(E.X), enumInBranch(E.X), any(true), anyInBranch(true), sealed(C), parameter(1)))
    println(listOf(string(nothing()), any(nothing()), anyInBranch(nothing()), sealed(nothing()), parameter(nothing<String>())))
    println(listOf(checked(""), checkedBoolean(true), ofAny(true), checkedEnum(E.X), property(P(true, "")), ofVal(P(true, "")), ofString(P(true, ""))))
}
