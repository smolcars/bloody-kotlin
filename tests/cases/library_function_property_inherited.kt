// A function-typed property that a class inherits from a library is called
// like one of its own.
// FILE: lib/Lib.kt
package l
open class P(val plain: (Int) -> String, protected val prot: (Int) -> String)
abstract class Base<in E : Any>(protected val dispatch: suspend (E) -> Unit) {
    abstract suspend fun consume(e: E)
}
abstract class Mid(dispatch: suspend (Int) -> Unit) : Base<Int>(dispatch)
// FILE: Main.kt
import kotlin.coroutines.*
import l.*
class B(p: (Int) -> String) : P(p, p) {
    fun d() = this.plain(1)
    fun e() = plain(2)
    fun f() = this.prot(3)
    fun g() = prot(4)
    fun h() = listOf(5).map { prot(it) + plain(it) }
    inner class I { fun i() = prot(6) + this@B.prot(7) }
}
fun B.x() = plain(8)
fun P.y() = plain(9)
fun main() {
    val b = B { "<$it>" }; println(b.d() + b.e() + b.f() + b.g() + b.h() + b.I().i() + b.x() + b.y() + b.plain(10) + (b as? B)?.plain(11))
    suspend { Handler { println("dispatched $it") }.consume(12) }.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
}
class Handler(dispatch: suspend (Int) -> Unit) : Mid(dispatch) {
    override suspend fun consume(e: Int) = dispatch(e)
}
