// REJECT: inapplicable candidate: ::top
val top = 1
fun s(g: suspend () -> Int) {}
fun main() = s(::top)
