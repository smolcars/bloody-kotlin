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
// PRINTS: 1:2:2:2:2:10
// PRINTS: 1:2:4:2:4:10
// FILE: Main.kt
val saved = mutableListOf<Any>()
@Suppress("UNCHECKED_CAST")
fun <T> cast(a: Any): T = a as T
inline fun helper(g: () -> Int) = g()
class Box(val id: Int) {
    inline fun runCall(x: Int, crossinline b: () -> Int): String {
        val o = object {
            val v = x
            inline fun m(f: () -> Int) = "$v:${b()}:${f()}:${helper(b)}:${helper(f)}:${id}"
        }
        saved.add(o)
        val target = if (saved.size > 1) cast(saved[0]) else o
        return target.m(b)
    }
}
fun main() {
    val b1 = Box(10)
    val b2 = Box(20)
    for (i in 1..2) {
        val y = i * 2
        val box = if (i == 1) b1 else b2
        println(box.runCall(i) { y })
    }
}
