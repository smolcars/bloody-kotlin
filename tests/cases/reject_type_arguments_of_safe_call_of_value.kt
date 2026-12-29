// REJECT: one type argument expected for 'invoke<T>'
// They are checked as those of any other call.
class Make { operator fun <T> invoke(x: T): List<T> = listOf(x) }
class P(val f: Make, val h: (Int) -> Int)
class O<A>(val a: A) { inner class K<T>(val x: T, val y: T) }
fun q(p: P?, o: O<String>?) {
  p?.f<Long>("a")
  p?.f<Long, Int>(3)
  p?.f<Nope>(3)
  p?.h<Int>(3)
  o?.K<Long>(3, "4")
  o?.K<Long, Long>(3, 4)
  val s: List<String>? = p?.f<Long>(3)
  val t: Int = p?.f<Int>(3)
}
fun main() {}
