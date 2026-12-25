// REJECT: ambigu
fun f(x: () -> Int) = "fn"; fun f(x: String) = "str"
fun main() { val c = System.nanoTime() > 0; println(f(if (c) { { 1 } } else { { 2 } })) }
