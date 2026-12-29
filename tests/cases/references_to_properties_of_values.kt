// A reference to a property of a value has the type of that property, also beside one to a function.
import kotlin.reflect.*
class Box<T>(val item: T, var n: Int) { fun one() = 1; fun item2() = item }
class Ep(val a: Long, var v: Int) { fun f() = 1; fun name2() = "n"; val String.ext get() = 3 }
object Ob { val p = "p"; var q = 2; fun p2() = "p2" }
fun <T> id(x: T): T = x
fun <T> two(x: T, y: T): T = y
fun <T> foo(f: () -> T): T = f()
fun <T> list(vararg x: T): List<T> = x.toList()
fun main() {
  val e = Ep(5, 6); val b = Box("s", 2)
  println(two(e::f, e::a)()); println(two(e::a, e::f)()); println(two(e::a, e::v)()); println(two(e::a, e::v).name)
  println(id(e::a).get()); val m = id(e::v); m.set(9); println(e.v); println(id(e::v) is KMutableProperty0<*>)
  println(list(e::f, e::a, e::v).map { it() }); println(id(b::n).get()); println(id(b::item).get()); println(foo(b::item)); println(foo(b::item2))
  println(foo(e::a)); println(foo(Ob::p)); println(id(Ob::p).name); println(two(Ob::p, Ob::p2)()); println(id(Ob::q).get())
  with(e) { println(id(::a).name); println(foo(::v)); println(two(::a, ::v).get()); println(foo(::f)) }
  val x: () -> Any = id(e::a); println(x()); val y: KProperty0<Any> = id(e::a); println(y.get())
  println("abc".run { id(::length).get() }); println(id("abc"::length).get()); println(id(listOf(1, 2)::size).get())
  println(run(e::f)); println(run(e::name2)); println(lazy(e::f).value); println(generateSequence(1) { it + 1 }.take(3).map(e.v::plus).toList())
}
