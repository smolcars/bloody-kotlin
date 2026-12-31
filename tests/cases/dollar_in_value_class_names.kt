// A `$` in the name of a value class is in the text that the names of functions have a hash of.
// FILE: lib/Lib.kt
package l
class `Out$er` { @JvmInline value class In(val v: String) }
@JvmInline value class `K$L`(val v: String)
@JvmInline value class `$`(val v: String)
@JvmInline value class `X$`(val v: Int)
@JvmInline value class `$X`(val v: Int)
@JvmInline value class `A$$B`(val v: Int)
class G<T>
class O { @JvmInline value class In(val v: String); class `P$Q` { @JvmInline value class In(val v: String) } }
fun k(x: `K$L`) = x.v
fun k(x: `$`) = x.v
fun k(x: `X$`) = x.v
fun k(x: `$X`) = x.v
fun k(x: `A$$B`) = x.v
fun k(x: O.In) = x.v
fun k(x: O.`P$Q`.In) = x.v
fun k(x: `Out$er`.In) = x.v
fun k(x: `K$L`?) = x?.v
fun k(x: `K$L`, y: `Out$er`) = x.v
fun k(x: O.In, y: G<`K$L`>) = x.v
fun k(x: O.In, y: `Out$er`.In) = x.v
class R { fun r(): `K$L` = `K$L`("a"); fun O.In.r(): `X$` = `X$`(1) ; val p: `K$L` = `K$L`("p"); var q: `Out$er`.In = `Out$er`.In("") }
interface Get<T> { fun get(x: T): String }
class GetK : Get<`K$L`> { override fun get(x: `K$L`) = x.v }
// FILE: Main.kt
import l.*
class Mine : Get<`Out$er`.In> { override fun get(x: `Out$er`.In) = "mine" + x.v }
fun <T> get(g: Get<T>, x: T) = g.get(x)
fun main() {
  println(k(`K$L`("a")) + k(`$`("b")) + k(`X$`(1)) + k(`$X`(2)) + k(`A$$B`(3)) + k(O.In("c")) + k(O.`P$Q`.In("d")) + k(`Out$er`.In("e")))
  println(k(null as `K$L`?) + k(`K$L`("a"), `Out$er`()) + k(O.In("c"), G<`K$L`>()) + k(O.In("c"), `Out$er`.In("e")))
  val r = R(); println(r.r().v + with(r) { O.In("x").r().v } + r.p.v + r.q.v); r.q = `Out$er`.In("q"); println(r.q)
  println(GetK().get(`K$L`("g")) + get(GetK(), `K$L`("h")) + get(Mine(), `Out$er`.In("i")))
  for (c in listOf("LibKt", "R", "GetK")) println(Class.forName("l.$c").declaredMethods.map { it.name }.sorted())
}
