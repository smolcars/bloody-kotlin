// CASE: members of a value class that take function types of different arity
// FILE: lib/Lib.kt
package lib
@JvmInline value class V(val s: String) {
    fun f(a: (Int) -> Int, b: () -> Int): Int = a(1) + b()
    fun g(a: (Int, Int) -> Int, b: (String) -> String): String = b("${a(1, 2)}$s")
    fun same(a: (Int) -> Int, b: (Int) -> Int): Int = a(1) + b(2)
    inline fun h(a: (Int) -> Int, b: () -> Int): Int = a(1) + b()
    suspend fun k(a: suspend (Int) -> Int, b: () -> Int): Int = a(1) + b()
    fun <T> t(a: (T) -> T, b: () -> T): T = a(b())
}
class C(val s: String) { fun f(a: (Int) -> Int, b: () -> Int): Int = a(1) + b() }
@JvmInline value class N(val n: Int) { fun f(a: (Int) -> Int, b: () -> Int): Int = a(n) + b() }
@JvmInline value class G<T>(val s: T) { fun f(a: (T) -> Int, b: () -> T): Int = a(b()) }

// FILE: Main.kt
import kotlin.coroutines.*
import lib.*
fun main() {
    println(C("c").f({ it + 1 }) { 5 })
    println(V("c").same({ it + 1 }) { 5 })
    println(V("c").f({ it + 1 }) { 5 })
    println(V("c").g({ a, b -> a + b }) { "<$it>" })
    println(V("c").h({ it + 1 }) { 5 })
    println(V("c").t({ it + "1" }) { "5" })
    var kept: Any? = null
    suspend { V("c").k({ it + 1 }) { 5 } }.startCoroutine(Continuation(EmptyCoroutineContext) { kept = it.getOrThrow() })
    println(kept)
    println(N(4).f({ it + 1 }) { 5 })
    println(G("g").f({ it.length }) { "abc" })
}

// CASE: context parameters beside function types
// FILE: lib/Lib.kt
package lib
context(c: () -> Int) fun f(a: (Int) -> Int): Int = a(1) + c()
context(c: () -> Int) fun ((Int) -> Int).g(): Int = this(1) + c()
context(c: (Int, Int) -> Int) fun String.h(a: () -> Int, b: (String) -> Int): Int = c(a(), b(this))
class M { context(c: (Int, Int) -> Int) fun h(a: () -> Int, b: (String) -> Int): Int = c(a(), b("abc")) }
@JvmInline value class V(val s: String) {
    context(c: (Int, Int) -> Int) fun h(a: () -> Int, b: (String) -> Int): Int = c(a(), b(s))
    fun ((Int) -> String).e(a: () -> Int): String = this(a()) + s
}
// FILE: Main.kt
import lib.*
fun main() {
    val zero: () -> Int = { 5 }
    val two: (Int, Int) -> Int = { a, b -> a * b }
    context(zero) { println(f { it + 1 }) }
    context(zero) { val k: (Int) -> Int = { it + 1 }; println(k.g()) }
    context(two) { println("ab".h({ 3 }) { it.length }) }
    context(two) { println(M().h({ 3 }) { it.length }) }
    context(two) { println(V("abcd").h({ 3 }) { it.length }) }
    with(V("v")) { val k: (Int) -> String = { "$it" }; println(k.e { 3 }) }
}
