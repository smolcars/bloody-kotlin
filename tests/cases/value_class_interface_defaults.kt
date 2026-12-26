import l.*
import kotlin.coroutines.CoroutineContext

// A value class inherits its interfaces' default members, called on it and through them.
@JvmInline value class El(val k: Int) : CoroutineContext.Element { override val key get() = K; companion object K : CoroutineContext.Key<El> }
interface G<T> { fun f(t: T): String = "G$t"; val p: T?  get() = null; fun <R> g(r: R, t: T): List<R> = listOf(r); fun many(vararg x: String, y: Long = 3): Int = x.size; fun z(q: Int = 2) = q }
@JvmInline value class VG(@get:A(1) @A(2) @field:A(3) val i: Int) : G<String>, D { @A(7) constructor(@A(8) s: String) : this(s.length); val self: VG get() = this }
@JvmInline value class VI(val s: String) : G<Int>
@A class W<T>(val t: T)
fun main() {
  val v = VG(3); println(v.f("a")); println(v.p); println(v.g(1, "x")); println(v.many("a", "b")); println(v.d("q")); println(v.e); println(v.z()); println(v.dd())
  val g: G<String> = v; println(g.f("b")); println(g.g("r", "s")); println(g.z()); println(g.p)
  println(VI("s").f(4)); val gi: G<Int> = VI("t"); println(gi.f(5)); println(VI("u").g("k", 1))
  println((v as D).d("z")); println(El(3)[El]?.k); println((El(1) + El(2)).fold(0) { a, _ -> a + 1 }); println(El(1).minusKey(El))
  for (c in listOf(VG::class.java, VI::class.java)) println(c.declaredMethods.filter { !it.isSynthetic }.map { it.name + it.parameterTypes.map { p -> p.simpleName } + it.modifiers }.sorted())
}
// FILE: lib/L.kt
package l
annotation class A(val n: Int = 0)
interface D { @A(1) fun d(@A(2) x: String): String? = "d$x"; @get:A(3) val e: Int get() = 5; fun dd(n: Int = 4): Int = n }
@JvmInline value class LV(val i: Int) : D
fun lv() = LV(3)
