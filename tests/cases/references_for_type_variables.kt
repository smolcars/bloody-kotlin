// A callable reference that is passed for a type variable has its own type, which has a name.
class Ep(val published: Long?, val added: Long) { fun f() = 1; fun name2() = "n" }
fun a(x: Int) = x + 1
fun b(x: Int) = x + 2
fun o(x: Int) = "int"
fun o(x: String) = "string"
fun <T> id(x: T): T = x
fun <T, R> ap(x: T, f: (T) -> R): R = f(x)
fun <A, B, C> comp(f: (A) -> B, g: (B) -> C): (A) -> C = { g(f(it)) }
fun take(f: (Int) -> String) = f(1)
fun <T> pick(c: Boolean, x: T, y: T): T = if (c) x else y
fun p(f: (Int) -> Int) = "fi"
@JvmName("ps") fun p(f: (String) -> Int) = "fs"
fun p(f: Any) = "any"
fun main() {
  println(listOf(::a, ::b).map { it(1) })
  for (f in listOf(::a, ::b)) println(f.name)
  val eps = listOf(Ep(3, 1), Ep(2, 5), Ep(2, 4))
  println(eps.sortedWith(compareBy(Ep::published, Ep::added)).map { it.added })
  println(eps.map(Ep::added)); println(eps.map(Ep::f)); println(eps.associateBy(Ep::added, Ep::f))
  println(ap(1, ::o)); println(ap("s", ::o)); println(take(::o))
  println(comp(::a, ::b)(1)); println(comp(Ep::f, ::a)(eps[0]))
  println(comp(::a, ::o)(1))
  println(p(::a)); println(p(String::length))
  println(pick(true, ::a, ::b)(1))
  val g: (Int) -> String = id(::o); println(g(2))
  val h: (String) -> String = pick(false, ::o, ::o); println(h("x"))
  val i = if (g(1) == "int") ::a else ::b; println(i(1)); println(i.name)
  println(mapOf("a" to ::a, "b" to ::b).values.map { it.name })
  println(listOf(Ep::published, Ep::added).map { it.get(eps[0]) })
  println(listOf(1, 2).fold(0, Int::plus)); println(listOf("1").map(String::toInt).sumOf(::a))
  println(eps.map(Ep::name2).map(String::length)); println(eps.maxOf(Ep::added))
  println(run { ::a }(1)); println(eps.minByOrNull(Ep::added)?.f())
  println(listOf("a").map(::StringBuilder).joinToString()); println(listOf(3).map(::id))
}
