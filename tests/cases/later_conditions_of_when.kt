// A condition of a `when` branch runs where those before it failed, and so do the branches after it: after `!is Int` the value is an Int, and after `null` it isn't null.
interface P { fun p(): String }
interface Q { fun q(): String }
class Both : P, Q { override fun p() = "p"; override fun q() = "q" }
class OnlyP : P { override fun p() = "only p" }
sealed interface S { val s: String }
class A(override val s: String, val a: String) : S
class B(override val s: String, val b: String) : S
enum class E { X, Y, Z }
class Box(val v: Any?)
fun <T> next(value: T): T = value

fun digit(x: Any): String = when (x) { !is Int, !in 1..9 -> "no digit"; else -> "digit ${x + 1}" }
fun letter(x: Any?): String = when (x) { null, !is Char, !in 'a'..'z' -> "no letter"; else -> "letter ${x.uppercaseChar()}" }
fun word(x: Any): String = when (x) { !is String, "", in "a".."c" -> "no word"; "dog" -> x.uppercase(); else -> x + x.length }
fun last(x: Any): String = when (x) { is String, !is Int -> "no Int"; in 1..9 -> "small ${x + 1}"; else -> "large ${x - 1}" }
fun ofNull(x: Any?): String = when (x) { !is Int?, null -> "nothing"; else -> "${x + 1}" }
fun both(x: Any): String = when (x) { !is P, !is Q -> "not both"; else -> x.p() + x.q() }
fun <T> parameter(x: T): String = when (x) { !is P?, !is Q -> "not both"; else -> x.p() + x.q() }
fun used(x: Any): String = when (x) { !is String, x.trim() -> "trimmed"; else -> "spaces in '$x' ${x.length}" }
fun usedAfterNull(x: String?): String = when (x) { "", null, x.trim() -> "trimmed"; else -> "spaces ${x.length}" }
fun usedInRange(x: Any): String = when (x) { !is Int, in x + 1..x + 2, in listOf(1, 2), x - x -> "found"; else -> "${x * 2}" }
fun entry(x: Any): String = when (x) { !is E, E.X -> "no Y or Z"; E.Y -> x.name; else -> x.name + x.ordinal }
fun flag(x: Any): Int = when (x) { !is Boolean, true -> 0; else -> if (x) 1 else 2 }
fun of(x: Any): String = when (x) { !is S, is A -> "no B"; is B -> x.b + x.s; else -> "none" }
fun property(y: Box): String = when (y.v) { !is Int, !in 1..9 -> "no digit"; else -> "digit ${y.v + 1}" }
fun safeProperty(y: Box?): String = when (y?.v) { !is Int, !in 1..9 -> "no digit"; else -> "digit ${y.v + 1}" }
fun variable(start: Any): String { var x = next(start); val s = when (x) { !is Int, !in 1..9 -> "no digit"; else -> "digit ${x + 1}" }; x = 1; return s + x }
fun named(start: Any): String = when (val x = next(start)) { !is Int, !in 1..9 -> "no digit"; else -> "digit ${x + 1}" }
fun afterReturn(x: Any): String { when (x) { !is Int, !in 1..9 -> return "no digit" }; return "digit ${x + 1}" }
fun afterNull(x: Any?): String { when (x) { null, !is Q -> return "no Q" }; return x.q() }
fun inLoop(values: List<Any>): Int { var sum = 0; for (x in values) { when (x) { !is Int, !in 1..9 -> continue }; sum += x }; return sum }
fun assigned(start: Any): String { var x = next(start); return when (x) { !is Int, run { x = "new"; 1 } -> "no Int or 1"; else -> "$x" } }
fun afterGuard(x: Any): String = when (x) { is Int if x > 5 -> "large"; !is Int, !in 1..9 -> "no digit"; else -> "digit ${x + 1}" }

fun main() {
    val values = listOf(0, 1, 5, 9, 'k', 'K', "", "b", "dog", "cat ", 3L, true, false, Both(), OnlyP(), A("s", "a"), B("s", "b"), E.X, E.Y, E.Z)
    for (x in values) {
        println(listOf(digit(x), letter(x), word(x), last(x), ofNull(x), both(x), parameter(x), used(x), usedInRange(x), entry(x), flag(x), of(x)))
        println(listOf(property(Box(x)), safeProperty(Box(x)), variable(x), named(x), afterReturn(x), afterNull(x), assigned(x), afterGuard(x)))
    }
    println(listOf(letter(null), ofNull(null), parameter(null), safeProperty(null), safeProperty(Box(null)), afterNull(null), inLoop(values)))
    println(listOf(usedAfterNull(null), usedAfterNull(""), usedAfterNull("a"), usedAfterNull(" a")))
}
