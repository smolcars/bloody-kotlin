// kotlinc: -Xmulti-platform -Xcommon-sources=stdlibExpectActualKinds/common.kt
package kinds

actual class Box actual constructor(n: Int) {
    actual val n: Int = n
    actual val String.width: Int get() = length + n
    actual fun get(i: Int): Text = Text("$n/$i")
    fun more() = "more"
}
actual typealias Text = java.lang.StringBuilder
actual enum class Mode { ON, OFF }
actual fun over(a: Int): Text = Text("over $a")
actual fun over(a: String): Int = a.length
actual fun String.over(a: Int): Int = a * 10
actual fun <T> over(a: T, b: List<T>): T = b.firstOrNull() ?: a
actual val size: Int = 100
actual val String.size: Int get() = length
actual val Int.size: Int get() = this
actual val lazily: Box by lazy { Box(1000) }

fun main() {
    println(count())
    println(Use(Box(2), over(7)).width())
    println("${Box().get()} ${Box(3).get(4)} ${over(7)} ${over("a", listOf("b"))} ${Box().more()} ${mode()}")
}
