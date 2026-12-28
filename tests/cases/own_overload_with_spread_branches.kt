// The type that a spread's branches have depends on the function that takes them.
fun listOf(vararg x: MutableList<Any>): String = "own ${x.toList()}"
fun <T> shown(x: T): T = x

fun main() {
    val yes = true
    println(shown(listOf(*if (yes) arrayOf(mutableListOf("a")) else arrayOf(mutableListOf("b")))))
    println(shown(listOf(*arrayOf(mutableListOf("c")))))
    println(shown(listOf(*(if (yes) arrayOf(mutableListOf("d")) else null)!!)))
}
