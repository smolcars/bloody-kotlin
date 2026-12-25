fun a(n: Int, x: ((String) -> Int)?) = "a " + x?.invoke("abc")
fun a(s: String, x: (() -> Int)?) = "z " + x?.invoke()
fun b(n: Int, x: (String) -> Int) = "b " + x("abc")
fun b(n: Int, x: String?) = "str"
fun <T> c(a: T, x: ((T) -> Int)?) = "c " + x?.invoke(a)
fun c(a: Int, x: String?) = "str"
fun h(a: Int, x: () -> Unit) = "h"
fun h(a: String, x: () -> Unit) = "hz"
fun <T> items(l: List<T>, key: ((T) -> Any)? = null, c: (T) -> Unit) {
    l.forEach { println(key?.invoke(it)); c(it) }
}
val g: (String) -> Int = { 9 }
val n: ((String) -> Int)? = { 10 }
fun main() {
    val t = System.nanoTime() > 0
    println(a(1, if (t) { { it.length } } else null))
    println(a(1, when { t -> { { s -> s.length + 1 } }; else -> { null } }))
    println(a("", if (t) null else { { 1 } }))
    println(a(1, if (!t) { { it.length } } else n))
    println(b(1, if (n != null) n else { { it.length } }))
    println(b(1, if (!t) { { it.length } } else g))
    println(b(1, if (t) { val k = 2; { it.length + k } } else g))
    println(c("abc", if (t) { { it.length } } else null))
    println(h(1, if (t) { { println("q") } } else { { } }))
    items(listOf("abc"), key = if (t) { { it.length } } else null) { println(it.uppercase()) }
}
