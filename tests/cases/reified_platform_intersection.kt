// A reified type parameter inferred to an intersection type with a Java value among
// the arguments is only a warning, and stands for the components' common supertype.
interface Shape
open class Base : Shape
interface Round : Shape
class Circle : Base(), Round
class Ring : Base(), Round
class Info { val parts = arrayOf(1, "a", version()) }

fun version() = java.lang.System.getProperty("java.vm.specification.vendor")
fun <T> ref(x: T) = java.util.concurrent.atomic.AtomicReference(x)
fun <T> same(x: T): T = x
fun <T> spread(vararg x: T) = x.javaClass
fun kind(x: Any) = "any"
fun kind(x: Comparable<*>) = "comparable"

inline fun <reified T> types(vararg x: T) = println("${T::class.java} ${x.javaClass} ${null is T}")
inline fun <reified T> pair(x: T, y: T) = arrayOf(x, y)

fun main() {
    println(arrayOf(1, "a", version()).javaClass)
    println(arrayOf(version(), true, "b", 2.0).javaClass)
    println(arrayOf(arrayOf(1, version()), arrayOf("b", 2, version())).javaClass)
    println(arrayOf(ref(Circle()).get(), Ring()).javaClass)
    println(listOf(1, "a", version()).toTypedArray().javaClass)
    types(1, "a", version())
    types(ref(Circle()).get(), Ring())
    println(pair(1, version()).javaClass)
    println("${spread(1, "a")} ${spread(Circle(), Ring())} ${Info().parts.javaClass} ${kind(Info().parts[0])}")

    var numbers = arrayOf(1, 2.0, java.lang.Integer.valueOf(3))
    println(numbers[1].toInt() + same(numbers)[2].toInt() + numbers.sumOf { it.toInt() })
    for (n in numbers) println("${n.toLong()} ${kind(n)}")
    val (first, second) = numbers
    println(first.toDouble() + second.toDouble())
    numbers[0] = 7
    println(numbers.toList())
    numbers = arrayOf(ref(4).get(), 5.5)
    println("${numbers.javaClass} ${(numbers + 5L).size}")
    val shapes: Array<Shape> = arrayOf(ref(Circle()).get(), Ring())
    println(shapes.javaClass)
}
