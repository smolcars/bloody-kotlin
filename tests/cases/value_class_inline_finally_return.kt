// A library value class's inline member with try/finally and a non-local return.
// FILE: lib/Lib.kt
package lib
@JvmInline
value class V(val x: Int) {
    inline fun runIt(f: (Int) -> Int): Int {
        var r = 0
        try {
            r = f(x)
        } finally {
            println("fin:$x:$r")
        }
        return r
    }
    inline fun runCatch(f: (Int) -> Int): Int {
        try {
            return f(x)
        } catch (e: RuntimeException) {
            return -1
        } finally {
            println("cfin:$x")
        }
    }
    inline fun forward(f: (Int) -> Int): Int = runIt(f)
}
// FILE: Main.kt
import lib.*
fun a(): Int {
    V(7).runIt { if (it > 0) return it + 1; it }
    return 0
}
fun b(): Int {
    V(9).runCatch { if (it > 0) return it + 2; it }
    return 0
}
fun c(): Int {
    V(5).forward { if (it > 0) return it * 3; it }
    return 0
}
fun main() {
    println(a())
    println(b())
    println(c())
}
