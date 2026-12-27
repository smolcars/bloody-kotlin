// MESSAGES: -Wextra
// Comparisons, casts and divisions that say nothing, or never what they seem to.
package comparisons

interface Marker
enum class Color : Marker { Red, Blue }
enum class Shape { Round }
@JvmInline value class Meters(val value: Int)
open class Base { override fun equals(other: Any?): Boolean = true; override fun hashCode(): Int = 1 }
class Derived : Base()

fun comparisons(color: Color, marker: Marker, any: Any?, n: Int, big: Long, maybe: Int?, meters: Meters, text: String, numbers: IntArray) {
    println(color == marker); println(n === 1); println(maybe === n); println(any === n)
    println(meters == meters); println(numbers == numbers); println(numbers.equals(numbers))
    println(java.util.Optional.of(1) === java.util.Optional.of(1)); println(Base() == Derived())
    synchronized(java.util.Optional.of(1)) { println(big) }
    if (any is String) { println(any == text); println(any === text) }
}

fun casts(any: Any?, n: Int, maybe: Int?, text: String, list: List<Int>) {
    println(n as Int); println(text as CharSequence); println(any as? Any); println(maybe as Int?); println(list as List<Int>)
    println(text is String); println(text is CharSequence); println(n is Int); println(any is Any?); println(list is List<Int>)
    println(maybe!!); println(n!!); println(text?.length); println(text ?: "b"); println(maybe ?: 1)
    println((any as String) as String); println(list as List<String>); println(any as List<Int>); println(list as MutableList<Int>)
    if (maybe != null) { println(maybe!!); println(maybe as Int); println(maybe ?: 2); println(maybe?.toString()) }
}

const val ZERO = 0

fun divisions(n: Int, u: UInt, d: Double) {
    println(n / 0); println(n % 0); println(n.div(0)); println(n.rem(ZERO)); println(u / 0u); println(d / 0); println(1.0 / 0.0); println(5L.floorDiv(0))
    println(n.toInt()); println(1.toInt()); println(n.toLong().toLong()); println("a".toString()); println('c'.toChar())
}
