// The first check of these lambdas doesn't know the type that is wanted of them. It finds no errors that stay.
fun <T> later(f: () -> T): T = f()

fun <T> change(f: (T) -> T): (T) -> T = f

fun over(x: Int): Int = x + 1

fun over(x: String): String = x

interface Shape

class Ring(val r: Int) : Shape

class Box(val b: Int) : Shape

class Holder<T>(var t: T)

fun reference(): (Int) -> Int = run { ::over }

fun references(): List<(Int) -> Int> = run { listOf(::over) }

fun change(): (Int) -> Int = run { println("change"); change { it + 1 } }

fun changes(): List<(Int) -> Int> = run { listOf({ it + 1 }) }

fun byName(): Map<String, (Int) -> Int> = run { mapOf("a" to { it + 1 }) }

fun late(): Lazy<(Int) -> Int> = run { lazy { { it + 1 } } }

fun longs(b: Boolean): List<Long> = run { if (b) emptyList() else listOf(1) }

fun order(): Comparator<String> = run { compareBy { it.length } }

fun shapes(): Set<Shape> = 1.let { setOf(Ring(it), Box(it)) }

fun byte(b: Boolean): Byte = run { if (b) 1 else 2 }

fun holder(): Holder<Long?> = later { Holder(1) }

// What the first check has found out at its end doesn't hold at the start of the second one.
fun assigned(): Long {
    var r: Any = "ab"
    if (r !is String) return 1
    return run { val m = r.length; r = 1; if (m > 0) 1 else 2 }
}

fun nulled(): List<(Int) -> Int> {
    var r: String? = "abc"
    return run { val m = r?.length ?: 0; r = null; listOf({ it + m }) }
}

fun initialized(): List<(Int) -> Int> {
    val x: Int
    return run { x = 1; listOf({ it + x }) }
}

fun returning(q: Any): Byte = run { if (q !is String) return 5; if (q.length > 1) 1 else 2 }

fun declaring(): Long = run {
    class L(val v: Int)
    val l = L(1)
    fun g() = l.v
    if (g() > 0) 1 else 2
}

fun objects(q: String?): List<(Int) -> Int> = run { val o = object { val n = q?.length }; listOf({ it + (o.n ?: 0) }) }

// Its first check rewrites the body: safe calls, assignments of elements, loops and destructuring.
fun safe(q: String?): List<(Int) -> Int> = run { val n = q?.length; listOf({ it + (n ?: 0) }) }

fun safeInFunction(q: String?): List<(Int) -> Int> = run {
    fun n() = q?.length
    listOf({ it + (n() ?: 0) })
}

fun safeInClass(q: String?): List<(Int) -> Int> = run {
    class C { val n = q?.length }
    val o = C()
    listOf({ it + (o.n ?: 0) })
}

fun elements(q: Array<Int>): List<(Int) -> Int> = run { q[0]++; q[0] += 2; val m = mutableListOf(1); m += 3; m[0] += 4; listOf({ it + q[0] + m.sum() }) }

fun loop(q: String): Long = run { var i = 0; i++; i += 2; val (a, b) = q to i; for (x in 0..1) i += x + a.length; if (b > 5) 1 else i.toLong() }

fun nested(q: List<Int>): List<(Int) -> Int> = run { val s = "$q ${q.map { it + 1 }}"; val z = q.fold(0) { a, b -> a + b }; listOf({ it + z + s.length }) }

fun branches(q: Any): List<(Int) -> Int> = run { val z = when (q) { is String -> q.length; is Int -> q; else -> 0 }; val r = runCatching { z / 0 }.getOrElse { 7 }; listOf({ it + z + r }) }

fun delegate(q: String?): List<(Int) -> Int> = run { val f = { x: Int -> x + (q?.length ?: 0) }; val u = f(1); val l by lazy { u }; listOf({ it + l }) }

fun main() {
    println("${reference()(1)} ${references()[0](1)} ${change()(1)} ${changes()[0](1)} ${byName()["a"]!!(1)} ${late().value(1)}")
    println("${longs(true)} ${longs(false)[0] + 1L} ${listOf("bb", "a").sortedWith(order())} ${shapes().size} ${byte(true)} ${holder().t}")
    println("${assigned()} ${nulled()[0](1)} ${initialized()[0](1)} ${returning(1)} ${returning("ab")} ${declaring()} ${objects("ab")[0](1)}")
    println("${safe("ab")[0](1)} ${safeInFunction("ab")[0](1)} ${safeInClass("ab")[0](1)} ${elements(arrayOf(1))[0](1)}")
    println("${loop("a")} ${nested(listOf(1, 2))[0](1)} ${branches("ab")[0](1)} ${delegate("ab")[0](1)}")
}
