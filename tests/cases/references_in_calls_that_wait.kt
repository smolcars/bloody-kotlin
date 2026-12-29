class Box<T>(var v: T) { override fun toString() = "Box($v)" }
fun <T, R> conv(x: T, f: (T) -> R): R = f(x)
fun <T> wrap(x: T): List<T> = listOf(x)
fun <T> later(f: () -> T): T = f()
fun over(x: Int): String = "int$x"
fun over(x: String): Int = x.length
fun main() {
    val a: Box<List<Any>> = Box(conv(1, ::wrap)); a.v = listOf("x"); println(a)
    val b: (Int) -> List<Any> = later { ::wrap }; println(b(3))
    val c: (Int) -> String = later { ::over }; println(c(3))
    val d: Box<(String) -> Int> = later { Box(::over) }; println(d.v("abc"))
    val e: Box<(String) -> List<String>> = Box(::wrap); println(e.v("w"))
    val f: List<(Int) -> String> = listOf(::over, { "l$it" }); println(f.map { it(4) })
    val g: (Int) -> String = if (a.v.isEmpty()) ::over else later { ::over }; println(g(5))
    println(conv(later { 1 }, ::over)); println(later { conv("four", ::over) })
    val h: Box<Box<List<Any>>> = Box(later { Box(conv(1, ::wrap)) }); println(h)
}
