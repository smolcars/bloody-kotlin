// CASE: public inline object with private object property and in-place lambda
// FILE: lib/Lib.kt
package lib
inline fun makeInPlace(crossinline b: () -> String): Any = object {
    private val o = object { override fun toString() = "O" }
    fun f() = { "$o${b()}" }()
    fun g(x: Int) = ({ y: Int -> "$o$x$y${b()}" })(2)
    fun h() = { "$o${b()}" }.invoke()
    fun r(flag: Boolean) = (l@ { if (flag) return@l "${o}1"; "${o}2" })()
    fun anon(x: Int) = (fun(y: Int): Int { if (y < 0) return -1; return x + y })(3)
    fun recv() = (fun Int.() = this + 1)(6)
    fun dstr() = { (a, c): Pair<Int, Int> -> a + c }(4 to 5)
    override fun toString() = "${f()}:${g(1)}:${h()}:${r(true)}:${r(false)}:${anon(2)}:${recv()}:${dstr()}"
}
// FILE: Main.kt
import lib.*
fun main() {
    println(makeInPlace { "B" })
}
// CASE: copied library object with inlined private function and setter writing field
// FILE: lib/Lib.kt
package lib
inline fun makeMut(crossinline b: () -> String): Any = object {
    private fun s(v: Int) { q = v }
    var q = 1
    var p = 2
        private set
    private fun setBoth(a: Int, c: Int) {
        s(a)
        p = c
    }
    override fun toString(): String {
        setBoth(8, 9)
        return "$q:$p:${b()}"
    }
}
// FILE: Main.kt
import lib.*
fun main() {
    println(makeMut { "B" })
}
// CASE: public inline calling inline member of its own object from another package
// FILE: lib/Lib.kt
package lib
inline fun runObj(x: Int, crossinline b: () -> String): String {
    val o = object {
        inline fun call(): String = "$x:${b()}"
    }
    return o.call()
}
class Host(val tag: String) {
    inline fun runHost(x: Int, crossinline b: () -> String): String {
        val o = object {
            inline fun call(): String = "$tag:$x:${b()}"
        }
        return o.call()
    }
}
// FILE: Main.kt
package other
import lib.*
fun main() {
    println("${runObj(7) { "OK" }}:${Host("H").runHost(8) { "GO" }}")
}
// CASE: inline member of inline function object called on object of another call
// PRINTS: 1:2:2:2:2:2:2:2:2:10
// PRINTS: 1:2:4:2:4:2:4:4:2:10
// PRINTS: 1:10:10:10:10:10:10:10:10:10
// PRINTS: 1:10:20:10:20:10:20:20:10:10
// PRINTS: 1a1a:1a1a
// PRINTS: 2b1a:2b1a
// FILE: lib/Lib.kt
package lib
inline fun both(a: () -> Int, c: () -> Int) = "${a()}:${c()}"
// FILE: Main.kt
import lib.both
val saved = mutableListOf<Any>()
val savedVia = mutableListOf<Any>()
val savedCross = mutableListOf<Any>()
@Suppress("UNCHECKED_CAST")
fun <T> cast(a: Any): T = a as T
inline fun helper(g: () -> Int) = g()
inline fun defer(crossinline c: () -> String): String {
    val r = object { fun go() = c() }
    return r.go()
}
class Box(val id: Int) {
    inline fun runCall(x: Int, store: MutableList<Any>, crossinline b: () -> Int): String {
        val o = object {
            val v = x
            inline fun m(f: () -> Int) = "$v:${b()}:${f()}:${helper(b)}:${helper(f)}:${both(b, f)}:${both(f, b)}:${id}"
        }
        store.add(o)
        val target = if (store.size > 1) cast(store[0]) else o
        return target.m(b)
    }
    inline fun via(i: Int) = runCall(i, savedVia) { id }
}
class Host(val n: String) {
    inline fun r(crossinline b: () -> String): String {
        val o = object {
            inline fun k(crossinline f: () -> String): String {
                val l = { f() + b() }
                return "${defer { f() + b() }}:${l()}"
            }
        }
        savedCross.add(o)
        val t = if (savedCross.size > 1) cast(savedCross[0]) else o
        return t.k(b)
    }
    fun a(z: String) = r { n + z }
}
fun main() {
    val b1 = Box(10)
    val b2 = Box(20)
    for (i in 1..2) {
        val y = i * 2
        val box = if (i == 1) b1 else b2
        println(box.runCall(i, saved) { y })
    }
    for (i in 1..2) {
        val box = if (i == 1) b1 else b2
        println(box.via(i))
    }
    println(Host("1").a("a"))
    println(Host("2").a("b"))
}
