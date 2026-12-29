// CASE: inherited ones
// REJECT: it is private in 'Base'
open class V { fun f() = 1; val p = 1; var q = 1; fun String.e() = 1; val String.x get() = 1 }
open class Base { private companion object : V() }
class Sub : Base() {
    fun a() = f()
    fun b() = p
    fun c() { q = 2 }
    fun d() = "".e()
    fun e() = "".x
    fun g() = { f() + p }
    fun h() = ::f
    val i = f()
    init { p.toString() }
    fun j() = Base.f()
    fun k() = Base.p
    fun l() { Base.q = 2 }
}
fun main() {}
// CASE: its own ones
// REJECT: it is private in 'Base'
open class Base { private companion object { fun f() = 1; val p = 1; var q = 1; fun String.e() = 1; val String.x get() = 1 } }
class Sub : Base() {
    fun a() = f()
    fun b() = p
    fun c() { q = 2 }
    fun d() = "".e()
    fun e() = "".x
    fun g() = { f() + p }
    fun h() = ::f
    fun i() = Base.f()
    fun j() = Base.p
}
fun main() {}
// CASE: of a receiver
// REJECT: it is private in 'A'
class A { private val x = 1; private var y = 1; private fun z() = 1 }
fun a(a: A) = with(a) { x }
fun b(a: A) { with(a) { y = 2 } }
fun c(a: A) = with(a) { z() }
fun A.d() = x
fun A.e() { y = 1 }
fun A.f() = z()
fun g(a: A) = with(a) { x.toString() + 1 }
fun main() {}
