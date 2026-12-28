// A jump out of nested copies runs each finally block with the variables and lambdas of its own copy.

interface Op { fun run(): Int }

inline fun each(n: Int, block: (Int) -> Unit) { for (i in 0 until n) try { block(i) } finally { print("f$i ") } }
inline fun once(n: Int, block: (Int) -> Unit) { val i = n; try { block(i) } finally { print("once$i ") } }
inline fun later(crossinline block: (Int) -> Int): () -> Int = { block(2) + 1 }
inline fun made(crossinline block: (Int) -> Int): Op = object : Op { override fun run() = block(3) }
inline fun <T> ended(crossinline end: (Int) -> Int, block: (Int) -> T): T { val k = 7; try { return block(k) } finally { print("e${end(k)} ") } }
inline fun inLambda(crossinline end: (Int) -> Int, block: () -> Unit) { try { block() } finally { print("l${later { end(it) }()} ") } }
inline fun inObject(crossinline end: (Int) -> Int, block: () -> Unit) { try { block() } finally { print("o${object : Op { override fun run() = end(4) }.run()} ") } }
inline fun inCopy(crossinline end: (Int) -> Int, block: () -> Unit) { try { block() } finally { print("c${made { end(it) }.run()} ") } }
inline fun <reified T> kind(v: Any, block: () -> Unit) { try { block() } finally { print("${T::class.simpleName}:${v is T} ") } }

// The finally block calls the lambda that the jump is in, so its code is in itself.
inline fun again(n: Int, a: (Int) -> Int, b: (Int) -> Int): Int { val q = n + 1; try { a(b(n)) } finally { a(run { var y = q; y }); b(b(n)) }; return 0 }
var calls = 0
fun counted(): Int = ++calls
fun pair(x: Int, y: Int, z: Int): Int { print("($x $y $z) "); return x + y }

fun loops(): Int { for (k in 0..3) each(2) { x -> each(3) { y -> if (y > k) continue; if (k == 2) break; print("[$k$x$y] ") } }; return 1 }
fun outer(): Int { once(5) { x -> once(3) { y -> if (y > 2) return x } }; return 0 }
fun label(): Int { once(5) l@{ x -> once(3) { y -> if (y > 2) return@l }; print(x) }; return 2 }
fun lambdas(k: Int): Int { inLambda({ it + k }) { inObject({ it * k }) { inCopy({ it - k }) { if (k > 0) return 3 } } }; return 4 }
fun same(k: Int): Int { inCopy({ it + k }) { inCopy({ it * 10 + k }) { inObject({ it }) { inObject({ -it }) { if (k > 0) return 5 } } } }; return 6 }
fun changed(): Int { var sum = 0; ended({ sum += it; sum }) { x -> ended({ sum += x * it; sum }) { y -> return sum + x + y } } }
fun forward(): String { ended({ v -> ended({ it - 1 }) { w -> v * w } }) { x -> kind<Long>(5L) { kind<Int>(5L) { return "s$x" } } }; return "" }
fun ownFinally(): Int { try { once(1) { x -> once(2) { return x } } } finally { once(8) { x -> print("own$x ") } }; return 0 }
fun leaves(): Int { for (i in 0..3) try { while (true) { once(i) { if (i > 1) return i; break } } } finally { if (i == 2) break }; return 9 }
fun inItself(p: Int): Int { again(1, { v -> var w = v * 2; again(p, { u -> print("$u$v$w "); u + v + w }, { y -> if (p > 3) return v + w; y }) }, { v -> v }); return 0 }
fun ahead(p: Int): Int { again(1, { v -> pair(z = counted(), y = counted(), x = again(p, { u -> u }, { y -> if (p > 3) return y; y })) }, { v -> v }); return 0 }

fun main() {
    println(loops())
    println(outer())
    println(label())
    for (k in 0..1) { println(lambdas(k)); println(same(k)) }
    println(changed())
    println(forward())
    println(ownFinally())
    println(leaves())
    for (p in 3..4) { println(inItself(p)); println(ahead(p)) }
}
