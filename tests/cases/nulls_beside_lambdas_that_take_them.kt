fun <T> same(f: (T) -> Unit, g: () -> T) { f(g()) }
fun <T> id(x: T): T = x
fun <T : Any> sure(x: T?): T = x!!
fun <T> pair(a: T, b: T): List<T> = listOf(a, b)
fun <T> later(f: () -> T): T = f()
fun <T> orElse(a: T?, b: () -> T): T = a ?: b()
class Box<T>(val v: T)
fun smart(s: String?) {
    if (s != null) same({ x: String -> println(x) }, { s })
    if (s == null) return
    same({ x: String -> println(x) }, { id(s) })
    same({ x: List<String> -> println(x) }, { listOf(s) })
}
fun operators(n: Int?, l: Long?): String {
    if ({ n }.let { it() } in 0..2) return "in"
    if (later { n } == 3) return "three"
    if (later { l } != null) return "long"
    return "none"
}
fun <T> generic(x: T, y: T?) {
    same({ a: T? -> println(a) }, { y })
    same({ a: Any? -> println(a) }, { x })
}
fun <T : Any> bounded(y: T?) { same({ a: T -> println(a) }, { y!! }); println(sure(y)) }
fun main() {
    smart("a"); println(operators(1, null)); println(operators(3, null)); println(operators(9, 1)); generic(1, null); bounded("b")
    same({ x: String? -> println(x) }, { null })
    same({ x: List<Int?> -> println(x) }, { listOf(1, null) })
    same({ x: String -> println(x) }, { orElse(null) { "c" } })
    same({ x: Int -> println(x) }, { listOf(1, null).filterNotNull().first() })
    same({ x: String -> println(x) }, { System.getProperty("java.version")!!.take(0) })
    same({ x: String -> println(x.take(0)) }, { System.getProperty("java.version") })
    same({ x: Int -> println(x) }, { mapOf("a" to 1)["a"] ?: 0 })
    same({ x: String -> println(x) }, { later { val s: String? = "d"; s ?: "e" } })
    val b: Box<String?> = Box(null); println(b.v)
    val m: Map<String, Int?> = mapOf("a" to null); println(m)
    println(pair(null, "f")); println(pair<String?>("g", null))
}
