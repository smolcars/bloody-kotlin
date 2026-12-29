import java.util.function.*
fun top(x: Int) = "f$x"
val top: (Int) -> String = { "v$it" }
fun <T, R> conv(x: T, f: (T) -> R): R = f(x)
class A { val both = 1; fun both(x: Int) = x; fun <T> T.ext() = this; companion object { fun make(n: Int) = A(); fun <T> gen(x: T) = listOf(x) }; fun inner() = conv(1, ::both); fun viaThis() = conv(1, this::both) }
object Reg { fun <T> put(x: T): List<T> = listOf(x); val size = 3 }
enum class E { X, Y }
fun main() {
    println(conv(1, ::top)); println(A().inner()); println(A().viaThis()); println(conv(1, A::make) is A); println(conv(1, A::gen)); println(conv("r", Reg::put)); println(conv("X", E::valueOf))
    println(listOf("X").map(E::valueOf)); println(listOf(1, 2).map(Int::toString)); println(listOf("1").map(String::toInt)); println(listOf(1).map(Integer::toHexString)); println(listOf("a").map(String::length))
    println(listOf(3, 1).sortedWith(Comparator(Int::compareTo))); println(Supplier(::A).get() is A); println(BinaryOperator<Int>(Math::max).apply(1, 2)); println(listOf(1, 2).reduce(Int::plus)); println(listOf(1.5).map(Double::toInt))
    println(listOf(1, 2).fold(0, Int::plus)); println(sequenceOf(1, 2).map(Reg::put).toList()); println(listOf(listOf(1), listOf()).filter(List<Int>::isNotEmpty)); println(listOf(1 to 2).map(Pair<Int, Int>::first)); println(mapOf(1 to 2).map(Map.Entry<Int, Int>::value))
    println(generateSequence(1, 1::plus).take(3).toList()); println(listOf("b", "a").sortedWith(String.CASE_INSENSITIVE_ORDER::compare)); println(listOf(1, null).mapNotNull(Reg::put)); println(conv(2, 3::times)); println(listOf('a').map(Char::uppercaseChar)); println(listOf("x").associateBy(String::hashCode))
}
