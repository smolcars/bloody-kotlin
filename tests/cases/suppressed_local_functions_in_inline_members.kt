// FILE: lib/Lib.kt
@file:Suppress("NOT_YET_SUPPORTED_IN_INLINE", "OVERRIDE_BY_INLINE")

package lib

import kotlin.coroutines.*

// Copies of an inline function have its local functions as methods of their own, or call those of its class.
interface R { fun go(): Any? }
fun hold(f: () -> Any?) = f()
var next: Continuation<Unit>? = null
suspend fun pause() = suspendCoroutine<Unit> { next = it }
suspend fun wait(f: suspend () -> Any?) = f()
fun done(f: suspend () -> Any?): Any? {
    var result: Any? = "none"
    f.startCoroutine(Continuation(EmptyCoroutineContext) { result = it.getOrElse { e -> e.toString() } })
    while (next != null) next!!.also { next = null }.resume(Unit)
    return result
}

interface Defaults { fun inherits(g: () -> Any? = { 40 }): Any? }
class C(val n: Int) : Defaults {
    inline fun body(p: Int): Any? {
        val k = 1
        fun h(x: Int = n): Int = if (x == 0) k + p else h(x - 1) + 1
        return listOf(h(), h(1), hold { h(2) }, object : R { override fun go() = h(3) }.go())
    }
    inline fun <reified T> inDefault(t: T, r: R = run {
        fun mk(): R = object : R { override fun go() = n + 10 }
        mk()
    }): R = r
    inline fun <reified T> nested(): Any? {
        fun String.h(): Any? {
            fun i() = length + n
            return hold { i() }
        }
        return listOf("abc".h(), T::class.simpleName)
    }
    inline val property: Any?
        get() {
            fun h() = n + 20
            return h()
        }
    private inline fun own(): Any? {
        fun h() = n + 30
        return h()
    }
    fun callsOwn() = listOf(own(), hold { own() }, object : R { override fun go() = own() }.go())
    suspend inline fun suspends(p: Int): Any? {
        suspend fun h(x: Int = n): Int {
            pause()
            return x + p
        }
        return listOf(h(), h(1), wait { h(2) })
    }
    override inline fun inherits(g: () -> Any?) = listOf(n, g())
}
suspend inline fun top(p: Int): Any? {
    suspend fun h(): Int {
        pause()
        return p
    }
    return h()
}
class SameModule {
    fun f(c: C) = with(c) {
        listOf(body(2), hold { body(3) }, inDefault("").go(), nested<String>(), property, inherits { 41 }, done { suspends(4) }, done { listOf(suspends(5), top(6)) })
    }
}
// FILE: Main.kt
package app

import lib.*

class Other {
    fun f(c: C) = with(c) {
        listOf(body(2), hold { body(3) }, inDefault("").go(), nested<String>(), property, inherits { 41 }, inherits(), done { suspends(4) }, done { listOf(suspends(5), top(6)) })
    }
    fun g(c: C) = object : R { override fun go(): Any? = listOf(c.body(7), done { c.suspends(8) }) }.go()
}

fun main() {
    println(SameModule().f(C(5)))
    println(Other().f(C(6)))
    println(Other().g(C(7)))
    println(C(8).callsOwn())
}
