// A lambda in an object that other modules copy with the function around it.
// FILE: lib/lib.kt
package lib
fun interface Act { fun act(i: Int): Int }
inline fun field(crossinline f: () -> Any?) = object { val a = { listOf(f()) }; fun go() = a() }.go()
inline fun method(crossinline f: (Int) -> Int) = object : Act {
    private val k = 10
    private fun hidden(x: Int) = x + k
    override fun act(i: Int) = listOf(i, i + 1).map { f(it) }.sumOf { hidden(it) } + call { hidden(f(it)) }
    fun call(g: (Int) -> Int) = g(5)
}
inline fun lazily(crossinline f: () -> String) = object { val v by lazy { f() + "!" }; override fun toString() = v }.toString()
inline fun nested(crossinline f: () -> Int) = object {
    fun go() = object { val g = { { f() + 1 }() + 1 }; fun h() = g() }.h()
}.go()
inline fun runnable(crossinline f: () -> Unit) = object { val r = Runnable { f() }; fun go() = r.run() }.go()
inline fun plain() = object { var count = 0; val inc = { count++ }; fun go(): Int { inc(); inc(); return count } }.go()
private inline fun hidden(crossinline f: () -> Int) = object { val a = { f() }; fun go() = a() }.go()
fun useHidden() = hidden { 40 }
@PublishedApi internal inline fun published(crossinline f: () -> Int) = object { val a = { f() }; fun go() = a() }.go()
inline fun viaPublished(crossinline f: () -> Int) = published { f() + 1 }
class C(private val p: Int) {
    inline fun member(crossinline f: (C) -> Int) = object { val a = { f(this@C) + open() }; fun go() = a() }.go()
    fun open() = p
}
// FILE: Main.kt
import lib.*
fun main() {
    var n = 1
    println(field { n++ })
    println(method { it * 2 + n }.act(3))
    println(lazily { "v$n" })
    println(nested { n * 7 })
    runnable { n += 5 }
    println(plain() + n)
    println(useHidden())
    println(viaPublished { n + 100 })
    println(C(9).member { it.open() + n })
}
