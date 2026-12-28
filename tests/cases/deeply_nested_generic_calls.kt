// A nested call is solved once, with the call around it, so that the time doesn't grow
// exponentially with the depth.

inline fun <reified T> log(x: T): T {
    print("${T::class.simpleName} ")
    return x
}
fun <T> id(x: T): T = x
fun <T> two(a: T, b: T): List<T> = listOf(a, b)

fun main() {
    val c = "".isEmpty()
    val calls = id(id(id(id(id(id(id(id(id(id(id(id(id(id(id(id(id(id(id(id(id(id(id(id(1L))))))))))))))))))))))))
    println(calls)
    val branches = id(if (c) id(id(if (c) id(id(if (c) id(id(if (c) id(id(if (c) id(id(if (c) id(log(1) ?: log(0)) else null) ?: log(2)) else null) ?: log(4)) else null) ?: log(6)) else null) ?: log(8)) else null) ?: log(10)) else null)
    println(branches)
    val lists = id(id(id(id(id(id(id(id(id(two(log(1), 7L))))))))))
    println(lists)
    val tree = (if (c) (if (c) (if (c) (if (c) (if (c) (if (c) (if (c) (if (c) (if (c) (if (c) (if (c) (if (c) log(1) else log(0)) else log(1)) else log(2)) else log(3)) else log(4)) else log(5)) else log(6)) else log(7)) else log(8)) else log(9)) else log(10)) else log(11))
    println(tree)
    val long: Long? = id(if (c) id(id(if (c) id(id(if (c) id(id(if (c) id(id(if (c) id(id(if (c) id(log(1) ?: log(0)) else 5L) ?: log(2)) else 5L) ?: log(4)) else 5L) ?: log(6)) else 5L) ?: log(8)) else 5L) ?: log(10)) else 5L)
    println(long)
}
