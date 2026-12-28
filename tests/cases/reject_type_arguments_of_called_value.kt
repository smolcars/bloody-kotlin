// The old parser couldn't read the type arguments of `Unit`.
// REJECT: no type arguments expected
fun f(): Int.() -> Unit = { println(Unit<Int>) }

fun main() {
    1.when { else -> f() }<Int>()
}
