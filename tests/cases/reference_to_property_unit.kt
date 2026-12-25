// REJECT: inferred type is Int but Unit was expected
val top = 1
fun s(g: () -> Unit) {}
fun main() = s(::top)
