// An overload is chosen for each call without checking its argument again. If each level did, this
// would take minutes.

fun <T> id(x: T): T = x
fun f(x: Long): Long = x + 1
fun f(x: String): String = x
fun <T> g(x: List<T>): T = x[0]
fun <T : Number> g(x: T): T = x

fun main() {
    println(f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(f(1)))))))))))))))))))))))
    println(g(g(g(g(g(g(g(g(g(g(g(g(g(g(g(g(g(g(g(g(g(g(1)))))))))))))))))))))))
    println(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(f(id(1)))))))))))))))))))))))))))))))))))))))))))))
    println(f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) f(if (true) 1 else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2) else 2))
}
