// The type arguments of a safe call of a value, or of an inner class's constructor, are its own.
class Make { operator fun <T> invoke(x: T): List<T> = listOf(x) }
class P(val f: Make, val g: Make?)
class Named { operator fun <A, B> invoke(a: A, b: B): Pair<A, B> = a to b }
operator fun <T> String.invoke(x: T): List<T> = listOf(x)
class O<A>(val a: A) { inner class K<T>(val x: T, val y: T); inner class M(val x: A) }
class Q(val n: Named, val s: String)
fun a(p: P?): List<Long>? = p?.f<Long>(3)
fun on(x: List<Long>?) = println("long $x")
fun on(x: Any?) = println("any $x")
fun show(x: Any?) { println("$x ${(x as? List<*>)?.first()?.let { v -> (v as Any).javaClass }}") }
fun <T> id(x: T): T = x
fun main() {
  val p = P(Make(), Make()); val none: P? = null
  show(a(p)); show(a(null))
  val q: P? = p
  show(q?.f<Any>(3)); show(q?.f<Long>(3)); show(none?.f<Long>(3))
  show(q?.f<Long>(3)?.map { it + 1L })
  on(q?.f<Long>(3)); on(q?.f<Int>(3)); on(id(q?.f<Long>(3)))
  val k: Q? = Q(Named(), "s")
  val r = k?.n<Long, Byte>(1, 2); println("${r?.first?.let { v -> (v as Any).javaClass }} ${r?.second?.let { v -> (v as Any).javaClass }}")
  val r2 = k?.n<Long, Any>(b = 2, a = 1); println("${r2?.first?.let { v -> (v as Any).javaClass }} ${r2?.second?.let { v -> (v as Any).javaClass }}")
  show(k?.s<Long>(5))
  val o: O<String>? = O("o")
  val i = o?.K<Long>(3, 4); println("${i?.x?.let { v -> (v as Any).javaClass }} ${i?.y}")
  val j: O<String>.K<Any>? = o?.K<Any>(3, "b"); println("${j?.x?.let { v -> (v as Any).javaClass }} ${j?.y}")
  println(o?.M("z")?.x)
  println(o?.K<_>(3, 4)?.x)
  show(q?.f<Long>(if (none == null) 1 else 2))
}
