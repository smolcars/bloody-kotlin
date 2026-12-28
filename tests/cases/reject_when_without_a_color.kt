// REJECT: exhaustive
enum class Color { RED, GREEN }
fun f(c: Color) = when (c) { Color.RED -> 1 }
fun main() { println(f(Color.RED)) }
