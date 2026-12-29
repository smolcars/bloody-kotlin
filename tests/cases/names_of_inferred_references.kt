// A reference keeps its name through calls that infer its type.
import kotlin.reflect.*
class Ep(val published: Long?, val added: Long) { fun f() = 1; fun name2() = "n" }
fun a(x: Int) = x + 1
fun b(x: Int) = x + 2
fun s(x: Int) = "s"
fun <T> id(x: T): T = x
fun <T> two(x: T, y: T): T = x
fun main() {
  println(id(::a).name)
  println(listOf(::a)[0].name)
  q(false, Ep(1, 2))
}
fun q(c: Boolean, ep: Ep) {
  println(listOf(Ep::f)[0].name)
  println(two(::a, ::b).name)
  println(two(::a, ::s).name)
  println(two(Ep::f, Ep::name2).name)
  println(two(Ep::added, Ep::published).name)
  println(two(ep::f, ep::name2).name)
  println(two(Ep::added, Ep::f)(ep))
  println(two(Ep::added, Ep::f).name)
  println(mapOf("a" to ::a).values.first().name)
  val f = if (c) ::a else ::b; println(f.name)
  println(listOf(::a, ::b).first().name)
  val l: List<KFunction1<Int, Int>> = listOf(::a, ::b)
  val m: List<(Int) -> Int> = listOf(::a, ::b)
  val n: List<KFunction<*>> = listOf(::a, ::s)
  println(id(id(::a)).name)
  println(listOf(::a, { x: Int -> x })[0](1))
  println((::a).let { it.name })
  println(id(::Ep).name)
}
