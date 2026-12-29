// What a `when` says of a subject that is known to be null, or that has a branch for null.
// CASE: a comparison of null
// NAMES:
enum class E { X, Y }
object C
fun a1(x: Any?): Int = when (x) { null -> when (x) { false -> 1; else -> 2 }; else -> 7 }
fun a2(x: Any?): Int { if (x == null) return when (x) { false -> 1; else -> 2 }; return 3 }
fun a3(x: Any?): Int { if (x == null) return when (x) { false -> 1; true -> 3; else -> 2 }; return 3 }
fun a4(x: Any?): Int { if (x == null) return when (x) { "a" -> 1; 5 -> 3; E.X -> 4; C -> 5; null -> 6; else -> 2 }; return 3 }
fun a5(x: Boolean?): Int { if (x == null) return when (x) { false -> 1; true -> 3; else -> 2 }; return 3 }
fun a6(x: Boolean?): Int = when (x) { null -> when (x) { false -> 1; else -> 2 }; else -> 7 }
fun a7(x: E?): Int = when (x) { null -> when (x) { E.X -> 1; else -> 2 }; else -> 7 }
fun a8(x: String?): Int = when (x) { null -> when (x) { "" -> 1; else -> 2 }; else -> 7 }
fun a9(x: Any?): Int { if (x == null) { if (x == false) return 1; if (x == "") return 2 }; return 3 }
fun a11(x: Any?): Int { return when (x) { null -> when (x) { false -> 1; null -> 2 }; else -> 7 } }
fun a12(x: Any?, y: Any?): Int { if (x == null) return when (x) { y -> 1; else -> 2 }; return 3 }
fun a13(x: Any?, y: Any): Int { if (x == null) return when (x) { y -> 1; else -> 2 }; return 3 }
fun a14(x: Any?): Int { if (x == null) return when (x) { false, true -> 1; else -> 2 }; return 3 }
fun a15(x: Any?): Int { if (x == null) return when (val y = x) { false -> 1; else -> 2 }; return 3 }
fun main() {}
// CASE: an else after null
// NAMES:
object C
fun a1(x: Any?): Int { if (x == null) return when (x) { null -> 6; else -> 2 }; return 3 }
fun a2(x: Any?): Int { if (x == null) return when (x) { "a" -> 1; else -> 2 }; return 3 }
fun a3(x: String?): Int = when (x) { null -> when (x) { null -> 1; else -> 2 }; else -> 3 }
fun a4(x: Any?): Int { if (x == null) return when (x) { is Int -> 1; null -> 6; else -> 2 }; return 3 }
fun a5(x: Any?): Int { if (x == null) return when (x) { is Int? -> 1; else -> 2 }; return 3 }
fun a6(x: Any?): Int { if (x == null) return when (x) { !is Int -> 1; else -> 2 }; return 3 }
fun a7(x: Nothing?): Int = when (x) { null -> 1; else -> 2 }
fun a8(x: Boolean?): Int { if (x == null) return when (x) { null -> 6; else -> 2 }; return 3 }
fun a9(x: Boolean?): Int { if (x == null) return when (x) { null -> 6; true -> 1; else -> 2 }; return 3 }
fun <T> a10(x: T): Int { if (x == null) return when (x) { null -> 6; else -> 2 }; return 3 }
fun a11(x: Any?): Int = when (x) { is Any -> 1; null -> 2; else -> 3 }
fun a12(x: Any?): Int { if (x == null) return when (x) { null, 1 -> 6; else -> 2 }; return 3 }
fun a13(x: Any?): Int { if (x == null) return when (x) { null -> 6; 2 -> 5; else -> 2 }; return 3 }
fun a14(x: Any?, c: Boolean): Int { if (x == null) return when (x) { null if c -> 6; else -> 2 }; return 3 }
fun main() {}
// CASE: an else after null and the type itself
// NAMES:
interface I
fun a1(x: String?): Int = when (x) { null -> 1; is String -> 2; else -> 3 }
fun a2(x: List<Int>?): Int = when (x) { is List<Int> -> 1; null -> 2; else -> 3 }
fun a3(x: I?): Int = when (x) { null, is I -> 2; else -> 3 }
fun a4(x: I?): Int = when (x) { null, is Any -> 2; else -> 3 }
fun <T : I?> a5(x: T): Int = when (x) { null -> 1; is I -> 2; else -> 3 }
fun <T> a6(x: T): Int = when (x) { null -> 1; is Any -> 2; else -> 3 }
fun a7(x: Int?): Int = when (x) { null -> 1; is Int -> 2; else -> 3 }
fun a8(x: Int?): Int = when (x) { null -> 1; is Number -> 2; else -> 3 }
fun a9(x: I?): Int { when (x) { null -> return 1; is I -> return 2; else -> return 3 } }
fun a10(x: I?): Int = when (x) { null -> 1; is I -> 2 }
fun main() {}
// CASE: a type parameter that is null, and Unit
// NAMES:
object C
fun a1(u: Unit?): Int = when (u) { null -> 1; Unit -> 2; else -> 3 }
fun a2(u: Unit?): Int = when (u) { null -> 1; is Unit -> 2; else -> 3 }
fun a3(u: C?): Int = when (u) { null -> 1; C -> 2; else -> 3 }
fun a4(u: Unit): Int = when (u) { Unit -> 2; else -> 3 }
fun <T> a5(x: T): Int { if (x == null) return when (x) { "a" -> 6; else -> 2 }; return 3 }
fun <T> a6(x: T): Int { if (x == null) { if (x == null) return 1; if (x != null) return 2 }; return 3 }
fun <T : Any> a7(x: T?): Int { if (x == null) return when (x) { null -> 6; else -> 2 }; return 3 }
fun <T : Any> a8(x: T?): Int { if (x == null) return when (x) { "a" -> 6; else -> 2 }; return 3 }
fun <T : Any> a9(x: T?): Int { if (x == null) { if (x == null) return 1; if (x != null) return 2 }; return 3 }
fun <T : String?> a10(x: T): Int { if (x == null) return when (x) { null -> 6; else -> 2 }; return 3 }
fun <T> a11(x: T): Int = when (x) { null -> when (x) { null -> 6; else -> 2 }; else -> 3 }
fun <T> a12(x: T): Int { if (x == null) return when (val y = x) { null -> 6; else -> 2 }; return 3 }
class B<T>(val x: T) { fun a13(): Int { if (x == null) return when (x) { null -> 6; "" -> 1; else -> 2 }; return 3 } }
fun <T> a14(x: T): Int = when (x) { is Any -> 1; null -> 2; "" -> 3; else -> 3 }
fun main() {}
