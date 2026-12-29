// A reference names a member of an implicit receiver before a top-level function of the same name
class A {
    fun u(x: Int) = "A$x"
    fun d(x: Int, y: Int = 1) = "d$x$y"
    fun v(vararg x: Int) = "v${x.size}"
    inner class Inner {
        fun inside() = id(::u)(5)
    }
}

fun u(x: Int) {}
fun d(x: Int) = x
fun v(x: Int) = x

fun <T> id(x: T): T = x

fun A.extension() = id(::u)(3)

class B : Base() {
    fun f() = listOf(::u).map { it(7) }
}

open class Base {
    fun u(x: Int) = "Base$x"
}

class C(private val tag: String = "private") {
    private fun m(x: Int) {}
    fun own() = id(::tag).get()
}

val C.tag get() = 5
fun C.m(x: Int) = "em$x"

fun box(): String {
    with(A()) {
        val z = id(::u)
        if (z(1) != "A1") return "with: ${z(1)}"
        if (listOf(::u)[0](2) != "A2") return "listOf"
        if (id(::d)(1, 2) != "d12") return "default"
        if (id(::v)(intArrayOf(1, 2)) != "v2") return "vararg"
    }
    if (A().extension() != "A3") return "extension"
    if (A().Inner().inside() != "A5") return "inner"
    if (B().f() != listOf("Base7")) return "base"
    if (id(C::m)(C(), 2) != "em2") return "private function"
    if (id(C()::m)(3) != "em3") return "private function, bound"
    if (id(C()::tag).get() + 1 != 6) return "private property"
    if (id(C::tag).get(C()) + 1 != 6) return "private property, unbound"
    if (C().own() != "private") return "own"
    return "OK"
}

fun main() = println(box())
