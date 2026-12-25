class Sc { fun items(n: Int, key: ((Int) -> Any)? = null, c: (Int) -> Unit) { println("n$n") } }
inline fun <T> Sc.items(l: List<T>, noinline key: ((T) -> Any)? = null, c: (T) -> Unit) { println("l${l.size}") }
inline fun <T> Sc.items(l: Array<T>, noinline key: ((T) -> Any)? = null, c: (T) -> Unit) { println("a${l.size}") }
enum class I { B, A }
class M(val l: List<String>, val n: Map<String, Int>) { fun pick(f: (String) -> Boolean) = l.filter(f); val sub get() = this }
fun f(s: String) = "s"; fun f(s: Any) = "any"
fun f(n: Int, g: () -> Unit) = "int"; fun f(n: List<Int>, g: () -> Unit) = "list"
fun g(b: Sc.() -> Unit) = Sc().b()
fun main() {
  val m = M(listOf("x", "yy"), mapOf("k" to 1))
  g {
    items(I.entries.sortedBy { it.name }) { i -> println(i) }
    items(m.sub.l.filter { it.length > 1 }.sortedBy { it }) { println(it) }
    items(m.l.size) { }
    items(m.l.sumOf { it.length }) { }
    items(m.n.map { it.key }) { println(it) }
    items(m.pick { it == "x" }) { println(it) }
    items(m.l.filter { true }.size) { }
    items(m.l.map { it }.toTypedArray()) { println(it) }
    items(m.l.count { true }, key = { it }) { }
  }
  println(f(m.l.filter { true })); println(f(m.l.joinToString { "z" })); println(f(m.l.map { it.length }) { })
}
