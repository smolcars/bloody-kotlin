// A crossinline lambda is passed on to an inline member that calls it in a lambda of its own, while
// other code of the same object calls it too. Copies of the same function are nested in each other.
interface R { fun go(n: Int): Int }
class Button { var on: R? = null }
inline fun Button.click(crossinline h: (Int) -> Int) {
    on = object : R {
        private inline fun safe(crossinline c: (Int) -> Int): Int {
            val job = { try { c(1) } catch (e: ArithmeticException) { val again = { h(5) }; again() } }
            return job()
        }
        override fun go(n: Int): Int = safe { h(it - 1) } + safe(h)
    }
}
inline fun locals(crossinline b: (Int) -> Int): R = object : R {
    inline fun m(crossinline c: (Int) -> Int): Int {
        val r = { val q = { val x = 1; val y = 2; val z = 3; x + y + z + b(0) }; q() + c(0) }
        return r()
    }
    override fun go(n: Int): Int = m(b)
}
inline fun either(crossinline b: (Int) -> Int): R = object : R {
    inline fun m(crossinline c: (Int) -> Int): Int { val r = { val q = { b(1) }; q() + c(2) }; return r() }
    override fun go(n: Int): Int = if (n < 0) m(b) else b(n)
}
inline fun nested(a: Int, crossinline b: (Int) -> Int): R = object : R {
    inline fun k(crossinline d: (Int) -> Int): Int { val r = { d(1) }; return r() }
    inline fun m(crossinline c: (Int) -> Int): Int { val r = { k { c(7) + b(0) * 2 } }; return r() }
    override fun go(n: Int): Int = m { b(a) }
}
fun real(f: (Int) -> Int) = f
class K(val k: Int) {
    inline fun held(a: Int, crossinline b: (Int) -> Int): R {
        var u = k
        return object : R {
            inline fun last(crossinline c: (Int) -> Int, crossinline d: (Int) -> Int): Int = real { d(u) + 1 }(1)
            inline fun m(crossinline c: (Int) -> Int): Int { val r = { last(c, { c(7) }) }; return r() }
            override fun go(n: Int): Int { u += n; return m({ b(a) }) }
        }
    }
}
fun main() {
    val p = 10
    val button = Button()
    button.click { p / it }
    println(button.on!!.go(3))
    println(locals { it + p }.go(3))
    println("${either { it + p }.go(3)} ${either { it * p }.go(-3)}")
    println(nested(5) { x -> nested(x + 1) { it }.go(0) * 100 + x }.go(3))
    for (i in 0..2) {
        var t = i
        println("${K(1).held(i, { t += K(it).held(i + 1, { it }).go(t); t }).go(1)} $t")
    }
}
