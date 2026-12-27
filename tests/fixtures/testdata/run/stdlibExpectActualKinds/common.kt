package kinds

expect class Box(n: Int = 1) {
    val n: Int
    val String.width: Int
    fun get(i: Int = 0): Text
}
expect class Text
expect enum class Mode { ON, OFF }
expect fun over(a: Int): Text
expect fun over(a: String): Int
expect fun String.over(a: Int): Int
expect fun <T> over(a: T, b: List<T>): T
expect val size: Int
expect val String.size: Int
expect val Int.size: Int
expect val lazily: Box

class Use(val box: Box, val text: Text) {
    fun width() = with(box) { "four".width }
}
fun count(): Int = Box().n + size + "abc".size + 5.size + lazily.n + "x".over(3) + over("yy")
fun mode() = Mode.ON
