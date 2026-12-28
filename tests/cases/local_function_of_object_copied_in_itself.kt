// The lambda that a local function's argument inlines makes another copy of the object, whose local function is another one.
interface I { fun m(): Int }

inline fun argument(crossinline block: () -> Int): Int = object : I {
    override fun m(): Int {
        fun g(a: Int, b: Int = 1) = a + b
        return g(block())
    }
}.m()

inline fun ofThis(crossinline block: () -> Int): Int = object : I {
    val more = 5
    override fun m(): Int {
        fun g(a: Int) = a + more
        return g(block()) + g(1)
    }
}.m()

fun main() {
    println(argument { argument { 1 } })
    println(ofThis { ofThis { 1 } })
}
