// What a comparison says of a subject that is known to be null.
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
