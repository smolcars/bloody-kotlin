// The same for functions that return their type parameter, which is a `Unit` if the arguments let it.
fun <T> id(x: T): T = x
fun <T> orNull(x: T): T? = x
fun <T> g2(x: T, y: Long): T { println("g2L $x $y"); return x }
fun <T> g2(x: T, y: Any): List<T> { println("g2A"); return listOf(x) }
fun <T> g3(y: Long, f: () -> T): T { println("g3L"); return f() }
fun <T> g3(y: Any, f: () -> T): T { println("g3A"); return f() }
fun <T> g4(x: T?, y: Long): T? { println("g4L $x"); return x }
fun <T> g4(x: T?, y: Any): T? { println("g4A"); return x }
fun <T : Number> g5(x: Long): T? { println("g5L"); return null }
fun <T : Number> g5(x: Any): T? { println("g5A"); return null }
fun <T> g6(x: Long): T? { println("g6L"); return null }
fun <T> g6(x: Any): T? { println("g6A"); return null }
fun <T : Any> g7(x: Long, y: T): T { println("g7L $y"); return y }
fun <T : Any> g7(x: Any, y: T): T { println("g7A"); return y }
fun <T, R> T.g8(x: Long, y: R): R { println("g8L $this $y"); return y }
fun <T, R> T.g8(x: Any, y: R): R { println("g8A"); return y }
fun <T> g9(x: Long): T { println("g9L"); @Suppress("UNCHECKED_CAST") return Unit as T }
fun <T> g9(x: Any): T { println("g9A"); @Suppress("UNCHECKED_CAST") return Unit as T }
fun unit(f: () -> Unit) = f()
fun main() {
  unit { g2(1, orNull(3) ?: 4) }; unit { g2(id("s"), id(3)) }; unit { g2(orNull(1) ?: 2L, id(3)) }; unit { g2(Unit, id(3)) }
  unit { g3(3) { 4 } }; unit { g3(id(3)) { "x" } }; unit { g4(null, id(3)) }; unit { g4(id(5), id(3)) };
  unit { g9(id(3)) }; unit { g9(orNull(3) ?: 4) }; unit { g7(id(3), id("y")) }; unit { g7(id(3), orNull(3) ?: 4L) }; unit { 1.g8(id(3), id(2)) }; unit { id(1).g8(id(3), orNull(2) ?: 3L) }; unit { g2(g2(1, id(3)), id(3)) }
  unit { g2(listOf(id(1)), id(3)).size }; unit { orNull("n")?.g8(id(3), id('c')) }
}
