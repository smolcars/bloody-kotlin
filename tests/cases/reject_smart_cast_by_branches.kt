// REJECT: length
// The if is an Any, as expected of it, so x is no String.
fun main() {
    val x: Any = if (System.nanoTime() > 0) "abc" else "de"
    println(x.length)
}
