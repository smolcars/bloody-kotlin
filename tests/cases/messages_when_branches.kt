// MESSAGES: -Wextra
// Branches of a `when` that say the same as one before, or that can't be reached.
package branches

enum class Color { Red, Blue }
sealed interface Shape { class Round(val r: Int) : Shape; data object Flat : Shape }

fun constants(n: Int, text: String, c: Char, flag: Boolean): Int {
    val a = when (n) { 1 -> 1; 2, 1 -> 2; 3, 3 -> 3; -4 -> 4; -4 -> 5; else -> 0 }
    val b = when (text) { "a" -> 1; "b", "a" -> 2; "" -> 3; else -> 0 }
    val d = when (c) { 'a' -> 1; 'a' -> 2; else -> 0 }
    val e = when (flag) { true -> 1; false -> 2; true -> 3; else -> 0 }
    val f = when (n) { -5 -> 1; -(5) -> 2; -(6) -> 3; -6 -> 4; -(-5) -> 5; 5 -> 6; else -> 0 }
    val g = when (n.toLong()) { -5L -> 1; -(5L) -> 2; else -> 0 }
    return a + b + d + e + f + g
}

fun types(any: Any?, color: Color, shape: Shape): Int {
    val a = when (any) { is Int -> 1; is String, is Int -> 2; !is Long -> 3; null -> 4; null -> 5; else -> 0 }
    val b = when (color) { Color.Red -> 1; Color.Blue -> 2; Color.Red -> 3; else -> 0 }
    val c = when (color) { Color.Red, Color.Blue -> 1; else -> 0 }
    val d = when (shape) { is Shape.Round -> shape.r; Shape.Flat -> 2; else -> 0 }
    val e = when (shape) { is Shape.Round -> 1; is Shape.Flat -> 2; is Shape.Round -> 3 }
    return a + b + c + d + e
}

fun conditions(any: Any, n: Int): Int {
    val a = when { n > 1 -> 1; n > 1 -> 2; any is String -> 3; any is String -> 4; else -> 5 }
    val b = when (any) { is String if any.length > 1 -> 1; is String -> 2; is String if n > 1 -> 3; else -> 0 }
    val c = when (val m = n + 1) { 1 -> m; 1 -> 2; else -> 0 }
    return a + b + c
}
