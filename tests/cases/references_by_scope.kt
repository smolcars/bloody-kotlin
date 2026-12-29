// A callable reference means the function of the innermost scope that has one that fits, also one that fits with its default values.
fun bar(): Int = 0
fun baz(x: Int): String = "outer"
fun qux(): String = "outer"
fun <T> foo(f: () -> T): T = f()
fun <T> fee(x: Int, f: (Int) -> T): T = f(x)
fun <T> id(x: T): T = x
fun <T> pair(x: T, y: T): List<T> = listOf(x, y)
fun unit(f: () -> Unit) = f()
class Ep { fun name2() = "n"; val v = 3; fun one() = 1; fun two(x: Int = 7) = x }
object Scope {
  fun bar(x: Int = 0): String = "inner$x"
  fun baz(x: Any): String = "inner"
  fun qux(x: Int): String = "inner"
  fun only(x: Int, y: Int = 2) = x + y
  object Nested {
    fun bar(a: String = "d"): Double = 1.5
    fun baz(x: Number) = "nested"
    fun test() { println(foo(::bar)); println(fee(1, ::baz)); println(foo(::qux)); println(fee(1, ::only)); println(fee(2, ::qux)) }
  }
  fun test() {
    println(foo(::bar)); println(foo(Scope::bar)); println(fee(1, ::baz)); println(foo(::qux)); println(fee(1, ::qux)); println(fee(1, ::only))
    println(id(::only).name); println(id(::only)(1, 5)); println(pair(::only, ::only).size)
  }
}
fun main() {
  println(foo(::bar)); println(fee(1, ::baz)); println(foo(::qux)); Scope.test(); Scope.Nested.test()
  val e = Ep(); println(foo(e::name2)); println(foo(e::v)); println(foo(e::two)); println(pair(e::one, e::two).size)
  with(e) { println(foo(::name2)); println(foo(::one)); println(foo(::two)) }
  fun qux() = "local"
  println(foo(::qux)); println(id(::qux).name)
}
