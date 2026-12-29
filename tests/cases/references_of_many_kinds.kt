// References that are generic, overloaded, adapted, bound or suspend where a call infers its type variables.
import kotlin.reflect.*
class Ep(val a: Long, val b: String) { fun f() = 1; fun g(x: Int) = x; fun h(x: Int, y: String = "d") = y; var v = 1 }
fun s(x: Int) = "s"
fun t(x: Int, y: Int = 5) = x + y
fun vs(vararg x: Int) = x.size
fun over(x: Int) = "int"
fun over(x: String) = "str"
fun <T> gen(x: T): List<T> = listOf(x)
fun u(x: Int) { println("u$x") }
suspend fun sus(x: Int) = x
fun <T> id(x: T): T = x
fun <T> opt(x: T?): T? = x
fun <A, R> call(a: A, f: (A) -> R): R = f(a)
fun <A> each(a: A, f: (A) -> Unit) = f(a)
fun <R> kf(f: KFunction1<Int, R>): R = f(3)
fun <T, V> prop(p: KProperty1<T, V>, x: T): V = p.get(x)
fun <T> cmp(vararg f: (T) -> Comparable<*>?): Int = f.size
fun <T> both(a: T, b: T): List<T> = listOf(a, b)
fun main() {
  println(call(1, ::t)); println(call(2, ::vs)); println(call(3, ::over)); println(call("x", ::over)); println(call(4, ::gen))
  each(1, ::u); each(2, ::s); each("q", ::println); println(kf(::s)); println(prop(Ep::a, Ep(7, "b")))
  println(cmp(Ep::a, Ep::b)); println(id(Ep::v).name); println(id(Ep::v) is KMutableProperty1<*, *>)
  println(opt(::s)?.name); println(both(::s, ::u).map { it.name }); println(both(::s, null)[0]?.name)
  val e = Ep(1, "z"); println(id(e::g)(8)); println(both(e::f, e::a).map { it() }); println(call(1, e::h))
  println(id(::Ep)(1, "n").b); println(id(::sus).name)
  val x: (Int) -> Any = id(::s); println(x(1)); val y: Any = id(::s); println(y is KFunction<*>)
  val z: KFunction1<Int, Any> = id(::s); println(z.name); val w: Function1<Int, CharSequence>? = opt(::s); println(w!!(1))
  println(both(::s, { x: Int -> "l" })[1](1)); println(listOf(1, 2).map(::t)); println(listOf("a", "bc").map(String::length))
  println(both(Ep::a, Ep::b).map { it.name }); println(both(::s, ::t).size); println(id(::t).name); println(id(::vs).name)
  println(both(1, ::s).size); println(listOf(1, 2).associateWith(::s)); println(listOf(3, 1).sortedBy(Int::unaryMinus)); println(id(Int::toString)(4))
}
