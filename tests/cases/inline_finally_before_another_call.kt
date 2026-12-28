import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

// A jump out of the lambda runs a finally block, and later calls of the same inline function get their own lambdas.
// The compiler sees the lambda or object of an assignment like += twice.
val late = mutableListOf<() -> Unit>()
inline fun add(crossinline c: () -> Unit, b: () -> Unit) { b(); late += { c() } }
inline fun addTwo(crossinline c: () -> Unit, crossinline d: () -> Unit, b: () -> Unit) { late += { d(); c() }; b(); late += { c(); late.size.let { println("size ${it > 0}"); d() } } }
class Events { var h: (() -> Unit)? = null; operator fun plus(f: () -> Unit): Events { h = f; return this } }
inline fun on(e: Events, crossinline c: () -> Unit, b: () -> Unit) { var x = e; x += object : () -> Unit { override fun invoke() { c() } }; b() }
class Box(var f: () -> Int) { operator fun inc(): Box { val g = f; f = { g() + 1 }; return this } }
inline fun counted(crossinline c: () -> Int, b: () -> Unit): Int { val list = mutableListOf(Box { c() }); b(); list[0].f = { c() * 2 }; list[0]++; return list[0].f() }

fun one(s: Int, p: Int, leave: Boolean) { try { add({ println("one p=$p s=$s") }) { if (leave) return } } finally { println("finally") } }
fun two(q: Int, r: Int) { add({ println("two r=$r q=$q") }) { println("b") } }
fun small(p: Int, leave: Boolean) { try { add({ println("small $p") }) { if (leave) return } } finally { println("finally") } }
fun three(q: Int, r: Int) { add({ println("three $r") }) { println("b") } }
fun locked(l: ReentrantLock, s: Int, leave: Boolean) { l.withLock { add({ println("locked $s") }) { if (leave) return } } }
fun four(l: Long, r: Int, u: Int) { add({ println("four $r $u $l") }) { println("b") } }
fun pair(a: String, b: Long, leave: Boolean) { for (i in 0..1) { try { addTwo({ println("pair $a") }, { println("pair $b $i") }) { if (leave) continue; if (i == 1) return } } finally { add({ println("in finally $i $a") }) { println("nested") } } } }
fun five(b: Int, a: Double) { addTwo({ println("five $a") }, { println("five $b") }) { println("b") } }
fun event(e: Events, s: Int, leave: Boolean) { try { on(e, { println("event $s") }) { if (leave) return } } finally { println("finally") } }
fun six(e: Events, r: Int) { on(e, { println("six $r") }) { println("b") } }
fun count(n: Long, m: Int, leave: Boolean): Int { try { return counted({ m + n.toInt() }) { if (leave) return -1 } } finally { println("finally") } }
fun seven(m: Int, n: Int): Int = counted({ m * 10 + n }) { println("b") }

fun main() {
    for (leave in listOf(false, true)) {
        one(1, 2, leave); two(3, 4); small(1, leave); three(2, 3)
        locked(ReentrantLock(), 1, leave); four(2L, 4, 5); pair("a", 7L, leave); five(8, 1.5)
        late.forEach { it() }
        late.clear()
        val e = Events(); event(e, 1, leave); e.h!!(); six(e, 4); e.h!!()
        println(count(1L, 2, leave)); println(seven(3, 4))
    }
}
