// CASE: go to a function without a receiver where that one's doesn't take them
fun make() = "made"
fun need(x: Any?) = "need $x"
fun <T> T.on(f: T.() -> String) = "ext " + f()
fun <T> on(f: () -> T) = "plain " + f()
fun Any.pick(f: () -> String) = "ext " + f()
fun pick(f: (Int) -> String) = "plain " + f(1)
fun number(x: Int) = "number $x"
fun over() = "none"
fun over(x: Any?) = "one"
val top = "top"
class C(val given: String = "given") {
    override fun toString() = "C"
    val member = "member"
    fun own() = "own"
    fun taking(c: C) = "taking $c"
    fun <T> generic(x: T) = "generic $x"
    fun a() = run(::make)
    fun b() = run(::own)
    fun c() = run(C::own)
    fun d() = run(::need)
    fun e() = run(::taking)
    fun f() = on(::make) + " " + on(::over)
    fun g() = pick(::number) + " " + pick(::make)
    fun h() = run(::top) + run(::member) + run(C::member)
    fun i() = run(::C).given
    fun j() = runCatching(::make).getOrNull() + " " + runCatching(::own).getOrNull()
    fun k() = with("text") { run(::make) + " " + run(::own) + " " + run(String::length) + " " + run(::need) }
    fun l() = run((::make)) + " " + run(this::own) + " " + this.run(::need)
    fun m() = run(::generic)
    fun n() = run(if (member == "") ::make else ::own)
    inner class I { fun a() = run(::own) + " " + run(::make) + " " + run(I::b); fun b() = "inner" }
}
fun String.o() = run(::make) + " " + run(String::length) + " " + run(::need)
fun main() {
    val c = C()
    println("${c.a()}, ${c.b()}, ${c.c()}, ${c.d()}, ${c.e()}, ${c.f()}, ${c.g()}, ${c.h()}, ${c.i()}, ${c.j()}")
    println("${c.k()}, ${c.l()}, ${c.m()}, ${c.n()}, ${c.I().a()}, ${"o".o()}")
}
// CASE: leave out default values, and find members of objects
fun f() = "top"
fun all(x: Int = 1, y: Int = 2) = "$x$y"
class C(val given: String = "given") {
    companion object { fun f(x: Int) = "companion $x"; fun make() = "made"; val prop = "prop" }
    fun other(y: Int = 3) = "other $y"
    fun a() = 1.let(::f)
    fun b() = run(::make) + run(::prop)
    fun c() = run(::all) + run(::C).given
    fun d() = run(C::other) + run(::other)
    fun e() = with("text") { run(::other) + run(::make) + run(::C).given }
}
object O {
    fun own() = "own"
    fun a() = run(::own)
    class N { fun a() = run(::own) + run(O::own) }
}
open class P { fun inherited() = "inherited"; companion object { fun of() = "of" } }
class Q : P() { fun a() = run(::inherited) + run(::of) }
class Out { fun out() = "out"; inner class In { fun a() = run(::out) + run(this@Out::out) } }
fun main() {
    val c = C()
    println("${c.a()}, ${c.b()}, ${c.c()}, ${c.d()}, ${c.e()}")
    println("${O.a()}, ${O.N().a()}, ${Q().a()}, ${Out().In().a()}")
}
// CASE: tell functional interfaces and suspend functions apart
fun interface Zero { fun go(): String }
fun interface One { fun go(x: Int): String }
fun Any.sam(s: One) = "ext " + s.go(1)
fun sam(s: Zero) = "plain " + s.go()
fun Any.later(f: suspend (Int) -> String) = "ext"
fun later(f: suspend () -> String) = "plain"
fun zero() = "zero"
fun one(x: Int) = "one $x"
suspend fun waiting() = "waiting"
class C {
    fun a() = sam(::zero) + ", " + sam(::one)
    fun b() = later(::waiting) + ", " + later(::one) + ", " + later(::zero)
}
fun main() { println(C().a() + ", " + C().b()) }
