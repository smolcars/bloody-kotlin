class V(val f: (String) -> String, val g: (Int, Int) -> Int, val h: Int) {
  fun f(a: Int) = "fun $a"
  fun g(a: Int) = a
  fun h(a: Int) = a + h
}
class G<T>(val t: T, val k: (T) -> String) { fun k() = "fun k"; fun k(a: Int, b: Int) = "two" }
fun main() {
  val v = V({ "prop $it" }, { a, b -> a * b }, 5)
  println(v.f("s")); println(v.f(1)); println(v.g(2, 3)); println(v.g(4)); println(v.h(1))
  val g = G("t") { "k:$it" }
  println(g.k()); println(g.k("z")); println(g.k(1, 2)); println(g.k(g.t))
  val n: V? = v
  println(n?.f("n")); println(n?.f(3)); println(n?.g(3, 3))
}
