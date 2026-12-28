// REJECT: inferred type is UInt but Int was expected
fun main() {
    val x = if (System.nanoTime() > 0) 1u else 300
    println(x)
}
