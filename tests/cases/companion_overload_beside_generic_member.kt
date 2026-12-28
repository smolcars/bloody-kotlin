// The member's T doesn't take a String, so that the companion's function is called.

class ByText<T : Any> : Comparator<T> {
    override fun compare(a: T, b: T): Int = compare(a.toString(), b.toString())
    companion object {
        @JvmStatic fun compare(a: String, b: String): Int = a.length - b.length
    }
}

fun main() {
    println(ByText<Int>().compare(10, 5))
    println(ByText.compare("a", "bcd"))
}
