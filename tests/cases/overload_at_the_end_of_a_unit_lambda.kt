// A call that ends a lambda whose result is dropped is chosen like any other.
fun <T> id(x: T): T = x
fun <T> orNull(x: T): T? = x
fun a(x: Long) = println("Long")
fun a(x: Any) = println("Any")
fun n(x: Long): Int { println("nLong"); return 1 }
fun n(x: Any): String { println("nAny"); return "" }
fun <T> g(x: T): T { println("g $x"); return x }
fun <T> g2(x: T, y: Long): T { println("g2L"); return x }
fun <T> g2(x: T, y: Any): List<T> { println("g2A"); return listOf(x) }
fun one(x: Long) = println("one $x")
fun <T> mk(): T { println("mk"); @Suppress("UNCHECKED_CAST") return Unit as T }
fun <T> l(x: List<T>, y: T) = println("l $x $y")
fun unit(f: () -> Unit) = f()
fun on(f: (Int) -> Unit) = f(1)
class C { var v: Any? = null; fun s(x: Long) = apply { println("sL") }; fun s(x: Any) = apply { println("sA") } }
fun main() {
  unit { a(id(orNull(-3) ?: 0)) }; unit { a(id(3)) }; unit { a(if (id(true)) 3 else id(4)) }; unit { n(id(3)) }; unit { n(orNull(3) ?: 4) }
  unit { g(id(3)) }; unit { g2(id("s"), id(3)) }; unit { g2(1, orNull(3) ?: 4) }; unit { one(id(3)) }; unit { one(orNull(3) ?: 4) }; unit { mk() }; unit { id(mk()) }
  unit { l(listOf(id(3)), 4L) }; unit { l(emptyList(), 3) }; on { a(id(3)) }; on { it.let { x -> a(id(3)) } }; unit { C().s(id(3)).s(orNull(4) ?: 5) }
  unit { if (id(true)) a(id(3)) else n(id(3)) }; unit { val z = 3; a(id(3)); a(orNull(3) ?: 4) }; unit { return@unit a(id(3)) }; val f: () -> Unit = { a(id(3)) }; f(); val h: () -> Unit = { a(orNull(3) ?: 2) }; h()
  unit { orNull(C())?.s(id(3)) }; unit { println(id(3)) }; unit { StringBuilder().append(id("x")).append(orNull('c') ?: 'd') }; listOf(1).forEach { a(id(3)) }; run { a(id(3)) }
  unit { mutableListOf<Long>().add(id(3)) }; unit { mutableMapOf("a" to 1L).put("b", orNull(3) ?: 4) }; unit { maxOf(id(3), 4L) }; unit { Thread { a(id(3)) }.run() }
}
