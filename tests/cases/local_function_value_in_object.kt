fun interface L { fun on(a: String) }
inline fun g(crossinline on: (String) -> Unit): L = object : L { override fun on(a: String) { if (a.length < 3) runCatching { on(a + "x") } } }
fun g2(on: (String) -> Unit): L = object : L { override fun on(a: String) { if (a.length < 3) runCatching { on(a + "x") } } }
fun g3(on: (String) -> Unit): L = object : L { override fun on(a: String) { if (a.length < 3) run { on(a + "x") } } }
fun g4(on: (String) -> Unit): L = object : L { override fun on(a: String) { if (a.length < 3) on(a + "x") } }
inline fun g5(crossinline on: (String) -> Unit): L = object : L { override fun on(a: String) { if (a.length < 3) on(a + "x") } }
fun g6(on: (String) -> Unit): L { class X : L { override fun on(a: String) { if (a.length < 3) listOf(1).forEach { on(a + "x") } } }; return X() }
fun main() {
  g { println("1 $it") }.on("a"); g2 { println("2 $it") }.on("a"); g3 { println("3 $it") }.on("a"); g4 { println("4 $it") }.on("a"); g5 { println("5 $it") }.on("a"); g6 { println("6 $it") }.on("a")
}
