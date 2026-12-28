// REJECT: null
fun count(vararg xs: String) = xs.size
fun f(args: Array<String>?) = count(*(args ?: null))
fun main() { println(f(null)) }
