import kotlin.coroutines.*
class Impl : l.Db() { override fun go() { val d = object : l.Db.Del() { override fun open() { val c: List<String>? = mCb; mD = "x"; println(c); println(mD) } }; d.open() } }
fun main() { Impl().go(); val s = Sub(); s.direct(); s.lambdas(); println(s.obj()); s.In().go(); Sub.Nest().go(s); Sub.go(s); println(Msg(5).hashCode()); println(Msg(5).also { it.hashCode() }.twice()); start { s.sus() }; println("$plain $hidden") }
var plain = "top"; val hidden = "top"
fun call(f: () -> Unit) = f()
inline fun inl(f: () -> Unit) = f()
fun start(f: suspend () -> Any?) = f.startCoroutine(Continuation(EmptyCoroutineContext) { println(it) })
class Msg(val x: Int) : l.Message<Int>(x) {
  override fun hashCode(): Int { var r = super.hashCode; if (r == 0) { r = x * 37; super.hashCode = r }; return r }
  fun twice(): Int { call { super.hashCode *= 2; super.hashCode++ }; return super.hashCode }
}
class Sub : l.Fields<String, Int>("t", 1) {
  fun direct() { println(plain); plain = null; println(plain?.size); vol = "v"; println(vol?.length); old += 2; old++; println(old); late = "L"; late += "x"; println(late); println(gen.length); gen = "gg"; println(gen); println(num + 1); num = 5; println(num); println(wide++); println(wide); println(hidden); println(STATIC); println(CONST); fix.add(2); println(fix) }
  fun lambdas() {
    call { plain = listOf("b"); println(plain); vol += "w"; println(vol); old -= 1; println(--old); late += "y"; println(late); gen += "h"; println(gen.length); num++; num *= 3; println(num); wide += 4; println(wide--); println(fix.size); println(hidden); STATIC = 4; STATIC++; println(STATIC); println(CONST) }
    call { inl { println(old); old = 8 }; viaInline { println(it) }; val ref = ::old; ref.set(4); println(ref.get()); println(this::gen.get()); println(fn(2)); println(fn()) }
  }
  fun obj() = object { val seen = old; override fun toString(): String { old *= 2; this@Sub.wide--; gen = "o"; return "$seen $old $wide $gen $num $late" } }.toString()
  inner class In { fun go() { println(old); this@Sub.old = 9; println(super@Sub.old); super@Sub.old += 1; vol = "in"; println(vol) } }
  class Nest { fun go(s: Sub) { s.old -= 3; println(s.old); println(s.gen); println(s.fn(3)) } }
  companion object { fun go(s: Sub) { s.old = 13; println(s.old); println(s.num) } }
  suspend fun sus(): Int { val f: suspend () -> Unit = { old = 6; println(old) }; f(); return old }
}
// FILE: lib/Lib.kt
package l
abstract class Db { @Suppress("X") @Deprecated("Will be hidden") @JvmField protected var mCb: List<String>? = listOf("a"); @Volatile @JvmField @Deprecated("w") protected var mD: String? = null; abstract fun go(); abstract class Del { abstract fun open() } }
abstract class Message<T>(val t: T) { @Transient @JvmField protected var hashCode: Int = 0 }
open class Fields<T, N>(@JvmField protected var gen: T, @JvmField protected var num: N) {
  @JvmField protected var plain: List<String>? = listOf("a"); @Volatile @JvmField protected var vol: String? = null; @Deprecated("w") @JvmField protected var old: Int = 1; protected lateinit var late: String
  @JvmField protected var wide = 7L; @JvmField protected val fix = mutableListOf(1); @Deprecated("h", level = DeprecationLevel.HIDDEN) @JvmField protected var hidden: Int = 3
  protected fun fn(a: Int = 5) = a + old
  protected inline fun viaInline(g: (Int) -> Unit) { g(old); old++; g(fn(1)) }
  companion object { @JvmField protected var STATIC = 2; protected const val CONST = 3 }
}
