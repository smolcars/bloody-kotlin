// REJECT: none of the 2 candidates for 'a' takes (Char)
// The last call of a lambda is wrong, though its result is dropped.
fun <T> id(x: T): T = x
fun a(x: Long) {}
fun a(x: String) {}
fun <T> g(x: T, y: Long): T = x
fun <T> g(x: T, y: String): T = x
fun <T : Number> g5(x: Long): T? = null
fun <T : Number> g5(x: Any): T? = null
fun <T> g6(x: Long): T? = null
fun <T> g6(x: Any): T? = null
fun <T : Number> g0(x: Long): T = TODO()
fun <T : Number> g0(x: Any): T = TODO()
fun unit(f: () -> Unit) = f()
fun <T> need(): T = TODO()
fun main() {
  unit { a(id('c')) }
  unit { g(1, id('c')) }
  unit { g(need(), id(3)) }
  unit { g(nope, id(3)) }
  unit { a(id(3), id(4)) }
  unit { g<String>(1, id(3)) }
  unit { a(need()) }
  unit { g5(id(3)) }
  unit { g6(id(3)) }
  unit { g0(id(3)) }
}
