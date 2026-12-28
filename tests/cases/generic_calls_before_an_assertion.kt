// A generic call in branches before a !! is inferred from what the operator expects.
@Suppress("UNCHECKED_CAST")
fun <T> box(x: Any): T? = x as? T

fun main() {
    for (c in listOf(true, false)) {
        println("a" + (if (c) box("b") else box("c"))!!)
        println("a" < (box("b") ?: box("c"))!!)
        println((if (c) box(3L) else box(50L))!! in 1L..10L)
        println((if (c) box(3) else box(50))!! in 1..10)
        println(false < (if (c) box(true) else box(false))!!)
        println('a' < (if (c) box('b') else box('a'))!!)
        println((1..(if (c) box(3) else box(5))!!).last)
    }
}
