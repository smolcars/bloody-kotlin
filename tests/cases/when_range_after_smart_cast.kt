fun range(x: Any) = when (x) { !is Int -> -1; in 1..9 -> x + 1; else -> 0 }
fun not(x: Any) = when (x) { !is Int -> -1; !in 1..9 -> x + 1; else -> 0 }
fun long(x: Any?) = when (x) { !is Long -> -1; in 1..9 -> x + 1; in 20L until 30L, 50L -> 1; else -> 0 }
fun char(x: Any) = when (x) { !is Char -> 'n'; in 'a'..'c' -> x; in "xyz" -> '!'; else -> '-' }
fun <T> charOf(x: T) = when (x) { !is Char -> "n"; in 'a'..'c' -> "$x"; else -> "-" }
fun list(x: Any) = when (x) { !is Int -> -1; 5 -> 3; in listOf(1, 2) -> 4; !in intArrayOf(8) -> 5; else -> x + 1 }
fun <T : Comparable<*>> bounded(x: T) = when (x) { !is Int -> -1; in 1..9 -> x + 1; else -> 0 }
fun nullable(x: Int?) = when (x) { null -> -1; in 1..9 -> x + 1; in setOf(11) -> 7; else -> 0 }
fun named(a: Any) = when (val x = a) { !is String -> 1; in "a".."c" -> x.length; in listOf("e") -> 9; else -> 0 }
@JvmInline value class V(val i: Int)
operator fun IntRange.contains(v: V) = v.i in this
fun ofProgram(v: V) = when (v) { in 1..9 -> 1; else -> 2 }
fun value(x: Any) = when (x) { !is V -> -1; in 1..9 -> x.i; else -> 0 }
fun unsigned(x: Any) = when (x) { !is UInt -> -1; in 1u..9u -> x.toInt(); else -> 0 }
fun double(x: Any) = when (x) { !is Double -> -1; in 1.0..9.0 -> 1; else -> 0 }
fun narrower(x: Any) = when { x !is Int -> 0; else -> when (x) { in 1..9 -> 1; in listOf(20) -> 2; else -> 3 } }
fun member(p: Pair<Any, Int>) = when (p.first) { !is Int -> 0; in 1..9 -> 1; in listOf(20) -> 2; else -> 3 }
fun short(x: Short) = when (x) { in 1..9 -> 1; !in 1L..99L -> 2; else -> 3 }
fun byte(x: Any) = when (x) { !is Byte -> 0; in 1..9 -> 1; else -> 2 }

fun main() {
    println(listOf<Any>(5, 50, "a").map { range(it) to not(it) })
    println(listOf(5L, 25L, 50L, 60L, 5, null).map { long(it) })
    println(listOf<Any>('b', 'x', 'k', 1).map { "${char(it)}${charOf(it)}" })
    println(listOf<Any>(5, 1, 8, 9, "").map { list(it) })
    println(listOf(bounded(3), bounded(30), bounded("")))
    println(listOf(null, 3, 11, 12).map { nullable(it) })
    println(listOf<Any>(1, "b", "e", "f").map { named(it) })
    println(listOf<Any>(1, V(3), V(30)).map { value(it) })
    println(listOf(ofProgram(V(3)), ofProgram(V(10))))
    println(listOf<Any>(1, 3u, 30u).map { unsigned(it) })
    println(listOf<Any>(1, 3.0, 30.0).map { double(it) })
    println(listOf<Any>("", 3, 20, 30).map { "${narrower(it)}${member(it to 1)}" })
    println(listOf(short(5), short(200), short(50), byte(5.toByte()), byte(50.toByte()), byte(5)))
}
