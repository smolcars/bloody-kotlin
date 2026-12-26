// References to String's and the numbers' functions: where an expected
// function type, or the parameter types of an overload, tell which one, and
// those without one that only one function fits.
// FILE: Main.kt
import java.util.Locale

// Nearer than the standard library's, which it hides without an expected
// type.
fun String.lowercase(n: Int) = "$this $n"

fun upper(f: (String) -> String) = "one " + f("ab")
fun upper(f: (String, Int) -> String) = "two " + f("ab", 2)
fun number(f: (String) -> Int) = f("12")
fun number(f: (String, Int) -> Int, radix: Int) = f("12", radix)
fun compare(f: (Int, Long) -> Int) = f(1, 2L)
fun <T> both(a: T, b: T, f: (T, T) -> Int) = f(a, b)

fun main() {
    val plain: (String) -> String = String::uppercase
    val locale: (String, Locale) -> String = String::uppercase
    val radix: (String, Int) -> Int = String::toInt
    val bound: (Int) -> Int = "11"::toInt
    val chars: (String, Int, Int) -> CharArray = String::toCharArray
    println(listOf(plain("a"), locale("i", Locale.ROOT), radix("11", 2), bound(2), chars("abc", 1, 3).size))
    val long: (Int, Long) -> Int = Int::compareTo
    val double: (Double) -> Int = 1.0::compareTo
    println(listOf(long(3, 2L), double(2.0), compare(Int::compareTo)))
    println(listOf("3").map(String::toInt) + listOf("4").sumOf(String::toInt) + "q".run(String::toCharArray).size)
    println(upper(String::uppercase) + number(String::toInt) + number(String::toInt, 3))
    println(listOf(3, 1, 2).sortedWith(Int::compareTo))
    println(both("a", "b", String::compareTo) + both(2, 1, Int::compareTo))

    val own = String::lowercase
    println(own("z", 1) + "y"::lowercase.invoke(2))
    val compare = String::compareTo
    val part = "abcd"::subSequence
    println("${compare("a", "b")} ${part(1, 3)} ${compare.name} ${part.name}")
    @Suppress("DEPRECATION") val capitalize = String::capitalize
    val sum = List<Int>::sum
    val max = listOf(1.5, 0.5)::max
    println("${capitalize("ab")} ${sum(listOf(1, 2))} ${max()}")
    val empty = String::isEmpty
    val length = String::length
    println("${empty("")} ${length("abc")} ${with("a") { ::isEmpty }()}")
}
