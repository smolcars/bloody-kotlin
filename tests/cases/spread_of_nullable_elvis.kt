// A spread argument of finished branches is an array of the parameter's type.
fun count(vararg xs: String) = xs.size
fun total(vararg xs: Int) = xs.sum()
fun main() {
    val none: Array<String>? = null; val some = arrayOf("a", "b"); val c = some.size == 2
    println(count(*(none ?: some))); println(count("x", *(if (c) some else arrayOf<String>()), "y"))
    println(total(*(if (c) intArrayOf(1, 2) else null)!!, 3))
}
