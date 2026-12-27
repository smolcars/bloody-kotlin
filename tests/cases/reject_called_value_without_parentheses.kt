// REJECT: no type arguments expected for 'invoke'
fun f(): Int.() -> Unit = { println(this) }

fun main() {
    1.when { else -> f() }<Int>
}
