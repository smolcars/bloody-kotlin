// The local function's method is in the interface, which the object expression's class calls it in.
interface I {
    fun f(): Int {
        fun g(x: Int) = x + 1
        return object { fun h() = g(2) }.h() + listOf(1, 2).map { g(it) }.sum()
    }
}

fun main() = println(object : I {}.f())
