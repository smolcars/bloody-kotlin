interface R { fun go(n: Int): Int }

inline fun direct(crossinline b: (Int) -> Int): R = object : R {
    inline fun m(c: (Int) -> Int) = c(3) + b(1)
    override fun go(n: Int): Int = m { it * n } + b(n)
}

inline fun crossed(crossinline b: (Int) -> Int): R = object : R {
    inline fun m(crossinline c: (Int) -> Int): Int { val r = Runnable { println(c(4) + b(2)) }; r.run(); return b(7) }
    override fun go(n: Int): Int = m { it * n + b(it) }
}

inline fun early(crossinline b: (Int) -> Int): R = object : R {
    inline fun m(c: (Int) -> Int): Int { try { return c(3) } finally { println("m ${b(1)}") } }
    override fun go(n: Int): Int { m { if (n > 5) return -1; b(it) }; return m { it + n } }
}

inline fun chained(crossinline b: (Int) -> Int): R = object : R {
    inline fun one(c: (Int) -> Int) = c(1) + b(10)
    inline fun two(c: (Int) -> Int) = one { x -> c(x) + b(x) } + one { it }
    override fun go(n: Int): Int = two { it + b(n) }
}

class Holder(val k: Int) {
    inline fun made(crossinline b: (Int) -> Int): R = object : R {
        inline fun m(c: (Int) -> Int) = c(k) + b(k)
        override fun go(n: Int): Int = m { it * n + k }
    }
    fun use(z: Int) = made { it + z + k }.go(2)
}

inline val Int.doubled: Int get() = this * 2
inline fun property(crossinline b: (Int) -> Int): R = object : R {
    inline val p: Int get() = b(5)
    override fun go(n: Int): Int = p + n.doubled
}

inline fun outside(crossinline b: (Int) -> Int): Int {
    val o = object { var k = 1; inline fun m(c: (Int) -> Int) = c(3) + b(k) }
    o.k = 5
    return o.m { it * 2 } + o.m { b(it) }
}
inline fun twice(crossinline f: (Int) -> Int): R = object : R { override fun go(n: Int) = f(n) + f(n + 1) }
inline fun passing(crossinline b: (Int) -> Int): R = object : R {
    inline fun m(c: (Int) -> Int) = c(3) + twice(b).go(1) + twice { b(it) + 1 }.go(2)
    override fun go(n: Int) = m { it + n } + m(b)
}
inline fun defaults(crossinline b: (Int) -> Int): R = object : R {
    inline fun m(a: Int = b(8), c: (Int) -> Int = { it }) = c(a) + b(1)
    override fun go(n: Int) = m() + m(n) + m { it + n }
}
inline fun arrays(crossinline b: (Int) -> Int): R = object : R {
    inline fun m(n: Int) = Array(n) { b(it) }.sum() + IntArray(n, b).sum() + Array(n, b).size
    override fun go(n: Int) = m(n)
}
inline fun operators(crossinline b: (Int) -> Int): R = object : R {
    inline operator fun Int.rem(c: (Int) -> Int) = c(this) - b(this)
    inline var p: Int get() = b(1); set(x) { b(x) }
    inline fun String.len(c: () -> Int) = b(length) + c()
    override fun go(n: Int): Int { p = n; return n % { it * 50 } + p + "abc".len { n } }
}
class Reader(var open: Int) {
    inline fun use(crossinline b: Reader.(Int) -> Int): R = object : R {
        inline fun m(c: (Int) -> Int): Int { open++; try { return c(1) + b(2) } finally { open-- } }
        override fun go(n: Int): Int { val a = m { it + n }; return a + m { return open * 1000 } }
    }
    fun other(o: Reader, q: Int): R = o.use { x -> open * 100 + this@Reader.open * 10 + x + q }
}
inline fun nested(crossinline b: (Int) -> Int): R = object : R {
    inline fun m(crossinline c: (Int) -> Int): R = twice { x -> c(x) + b(x * 10) }
    override fun go(n: Int): Int = m { it + n }.go(2)
}
inline fun again(crossinline b: (Int) -> Int): R = object : R {
    inline fun m(c: (Int) -> Int) = c(0) + b(1)
    override fun go(n: Int): Int = m { it + n }
}
inline fun reads(n: Int, crossinline b: () -> Unit): R = object : R {
    inline fun m(c: () -> Unit): Int { c(); b(); return n }
    override fun go(n: Int): Int = m { b(); b() }
}

fun main() {
    var seen = 0
    val x = 100
    println(direct { it + x }.go(2))
    println(direct { seen += it; seen }.go(2))
    println(crossed { it + x }.go(3))
    println(early { it + x }.go(3)); println(early { it + x }.go(9))
    println(chained { it * 2 + x }.go(5))
    println(Holder(3).use(4)); println(Holder(3).made { it + x }.go(4))
    println(property { it + x }.go(1))
    println(seen)

    seen = 0
    println(outside { seen += it; it + x }); println(seen)
    println(passing { it + x }.go(1))
    println(defaults { it * 2 + x }.go(1))
    println(arrays { it * 2 + x }.go(3))
    println(operators { seen += it; it * 2 + x }.go(3)); println(seen)
    val r = Reader(3); println(r.other(Reader(5), 7).go(2)); println(r.open)
    println(nested { it + x }.go(4))
    println(again { a -> again { b -> a * 1000 + b + x }.go(5) + again { it }.go(6) }.go(7))
    println(again { a -> val y = a + 1; again { b -> again { y * 100 + it + b }.go(b) }.go(y) }.go(1))
    println(reads(9) { seen++ }.go(1)); println(seen)
}
