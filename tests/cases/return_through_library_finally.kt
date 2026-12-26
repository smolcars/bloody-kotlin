import l.*

// A return out of a lambda runs the finally blocks of the library functions around it once.
class Cur(var n: Int, val name: String) : java.io.Closeable {
    fun moveToNext() = n-- > 0
    override fun close() { println("close $name") }
}
fun find(c: Cur, k: Int): String? {
    try {
        c.items { if (it.n == k) return "found ${it.n}" }
    } catch (e: Exception) { println("caught") }
    return null
}
fun state(c: Cur, k: Int): Pair<Int, Boolean> {
    c.items { cur ->
        val n = cur.n
        if (n == k) {
            return if (n > 1) { val d = n * 2; if (d > 5) Pair(d, true) else Pair(0, false) } else Pair(n, false)
        }
    }
    return Pair(-1, false)
}
fun outer(c: Cur) { c.items { a -> Cur(2, "in").items { b -> if (a.n == 1 && b.n == 0) return; println("${a.n} ${b.n}") } } }
fun num(c: Cur): Long { c.items { if (it.n == 0) return 7L }; return 0 }
fun fin(c: Cur): Int { c.fin2 { if (it == 2) return it }; return -1 }
fun lab(c: Cur): Int { var s = 0; c.items { if (it.n == 1) return@items; s += 10 + it.n }; return s }
fun main() {
    println(find(Cur(3, "a"), 1)); println(find(Cur(3, "b"), 9)); println(state(Cur(4, "c"), 3)); println(state(Cur(3, "d"), 1))
    outer(Cur(3, "o")); println(num(Cur(2, "e"))); println(fin(Cur(4, "f"))); println(lab(Cur(3, "g")))
}
// FILE: lib/L.kt
package l
import java.io.Closeable
interface C : Closeable
inline fun <T> T.items(op: (T) -> Unit) where T : Closeable {
    use { while (next(this)) op(this) }
}
fun next(c: Any) = c.javaClass.getMethod("moveToNext").invoke(c) as Boolean
inline fun Any.fin2(op: (Int) -> Unit) {
    var i = 0
    try { try { while (next(this)) op(i++) } finally { println("inner $i") } } finally { println("outer"); for (k in 0..1) println(k) }
}
