// REJECT: inferred type is Long but Int was expected
fun main() {
    val x: Int = -(-2147483648)
    println(x)
}
