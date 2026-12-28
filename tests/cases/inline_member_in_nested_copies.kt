interface Op { fun op(x: Int): Int }
class K(val k: Int) {
    inline fun f0(crossinline b0: (Int) -> Int, crossinline b1: (Int) -> Int): Op { var w0 = b1(k); return object : Op {
        val a1 = k; var c1 = w0
        inline fun mi3(n0: Int, c0: (Int) -> Int, c1: () -> Int): Int = ((b0(if (3 > n0) b1(4) else k) * 3 + c1()) * 3 + c0(w0)) * 3 + b1(w0) + k
        override fun op(x: Int): Int { c1 += x; return mi3(mi3(w0, { a1 + w0 }, { 8 }), { c1 + it }, { x }) + b1(a1) * 3 + b0(a1) }
    } }
}
fun t1(p: Int): Int { val m = p; return K(p).f0({ a -> K(2).f0({ m + it }, { it + a }).op(a) }, { it + 7 }).op(p) }
fun t2(p: Int): Int { val m = p; return K(p).f0({ a -> K(2).f0({ m + it }, { b -> K(p).f0({ p }, { a }).op(b) }).op(a) }, { it + 7 }).op(p) }
fun t3(p: Int): Int { val m = p; return K(p).f0({ a -> K(2).f0({ b -> K(a).f0({ m + b }, { m }).op(p) }, { it + 1 }).op(a) }, { it }).op(p) }
fun t4(p: Int): Int { val m = p; return K(p).f0({ m + it }, { it + 7 }).op(p) }
fun main() { for (p in 0..3) println("${t4(p)} ${t1(p)} ${t2(p)} ${t3(p)}") }
