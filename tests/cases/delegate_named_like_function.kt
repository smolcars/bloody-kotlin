import kotlin.reflect.KProperty
class D<T>(val v: T) { operator fun getValue(r: Any?, p: KProperty<*>): T = v }
fun <T> router(f: () -> T) = D(f())
val top by top("t")
fun top(s: String) = D(s)
class Host {
  private val router by router { 1 }
  val m by m()
  fun m() = D("m")
  val e by e()
  val z by lazy { z() }
  fun z() = "z"
  val plain = plain()
  fun plain() = "plain"
  val g: String get() = g()
  fun g() = "g"
  val c by D(c())
  fun c() = "c"
  val i = object { val q = q() }.q
  fun q() = "q"
  fun go() = listOf(router, m, e, z, plain, g, c, i)
}
fun Any.e() = D("e")
fun main() { println(Host().go()); println(top); val loc by D(loc()); println(loc); val lazyLoc = lazyLoc(); println(lazyLoc) }
fun loc() = "loc"
fun lazyLoc() = "ll"
