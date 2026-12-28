interface R { fun go(n: Int): Int }
inline fun chain(crossinline b: (Int) -> Int): R {
    val o = object { val k = 2; fun m(c: Int) = c + b(k); inline fun i(c: (Int) -> Int) = c(1) + b(k) }
    val p = object { fun q(n: Int) = o.m(n) * 2 }
    val u = object { fun q(n: Int) = n }
    return object : R { override fun go(n: Int) = p.q(n) + u.q(n) }
}
inline fun nests(crossinline b: (Int) -> Int): R {
    val o = object { val k = 2; fun m(c: Int) = c + b(k) }
    return object : R { override fun go(n: Int): Int { val z = object : R { override fun go(n: Int) = o.m(n) + 1 }; return z.go(n) } }
}
inline fun fromObject(crossinline b: (Int) -> Int): R {
    val o = object { val k = 2; fun m(c: Int) = c + b(k) }
    return object : R { override fun go(n: Int) = o.m(n) }
}
fun main() {
    println(chain { it + 100 }.go(7)); println(chain { it + 200 }.go(7))
    println(fromObject { it + 100 }.go(7)); println(nests { it + 100 }.go(7))
}
