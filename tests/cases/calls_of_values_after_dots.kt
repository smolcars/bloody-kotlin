// What is called after a dot can be any expression.
fun f(text: String): Int.() -> Unit = { println("$text $this") }

fun main() {
    1.if (true) { f("a") } else { f("b") }()
    2.(f("c"))()
    3.when { else -> f("d") }()
}
