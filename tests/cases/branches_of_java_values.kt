// The get of a Java List<Int> is an Int!, and so is a branch with it: it goes where an Int or an Int? is needed.
fun f(c: Boolean) {
    val list = java.util.Collections.singletonList<Int>(5)
    val a = if (c) try { list.get(0) } finally { println("got") } else 2
    val x: Int = a
    val y: Int? = a
    println(x + 1L + (y ?: 0))
    val b = if (c) (if (!c) 3 else list.get(0)) else "s"
    println(b.hashCode())
}
fun main() { f(true); f(false) }
