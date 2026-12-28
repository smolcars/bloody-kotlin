// An inline member puts its crossinline parameter in a lambda, and the inline function around it is used again in its own lambda.
interface R { fun go(n: Int): Int }
inline fun twice(crossinline f: (Int) -> Int): R = object : R {
    inline fun m(crossinline c: (Int) -> Int): Int { val r = { c(4) + 1 }; return r() }
    override fun go(n: Int): Int = m { f(n) + it }
}
inline fun other(crossinline z: (Int) -> Int): R = object : R {
    inline fun k(crossinline c: (Int) -> Int): Int { val r = object { fun run(q: Int) = c(q) - 1 }; return r.run(9) }
    override fun go(n: Int): Int = k { twice { q -> z(it) + n + q }.go(it) }
}
inline fun wrap(crossinline w: (Int) -> Int): R = twice { w(it) + 1 }
inline fun viaObject(crossinline b: (Int) -> Int): R {
    val o = object { inline fun m(crossinline c: (Int) -> Int): Int { val r = { c(4) + 1 }; return r() } }
    return object : R { override fun go(n: Int): Int = o.m { it * n + b(it) } }
}
class H(val h: Int) {
    inline fun own(crossinline b: (Int) -> Int): R = object : R {
        inline fun m(crossinline c: (Int) -> Int): Int { val r = { c(4) + h }; return r() }
        override fun go(n: Int): Int = m { h * n + b(it) }
    }
}
class Button { var click: R? = null }
inline fun on(b: Button, crossinline h: (Int) -> Int) {
    b.click = object : R {
        private inline fun guarded(crossinline c: () -> Int): Int { val task = { c() }; return task() }
        override fun go(n: Int): Int = guarded { h(n) }
    }
}
fun main() {
    val x = 10
    val s = StringBuilder()
    var t = 0
    println(twice { a -> s.append(a); val q = twice { s.append(it); it + x }; q.go(a) }.go(3))
    println(twice { a -> other { it + a }.go(a) + wrap { it + a }.go(a) }.go(3))
    println(other { a -> t += a; twice { b -> other { it + a + b + t }.go(b) }.go(a) }.go(3))
    println(viaObject { a -> viaObject { it + a + x }.go(a) }.go(3))
    println(H(2).own { a -> H(5).own { it + a + x }.go(a) }.go(3))
    val (a, b) = listOf(Button(), Button())
    on(a) { p -> on(b) { q -> p * q }; p + 1 }
    println("${a.click!!.go(5)} ${b.click!!.go(6)} $s $t")
}
