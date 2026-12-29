// CASE: in lambdas that inline functions put into objects
// FILE: lib/Lib.kt
package lib
interface Named { fun name(): String }
open class Root { protected open fun up() = "root" }
open class Base : Root() {
    protected fun h(n: Int = 7) = n
    protected val w = 8
    protected var v = 1
    @JvmField protected var field = 10
    protected fun String.ext() = "$this!"
    protected suspend fun later() = "later"
    override fun up() = "base"
    companion object {
        @JvmStatic protected val p = 1
        @JvmStatic protected var q = 2
        @JvmStatic protected fun f(n: Int = 5) = n
        @JvmStatic protected fun String.e(a: Int, b: Long) = "$this$a$b"
    }
}
inline fun make(crossinline b: () -> Any): Any = object { override fun toString() = "<${b()}>" }
// FILE: Main.kt
import lib.*
import kotlin.coroutines.*

inline fun plain(crossinline b: () -> Any): Any = object { override fun toString() = "[${b()}]" }
inline fun nested(crossinline b: () -> Any): Any = object { override fun toString() = { "(${b()})" }() }
inline fun twice(crossinline b: () -> Any): Any = plain { "${b()}${nested { b() }}" }
inline fun waits(crossinline b: suspend () -> Any): Any {
    var result: Any = "none"
    val block: suspend () -> Unit = { result = b() }
    block.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
    return result
}
class Host { inline fun member(crossinline b: () -> Any): Any = object : Named { override fun name() = "{${b()}}"; override fun toString() = name() } }

class Sub : Base() {
    override fun up() = "sub"
    fun members() {
        println(plain { h() }); println(plain { h(2) + w }); println(plain { v += 3; v++; v }); println(plain { field += 2; field })
        println(plain { "x".ext() }); println(plain { super.up() + up() }); println(plain { listOf(1, 2).map { it + h(it) } })
    }
    fun statics() {
        println(plain { p }); println(plain { q++; q += 2; q }); println(plain { f() + f(3) }); println(plain { "a".e(p, 2L) })
        println(make { "$p${q--}${f()}" + "b".e(3, 4L) })
    }
    fun inside() {
        println(nested { h() + p }); println(nested { "c".e(f(), 6L).ext() }); println(twice { v++ + q })
        println(plain { { h(4) + f(6) }() }); println(plain { object { override fun toString() = "${h(9)}${f(8)}" } }); println(Host().member { w + p })
        println(waits { later() + h() + q }); println(plain { nested { make { h() + q } } })
    }
    companion object { fun own() = plain { f(12) + p } }
    inner class Inner { fun all() = plain { h(13) + q } }
    class Nested { fun all() = plain { q } }
}
fun main() { val s = Sub(); s.members(); s.statics(); s.inside(); println(Sub.own()); println(s.Inner().all()); println(Sub.Nested().all()) }
