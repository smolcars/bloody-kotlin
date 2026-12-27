// REJECT: 5:5: an annotation before the label of a destructuring declaration is not supported
annotation class Mark

fun main() {
    println(1)
    @Mark pair@ val (a, b) = 1 to 2
    println(a + b)
    println(Unit<Int>)
}
