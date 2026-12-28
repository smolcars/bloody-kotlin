// REJECT: type mismatch: inferred type is
fun <T> id(x: T): T = x

fun main() {
    val x: ULong = id(1u.inv())
    println(x)
}
