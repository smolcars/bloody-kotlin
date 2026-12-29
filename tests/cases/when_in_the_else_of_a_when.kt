// A `when` without `else` needs only the values that the branches of a `when` around it, or before it, left over. Each condition of a branch rules out values where it fails, and others where it holds.
enum class E { X, Y, Z }
sealed interface S
class A(val a: String) : S
class B(val b: String) : S
object C : S
sealed class D : S
class D1(val d: String) : D()
class D2 : D()
fun <T> next(value: T): T = value

fun entry(x: E): String = when (x) { E.X -> "x"; else -> when (x) { E.Y -> "y"; E.Z -> "z" } }
fun entries(x: E): String = when (x) { E.X, E.Y -> "x or y"; else -> when (x) { E.Z -> "z" } }
fun nullableEntry(x: E?): String = when (x) { null, E.X -> "null or x"; else -> when (x) { E.Y -> "y"; E.Z -> x.name } }
fun lastBranch(x: E): String = when (x) { E.X -> "x"; E.Y -> "y"; else -> when (x) { E.Z -> "z" } }
fun ownBranch(x: E): String = when (x) { E.X, E.Y -> when (x) { E.X -> "x"; E.Y -> "y" }; else -> "z" }
fun flag(x: Boolean?): String = when (x) { null, true -> "null or true"; else -> when (x) { false -> "false" } }
fun ofAny(x: Any): String = when (x) { !is E, E.X -> "no y or z"; else -> when (x) { E.Y -> "y"; E.Z -> "z" } }
fun flagOfAny(x: Any): String = when (x) { !is Boolean, true -> "no false"; else -> when (x) { false -> "false" } }
fun subclass(x: S): String = when (x) { is A -> x.a; else -> when (x) { is B -> x.b; C -> "c"; is D -> "d" } }
fun subclasses(x: S?): String = when (x) { null, is A, C -> "null, a or c"; else -> when (x) { is B -> x.b; is D1 -> x.d; is D2 -> "d2" } }
fun oneOfD(x: S): String = when (x) { is A, is B, C, is D1 -> "no d2"; else -> when (x) { is D2 -> "d2" } }
fun nullOrA(x: S?): String = when (x) { null, is A -> when (x) { null -> "null"; is A -> x.a }; else -> "other" }
fun notSealed(x: Any): String = when (x) { !is S, is B, C -> "no a or d"; else -> when (x) { is A -> x.a; is D -> "d" } }
fun guarded(x: E, f: Boolean): String = when (x) { E.X if f -> "x and f"; E.Y -> "y"; else -> when (x) { E.X -> "x"; E.Z -> "z" } }

fun afterReturn(x: E): String { when (x) { E.X, E.Y -> return "x or y"; else -> {} }; return when (x) { E.Z -> "z" } }
fun afterSome(x: S): String { when (x) { is A -> return x.a; is B -> return x.b; else -> {} }; return when (x) { C -> "c"; is D -> "d" } }
fun afterNull(x: E?): String { when (x) { null, E.X -> return "null or x"; else -> {} }; return when (x) { E.Y -> "y"; E.Z -> "z" } }
fun ofVariable(start: S): String { var x = next(start); when (x) { is A, is B -> return "a or b"; else -> {} }; val s = when (x) { C -> "c"; is D -> "d" }; x = C; return s + (x === C) }
fun twice(x: S): String { when (x) { is A -> return "a"; else -> {} }; return when (x) { is B -> "b"; else -> when (x) { C -> "c"; is D -> "d" } } }
fun inLoop(values: List<E>): String { var s = ""; for (x in values) { when (x) { E.X -> continue; else -> {} }; s += when (x) { E.Y -> "y"; E.Z -> "z" } }; return s }

fun main() {
    for (x in E.entries) println(listOf(entry(x), entries(x), nullableEntry(x), lastBranch(x), ownBranch(x), guarded(x, true), guarded(x, false), afterReturn(x), afterNull(x)))
    for (x in listOf(A("a"), B("b"), C, D1("d1"), D2())) println(listOf(subclass(x), subclasses(x), oneOfD(x), nullOrA(x), notSealed(x), afterSome(x), ofVariable(x), twice(x)))
    for (x in listOf(E.X, E.Y, E.Z, true, false, 1)) println(listOf(ofAny(x), flagOfAny(x), notSealed(x)))
    println(listOf(nullableEntry(null), afterNull(null), subclasses(null), nullOrA(null), flag(null), flag(true), flag(false), inLoop(E.entries)))
}
