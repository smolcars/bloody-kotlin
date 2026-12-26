// REJECT: Expecting a class body
interface I { val id: Int get() = 5 }
fun main() {
    val x = object : I
    println(x.id)
}
