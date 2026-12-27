// The type arguments of `Unit` make the compiler read this file with its second parser.
// REJECT: no type arguments expected
fun f(): Int.() -> Unit = { println(Unit<Int>) }

fun main() {
    1.when { else -> f() }<Int>()
}
