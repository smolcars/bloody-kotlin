// Annotations in brackets on the receiver of an extension. The type arguments of `Unit` make the compiler read the file
// with its second parser.
@Target(AnnotationTarget.VALUE_PARAMETER)
annotation class Mark(val n: Int = 0)

@Target(AnnotationTarget.VALUE_PARAMETER)
annotation class Other

fun @receiver:[Mark] String.one() = 1
fun @receiver:[Mark(2) Other] String.two() = 2
val @receiver:[Mark(3)] String.three get() = 3
fun @receiver:Other @receiver:[Mark(4)] String.four() = 4

fun main() {
    println("${"".one()} ${"".two()} ${"".three} ${"".four()} ${Unit<Int>}")
    for (name in listOf("one", "two", "getThree", "four")) {
        val method = Class.forName("MainKt").getDeclaredMethod(name, String::class.java)
        println(method.parameterAnnotations[0].joinToString { it.toString() })
    }
}
